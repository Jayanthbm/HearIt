package com.jayanth.hearit.dashboard

import android.content.Context
import android.content.Intent
import android.media.AudioDeviceCallback
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jayanth.hearit.core.common.model.AudioOutputSettings
import com.jayanth.hearit.core.common.model.HistoryStatus
import com.jayanth.hearit.core.common.model.LockCondition
import com.jayanth.hearit.core.common.model.ScreenCondition
import com.jayanth.hearit.core.database.HistoryQuery
import com.jayanth.hearit.core.database.HistoryRepository
import com.jayanth.hearit.core.datastore.SettingsRepository
import com.jayanth.hearit.core.tts.AnnouncementSection
import com.jayanth.hearit.core.tts.BuiltAnnouncement
import com.jayanth.hearit.core.tts.SectionKind
import com.jayanth.hearit.core.tts.SpeechSettings
import com.jayanth.hearit.core.tts.TextToSpeechEngine
import com.jayanth.hearit.core.tts.TtsError
import com.jayanth.hearit.core.tts.UtteranceListener
import com.jayanth.hearit.service.AnnouncementService
import com.jayanth.hearit.service.SessionStore
import com.jayanth.hearit.setup.AudioOutputProbe
import com.jayanth.hearit.setup.DetectedOutput
import com.jayanth.hearit.setup.TestAnnouncementState
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Drives the dashboard (master prompt §13, phase P12).
 *
 * Reads live settings observations and the service-status flow, loads the newest history
 * rows, and exposes explicit start/stop/test events. It never starts the service on its
 * own: only [onStartService] (the Start button) does that, and only the service reports
 * itself running afterwards.
 *
 * Privacy: the dashboard state carries app names and outcomes from history, never message
 * text or senders; nothing is logged here (master prompt §17).
 */
@HiltViewModel
class DashboardViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val settingsRepository: SettingsRepository,
    private val historyRepository: HistoryRepository,
    private val sessionStore: SessionStore,
    private val serviceStatus: ServiceStatusMonitor,
    private val serviceControl: ServiceControl,
    private val audioOutputs: AudioOutputProbe,
    private val engine: TextToSpeechEngine,
) : ViewModel() {

    private val _state = MutableStateFlow(DashboardUiState())
    val state: StateFlow<DashboardUiState> = _state.asStateFlow()

    private val audioManager = context.getSystemService(AudioManager::class.java)

    private val audioDeviceCallback = object : AudioDeviceCallback() {
        override fun onAudioDevicesAdded(addedDevices: Array<out AudioDeviceInfo>?) {
            refreshAudioOutput()
        }

        override fun onAudioDevicesRemoved(removedDevices: Array<out AudioDeviceInfo>?) {
            refreshAudioOutput()
        }
    }

    init {
        audioManager?.registerAudioDeviceCallback(audioDeviceCallback, null)
        viewModelScope.launch {
            settingsRepository.settings.collect { settings ->
                val connected = audioOutputs.connectedOutputs()
                val resolvedOutput = resolveActiveOutput(settings.eligibility.audioOutput, connected)
                _state.update { current ->
                    current.copy(
                        loaded = true,
                        enabledAppCount = settings.enabledApps.size,
                        audioOutput = settings.eligibility.audioOutput,
                        outputLabel = resolvedOutput,
                        screenCondition = settings.eligibility.screenCondition,
                        lockCondition = settings.eligibility.lockCondition,
                        speechRate = settings.speech.speechRate,
                        speechVolume = settings.speech.volumeLevel,
                        isAdaptiveSpeedEnabled = sessionStore.isAdaptiveSpeedEnabled,
                        isVoiceBoostEnabled = sessionStore.isVoiceBoostEnabled,
                    )
                }
                refreshMultipointState()
            }
        }
        viewModelScope.launch {
            serviceStatus.state.collect { snapshot ->
                _state.update { current ->
                    current.copy(
                        service = snapshot,
                        lastStopReason = if (snapshot.isRunning) null else sessionStore.lastStopReason,
                    )
                }
                refreshMultipointState()
            }
        }
        viewModelScope.launch {
            historyRepository.observeCount().collect { count ->
                _state.update { current -> current.copy(totalAnnouncementsCount = count) }
            }
        }
        val startOfDay = getStartOfDayMillis()
        viewModelScope.launch {
            historyRepository.observeCountSinceAndStatus(startOfDay, HistoryStatus.ANNOUNCED).collect { count ->
                _state.update { current -> current.copy(todayAnnouncedCount = count) }
            }
        }
        viewModelScope.launch {
            historyRepository.observeCountSinceAndStatus(startOfDay, HistoryStatus.SKIPPED).collect { count ->
                _state.update { current -> current.copy(todaySkippedCount = count) }
            }
        }
        onRefresh()
    }

    private fun resolveActiveOutput(
        audioOutput: AudioOutputSettings,
        connected: List<DetectedOutput>,
    ): String? {
        val allowedIds = audioOutput.allowedBluetoothIds
        // 1. Check connected Bluetooth outputs allowed by policy
        val allowedBluetooth = connected.firstOrNull { output ->
            output.isBluetooth && audioOutput.allowBluetooth &&
                (allowedIds == null || (output.id != null && allowedIds.contains(output.id)))
        }
        if (allowedBluetooth != null) {
            return allowedBluetooth.label
        }

        // 2. Check connected Wired outputs allowed by policy
        val allowedWired = connected.firstOrNull { output ->
            !output.isBluetooth && audioOutput.allowWired
        }
        if (allowedWired != null) {
            return allowedWired.label
        }

        // 3. Fallback to Phone Speaker if allowed by policy
        if (audioOutput.allowPhoneSpeaker) {
            return "Phone Speaker"
        }

        return null
    }

    private fun getStartOfDayMillis(): Long {
        val calendar = java.util.Calendar.getInstance()
        calendar.set(java.util.Calendar.HOUR_OF_DAY, 0)
        calendar.set(java.util.Calendar.MINUTE, 0)
        calendar.set(java.util.Calendar.SECOND, 0)
        calendar.set(java.util.Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }

    /**
     * Re-reads the values that have no reactive source yet (session mute flag, connected
     * outputs) and reloads the history summary. Called when the screen resumes.
     */
    fun onRefresh() {
        val connected = audioOutputs.connectedOutputs()
        val currentAudioOutput = _state.value.audioOutput
        val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
        val isExempt = powerManager?.isIgnoringBatteryOptimizations(context.packageName) == true
        _state.update {
            it.copy(
                temporaryMuteActive = sessionStore.isTemporaryMuteActive,
                temporaryMuteMinutes = if (sessionStore.isTemporaryMuteActive) it.temporaryMuteMinutes else null,
                outputLabel = resolveActiveOutput(currentAudioOutput, connected),
                testSpeechDismissed = sessionStore.isTestSpeechDismissed,
                isRepeatShortcutEnabled = sessionStore.isRepeatLastShortcutEnabled,
                isBatteryOptimizationExempt = isExempt,
                isBatteryWarningDismissed = sessionStore.isBatteryWarningDismissed,
                lastStopReason = if (sessionStore.isStarted) null else sessionStore.lastStopReason,
            )
        }
        loadRecentHistory()
    }

    /** Instantly re-probes connected audio outputs on hardware change events. */
    fun refreshAudioOutput() {
        val connected = audioOutputs.connectedOutputs()
        val currentAudioOutput = _state.value.audioOutput
        val resolved = resolveActiveOutput(currentAudioOutput, connected)
        _state.update { it.copy(outputLabel = resolved) }
        refreshMultipointState()
    }

    override fun onCleared() {
        super.onCleared()
        audioManager?.unregisterAudioDeviceCallback(audioDeviceCallback)
    }

    /** Dismisses the battery optimization warning banner on the dashboard. */
    fun onDismissBatteryWarning() {
        sessionStore.isBatteryWarningDismissed = true
        _state.update { it.copy(isBatteryWarningDismissed = true) }
    }

    /** Prompts user to exempt Hear It from battery optimizations for uninterrupted background speech. */
    fun onRequestBatteryExemption() {
        try {
            val directIntent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                data = Uri.parse("package:${context.packageName}")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(directIntent)
            return
        } catch (_: Exception) {
            // Fall through to standard app details or ignore settings
        }
        try {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", context.packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            try {
                context.startActivity(
                    Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                )
            } catch (_: Exception) {
                // Ignore if settings cannot be opened
            }
        }
    }

    /** Sets temporary mute for the given duration in minutes (P16). */
    fun onTemporaryMuteClicked(durationMinutes: Int) {
        val action = when (durationMinutes) {
            15 -> AnnouncementService.ACTION_TEMPORARY_MUTE_15MIN
            30 -> AnnouncementService.ACTION_TEMPORARY_MUTE_30MIN
            60 -> AnnouncementService.ACTION_TEMPORARY_MUTE_60MIN
            120 -> AnnouncementService.ACTION_TEMPORARY_MUTE_120MIN
            -1 -> AnnouncementService.ACTION_TEMPORARY_MUTE_INDEFINITE
            else -> AnnouncementService.ACTION_TEMPORARY_MUTE_TOGGLE
        }
        sendServiceAction(action)
        _state.update { it.copy(temporaryMuteActive = true, temporaryMuteMinutes = durationMinutes) }
    }

    /** Clears the temporary mute state. */
    fun onTemporaryMuteCleared() {
        sendServiceAction(AnnouncementService.ACTION_TEMPORARY_MUTE_TOGGLE)
        _state.update { it.copy(temporaryMuteActive = false, temporaryMuteMinutes = null) }
    }

    /** Toggles Priority Announce on/off (P17). */
    fun onPriorityAnnounceToggled(active: Boolean) {
        sendServiceAction(
            if (active) {
                AnnouncementService.ACTION_PRIORITY_ANNOUNCE_ON
            } else {
                AnnouncementService.ACTION_PRIORITY_ANNOUNCE_OFF
            },
        )
    }

    /** Turns Priority Announce ON for [durationMinutes] (`<= 0` = Until turned off) (#4). */
    fun onPriorityAnnounceDurationSelected(durationMinutes: Int) {
        val durationMs = if (durationMinutes > 0) durationMinutes * 60_000L else -1L
        val intent = Intent(context, AnnouncementService::class.java)
            .setAction(AnnouncementService.ACTION_PRIORITY_ANNOUNCE_ON)
            .putExtra(AnnouncementService.EXTRA_PRIORITY_DURATION_MILLIS, durationMs)
        context.startService(intent)
    }

    /** Toggles explicit Multipoint pause/resume for the active Bluetooth earphone. */
    fun onToggleMultipointPause() {
        sendServiceAction(AnnouncementService.ACTION_MULTIPOINT_BUSY_TOGGLE)
    }

    fun refreshMultipointState() {
        val activeBt = runCatching { audioOutputs.connectedOutputs().firstOrNull { it.isBluetooth } }.getOrNull()
        val capable = activeBt?.id != null && sessionStore.isMultipointCapableFor(activeBt.id)
        val paused = capable && sessionStore.isMultipointBusyFor(activeBt?.id)
        _state.update { it.copy(isMultipointCapable = capable, isMultipointPaused = paused) }
    }

    /** Clears pending and call-held notifications from the queue (#8). */
    fun onClearQueue() {
        sendServiceAction(AnnouncementService.ACTION_CLEAR_QUEUE)
    }

    /** Re-speaks the last spoken announcement if available (#25). */
    fun onRepeatLastAnnouncement() {
        sendServiceAction(AnnouncementService.ACTION_REPEAT)
    }

    /** Updates the global screen condition requirement. */
    fun onScreenConditionChanged(condition: ScreenCondition) {
        viewModelScope.launch {
            settingsRepository.update { current ->
                current.copy(eligibility = current.eligibility.copy(screenCondition = condition))
            }
        }
    }

    /** Updates the global lock condition requirement. */
    fun onLockConditionChanged(condition: LockCondition) {
        viewModelScope.launch {
            settingsRepository.update { current ->
                current.copy(eligibility = current.eligibility.copy(lockCondition = condition))
            }
        }
    }

    /** Explicit Start (master prompt §4): the service reports back through the monitor. */
    fun onStartService() {
        val audioOutput = state.value.audioOutput
        if (!audioOutput.allowPhoneSpeaker) {
            val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
            val devices = audioManager?.getDevices(AudioManager.GET_DEVICES_OUTPUTS).orEmpty()
            val hasHeadphones = devices.any { device ->
                device.type == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP ||
                    device.type == AudioDeviceInfo.TYPE_BLUETOOTH_SCO ||
                    (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && device.type == AudioDeviceInfo.TYPE_BLE_HEADSET) ||
                    device.type == AudioDeviceInfo.TYPE_WIRED_HEADSET ||
                    device.type == AudioDeviceInfo.TYPE_WIRED_HEADPHONES ||
                    device.type == AudioDeviceInfo.TYPE_USB_HEADSET
            }
            if (!hasHeadphones) {
                _state.update { it.copy(showNoAudioOutputWarning = true) }
                return
            }
        }
        sessionStore.lastStopReason = null
        _state.update { it.copy(lastStopReason = null) }
        serviceControl.startAnnouncements()
    }

    fun onConfirmStartWithSpeaker() {
        viewModelScope.launch {
            settingsRepository.update { current ->
                current.copy(
                    eligibility = current.eligibility.copy(
                        audioOutput = current.eligibility.audioOutput.copy(allowPhoneSpeaker = true),
                    ),
                )
            }
            sessionStore.lastStopReason = null
            _state.update { it.copy(showNoAudioOutputWarning = false, lastStopReason = null) }
            serviceControl.startAnnouncements()
        }
    }

    fun onConfirmStartAnyway() {
        sessionStore.lastStopReason = null
        _state.update { it.copy(showNoAudioOutputWarning = false, lastStopReason = null) }
        serviceControl.startAnnouncements()
    }

    fun onDismissNoAudioOutputWarning() {
        _state.update { it.copy(showNoAudioOutputWarning = false) }
    }

    /** Explicit Stop (master prompt §4). */
    fun onStopService() {
        sessionStore.lastStopReason = null
        _state.update { it.copy(lastStopReason = null) }
        serviceControl.stopAnnouncements()
    }

    /** Searches history with the dashboard's filter state (P18). */
    fun onHistorySearch(filter: DashboardFilterState) {
        viewModelScope.launch {
            val entries = readHistory(toQuery(filter))
            entries?.let { publishHistory(it) } ?: run { }
        }
    }

    /** Clears all history. The screen asks for confirmation before calling this (P18). */
    fun onHistoryClearAll() {
        viewModelScope.launch {
            runCatching { historyRepository.deleteAll() }
                .onSuccess { loadRecentHistory() }
                .onFailure {
                    _state.update { it.copy(historyUnavailable = true, recentHistoryLoaded = true) }
                }
        }
    }

    /**
     * Speaks the fixed test announcement through the configured engine.
     *
     * Like the setup test, it bypasses the queue and history entirely, so it can never
     * create a history entry or disturb a pending announcement (master prompt §14).
     */
    fun onTestAnnouncement(text: String) {
        val announcement = BuiltAnnouncement(
            sections = listOf(AnnouncementSection(SectionKind.MESSAGE, text)),
            pauseBetweenSectionsMillis = 0L,
        )
        _state.update { it.copy(testAnnouncement = TestAnnouncementState.SPEAKING) }

        val accepted = engine.speak(
            announcement = announcement,
            settings = SpeechSettings(),
            listener = object : UtteranceListener {
                override fun onComplete(announcement: BuiltAnnouncement) {
                    _state.update { it.copy(testAnnouncement = TestAnnouncementState.COMPLETED) }
                }

                override fun onError(announcement: BuiltAnnouncement, error: TtsError) {
                    _state.update { it.copy(testAnnouncement = TestAnnouncementState.FAILED) }
                }
            },
        )
        if (!accepted) {
            _state.update { it.copy(testAnnouncement = TestAnnouncementState.FAILED) }
        }
    }

    /** Permanently dismisses the home test speech prompt. */
    fun onDismissTestSpeech() {
        sessionStore.isTestSpeechDismissed = true
        _state.update { it.copy(testSpeechDismissed = true) }
    }

    /**
     * Loads the newest history rows for the dashboard summary.
     *
     * The service records every pipeline outcome (L3), so this is empty only when nothing
     * has been announced yet. A read failure is surfaced as
     * [DashboardUiState.historyUnavailable] instead of being swallowed, because an
     * unreadable database is something the user should see.
     */
    private fun loadRecentHistory() {
        viewModelScope.launch {
            val entries = readHistory(HistoryQuery(limit = RECENT_HISTORY_LIMIT))
            entries?.let { publishHistory(it) } ?: run { }
        }
    }

    /** Reads one page, reporting failure through state instead of throwing. */
    private suspend fun readHistory(query: HistoryQuery) =
        runCatching { historyRepository.page(query) }.getOrElse { error ->
            _state.update {
                it.copy(
                    recentHistory = emptyList(),
                    recentHistoryLoaded = true,
                    historyUnavailable = true,
                )
            }
            null
        }

    private fun publishHistory(entries: List<com.jayanth.hearit.core.database.HistoryEntry>) {
        _state.update {
            it.copy(
                recentHistory = entries.map { entry ->
                    RecentAnnouncement(
                        id = entry.id,
                        appName = entry.appName,
                        status = entry.status,
                        recordedAtMillis = entry.recordedAtMillis,
                    )
                },
                recentHistoryLoaded = true,
                historyUnavailable = false,
            )
        }
    }

    /**
     * Maps the UI filter onto the database query.
     *
     * The free-text query goes to `searchText`, which matches app name, sender or stored
     * message text — the same field the History screen searches, so both surfaces agree.
     */
    private fun toQuery(filter: DashboardFilterState): HistoryQuery = HistoryQuery(
        packageName = filter.filterPackageName,
        status = filter.filterStatus,
        appName = filter.filterAppName,
        searchText = filter.query.trim().takeIf { it.isNotEmpty() },
        sender = filter.filterSender,
        dateFrom = filter.filterDateFrom,
        dateTo = filter.filterDateTo,
        sortBy = when (filter.filterSortBy) {
            DashboardSortBy.RecentFirst -> HistoryQuery.SortBy.RecentFirst
            DashboardSortBy.OldestFirst -> HistoryQuery.SortBy.OldestFirst
            DashboardSortBy.ByApp -> HistoryQuery.SortBy.ByApp
        },
    )

    private fun sendServiceAction(action: String) {
        context.startService(Intent(context, AnnouncementService::class.java).setAction(action))
    }

    companion object {

        /** Rows shown in the dashboard summary; the history feature owns paging. */
        const val RECENT_HISTORY_LIMIT: Int = 5

        /** Number of rows per page when browsing history (P18). */
        const val HISTORY_PAGE_SIZE: Int = 20
    }
}
