package com.jayanth.hearit.wear

import com.google.android.gms.wearable.MessageEvent
import com.google.android.gms.wearable.WearableListenerService
import com.jayanth.hearit.core.database.HistoryRepository
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.json.JSONObject

/**
 * Listens for requests from the Wear OS companion app.
 */
@AndroidEntryPoint
class PhoneWearableListenerService : WearableListenerService() {

    @Inject
    lateinit var historyRepository: HistoryRepository

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onMessageReceived(messageEvent: MessageEvent) {
        when (messageEvent.path) {
            "/request/sync" -> {
                WearDataLayerSync.syncAllNow(this) { _, _ -> }
                WearDataLayerSync.syncRecentHistory(this, historyRepository)
                val sessionStore = com.jayanth.hearit.service.SessionStore(this)
                val isRunning = sessionStore.isStarted
                val activeBtId = runCatching {
                    com.jayanth.hearit.setup.AndroidAudioOutputProbe(this).connectedOutputs()
                        .firstOrNull { it.isBluetooth }?.id
                }.getOrNull()
                val isCapableNow = isRunning && activeBtId != null && sessionStore.isMultipointCapableFor(activeBtId)
                WearDataLayerSync.syncMultipointStatus(
                    this,
                    isCapable = isCapableNow,
                    isPaused = isCapableNow && sessionStore.isMultipointBusyFor(activeBtId),
                )
            }
            "/multipoint/toggle" -> {
                val serviceIntent = android.content.Intent(this, com.jayanth.hearit.service.AnnouncementService::class.java).apply {
                    action = com.jayanth.hearit.service.AnnouncementService.ACTION_MULTIPOINT_BUSY_TOGGLE
                }
                startService(serviceIntent)
            }
            "/history/delete" -> {
                runCatching {
                    val json = JSONObject(String(messageEvent.data, Charsets.UTF_8))
                    val historyId = json.optLong("historyId", 0L)
                    val key = json.optString("id", "")
                    scope.launch {
                        if (historyId != 0L) {
                            historyRepository.delete(historyId)
                        } else if (key.isNotBlank()) {
                            val entry = historyRepository.latestFor(key)
                            if (entry != null) {
                                historyRepository.delete(entry.id)
                            }
                        }
                    }
                }
            }
            else -> super.onMessageReceived(messageEvent)
        }
    }
}
