package com.jayanth.hearit.applications

import android.content.Intent
import android.provider.Settings
import android.text.format.DateUtils
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.FilterAlt
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.jayanth.hearit.R
import com.jayanth.hearit.ui.components.StatusPill
import com.jayanth.hearit.ui.components.SwipeToDeleteContainer
import kotlinx.coroutines.launch
import com.jayanth.hearit.core.common.model.AppCategory
import com.jayanth.hearit.core.common.model.DefaultAppCategories
import com.jayanth.hearit.core.common.model.IntelligencePresets
import com.jayanth.hearit.core.common.model.MatchTarget
import com.jayanth.hearit.core.common.model.MediaReplacementRule
import com.jayanth.hearit.core.common.model.SyncNoiseRule
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.VisibilityOff
import com.jayanth.hearit.core.common.model.AppPriority
import com.jayanth.hearit.core.common.model.AudioFocusPolicy
import com.jayanth.hearit.core.common.model.HistoryStatus
import com.jayanth.hearit.core.common.model.HistoryStorageMode
import com.jayanth.hearit.core.common.model.KeywordMatchMode
import com.jayanth.hearit.core.common.model.SkipReason
import com.jayanth.hearit.core.database.HistoryEntry
import com.jayanth.hearit.core.rules.KeywordMatcher
import com.jayanth.hearit.history.getDateGroup
import com.jayanth.hearit.history.skipReasonLabel
import com.jayanth.hearit.ui.components.verticalScrollbar

/**
 * Entry point of the Applications feature (master prompt §5, phase P13).
 */
@Composable
fun ApplicationsRoute(
    viewModel: ApplicationsViewModel,
    onDetailBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.state.collectAsState()
    val settings = state.settings
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    var filterType by rememberSaveable { mutableIntStateOf(0) } // 0 = All, 1 = Selected, 2 = Unselected (persisted across details view & configuration changes)

    LaunchedEffect(Unit) {
        viewModel.userMessage.collect { message ->
            snackbarHostState.showSnackbar(
                message = message,
                duration = androidx.compose.material3.SnackbarDuration.Short,
            )
        }
    }
    LaunchedEffect(viewModel) {
        viewModel.historyUndoMessage.collect {
            val result = snackbarHostState.showSnackbar(
                message = "Notification deleted",
                actionLabel = "Undo",
                duration = androidx.compose.material3.SnackbarDuration.Long,
            )
            if (result == androidx.compose.material3.SnackbarResult.ActionPerformed) {
                viewModel.onUndoDeleteHistory()
            }
        }
    }

    BackHandler(enabled = settings != null) {
        if (onDetailBack != null) onDetailBack() else viewModel.onCloseApp()
    }
    BackHandler(enabled = settings == null && state.isSelectionMode) { viewModel.onClearSelection() }

    Box(modifier = modifier.fillMaxSize()) {
        AnimatedContent(
            targetState = settings != null,
            transitionSpec = {
                if (targetState) {
                    slideInHorizontally(animationSpec = tween(280, easing = FastOutSlowInEasing)) { it } +
                        fadeIn(animationSpec = tween(280)) togetherWith
                        slideOutHorizontally(animationSpec = tween(280, easing = FastOutSlowInEasing)) { -it } +
                        fadeOut(animationSpec = tween(280))
                } else {
                    slideInHorizontally(animationSpec = tween(280, easing = FastOutSlowInEasing)) { -it } +
                        fadeIn(animationSpec = tween(280)) togetherWith
                        slideOutHorizontally(animationSpec = tween(280, easing = FastOutSlowInEasing)) { it } +
                        fadeOut(animationSpec = tween(280))
                }
            },
            label = "AppSettingsNavigationTransition",
            modifier = Modifier.fillMaxSize(),
        ) { isShowingSettings ->
            if (!isShowingSettings || settings == null) {
                ApplicationsListScreen(
                    state = state,
                    icons = viewModel.icons,
                    filterType = filterType,
                    onFilterTypeChange = { filterType = it },
                    onQueryChange = viewModel::onQueryChange,
                    onToggleApp = viewModel::onToggleApp,
                    onTogglePriorityAnnounce = viewModel::onTogglePriorityAnnounce,
                    onOpenApp = viewModel::onOpenApp,
                    onSelectAllVisible = viewModel::onSelectAllVisible,
                    onDeselectAllVisible = viewModel::onDeselectAllVisible,
                    onToggleSelectionMode = viewModel::onToggleSelectionMode,
                    onToggleSelectPackage = viewModel::onToggleSelectPackage,
                    onSelectAllForBatch = viewModel::onSelectAllForBatch,
                    onClearSelection = viewModel::onClearSelection,
                    onBatchSetEnabled = viewModel::onBatchSetEnabled,
                    onBatchSetPriorityAnnounce = viewModel::onBatchSetPriorityAnnounce,
                    onBatchResetToGlobal = viewModel::onBatchResetToGlobal,
                    onSetAppCategory = viewModel::onSetAppCategory,
                    onResetAppCategory = viewModel::onResetAppCategory,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                AppSettingsScreen(
                    state = settings,
                    icons = viewModel.icons,
                    onBack = viewModel::onCloseApp,
                    onToggleEnabled = { viewModel.onToggleApp(settings.packageName) },
                    onTogglePriorityAnnounce = { viewModel.onTogglePriorityAnnounce(settings.packageName) },
                    onSpeechRateChanged = viewModel::onSpeechRateChanged,
                    onSpeechPitchChanged = viewModel::onSpeechPitchChanged,
                    onSpeechVoiceChanged = viewModel::onSpeechVoiceChanged,
                    onAutoDismissChanged = viewModel::onAutoDismissChanged,
                    onPriorityChanged = viewModel::onPriorityChanged,
                    onHistoryStorageModeChanged = viewModel::onHistoryStorageModeChanged,
                    onHistoryRetentionChanged = viewModel::onHistoryRetentionChanged,
                    onRespectDndChanged = viewModel::onRespectDndChanged,
                    onQueueDuringCallChanged = viewModel::onQueueDuringCallChanged,
                    onAudioFocusChanged = viewModel::onAudioFocusChanged,
                    onAddFilter = viewModel::onAddFilter,
                    onRemoveFilter = viewModel::onRemoveFilter,
                    onFilterModeChanged = viewModel::onFilterModeChanged,
                    onToggleFilterEnabled = viewModel::onToggleFilterEnabled,
                    onSetSkipOtp = viewModel::onSetSkipOtp,
                    onUpdateAnnouncementOrder = viewModel::onUpdateAnnouncementOrder,
                    onSetSkipMediaOnlyNotifications = viewModel::onSetSkipMediaOnlyNotifications,
                    onSetHideSkippedMediaFromHistory = viewModel::onSetHideSkippedMediaFromHistory,
                    onSetSkipMediaScope = viewModel::onSetSkipMediaScope,
                    snackbarHostState = snackbarHostState,
                    onResetToGlobal = viewModel::onResetToGlobal,
                    onPlayHistoryEntry = viewModel::onPlayHistoryEntry,
                    onStopPlaying = viewModel::onStopPlaying,
                    onDeleteHistoryEntry = viewModel::onDeleteHistoryEntry,
                    onDeleteMultipleHistoryEntries = viewModel::onDeleteMultipleHistoryEntries,
                    onClearAppHistory = viewModel::onClearAppHistory,
                    onSpokenNameChanged = viewModel::onSpokenNameChanged,
                    onSetCategory = { category -> viewModel.onSetAppCategory(settings.packageName, category) },
                    onResetCategory = { viewModel.onResetAppCategory(settings.packageName) },
                    onMessagingPolishEnabledChanged = viewModel::onMessagingPolishEnabledChanged,
                    onSetMessagingNoiseRule = viewModel::onSetMessagingNoiseRule,
                    onRemoveMessagingNoisePhrase = viewModel::onRemoveMessagingNoisePhrase,
                    onLoadDefaultNoiseRules = viewModel::onLoadDefaultNoiseRules,
                    onHideNoisePhraseMatchesChanged = viewModel::onHideNoisePhraseMatchesChanged,
                    onSetMessagingMediaMapping = viewModel::onSetMessagingMediaMapping,
                    onRemoveMessagingMediaMapping = viewModel::onRemoveMessagingMediaMapping,
                    onLoadDefaultMediaMappings = viewModel::onLoadDefaultMediaMappings,
                    onImportMediaMappings = viewModel::onImportMediaMappings,
                    onOpenAppNotificationSettings = {
                        val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                            .putExtra(Settings.EXTRA_APP_PACKAGE, settings.packageName)
                        runCatching { context.startActivity(intent) }
                    },
                    onConfirmHistoryPlayBypass = viewModel::onConfirmHistoryPlayBypass,
                    onDismissHistoryPlayBlocked = viewModel::onDismissHistoryPlayBlocked,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 12.dp, start = 16.dp, end = 16.dp)
                .zIndex(99f),
        )
    }
}

/**
 * The app list: search, filter/batch selection, and modern app cards.
 */
@Composable
private fun ApplicationsListScreen(
    state: ApplicationsUiState,
    icons: AppIconLoader,
    filterType: Int,
    onFilterTypeChange: (Int) -> Unit,
    onQueryChange: (String) -> Unit,
    onToggleApp: (String) -> Unit,
    onTogglePriorityAnnounce: (String) -> Unit,
    onOpenApp: (String) -> Unit,
    onSelectAllVisible: (Collection<String>) -> Unit,
    onDeselectAllVisible: (Collection<String>) -> Unit,
    onToggleSelectionMode: (String?) -> Unit,
    onToggleSelectPackage: (String) -> Unit,
    onSelectAllForBatch: (Collection<String>) -> Unit,
    onClearSelection: () -> Unit,
    onBatchSetEnabled: (Boolean) -> Unit,
    onBatchSetPriorityAnnounce: (Boolean) -> Unit,
    onBatchResetToGlobal: () -> Unit,
    onSetAppCategory: (String, com.jayanth.hearit.core.common.model.AppCategory?) -> Unit = { _, _ -> },
    onResetAppCategory: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var showSystemApps by rememberSaveable { mutableStateOf(false) }
    var showCategoriesDialog by rememberSaveable { mutableStateOf(false) }
    // "Priority" tab removed; keep star toggle on rows. Coerce any persisted priority filter.
    LaunchedEffect(filterType) {
        if (filterType !in 0..2) onFilterTypeChange(0)
    }
    val displayedApps = remember(
        state.visibleApps,
        state.enabledApps,
        filterType,
        showSystemApps,
    ) {
        val base = if (showSystemApps) state.visibleApps else state.visibleApps.filter { !it.isSystemApp || it.packageName in state.enabledApps }
        when (filterType) {
            1 -> base.filter { it.packageName in state.enabledApps }
            2 -> base.filter { it.packageName !in state.enabledApps }
            else -> base
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 8.dp),
    ) {
        // Morphe-style Capsule Search Bar (~52dp height, vertically centered with decorationBox, zero text cut-off)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )

                BasicTextField(
                    value = state.query,
                    onValueChange = onQueryChange,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 15.sp,
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    decorationBox = { innerTextField ->
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            if (state.query.isEmpty()) {
                                Text(
                                    text = "Search installed apps…",
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                        fontSize = 15.sp,
                                    ),
                                    maxLines = 1,
                                )
                            }
                            innerTextField()
                        }
                    },
                )

                if (state.query.isNotEmpty()) {
                    IconButton(
                        onClick = { onQueryChange("") },
                        modifier = Modifier.size(32.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Clear search",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Filter Tabs: All / Selected / Unselected (Full Row Modern Capsule Segments)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                val filters = listOf(
                    0 to "All",
                    1 to "Enabled (${state.enabledApps.size})",
                    2 to "Off",
                )
                filters.forEach { (type, label) ->
                    val isSelected = filterType == type
                    val pillBg by animateColorAsState(
                        targetValue = if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                        animationSpec = spring(stiffness = Spring.StiffnessMedium),
                        label = "pillBg",
                    )
                    val textTint by animateColorAsState(
                        targetValue = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                        animationSpec = spring(stiffness = Spring.StiffnessMedium),
                        label = "textTint",
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(11.dp))
                            .background(pillBg)
                            .clickable { onFilterTypeChange(type) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = textTint,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        val showSystemFilter = filterType != 1 // In the Enabled tab (1), no need of system hidden filter
        val showCategoriesFilter = filterType != 2 // In the Off tab (2), no need of categories filter

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 4.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (showSystemFilter) {
                FilterChip(
                    selected = showSystemApps,
                    onClick = { showSystemApps = !showSystemApps },
                    label = {
                        Text(
                            text = if (showSystemApps) "System Shown" else "System Hidden",
                            fontSize = 11.5.sp,
                            maxLines = 1,
                        )
                    },
                    shape = RoundedCornerShape(10.dp),
                )
            }
            if (showCategoriesFilter) {
                FilterChip(
                    selected = false,
                    onClick = { showCategoriesDialog = true },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp),
                        )
                    },
                    label = {
                        Text(
                            text = "Categories",
                            fontSize = 11.5.sp,
                            maxLines = 1,
                        )
                    },
                    shape = RoundedCornerShape(10.dp),
                )
            }
        }

        if (showCategoriesDialog) {
            com.jayanth.hearit.intelligence.AppCategoriesDialog(
                apps = state.apps.filter { it.packageName in state.enabledApps },
                appCategories = state.appCategories,
                onSetAppCategory = onSetAppCategory,
                onResetAppCategory = onResetAppCategory,
                onDismiss = { showCategoriesDialog = false },
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        if (!state.loading && !state.catalogUnavailable && displayedApps.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${displayedApps.size} ${if (displayedApps.size == 1) "app" else "apps"}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold,
                )

            }
            Spacer(modifier = Modifier.height(4.dp))
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when {
                state.loading -> Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(36.dp))
                }

                state.catalogUnavailable -> Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(R.string.applications_catalog_unavailable),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                    )
                }

                displayedApps.isEmpty() -> {
                    ApplicationsEmptyCard(
                        query = state.query,
                        filterType = filterType,
                        onClearQuery = { onQueryChange("") },
                        onResetFilter = { onFilterTypeChange(0) },
                    )
                }

                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(items = displayedApps, key = { app -> app.packageName }) { app ->
                        ApplicationRow(
                            app = app,
                            enabled = app.packageName in state.enabledApps,
                            isPriorityListed = app.packageName in state.priorityAnnounceApps,
                            isSelectionMode = state.isSelectionMode,
                            isSelected = app.packageName in state.selectedPackages,
                            icons = icons,
                            onToggle = { onToggleApp(app.packageName) },
                            onTogglePriority = { onTogglePriorityAnnounce(app.packageName) },
                            onToggleSelect = { onToggleSelectPackage(app.packageName) },
                            onEnterSelectionMode = { onToggleSelectionMode(app.packageName) },
                            onOpenSettings = { onOpenApp(app.packageName) },
                        )
                    }
                    item { Spacer(modifier = Modifier.height(if (state.isSelectionMode) 190.dp else 100.dp)) }
                }
            }

            val allDisplayedSelected = displayedApps.isNotEmpty() && displayedApps.all { it.packageName in state.selectedPackages }
            androidx.compose.animation.AnimatedVisibility(
                visible = state.isSelectionMode,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
                modifier = Modifier.align(Alignment.BottomCenter),
            ) {
                ApplicationsBatchActionBar(
                    selectedCount = state.selectedPackages.size,
                    allVisibleSelected = allDisplayedSelected,
                    onToggleSelectAll = { onSelectAllForBatch(displayedApps.map { it.packageName }) },
                    onEnableSelected = { onBatchSetEnabled(true) },
                    onDisableSelected = { onBatchSetEnabled(false) },
                    onAddToPriority = { onBatchSetPriorityAnnounce(true) },
                    onResetSelected = onBatchResetToGlobal,
                    onExitSelectionMode = onClearSelection,
                )
            }
        }
    }
}

@Composable
private fun ApplicationsEmptyCard(
    query: String,
    filterType: Int,
    onClearQuery: () -> Unit,
    onResetFilter: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 36.dp, horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Surface(
                modifier = Modifier.size(64.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerHighest,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    val icon = when {
                        query.isNotBlank() -> Icons.Rounded.SearchOff
                        filterType == 1 -> Icons.Rounded.NotificationsOff
                        filterType == 2 -> Icons.Rounded.CheckCircle
                        else -> Icons.Rounded.Apps
                    }
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(30.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            val title = when {
                query.isNotBlank() -> "No matching apps found"
                filterType == 1 -> "No enabled apps"
                filterType == 2 -> "All apps enabled"
                else -> "No applications available"
            }

            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(6.dp))

            val description = when {
                query.isNotBlank() -> "No installed apps match \"${query.trim()}\". Try another term or clear the search query."
                filterType == 1 -> "You haven't enabled speech announcements for any apps yet. Switch to 'All' or 'Off' to turn them on."
                filterType == 2 -> "Every installed application currently has announcement permissions enabled."
                else -> "No installed apps were detected on this device."
            }

            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                lineHeight = 18.sp,
            )

            if (query.isNotBlank()) {
                Spacer(modifier = Modifier.height(20.dp))
                OutlinedButton(
                    onClick = onClearQuery,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Clear search", fontWeight = FontWeight.SemiBold)
                }
            } else if (filterType in 1..3) {
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = onResetFilter,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                ) {
                    Text("Show All Apps", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ApplicationRow(
    app: AppEntry,
    enabled: Boolean,
    isPriorityListed: Boolean,
    isSelectionMode: Boolean = false,
    isSelected: Boolean = false,
    icons: AppIconLoader,
    onToggle: () -> Unit,
    onTogglePriority: () -> Unit,
    onToggleSelect: () -> Unit,
    onEnterSelectionMode: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .combinedClickable(
                onClick = { if (isSelectionMode) onToggleSelect() else onOpenSettings() },
                onLongClick = { if (!isSelectionMode) onEnterSelectionMode() else onToggleSelect() },
            ),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = when {
                isSelected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                enabled -> MaterialTheme.colorScheme.surfaceContainerHigh
                else -> MaterialTheme.colorScheme.surfaceContainer
            },
        ),
        border = BorderStroke(
            1.dp,
            when {
                isSelected -> MaterialTheme.colorScheme.primary
                enabled -> MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
            },
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // App Icon
            Surface(
                modifier = Modifier.size(42.dp),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    AppIcon(icons = icons, packageName = app.packageName)
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // App Label & Package (tapping opens settings)
            Column(
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = app.label,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = if (enabled) FontWeight.SemiBold else FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = app.packageName,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(modifier = Modifier.width(6.dp))

            if (isSelectionMode) {
                Checkbox(
                    checked = isSelected,
                    onCheckedChange = { onToggleSelect() },
                )
            } else {
                // 1-tap Priority Star (#5)
                IconButton(
                    onClick = onTogglePriority,
                    modifier = Modifier.size(34.dp),
                ) {
                    Icon(
                        imageVector = if (isPriorityListed) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                        contentDescription = if (isPriorityListed) "Remove from Priority List" else "Add to Priority List",
                        tint = if (isPriorityListed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(19.dp),
                    )
                }

                Spacer(modifier = Modifier.width(2.dp))

                // Switch (ONLY toggles enable / disable)
                Switch(
                    checked = enabled,
                    onCheckedChange = { onToggle() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                        checkedTrackColor = MaterialTheme.colorScheme.primary,
                    ),
                )
            }
        }
    }
}

@Composable
private fun AppIcon(icons: AppIconLoader, packageName: String) {
    var icon by remember(packageName) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(packageName) {
        icon = icons.load(packageName)
    }
    val loaded = icon
    if (loaded != null) {
        Image(bitmap = loaded, contentDescription = null, modifier = Modifier.size(32.dp))
    } else {
        Icon(
            imageVector = Icons.Rounded.Notifications,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
        )
    }
}

// ============================================================================
// App Settings Screen (Per-App Rules with Inheritance)
// ============================================================================

@Composable
private fun AppSettingsScreen(
    state: AppSettingsUiState,
    icons: AppIconLoader,
    onBack: () -> Unit,
    onToggleEnabled: () -> Unit,
    onTogglePriorityAnnounce: () -> Unit,
    onSpeechRateChanged: (Float?) -> Unit,
    onSpeechPitchChanged: (Float?) -> Unit,
    onSpeechVoiceChanged: (String?) -> Unit,
    onAutoDismissChanged: (Boolean?) -> Unit,
    onPriorityChanged: (AppPriority?) -> Unit,
    onHistoryStorageModeChanged: (HistoryStorageMode?) -> Unit,
    onHistoryRetentionChanged: (Int?) -> Unit,
    onRespectDndChanged: (Boolean?) -> Unit,
    onQueueDuringCallChanged: (Boolean?) -> Unit,
    onAudioFocusChanged: (AudioFocusPolicy?) -> Unit,
    onAddFilter: (keyword: String, mode: KeywordMatchMode, isSender: Boolean) -> Unit,
    onRemoveFilter: (String) -> Unit,
    onFilterModeChanged: (KeywordMatchMode) -> Unit,
    onToggleFilterEnabled: (Boolean) -> Unit,
    onSetSkipOtp: (Boolean?) -> Unit,
    onUpdateAnnouncementOrder: (com.jayanth.hearit.core.common.model.AnnouncementOrder, com.jayanth.hearit.core.common.model.AnnouncementOrder, Int?) -> Unit,
    onSetSkipMediaOnlyNotifications: (Boolean) -> Unit,
    onSetHideSkippedMediaFromHistory: (Boolean) -> Unit,
    onSetSkipMediaScope: (Boolean, Boolean) -> Unit,
    snackbarHostState: SnackbarHostState,
    onResetToGlobal: () -> Unit,
    onPlayHistoryEntry: (HistoryEntry) -> Unit,
    onStopPlaying: () -> Unit,
    onDeleteHistoryEntry: (Long) -> Unit,
    onDeleteMultipleHistoryEntries: (Set<Long>) -> Unit = {},
    onClearAppHistory: (Int?) -> Unit,
    onSpokenNameChanged: (String?) -> Unit = {},
    onSetCategory: (AppCategory?) -> Unit = {},
    onResetCategory: () -> Unit = {},
    onMessagingPolishEnabledChanged: (Boolean?) -> Unit = {},
    onSetMessagingNoiseRule: (String?, String, MatchTarget, String?, Boolean) -> Unit = { _, _, _, _, _ -> },
    onRemoveMessagingNoisePhrase: (String) -> Unit = {},
    onLoadDefaultNoiseRules: () -> Unit = {},
    onHideNoisePhraseMatchesChanged: (Boolean) -> Unit = {},
    onSetMessagingMediaMapping: (String?, String, String, MatchTarget) -> Unit = { _, _, _, _ -> },
    onRemoveMessagingMediaMapping: (String) -> Unit = {},
    onLoadDefaultMediaMappings: () -> Unit = {},
    onImportMediaMappings: (List<MediaReplacementRule>) -> Unit = {},
    onConfirmHistoryPlayBypass: () -> Unit = {},
    onDismissHistoryPlayBlocked: () -> Unit = {},
    onOpenAppNotificationSettings: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var selectedTabKey by remember(state.packageName) { mutableStateOf("rules") }
    var showAddFilterDialog by remember { mutableStateOf(false) }
    var showClearHistoryDialog by remember { mutableStateOf(false) }
    var showClearStorageDialog by remember { mutableStateOf(false) }
    var filterTargetHistoryItem by remember { mutableStateOf<HistoryEntry?>(null) }
    var detailHistoryItem by remember { mutableStateOf<HistoryEntry?>(null) }
    var pendingDeleteHistoryItem by remember { mutableStateOf<HistoryEntry?>(null) }
    var isHistorySelectionMode by rememberSaveable(state.packageName) { mutableStateOf(false) }
    var selectedHistoryIds by rememberSaveable(state.packageName) { mutableStateOf(emptySet<Long>()) }
    var showBatchDeleteDialog by remember { mutableStateOf(false) }

    BackHandler(enabled = isHistorySelectionMode) {
        isHistorySelectionMode = false
        selectedHistoryIds = emptySet()
    }

    // Same gating as the global History screen: a blocked manual replay can be bypassed once,
    // and every other rule is still checked afterwards.
    state.pendingHistoryPlayBlocked?.let { pending ->
        val isDisabledApp = pending.reason == com.jayanth.hearit.core.common.model.SkipReason.APP_DISABLED
        AlertDialog(
            onDismissRequest = onDismissHistoryPlayBlocked,
            title = { Text(if (isDisabledApp) "App is disabled" else "Can't play") },
            text = {
                Text(
                    com.jayanth.hearit.history.playbackBlockMessage(
                        reason = pending.reason,
                        appName = pending.entry.appName.ifBlank { pending.entry.packageName },
                    ),
                )
            },
            confirmButton = {
                TextButton(onClick = onConfirmHistoryPlayBypass) { Text("Play anyway") }
            },
            dismissButton = {
                TextButton(onClick = onDismissHistoryPlayBlocked) { Text("Cancel") }
            },
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 8.dp),
    ) {
        // Top Navigation Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.dashboard_back),
                    tint = MaterialTheme.colorScheme.onBackground,
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Column(modifier = Modifier.weight(1f).padding(end = 6.dp)) {
                Text(
                    text = state.label,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 2,
                    lineHeight = 24.sp,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = state.packageName,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (state.enabled) {
                var showCategoryDialog by rememberSaveable { mutableStateOf(false) }
                val categoryLabel = when (state.category) {
                    AppCategory.MESSAGING, AppCategory.SMS -> "Messaging"
                    AppCategory.EMAIL -> "Email"
                    null -> "None"
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    modifier = Modifier.clickable(role = Role.Button) { showCategoryDialog = true },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = categoryLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            fontWeight = FontWeight.Bold,
                        )
                        Icon(
                            imageVector = Icons.Rounded.ArrowDropDown,
                            contentDescription = "Change category",
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }

                if (showCategoryDialog) {
                val defaultCategory = remember(state.packageName) { DefaultAppCategories.defaultCategoryFor(state.packageName) }
                val defaultLabel = when (defaultCategory) {
                    AppCategory.MESSAGING, AppCategory.SMS -> "Messaging"
                    AppCategory.EMAIL -> "Email"
                    null -> "None"
                }
                val isCustomized = state.category != defaultCategory

                AlertDialog(
                    onDismissRequest = { showCategoryDialog = false },
                    title = {
                        Text(
                            text = "App category",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Select how HearIt optimizes announcements for this app. System default is $defaultLabel.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            val options = listOf(
                                "Messaging" to AppCategory.MESSAGING,
                                "Email" to AppCategory.EMAIL,
                                "None" to null,
                            )
                            options.forEach { (label, cat) ->
                                val isSelected = state.category == cat
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable {
                                            onSetCategory(cat)
                                            showCategoryDialog = false
                                        }
                                        .background(
                                            if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                                            else Color.Transparent,
                                        )
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    RadioButton(
                                        selected = isSelected,
                                        onClick = {
                                            onSetCategory(cat)
                                            showCategoryDialog = false
                                        },
                                    )
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        }
                    },
                    confirmButton = {
                        if (isCustomized) {
                            TextButton(
                                onClick = {
                                    onResetCategory()
                                    showCategoryDialog = false
                                },
                            ) {
                                Text("Reset to default")
                            }
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showCategoryDialog = false }) {
                            Text("Done")
                        }
                    },
                )
            }
        }
    }

        Spacer(modifier = Modifier.height(10.dp))

        // Hero Card: App Icon, Status, and Enabled Switch
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
            border = BorderStroke(
                1.dp,
                if (state.enabled) MaterialTheme.colorScheme.primary.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
            ),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    modifier = Modifier.size(46.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        AppIcon(icons = icons, packageName = state.packageName)
                    }
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (state.enabled) "Enabled" else "Silenced",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (state.enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = if (state.enabled) "Announces eligible alerts" else "Notifications silenced",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Switch(
                    checked = state.enabled,
                    onCheckedChange = { onToggleEnabled() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                        checkedTrackColor = MaterialTheme.colorScheme.primary,
                    ),
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        val tabs = buildList {
            add(AppDetailTab("rules", "Rules", Icons.Rounded.Tune))
            if (state.enabled) {
                add(AppDetailTab("filters", "Filters", Icons.Rounded.FilterAlt))
                add(AppDetailTab("intel", "Smart", Icons.Rounded.AutoAwesome))
            }
            add(AppDetailTab("history", "History", Icons.Rounded.History))
        }
        val selectedTab = tabs.indexOfFirst { it.key == selectedTabKey }.takeIf { it >= 0 } ?: 0
        LaunchedEffect(tabs.map { it.key }, selectedTabKey) {
            if (tabs.none { it.key == selectedTabKey }) {
                selectedTabKey = tabs.firstOrNull()?.key ?: "rules"
            }
        }

        // App details tabs
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                tabs.forEachIndexed { index, tab ->
                    val isSelected = selectedTab == index
                    val tabBg by animateColorAsState(
                        targetValue = if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                        animationSpec = spring(stiffness = Spring.StiffnessMedium),
                        label = "tabBg",
                    )
                    val textTint by animateColorAsState(
                        targetValue = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                        animationSpec = spring(stiffness = Spring.StiffnessMedium),
                        label = "textTint",
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(11.dp))
                            .background(tabBg)
                            .selectable(
                                selected = isSelected,
                                role = Role.Tab,
                                onClick = { selectedTabKey = tab.key },
                            ),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = null,
                            tint = textTint,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = textTint,
                            maxLines = 1,
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Tab Content Area
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = {
                    if (targetState > initialState) {
                        slideInHorizontally(animationSpec = tween(280, easing = FastOutSlowInEasing)) { it } +
                            fadeIn(animationSpec = tween(280)) togetherWith
                            slideOutHorizontally(animationSpec = tween(280, easing = FastOutSlowInEasing)) { -it } +
                            fadeOut(animationSpec = tween(280))
                    } else {
                        slideInHorizontally(animationSpec = tween(280, easing = FastOutSlowInEasing)) { -it } +
                            fadeIn(animationSpec = tween(280)) togetherWith
                            slideOutHorizontally(animationSpec = tween(280, easing = FastOutSlowInEasing)) { it } +
                            fadeOut(animationSpec = tween(280))
                    }
                },
                label = "AppSettingsTabContentTransition",
                modifier = Modifier.fillMaxSize(),
            ) { tab ->
                when (tabs.getOrNull(tab)?.key ?: "rules") {
                    "rules" -> {
                // Tab 0: Rules
                // Tab 0: Rules & Filters
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    // Shortcut into Android's own notification settings for this app.
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .clickable(onClick = onOpenAppNotificationSettings),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Surface(
                                modifier = Modifier.size(34.dp),
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHighest,
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Notifications,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Notification settings",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "Open Android's notification screen for this app",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 11.sp,
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }

                    if (state.enabled) {
                        // Custom Spoken Name Card (Sleek Setting Row + Edit Dialog)
                        var showSpokenNameDialog by rememberSaveable { mutableStateOf(false) }
                        var tempSpokenName by rememberSaveable { mutableStateOf("") }

                        if (showSpokenNameDialog) {
                            AlertDialog(
                                onDismissRequest = { showSpokenNameDialog = false },
                                title = {
                                    Text(
                                        text = "Custom Spoken App Name",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                    )
                                },
                                text = {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(
                                            text = "HearIt will speak this nickname instead of '${state.label}'.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                        OutlinedTextField(
                                            value = tempSpokenName,
                                            onValueChange = { tempSpokenName = it },
                                            placeholder = { Text(state.label) },
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth(),
                                            trailingIcon = {
                                                if (tempSpokenName.isNotBlank()) {
                                                    IconButton(onClick = { tempSpokenName = "" }) {
                                                        Icon(Icons.Rounded.Close, contentDescription = "Clear")
                                                    }
                                                }
                                            },
                                        )
                                    }
                                },
                                confirmButton = {
                                    TextButton(
                                        onClick = {
                                            onSpokenNameChanged(tempSpokenName.trim().ifBlank { null })
                                            showSpokenNameDialog = false
                                        },
                                    ) {
                                        Text("Save", fontWeight = FontWeight.Bold)
                                    }
                                },
                                dismissButton = {
                                    Row {
                                        if (state.spokenName != null) {
                                            TextButton(
                                                onClick = {
                                                    onSpokenNameChanged(null)
                                                    showSpokenNameDialog = false
                                                },
                                            ) {
                                                Text("Reset")
                                            }
                                        }
                                        TextButton(onClick = { showSpokenNameDialog = false }) {
                                            Text("Cancel")
                                        }
                                    }
                                },
                            )
                        }

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(role = Role.Button) {
                                    tempSpokenName = state.spokenName ?: ""
                                    showSpokenNameDialog = true
                                },
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Surface(
                                        modifier = Modifier.size(36.dp),
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (state.spokenName != null) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Rounded.RecordVoiceOver,
                                                contentDescription = null,
                                                tint = if (state.spokenName != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(20.dp),
                                            )
                                        }
                                    }
                                    Column {
                                        Text(
                                            text = "Custom spoken name",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        Text(
                                            text = state.spokenName?.let { "'$it'" } ?: "Default (${state.label})",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (state.spokenName != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontWeight = if (state.spokenName != null) FontWeight.SemiBold else FontWeight.Normal,
                                        )
                                    }
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }

                    // Announcement Priority Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Speech Priority",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                if (!state.priority.isInherited) {
                                    TextButton(onClick = { onPriorityChanged(null) }) {
                                        Text("Revert to Global", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                            Text(
                                text = "Higher priority alerts jump ahead in the speech queue.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(42.dp),
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.5f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(3.dp),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    AppPriority.entries.forEach { priority ->
                                        val isSelected = state.priority.effective == priority
                                        val pillBg by animateColorAsState(
                                            targetValue = if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                                            label = "priorityPillBg",
                                        )
                                        val pillText by animateColorAsState(
                                            targetValue = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                            label = "priorityPillText",
                                        )
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxHeight()
                                                .clip(RoundedCornerShape(9.dp))
                                                .background(pillBg)
                                                .clickable { onPriorityChanged(priority) },
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text(
                                                text = stringResource(priorityLabelRes(priority)),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontSize = 12.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                color = pillText,
                                                maxLines = 1,
                                                softWrap = false,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Conditions: DND & Call Queue Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Conditions & Phone Calls",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            // Respect DND
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Respect Do Not Disturb",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    Text(
                                        text = if (state.respectDnd.isInherited) "Inherits global (silence during DND)" else "Custom override active",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 11.sp,
                                    )
                                }
                                Switch(
                                    checked = state.respectDnd.effective,
                                    onCheckedChange = { onRespectDndChanged(it) },
                                )
                            }

                            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                            // Queue During Calls
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Announce After Phone Calls",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    Text(
                                        text = if (state.queueDuringCall.isInherited) "Inherits global (queue during calls)" else "Custom override active",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 11.sp,
                                    )
                                }
                                Switch(
                                    checked = state.queueDuringCall.effective,
                                    onCheckedChange = { onQueueDuringCallChanged(it) },
                                )
                            }
                        }
                    }

                    // Audio Focus Policy Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Audio Focus Policy",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                            Text(
                                text = "How to handle background music playback during speech.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(42.dp),
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.5f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(3.dp),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    val focusOptions = listOf(
                                        AudioFocusPolicy.DUCK to "Duck",
                                        AudioFocusPolicy.PAUSE to "Pause",
                                        AudioFocusPolicy.NONE to "Ignore",
                                    )
                                    focusOptions.forEach { (policy, label) ->
                                        val isSelected = state.audioFocus.effective == policy
                                        val pillBg by animateColorAsState(
                                            targetValue = if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                                            label = "audioFocusPillBg",
                                        )
                                        val pillText by animateColorAsState(
                                            targetValue = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                            label = "audioFocusPillText",
                                        )
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxHeight()
                                                .clip(RoundedCornerShape(9.dp))
                                                .background(pillBg)
                                                .clickable { onAudioFocusChanged(policy) },
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontSize = 12.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                color = pillText,
                                                maxLines = 1,
                                                softWrap = false,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Priority List (#5), Voice/Speed/Pitch Override (#6) & Auto-Dismiss Override (#31)
                    PerAppPriorityVoiceAndDismissSection(
                        state = state,
                        onTogglePriorityAnnounce = onTogglePriorityAnnounce,
                        onSpeechRateChanged = onSpeechRateChanged,
                        onSpeechPitchChanged = onSpeechPitchChanged,
                        onSpeechVoiceChanged = onSpeechVoiceChanged,
                        onAutoDismissChanged = onAutoDismissChanged,
                    )
                } else {
                        // Banner showing announcements are silenced
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.5f)),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.surfaceContainerHighest,
                                    modifier = Modifier.size(44.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.NotificationsOff,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(22.dp),
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Announcements are silenced",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "Turn on announcements above to configure notification filters, speech priority, conditions, and audio focus policies for ${state.label}.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }

                    // History & Logs Storage + Update Handling + Retention Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "History & Logs Storage",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                            Text(
                                text = "Choose how notification content from this app is saved locally.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            // Storage Mode 3-pill segmented selector
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(42.dp),
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.5f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(3.dp),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    val storageOptions = listOf(
                                        HistoryStorageMode.FULL_CONTENT to "Full",
                                        HistoryStorageMode.METADATA_ONLY to "Metadata",
                                        HistoryStorageMode.DISABLED to "None",
                                    )
                                    storageOptions.forEach { (mode, label) ->
                                        val isSelected = state.historyStorageMode.effective == mode
                                        val pillBg by animateColorAsState(
                                            targetValue = if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                                            label = "storagePillBg",
                                        )
                                        val pillText by animateColorAsState(
                                            targetValue = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                            label = "storagePillText",
                                        )
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxHeight()
                                                .clip(RoundedCornerShape(9.dp))
                                                .background(pillBg)
                                                .clickable { onHistoryStorageModeChanged(mode) },
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontSize = 11.5.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                color = pillText,
                                                maxLines = 1,
                                                softWrap = false,
                                            )
                                        }
                                    }
                                }
                            }

                            if (state.historyStorageMode.effective == HistoryStorageMode.DISABLED) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "Speech announcements still play — this only stops local records. Update handling and retention do not apply.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                OutlinedButton(
                                    onClick = { showClearStorageDialog = true },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = MaterialTheme.colorScheme.error,
                                    ),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Clear all saved records", fontWeight = FontWeight.SemiBold)
                                }
                            } else {
                            HorizontalDivider(modifier = Modifier.padding(vertical = 14.dp))

                            // History Retention Section
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "History Retention",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                if (!state.historyRetention.isInherited) {
                                    TextButton(onClick = { onHistoryRetentionChanged(null) }) {
                                        Text("Revert to Global", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                            Text(
                                text = "How long notification logs for this app are kept before being deleted.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            // 4-pill segmented selector: Never, 7 Days, 30 Days, 90 Days
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(42.dp),
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.5f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(3.dp),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    val retentionOptions = listOf(
                                        null to "Never",
                                        7 to "7 Days",
                                        30 to "30 Days",
                                        90 to "90 Days",
                                    )
                                    val currentEffective = state.historyRetention.effective.let { if (it == 0 || it == -1) null else it }
                                    retentionOptions.forEach { (days, label) ->
                                        val isSelected = (days == null && currentEffective == null) || (days == currentEffective)
                                        val pillBg by animateColorAsState(
                                            targetValue = if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                                            label = "retentionPillBg",
                                        )
                                        val pillText by animateColorAsState(
                                            targetValue = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                            label = "retentionPillText",
                                        )
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxHeight()
                                                .clip(RoundedCornerShape(9.dp))
                                                .background(pillBg)
                                                .clickable { onHistoryRetentionChanged(days ?: 0) },
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontSize = 11.5.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                color = pillText,
                                                maxLines = 1,
                                                softWrap = false,
                                            )
                                        }
                                    }
                                }
                            }
                            }
                        }
                    }

                    // Reset to Global Action
                    if (state.hasOverrides) {
                        OutlinedButton(
                            onClick = onResetToGlobal,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.error,
                            ),
                        ) {
                            Icon(Icons.Rounded.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Reset App to Global Defaults", fontWeight = FontWeight.SemiBold)
                        }
                    }

                    Spacer(modifier = Modifier.height(130.dp))
                }
                    }
                    "filters" -> {
                // Filters
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    if (state.enabled) {
                        // Privacy & OTP Filter Card
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Skip verification codes (OTP)",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = if (state.skipOtp.override != null) {
                                                "Custom setting for this app."
                                            } else {
                                                "Inheriting global setting."
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 2,
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Switch(
                                        checked = state.skipOtp.effective,
                                        onCheckedChange = { onSetSkipOtp(it) },
                                    )
                                }
                                if (state.skipOtp.override != null) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    TextButton(
                                        onClick = { onSetSkipOtp(null) },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                    ) {
                                        Text("Reset to global default")
                                    }
                                }
                            }
                        }

                        // Content & Notification Filters Card
                        val filterSettings = state.keywordFilter.effective
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.FilterList,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp),
                                    )
                                    Text(
                                        text = "Notification Filters",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                                Switch(
                                    checked = filterSettings.enabled,
                                    onCheckedChange = onToggleFilterEnabled,
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                                        checkedTrackColor = MaterialTheme.colorScheme.primary,
                                    ),
                                )
                            }

                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Mute alerts matching specific blocked words, phrases, wildcard patterns, or senders.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )

                            if (filterSettings.enabled) {
                                Spacer(modifier = Modifier.height(12.dp))

                                // Active Filter Chips
                                Text(
                                    text = "Active Filtered Items (${filterSettings.keywords.size})",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                Spacer(modifier = Modifier.height(6.dp))

                                if (filterSettings.keywords.isEmpty()) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.5f),
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Text(
                                            text = "No custom filter rules yet. Tap 'Add Filter Word / Pattern' below or filter past alerts directly from the History tab.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(12.dp),
                                        )
                                    }
                                } else {
                                    FlowRow(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        filterSettings.keywords.forEach { keyword ->
                                            val parsed = AppSettingsEditor.parseFilterItem(keyword)
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                ) {
                                                    Surface(
                                                        shape = RoundedCornerShape(5.dp),
                                                        color = MaterialTheme.colorScheme.primary,
                                                    ) {
                                                        Text(
                                                            text = parsed.type.uppercase(),
                                                            style = MaterialTheme.typography.labelSmall,
                                                            fontSize = 9.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = MaterialTheme.colorScheme.onPrimary,
                                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                                                        )
                                                    }
                                                    Text(
                                                        text = parsed.text,
                                                        style = MaterialTheme.typography.labelMedium,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                    )
                                                    Icon(
                                                        imageVector = Icons.Rounded.Close,
                                                        contentDescription = "Remove filter",
                                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                                        modifier = Modifier
                                                            .size(16.dp)
                                                            .clip(CircleShape)
                                                            .clickable { onRemoveFilter(keyword) },
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                OutlinedButton(
                                    onClick = { showAddFilterDialog = true },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Add Filter Word / Pattern", fontWeight = FontWeight.SemiBold)
                                }

                                if (filterSettings.keywords.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(14.dp))
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                    Spacer(modifier = Modifier.height(10.dp))

                                    var testInput by rememberSaveable { mutableStateOf("") }
                                    val isMatch = remember(testInput, filterSettings.keywords, filterSettings.mode) {
                                        if (testInput.isBlank()) null
                                        else KeywordMatcher.matchesNotification(
                                            messageText = testInput,
                                            sender = null,
                                            keywords = filterSettings.keywords,
                                            mode = filterSettings.mode,
                                        )
                                    }

                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text(
                                                text = "Test Your Filters",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary,
                                            )
                                            if (isMatch != null) {
                                                Surface(
                                                    shape = RoundedCornerShape(6.dp),
                                                    color = if (isMatch) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primaryContainer,
                                                ) {
                                                    Text(
                                                        text = if (isMatch) "Filtered (Will Skip)" else "Passes (Will Speak)",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (isMatch) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onPrimaryContainer,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                    )
                                                }
                                            }
                                        }

                                        OutlinedTextField(
                                            value = testInput,
                                            onValueChange = { testInput = it },
                                            placeholder = {
                                                Text(
                                                    "Type sample message to test filter matching…",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                                )
                                            },
                                            modifier = Modifier.fillMaxWidth(),
                                            singleLine = true,
                                            shape = RoundedCornerShape(12.dp),
                                            textStyle = MaterialTheme.typography.bodyMedium,
                                            colors = TextFieldDefaults.colors(
                                                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                                disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                                focusedIndicatorColor = Color.Transparent,
                                                unfocusedIndicatorColor = Color.Transparent,
                                            ),
                                            trailingIcon = {
                                                if (testInput.isNotEmpty()) {
                                                    IconButton(onClick = { testInput = "" }) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.Close,
                                                            contentDescription = "Clear",
                                                            modifier = Modifier.size(16.dp),
                                                        )
                                                    }
                                                }
                                            },
                                        )
                                    }
                                }
                            }
                        }
                    }

                    } else {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Filters unavailable", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(
                                    "Enable announcements for this app to configure notification filters.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(130.dp))
                }
                    }
                    "intel" -> {
                        // Intelligence
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            val polishConfig = state.messagingPolish.override ?: state.messagingPolish.global
                            PerAppAnnouncementOrderCard(
                                config = polishConfig,
                                isMessaging = state.category == AppCategory.MESSAGING,
                                onUpdate = onUpdateAnnouncementOrder,
                            )
                            if (state.packageName == "com.whatsapp") {
                                WhatsAppMediaSkipCard(
                                    skipMedia = polishConfig.skipMediaOnlyNotifications,
                                    skipNormalChats = polishConfig.skipMediaInNormalChats,
                                    skipGroupChats = polishConfig.skipMediaInGroupChats,
                                    hideFromHistory = polishConfig.hideSkippedMediaFromHistory,
                                    onToggleSkipMedia = onSetSkipMediaOnlyNotifications,
                                    onSetScope = onSetSkipMediaScope,
                                    onToggleHideFromHistory = onSetHideSkippedMediaFromHistory,
                                )
                            }
                            PerAppCategoryIntelligenceCard(
                                state = state,
                                onMessagingPolishEnabledChanged = onMessagingPolishEnabledChanged,
                            )
                            if (state.category == AppCategory.MESSAGING || state.category == AppCategory.SMS || state.category == AppCategory.EMAIL) {
                                PerAppSyncNoiseCard(
                                    state = state,
                                    onSetMessagingNoiseRule = onSetMessagingNoiseRule,
                                    onRemoveMessagingNoisePhrase = onRemoveMessagingNoisePhrase,
                                    onLoadDefaultNoiseRules = onLoadDefaultNoiseRules,
                                    onHideNoisePhraseMatchesChanged = onHideNoisePhraseMatchesChanged,
                                )
                            }
                            PerAppSmartReplacementsCard(
                                state = state,
                                snackbarHostState = snackbarHostState,
                                onSetMessagingMediaMapping = onSetMessagingMediaMapping,
                                onRemoveMessagingMediaMapping = onRemoveMessagingMediaMapping,
                                onLoadDefaultMediaMappings = onLoadDefaultMediaMappings,
                                onImportMediaMappings = onImportMediaMappings,
                            )
                            Spacer(modifier = Modifier.height(130.dp))
                        }
                    }
                    "history" -> {
                // History
                Column(
                    modifier = Modifier.fillMaxSize(),
                ) {
                    if (isHistorySelectionMode) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "${selectedHistoryIds.size} selected",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                )

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    TextButton(
                                        onClick = {
                                            selectedHistoryIds = if (selectedHistoryIds.size == state.recentHistory.size) {
                                                emptySet()
                                            } else {
                                                state.recentHistory.map { it.id }.toSet()
                                            }
                                        },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                    ) {
                                        Text(
                                            text = if (selectedHistoryIds.size == state.recentHistory.size) "Deselect All" else "Select All",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }

                                    if (selectedHistoryIds.isNotEmpty()) {
                                        IconButton(
                                            onClick = { showBatchDeleteDialog = true },
                                            modifier = Modifier.size(32.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.DeleteOutline,
                                                contentDescription = "Delete selected",
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                    }

                                    TextButton(
                                        onClick = {
                                            isHistorySelectionMode = false
                                            selectedHistoryIds = emptySet()
                                        },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                    ) {
                                        Text("Done", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Notifications (${state.recentHistory.size})",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )

                            if (state.recentHistory.isNotEmpty()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    IconButton(
                                        onClick = { isHistorySelectionMode = true },
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = "Select",
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }

                                    IconButton(
                                        onClick = { showClearHistoryDialog = true },
                                        colors = androidx.compose.material3.IconButtonDefaults.iconButtonColors(
                                            contentColor = MaterialTheme.colorScheme.error,
                                        ),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = "Clear history",
                                        )
                                    }
                                }
                            }
                        }
                    }

                    when {
                        state.historyLoading -> {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center,
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(36.dp))
                            }
                        }

                        state.recentHistory.isEmpty() -> {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 16.dp),
                                shape = RoundedCornerShape(24.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(32.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Surface(
                                        modifier = Modifier.size(56.dp),
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.surfaceContainerHighest,
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Rounded.History,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(28.dp),
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(14.dp))
                                    Text(
                                        text = if (state.historyStorageMode.effective == HistoryStorageMode.DISABLED) {
                                            "History storage is off"
                                        } else {
                                            "No notification history yet"
                                        },
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center,
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = if (state.historyStorageMode.effective == HistoryStorageMode.DISABLED) {
                                            "Notifications from ${state.label} are still announced, but nothing is saved. Set History & Logs Storage to Full or Metadata in Rules to keep records."
                                        } else {
                                            "Notifications processed from ${state.label} will appear here in real-time. You can inspect exact messages, listen to them, or filter unwanted alerts."
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center,
                                    )
                                }
                            }
                        }

                        else -> {
                            val groupedHistory = remember(state.recentHistory) {
                                state.recentHistory.groupBy { getDateGroup(it.recordedAtMillis) }
                            }

                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                groupedHistory.forEach { (dateGroup, itemsInGroup) ->
                                    item(key = "header_$dateGroup") {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(top = 10.dp, bottom = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            Text(
                                                text = dateGroup,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary,
                                            )
                                            HorizontalDivider(
                                                modifier = Modifier.weight(1f),
                                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                                            )
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = MaterialTheme.colorScheme.surfaceVariant,
                                            ) {
                                                Text(
                                                    text = "${itemsInGroup.size}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                                                )
                                            }
                                        }
                                    }

                                    items(items = itemsInGroup, key = { it.id }) { entry ->
                                        val isSelected = entry.id in selectedHistoryIds
                                        SwipeToDeleteContainer(
                                            enabled = !isHistorySelectionMode,
                                            onDelete = { onDeleteHistoryEntry(entry.id) },
                                            shape = RoundedCornerShape(18.dp),
                                        ) {
                                            val isAlreadyFiltered = entry.reason == SkipReason.KEYWORD_FILTERED ||
                                                entry.reason == SkipReason.PRIVACY_SENSITIVE_KEYWORD ||
                                                entry.reason == SkipReason.SUPPRESSED_INTELLIGENCE ||
                                                entry.reason == SkipReason.PRIVACY_EXCLUDED_APP
                                            AppHistoryItemCard(
                                                entry = entry,
                                                isPlaying = state.playingHistoryId == entry.id,
                                                canFilter = state.enabled && !isAlreadyFiltered,
                                                isSelectionMode = isHistorySelectionMode,
                                                isSelected = isSelected,
                                                onToggleSelect = {
                                                    selectedHistoryIds = if (isSelected) {
                                                        selectedHistoryIds - entry.id
                                                    } else {
                                                        selectedHistoryIds + entry.id
                                                    }
                                                },
                                                onPlay = {
                                                    if (state.playingHistoryId == entry.id) {
                                                        onStopPlaying()
                                                    } else {
                                                        onPlayHistoryEntry(entry)
                                                    }
                                                },
                                                onFilterThis = { filterTargetHistoryItem = entry },
                                                onCardClick = {
                                                    if (isHistorySelectionMode) {
                                                        selectedHistoryIds = if (isSelected) {
                                                            selectedHistoryIds - entry.id
                                                        } else {
                                                            selectedHistoryIds + entry.id
                                                        }
                                                    } else {
                                                        detailHistoryItem = entry
                                                    }
                                                },
                                                onDelete = { pendingDeleteHistoryItem = entry },
                                            )
                                        }
                                    }
                                }
                                item { Spacer(modifier = Modifier.height(80.dp)) }
                            }
                        }
                    }
                }
            }
            }
        }
    }

    // Dialog: Full History Notification Details
    detailHistoryItem?.let { entry ->
        val isAlreadyFiltered = entry.reason == SkipReason.KEYWORD_FILTERED ||
            entry.reason == SkipReason.PRIVACY_SENSITIVE_KEYWORD ||
            entry.reason == SkipReason.SUPPRESSED_INTELLIGENCE ||
            entry.reason == SkipReason.PRIVACY_EXCLUDED_APP
        HistoryDetailDialog(
            entry = entry,
            isPlaying = state.playingHistoryId == entry.id,
            canFilter = state.enabled && !isAlreadyFiltered,
            onPlay = {
                if (state.playingHistoryId == entry.id) {
                    onStopPlaying()
                } else {
                    onPlayHistoryEntry(entry)
                }
            },
            onFilterThis = {
                detailHistoryItem = null
                filterTargetHistoryItem = entry
            },
            onDelete = {
                detailHistoryItem = null
                pendingDeleteHistoryItem = entry
            },
            onDismiss = { detailHistoryItem = null },
        )
    }

    // Dialog: Delete confirmation
    val deleting = pendingDeleteHistoryItem
    if (deleting != null) {
        AlertDialog(
            onDismissRequest = { pendingDeleteHistoryItem = null },
            title = { Text("Delete Notification Record", fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to delete this notification record from history?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        pendingDeleteHistoryItem = null
                        onDeleteHistoryEntry(deleting.id)
                    },
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteHistoryItem = null }) {
                    Text("Cancel")
                }
            },
        )
    }

    if (showBatchDeleteDialog && selectedHistoryIds.isNotEmpty()) {
        AlertDialog(
            onDismissRequest = { showBatchDeleteDialog = false },
            title = { Text("Delete ${selectedHistoryIds.size} announcements?", fontWeight = FontWeight.Bold) },
            text = { Text("These records will be permanently removed from this app's history.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showBatchDeleteDialog = false
                        onDeleteMultipleHistoryEntries(selectedHistoryIds)
                        selectedHistoryIds = emptySet()
                        isHistorySelectionMode = false
                    },
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showBatchDeleteDialog = false }) {
                    Text("Cancel")
                }
            },
        )
    }

    // Dialog: Add Custom Filter
    if (showAddFilterDialog) {
        AddCustomFilterDialog(
            appName = state.label,
            onDismiss = { showAddFilterDialog = false },
            onAdd = { keyword, mode, isSender ->
                onAddFilter(keyword, mode, isSender)
                showAddFilterDialog = false
            },
        )
    }

    // Dialog: Filter from History Item
    filterTargetHistoryItem?.let { entry ->
        FilterFromHistoryDialog(
            entry = entry,
            onDismiss = { filterTargetHistoryItem = null },
            onAdd = { keyword, mode, isSender ->
                onAddFilter(keyword, mode, isSender)
                filterTargetHistoryItem = null
            },
        )
    }

    // Dialog: Clear every record while storage is set to None
    if (showClearStorageDialog) {
        AlertDialog(
            onDismissRequest = { showClearStorageDialog = false },
            title = { Text("Clear saved records", fontWeight = FontWeight.Bold) },
            text = {
                Text("Delete every stored notification record for ${state.label}? This cannot be undone.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearStorageDialog = false
                        onClearAppHistory(null)
                    },
                ) {
                    Text("Delete all", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearStorageDialog = false }) {
                    Text("Cancel")
                }
            },
        )
    }

    // Dialog: Clear App History
    if (showClearHistoryDialog) {
        ClearAppHistoryDialog(
            appName = state.label,
            onDismiss = { showClearHistoryDialog = false },
            onClear = { olderThanDays ->
                showClearHistoryDialog = false
                onClearAppHistory(olderThanDays)
            },
        )
    }
}
}

@Composable
private fun ClearAppHistoryDialog(
    appName: String,
    onDismiss: () -> Unit,
    onClear: (olderThanDays: Int?) -> Unit,
) {
    var selectedDays by remember { mutableStateOf<Int?>(null) } // null = all, 1 = 1 day, 7 = 7 days, 30 = 30 days

    val options = listOf(
        null to "All",
        1 to "1 day old",
        7 to "1 week old",
        30 to "1 month old",
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Clear Notification History",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Select what notification records to delete for $appName:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectableGroup(),
                ) {
                    options.forEach { (days, label) ->
                        val isSelected = selectedDays == days
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 44.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .selectable(
                                    selected = isSelected,
                                    role = Role.RadioButton,
                                    onClick = { selectedDays = days },
                                )
                                .padding(horizontal = 4.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(
                                selected = isSelected,
                                onClick = null,
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = MaterialTheme.colorScheme.error,
                                ),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = label,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (isSelected) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onClear(selectedDays) }) {
                Text(
                    text = "Delete",
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}

@Composable
private fun AppHistoryItemCard(
    entry: HistoryEntry,
    isPlaying: Boolean,
    canFilter: Boolean = true,
    isSelectionMode: Boolean = false,
    isSelected: Boolean = false,
    onToggleSelect: () -> Unit = {},
    onPlay: () -> Unit,
    onFilterThis: () -> Unit,
    onCardClick: () -> Unit,
    onDelete: () -> Unit,
) {
    val relativeTime = remember(entry.recordedAtMillis) {
        DateUtils.getRelativeTimeSpanString(
            entry.recordedAtMillis,
            System.currentTimeMillis(),
            DateUtils.MINUTE_IN_MILLIS,
        ).toString()
    }
    val timestamp = if (entry.postTimeMillis > 0L) entry.postTimeMillis else entry.recordedAtMillis
    val formattedDateTime = remember(timestamp) {
        val cal = Calendar.getInstance()
        val currentYear = cal.get(Calendar.YEAR)
        cal.timeInMillis = timestamp
        val itemYear = cal.get(Calendar.YEAR)
        val pattern = if (currentYear == itemYear) "d MMM, h:mm a" else "d MMM yyyy, h:mm a"
        SimpleDateFormat(pattern, Locale.getDefault()).format(Date(timestamp))
    }
    val hasFilterableContent = !entry.messageText.isNullOrBlank() || !entry.sender.isNullOrBlank()

    val cardBorder = if (isSelected) {
        BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
    } else {
        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
    }
    val cardColors = if (isSelected) {
        CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                .compositeOver(MaterialTheme.colorScheme.surfaceContainer),
        )
    } else {
        CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = if (isSelectionMode) onToggleSelect else onCardClick),
        shape = RoundedCornerShape(18.dp),
        colors = cardColors,
        border = cardBorder,
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header: App Name / Sender (full width) + Status Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (isSelectionMode) {
                        Checkbox(
                            checked = isSelected,
                            onCheckedChange = { onToggleSelect() },
                            colors = CheckboxDefaults.colors(
                                checkedColor = MaterialTheme.colorScheme.primary,
                            ),
                            modifier = Modifier.size(28.dp),
                        )
                    } else {
                        Surface(
                            modifier = Modifier.size(30.dp),
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Notifications,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = entry.sender ?: entry.appName,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = relativeTime,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp,
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))
                StatusPill(status = entry.status)
            }

            // Skip Reason Tag
            val reason = entry.reason
            if (reason != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f),
                ) {
                    val labelPrefix = if (entry.status == HistoryStatus.INTERRUPTED) "Interrupted: " else "Reason: "
                    Text(
                        text = "$labelPrefix${skipReasonLabel(reason)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    )
                }
            }

            // Message text (Truncated to 2 lines with ...)
            val messageText = entry.messageText
            if (!messageText.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = messageText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    lineHeight = 18.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Footer Action Row: Date & Time (left) + Action Icons: Filter & Play (right)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = formattedDateTime,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 11.5.sp,
                    maxLines = 1,
                )

                if (!isSelectionMode) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        if (canFilter && hasFilterableContent) {
                            IconButton(
                                onClick = onFilterThis,
                                modifier = Modifier.size(32.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.FilterAlt,
                                    contentDescription = "Filter notification",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(19.dp),
                                )
                            }
                        }
                        IconButton(
                            onClick = onPlay,
                            modifier = Modifier.size(32.dp),
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                contentDescription = if (isPlaying) "Stop" else "Listen",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Full Notification Detail Popup on Card Click.
 */
@Composable
private fun HistoryDetailDialog(
    entry: HistoryEntry,
    isPlaying: Boolean,
    canFilter: Boolean = true,
    onPlay: () -> Unit,
    onFilterThis: () -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit,
) {
    val relativeTime = remember(entry.recordedAtMillis) {
        DateUtils.getRelativeTimeSpanString(
            entry.recordedAtMillis,
            System.currentTimeMillis(),
            DateUtils.MINUTE_IN_MILLIS,
        ).toString()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = entry.appName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = relativeTime,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                StatusPill(status = entry.status)
            }
        },
        text = {
            val detailScrollState = rememberScrollState()
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 380.dp)
                    .verticalScroll(detailScrollState)
                    .verticalScrollbar(detailScrollState)
                    .padding(end = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                val sender = entry.sender
                if (sender != null) {
                    Column {
                        Text(
                            text = "Sender",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = sender,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }

                Column {
                    Text(
                        text = "Notification Content",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                    )
                    SelectionContainer {
                        Text(
                            text = entry.messageText ?: "(No content stored)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }

                val reason = entry.reason
                if (reason != null) {
                    Text(
                        text = "Skip Reason: ${skipReasonLabel(reason)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                // Actions: Play and Filter This
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = onPlay,
                        modifier = if (canFilter) Modifier.weight(1f) else Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isPlaying) "Stop" else "Listen", maxLines = 1)
                    }

                    if (canFilter) {
                        Button(
                            onClick = onFilterThis,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FilterAlt,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Filter this", maxLines = 1)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDelete) {
                Text("Delete", color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        },
    )
}

@Composable
private fun FilterFromHistoryDialog(
    entry: HistoryEntry,
    onDismiss: () -> Unit,
    onAdd: (keyword: String, mode: KeywordMatchMode, isSender: Boolean) -> Unit,
) {
    var keywordText by remember { mutableStateOf(entry.messageText ?: entry.sender ?: "") }
    var selectedFilterKind by remember { mutableStateOf("Phrase") } // "Word", "Phrase", "Exact", "Sender"

    val selectedMode = when (selectedFilterKind) {
        "Word" -> KeywordMatchMode.WHOLE_WORD
        "Exact" -> KeywordMatchMode.EXACT
        else -> KeywordMatchMode.PHRASE
    }
    val isSender = selectedFilterKind == "Sender"

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Filter Alert from ${entry.appName}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Block notifications matching this text or sender from being announced.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                // Presets
                Text(
                    text = "Quick Presets",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    val sender = entry.sender
                    if (!sender.isNullOrBlank()) {
                        FilterChip(
                            selected = keywordText == sender && isSender,
                            onClick = {
                                keywordText = sender
                                selectedFilterKind = "Sender"
                            },
                            label = { Text("Sender: $sender", style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            shape = RoundedCornerShape(8.dp),
                        )
                    }

                    val message = entry.messageText
                    if (!message.isNullOrBlank()) {
                        FilterChip(
                            selected = keywordText == message && selectedFilterKind == "Exact",
                            onClick = {
                                keywordText = message
                                selectedFilterKind = "Exact"
                            },
                            label = { Text("Exact Sentence", style = MaterialTheme.typography.labelSmall, maxLines = 1) },
                            shape = RoundedCornerShape(8.dp),
                        )

                        val firstWord = message.split(Regex("\\s+")).firstOrNull { it.length > 3 && it.all { c -> c.isLetterOrDigit() } }
                        if (firstWord != null) {
                            FilterChip(
                                selected = keywordText == firstWord && selectedFilterKind == "Word",
                                onClick = {
                                    keywordText = firstWord
                                    selectedFilterKind = "Word"
                                },
                                label = { Text("Word: $firstWord", style = MaterialTheme.typography.labelSmall, maxLines = 1) },
                                shape = RoundedCornerShape(8.dp),
                            )
                        }

                        val pattern = message.replace(Regex("\\d+")) { "$1" }
                        if (pattern.contains("$1")) {
                            FilterChip(
                                selected = keywordText == pattern && selectedFilterKind == "Phrase",
                                onClick = {
                                    keywordText = pattern
                                    selectedFilterKind = "Phrase"
                                },
                                label = { Text("Pattern ($1)", style = MaterialTheme.typography.labelSmall, maxLines = 1) },
                                shape = RoundedCornerShape(8.dp),
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = keywordText,
                    onValueChange = { keywordText = it },
                    label = { Text(if (isSender) "Sender Name to Block" else "Filter Word or Pattern ($1 or *)") },
                    singleLine = false,
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                )

                var showFilterTypeInfo by remember { mutableStateOf(false) }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = "Filter Type",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        IconButton(
                            onClick = { showFilterTypeInfo = !showFilterTypeInfo },
                            modifier = Modifier.size(20.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Info,
                                contentDescription = "Filter types info",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(15.dp),
                            )
                        }
                    }

                    Text(
                        text = when (selectedFilterKind) {
                            "Word" -> "Whole word match"
                            "Phrase" -> "Pattern or phrase"
                            "Exact" -> "Exact full text"
                            "Sender" -> "Block by sender"
                            else -> ""
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                if (showFilterTypeInfo) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.65f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            FilterTypeInfoRow("Word", "Blocks if message contains this standalone whole word.")
                            FilterTypeInfoRow("Phrase", "Blocks phrases or patterns (supports wildcards * and numbers $1).")
                            FilterTypeInfoRow("Exact", "Blocks only when the notification text matches this entire message.")
                            FilterTypeInfoRow("Sender", "Blocks all notifications from this sender or contact name.")
                        }
                    }
                }

                // Perfectly aligned capsule segmented buttons
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.5f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        val kinds = listOf("Word", "Phrase", "Exact", "Sender")
                        kinds.forEach { kind ->
                            val isSelected = selectedFilterKind == kind
                            val pillBg by animateColorAsState(
                                targetValue = if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                                label = "filterKindPillBg",
                            )
                            val pillText by animateColorAsState(
                                targetValue = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                label = "filterKindPillText",
                            )
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(pillBg)
                                    .clickable {
                                        selectedFilterKind = kind
                                        if (kind == "Sender" && !entry.sender.isNullOrBlank()) {
                                            keywordText = entry.sender ?: ""
                                        }
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = kind,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 11.5.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = pillText,
                                    maxLines = 1,
                                    softWrap = false,
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (keywordText.isNotBlank()) {
                        onAdd(keywordText.trim(), selectedMode, isSender)
                    }
                },
                enabled = keywordText.isNotBlank(),
                shape = RoundedCornerShape(10.dp),
            ) {
                Text("Add Filter Rule", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}

@Composable
private fun AddCustomFilterDialog(
    appName: String,
    onDismiss: () -> Unit,
    onAdd: (keyword: String, mode: KeywordMatchMode, isSender: Boolean) -> Unit,
) {
    var keywordText by remember { mutableStateOf("") }
    var selectedFilterKind by remember { mutableStateOf("Word") } // "Word", "Phrase", "Exact", "Sender"

    val selectedMode = when (selectedFilterKind) {
        "Word" -> KeywordMatchMode.WHOLE_WORD
        "Exact" -> KeywordMatchMode.EXACT
        else -> KeywordMatchMode.PHRASE
    }
    val isSender = selectedFilterKind == "Sender"

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Add Filter for $appName",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Enter a keyword, phrase, wildcard pattern, or sender to block alerts from $appName.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                OutlinedTextField(
                    value = keywordText,
                    onValueChange = { keywordText = it },
                    label = { Text(if (isSender) "Sender Name to Block" else "Word, Sentence, or Pattern") },
                    placeholder = {
                        Text(if (isSender) "e.g. John, Swiggy, Bank Alerts" else "e.g. OTP, order delivered, or Balance: Rs *")
                    },
                    singleLine = false,
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                )

                if (!isSender) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        FilterChip(
                            selected = false,
                            onClick = { keywordText = (keywordText.trim() + " *").trim() },
                            label = { Text("Add Wildcard (*)", style = MaterialTheme.typography.labelSmall) },
                            shape = RoundedCornerShape(8.dp),
                        )
                        FilterChip(
                            selected = false,
                            onClick = { keywordText = (keywordText.trim() + " $1").trim() },
                            label = { Text("Add Code ($1)", style = MaterialTheme.typography.labelSmall) },
                            shape = RoundedCornerShape(8.dp),
                        )
                    }
                }

                var showFilterTypeInfo by remember { mutableStateOf(false) }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = "Filter Type",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        IconButton(
                            onClick = { showFilterTypeInfo = !showFilterTypeInfo },
                            modifier = Modifier.size(20.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Info,
                                contentDescription = "Filter types info",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(15.dp),
                            )
                        }
                    }

                    Text(
                        text = when (selectedFilterKind) {
                            "Word" -> "Whole word match"
                            "Phrase" -> "Pattern or phrase"
                            "Exact" -> "Exact full text"
                            "Sender" -> "Block by sender"
                            else -> ""
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                if (showFilterTypeInfo) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.65f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            FilterTypeInfoRow("Word", "Blocks if message contains this standalone whole word.")
                            FilterTypeInfoRow("Phrase", "Blocks phrases or patterns (supports wildcards * and numbers $1).")
                            FilterTypeInfoRow("Exact", "Blocks only when the notification text matches this entire message.")
                            FilterTypeInfoRow("Sender", "Blocks all notifications from this sender or contact name.")
                        }
                    }
                }

                // Perfectly aligned capsule segmented buttons
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.5f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        val kinds = listOf("Word", "Phrase", "Exact", "Sender")
                        kinds.forEach { kind ->
                            val isSelected = selectedFilterKind == kind
                            val pillBg by animateColorAsState(
                                targetValue = if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                                label = "addFilterKindPillBg",
                            )
                            val pillText by animateColorAsState(
                                targetValue = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                label = "addFilterKindPillText",
                            )
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(pillBg)
                                    .clickable { selectedFilterKind = kind },
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = kind,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 11.5.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = pillText,
                                    maxLines = 1,
                                    softWrap = false,
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (keywordText.isNotBlank()) {
                        onAdd(keywordText.trim(), selectedMode, isSender)
                    }
                },
                enabled = keywordText.isNotBlank(),
                shape = RoundedCornerShape(10.dp),
            ) {
                Text("Add Filter Rule", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}

@StringRes
private fun priorityLabelRes(priority: AppPriority): Int = when (priority) {
    AppPriority.NORMAL -> R.string.app_settings_priority_normal
    AppPriority.HIGH -> R.string.app_settings_priority_high
    AppPriority.CRITICAL -> R.string.app_settings_priority_critical
    AppPriority.LOW -> R.string.app_settings_priority_low
}

@StringRes
private fun storageLabelRes(mode: HistoryStorageMode): Int = when (mode) {
    HistoryStorageMode.FULL_CONTENT -> R.string.app_settings_storage_full
    HistoryStorageMode.METADATA_ONLY -> R.string.app_settings_storage_metadata
    HistoryStorageMode.DISABLED -> R.string.app_settings_storage_off
}

@StringRes
private fun audioFocusLabelRes(policy: AudioFocusPolicy): Int = when (policy) {
    AudioFocusPolicy.DUCK -> R.string.app_settings_audio_focus_duck
    AudioFocusPolicy.PAUSE -> R.string.app_settings_audio_focus_pause
    AudioFocusPolicy.NONE -> R.string.app_settings_audio_focus_none
}

@Composable
fun FilterTypeInfoRow(type: String, description: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Surface(
            shape = RoundedCornerShape(4.dp),
            color = MaterialTheme.colorScheme.primary,
        ) {
            Text(
                text = type.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
            )
        }
        Text(
            text = description,
            style = MaterialTheme.typography.bodySmall,
            fontSize = 11.5.sp,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
    }
}


@Composable
private fun WhatsAppMediaSkipCard(
    skipMedia: Boolean,
    skipNormalChats: Boolean,
    skipGroupChats: Boolean,
    hideFromHistory: Boolean,
    onToggleSkipMedia: (Boolean) -> Unit,
    onSetScope: (Boolean, Boolean) -> Unit,
    onToggleHideFromHistory: (Boolean) -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Skip media-only notifications",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Skip alerts like \"Sent 4 photos\" or \"Sent 1 video\" without text.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Switch(
                    checked = skipMedia,
                    onCheckedChange = onToggleSkipMedia,
                )
            }
            if (skipMedia) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = skipNormalChats,
                        onClick = { onSetScope(!skipNormalChats, skipGroupChats) },
                        label = { Text("Normal chats", maxLines = 1, softWrap = false) },
                    )
                    FilterChip(
                        selected = skipGroupChats,
                        onClick = { onSetScope(skipNormalChats, !skipGroupChats) },
                        label = { Text("Group chats", maxLines = 1, softWrap = false) },
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Save skipped media to history",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "Keep skipped media alerts in Notification History.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Switch(
                        checked = !hideFromHistory,
                        onCheckedChange = { save -> onToggleHideFromHistory(!save) },
                    )
                }
            }
        }
    }
}

@Composable
private fun PerAppAnnouncementOrderCard(
    config: com.jayanth.hearit.core.common.model.MessagingPolishConfig,
    isMessaging: Boolean,
    onUpdate: (com.jayanth.hearit.core.common.model.AnnouncementOrder, com.jayanth.hearit.core.common.model.AnnouncementOrder, Int?) -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "Announcement order",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "Choose whether to speak the sender or message body first.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
            )

            Text(
                text = "Normal messages",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    com.jayanth.hearit.core.common.model.AnnouncementOrder.SENDER_FIRST to "Sender first",
                    com.jayanth.hearit.core.common.model.AnnouncementOrder.BODY_FIRST to "Body first",
                ).forEach { (order, label) ->
                    FilterChip(
                        selected = config.normalOrder == order,
                        onClick = { onUpdate(order, config.groupOrder, config.groupSenderMaxWords) },
                        label = { Text(label, maxLines = 1, softWrap = false) },
                    )
                }
            }

            if (isMessaging) {
                Text(
                    text = "Group messages",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        com.jayanth.hearit.core.common.model.AnnouncementOrder.SENDER_FIRST to "Sender first",
                        com.jayanth.hearit.core.common.model.AnnouncementOrder.BODY_FIRST to "Body first",
                        com.jayanth.hearit.core.common.model.AnnouncementOrder.MEMBER_BODY_GROUP to "Member → Body → Group",
                    ).forEach { (order, label) ->
                        FilterChip(
                            selected = config.groupOrder == order,
                            onClick = { onUpdate(config.normalOrder, order, config.groupSenderMaxWords) },
                            label = { Text(label, maxLines = 1, softWrap = false) },
                        )
                    }
                }

                Text(
                    text = "Group sender length",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        null to "All",
                        2 to "2 words",
                        3 to "3 words",
                        4 to "4 words",
                    ).forEach { (words, label) ->
                        FilterChip(
                            selected = config.groupSenderMaxWords == words,
                            onClick = { onUpdate(config.normalOrder, config.groupOrder, words) },
                            label = { Text(label, maxLines = 1, softWrap = false) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PerAppCategoryIntelligenceCard(
    state: AppSettingsUiState,
    onMessagingPolishEnabledChanged: (Boolean?) -> Unit,
) {
    val config = state.messagingPolish.effective
    val effectiveEnabled = config.enabled ?: true

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            when (state.category) {
                AppCategory.MESSAGING, AppCategory.SMS -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            modifier = Modifier.weight(1f).padding(end = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Surface(
                                modifier = Modifier.size(32.dp),
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Chat,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                            Column {
                                Text(
                                    text = "Messaging polish",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "Suppresses sync noise, media placeholders, and duplicate group alerts.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    lineHeight = 16.sp,
                                )
                            }
                        }
                        Switch(
                            checked = effectiveEnabled,
                            onCheckedChange = { onMessagingPolishEnabledChanged(it) },
                        )
                    }
                }
                AppCategory.EMAIL -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Surface(
                            modifier = Modifier.size(32.dp),
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Email,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Email intelligence",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "Strips 'Re:' and 'Fwd:' prefixes, mobile sign-offs, and confidentiality footers.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                lineHeight = 16.sp,
                            )
                        }
                    }
                }
                null -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Surface(
                            modifier = Modifier.size(32.dp),
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Standard app intelligence",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "Standard universal speech cleaning rules apply.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                lineHeight = 16.sp,
                            )
                        }
                    }
                }
            }

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                thickness = 0.5.dp,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = "Universal intelligence active: URLs, currencies, emojis, markdown, and pronunciation.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 11.5.sp,
                    lineHeight = 15.sp,
                    maxLines = 2,
                )
            }
        }
    }
}

@Composable
private fun PerAppSyncNoiseCard(
    state: AppSettingsUiState,
    onSetMessagingNoiseRule: (String?, String, MatchTarget, String?, Boolean) -> Unit,
    onRemoveMessagingNoisePhrase: (String) -> Unit,
    onLoadDefaultNoiseRules: () -> Unit,
    onHideNoisePhraseMatchesChanged: (Boolean) -> Unit,
) {
    val config = state.messagingPolish.effective
    val rules = config.extraNoiseRules
    var isSearchVisible by remember(state.packageName) { mutableStateOf(false) }
    var searchQuery by remember(state.packageName) { mutableStateOf("") }
    val filteredRules = remember(rules, searchQuery) {
        if (searchQuery.isBlank()) rules
        else rules.filter { it.phrase.contains(searchQuery, ignoreCase = true) }
    }

    var showNoiseRuleDialog by remember(state.packageName) { mutableStateOf(false) }
    var noisePhraseInput by remember(state.packageName) { mutableStateOf("") }
    var noiseTargetInput by remember(state.packageName) { mutableStateOf(MatchTarget.BOTH) }
    var noiseRuleError by remember(state.packageName) { mutableStateOf<String?>(null) }
    var editingNoiseRule by remember(state.packageName) { mutableStateOf<SyncNoiseRule?>(null) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    modifier = Modifier.size(32.dp),
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsOff,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Sync noise suppression",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "Silences background sync and connection alerts before speaking.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        lineHeight = 16.sp,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    Text(
                        text = "Save sync noise to history",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "Keep silenced sync messages visible in Notification History.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        lineHeight = 16.sp,
                    )
                }
                Switch(
                    checked = !config.hideNoisePhraseMatches,
                    onCheckedChange = { onHideNoisePhraseMatchesChanged(!it) },
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(
                    onClick = onLoadDefaultNoiseRules,
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.RestartAlt,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("Defaults", style = MaterialTheme.typography.labelSmall)
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (rules.isNotEmpty()) {
                        IconButton(
                            onClick = {
                                isSearchVisible = !isSearchVisible
                                if (!isSearchVisible) searchQuery = ""
                            },
                            modifier = Modifier.size(32.dp),
                        ) {
                            Icon(
                                imageVector = if (isSearchVisible) Icons.Rounded.Close else Icons.Rounded.Search,
                                contentDescription = if (isSearchVisible) "Close search" else "Search noise phrases",
                                tint = if (isSearchVisible) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }

                    FilledTonalButton(
                        onClick = {
                            editingNoiseRule = null
                            noisePhraseInput = ""
                            noiseTargetInput = MatchTarget.BOTH
                            noiseRuleError = null
                            showNoiseRuleDialog = true
                        },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Add", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            if (isSearchVisible) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search noise phrases...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    trailingIcon = if (searchQuery.isNotEmpty()) {
                        {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Clear", modifier = Modifier.size(16.dp))
                            }
                        }
                    } else null,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                )
            }

            if (rules.isEmpty()) {
                Text(
                    text = "No sync noise rules configured. Tap 'Load defaults' or 'Add phrase'.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 4.dp),
                )
            } else if (filteredRules.isEmpty()) {
                Text(
                    text = "No phrases match '$searchQuery'.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 4.dp),
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 280.dp)
                        .verticalScroll(rememberScrollState()),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        filteredRules.forEach { rule ->
                            key(rule.phrase) {
                                SwipeableNoiseRuleRow(
                                    rule = rule,
                                    onClick = {
                                        editingNoiseRule = rule
                                        noisePhraseInput = rule.phrase
                                        noiseTargetInput = rule.target
                                        noiseRuleError = null
                                        showNoiseRuleDialog = true
                                    },
                                    onDismiss = {
                                        onRemoveMessagingNoisePhrase(rule.phrase)
                                    },
                                )
                            }
                        }
                    }
                }
            }

            if (showNoiseRuleDialog) {
                var noiseSenderInput by remember(editingNoiseRule) {
                    mutableStateOf(editingNoiseRule?.senderPhrase.orEmpty())
                }
                var noiseMatchBlankSender by remember(editingNoiseRule) {
                    mutableStateOf(editingNoiseRule?.matchBlankSender ?: false)
                }
                AlertDialog(
                    onDismissRequest = {
                        showNoiseRuleDialog = false
                        noiseRuleError = null
                        editingNoiseRule = null
                    },
                    title = { Text(if (editingNoiseRule != null) "Edit sync phrase" else "Add sync phrase") },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "Match location",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )

                            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                                val targets = listOf(
                                    MatchTarget.BODY to "Body",
                                    MatchTarget.SENDER to "Sender",
                                    MatchTarget.BOTH to "Both",
                                )
                                targets.forEachIndexed { index, (target, label) ->
                                    val isSelected = noiseTargetInput == target
                                    SegmentedButton(
                                        selected = isSelected,
                                        onClick = { noiseTargetInput = target },
                                        shape = SegmentedButtonDefaults.itemShape(index = index, count = targets.size),
                                        icon = {},
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        )
                                    }
                                }
                            }

                            if (noiseTargetInput == MatchTarget.SENDER || noiseTargetInput == MatchTarget.BOTH) {
                                Text(
                                    text = "Sender",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    FilterChip(
                                        selected = noiseMatchBlankSender,
                                        onClick = { noiseMatchBlankSender = true },
                                        label = { Text("None (blank)", maxLines = 1, softWrap = false) },
                                    )
                                    FilterChip(
                                        selected = !noiseMatchBlankSender,
                                        onClick = { noiseMatchBlankSender = false },
                                        label = { Text("Custom", maxLines = 1, softWrap = false) },
                                    )
                                }
                                if (!noiseMatchBlankSender) {
                                    OutlinedTextField(
                                        value = noiseSenderInput,
                                        onValueChange = {
                                            noiseSenderInput = it
                                            noiseRuleError = null
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        placeholder = { Text("Sender name or phrase") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(14.dp),
                                    )
                                }
                            }

                            if (noiseTargetInput == MatchTarget.BODY || noiseTargetInput == MatchTarget.BOTH) {
                                Text(
                                    text = "Body",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                OutlinedTextField(
                                    value = noisePhraseInput,
                                    onValueChange = {
                                        noisePhraseInput = it
                                        noiseRuleError = null
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    placeholder = { Text("e.g. Checking for new messages") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                )
                            }

                            if (noiseRuleError != null) {
                                Text(
                                    text = noiseRuleError!!,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error,
                                )
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                val bodyTrimmed = noisePhraseInput.trim()
                                val senderTrimmed = noiseSenderInput.trim()
                                if (noiseTargetInput == MatchTarget.BODY && bodyTrimmed.isEmpty()) {
                                    noiseRuleError = "Please enter a body phrase."
                                    return@TextButton
                                }
                                if (noiseTargetInput == MatchTarget.SENDER && !noiseMatchBlankSender && senderTrimmed.isEmpty()) {
                                    noiseRuleError = "Please enter a sender phrase or choose None."
                                    return@TextButton
                                }
                                if (noiseTargetInput == MatchTarget.BOTH && bodyTrimmed.isEmpty()) {
                                    noiseRuleError = "Please enter a body phrase."
                                    return@TextButton
                                }
                                val effectivePhrase = if (noiseTargetInput == MatchTarget.SENDER && bodyTrimmed.isEmpty()) {
                                    if (noiseMatchBlankSender) "None" else senderTrimmed
                                } else {
                                    bodyTrimmed
                                }
                                onSetMessagingNoiseRule(
                                    editingNoiseRule?.phrase,
                                    effectivePhrase,
                                    noiseTargetInput,
                                    if (noiseMatchBlankSender) null else senderTrimmed.takeIf { it.isNotEmpty() },
                                    noiseMatchBlankSender,
                                )
                                showNoiseRuleDialog = false
                                editingNoiseRule = null
                                noisePhraseInput = ""
                                noiseRuleError = null
                            },
                        ) {
                            Text(if (editingNoiseRule != null) "Save" else "Add")
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = {
                                showNoiseRuleDialog = false
                                noiseRuleError = null
                                editingNoiseRule = null
                            },
                        ) {
                            Text("Cancel")
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun PerAppSmartReplacementsCard(
    state: AppSettingsUiState,
    snackbarHostState: SnackbarHostState,
    onSetMessagingMediaMapping: (String?, String, String, MatchTarget) -> Unit,
    onRemoveMessagingMediaMapping: (String) -> Unit,
    onLoadDefaultMediaMappings: () -> Unit,
    onImportMediaMappings: (List<MediaReplacementRule>) -> Unit,
) {
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    val config = state.messagingPolish.effective
    val rules = config.mediaMappings
    var isSearchVisible by remember(state.packageName) { mutableStateOf(false) }
    var searchQuery by remember(state.packageName) { mutableStateOf("") }
    val filteredRules = remember(rules, searchQuery) {
        if (searchQuery.isBlank()) rules
        else rules.filter {
            it.match.contains(searchQuery, ignoreCase = true) ||
                it.spokenPhrase.contains(searchQuery, ignoreCase = true)
        }
    }

    var showAddMappingDialog by remember(state.packageName) { mutableStateOf(false) }
    var showImportDialog by remember(state.packageName) { mutableStateOf(false) }
    var mediaMatch by remember(state.packageName) { mutableStateOf("") }
    var mediaSpoken by remember(state.packageName) { mutableStateOf("") }
    var mediaTarget by remember(state.packageName) { mutableStateOf(MatchTarget.BODY) }
    var mappingError by remember(state.packageName) { mutableStateOf<String?>(null) }
    var editingMapping by remember(state.packageName) { mutableStateOf<MediaReplacementRule?>(null) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    modifier = Modifier.size(32.dp),
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Smart replacements",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "Replaces shorthand, symbols, or phrases with natural spoken words.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        lineHeight = 16.sp,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextButton(
                        onClick = onLoadDefaultMediaMappings,
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.RestartAlt,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("Defaults", style = MaterialTheme.typography.labelSmall)
                    }

                    TextButton(
                        onClick = { showImportDialog = true },
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FileDownload,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("Presets", style = MaterialTheme.typography.labelSmall)
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (rules.isNotEmpty()) {
                        IconButton(
                            onClick = {
                                isSearchVisible = !isSearchVisible
                                if (!isSearchVisible) searchQuery = ""
                            },
                            modifier = Modifier.size(32.dp),
                        ) {
                            Icon(
                                imageVector = if (isSearchVisible) Icons.Rounded.Close else Icons.Rounded.Search,
                                contentDescription = if (isSearchVisible) "Close search" else "Search replacements",
                                tint = if (isSearchVisible) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }

                    FilledTonalButton(
                        onClick = {
                            editingMapping = null
                            mediaMatch = ""
                            mediaSpoken = ""
                            mediaTarget = MatchTarget.BODY
                            mappingError = null
                            showAddMappingDialog = true
                        },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Add", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            if (isSearchVisible) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search replacements...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    trailingIcon = if (searchQuery.isNotEmpty()) {
                        {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Clear", modifier = Modifier.size(16.dp))
                            }
                        }
                    } else null,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                )
            }

            if (rules.isEmpty()) {
                Text(
                    text = "No replacements configured. Tap 'Load defaults', 'Import preset', or 'Add replacement'.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 4.dp),
                )
            } else if (filteredRules.isEmpty()) {
                Text(
                    text = "No replacements match '$searchQuery'.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 4.dp),
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 280.dp)
                        .verticalScroll(rememberScrollState()),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        filteredRules.forEach { rule ->
                            key(rule.match) {
                                SwipeableReplacementRow(
                                    rule = rule,
                                    onClick = {
                                        editingMapping = rule
                                        mediaMatch = rule.match
                                        mediaSpoken = rule.spokenPhrase
                                        mediaTarget = rule.target
                                        mappingError = null
                                        showAddMappingDialog = true
                                    },
                                    onDismiss = {
                                        onRemoveMessagingMediaMapping(rule.match)
                                        scope.launch {
                                            snackbarHostState.currentSnackbarData?.dismiss()
                                            val res = snackbarHostState.showSnackbar(
                                                message = "Removed \"${rule.match}\"",
                                                actionLabel = "Undo",
                                                duration = androidx.compose.material3.SnackbarDuration.Short,
                                            )
                                            if (res == androidx.compose.material3.SnackbarResult.ActionPerformed) {
                                                onSetMessagingMediaMapping(null, rule.match, rule.spokenPhrase, rule.target)
                                            }
                                        }
                                    },
                                )
                            }
                        }
                    }
                }
            }

            if (showAddMappingDialog) {
                AlertDialog(
                    onDismissRequest = {
                        showAddMappingDialog = false
                        mappingError = null
                        editingMapping = null
                    },
                    title = { Text(if (editingMapping != null) "Edit replacement" else "Add replacement") },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = mediaMatch,
                                onValueChange = {
                                    mediaMatch = it
                                    mappingError = null
                                },
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("Match text or symbol") },
                                placeholder = { Text("e.g. 📊 or IND or Re:") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                            )
                            OutlinedTextField(
                                value = mediaSpoken,
                                onValueChange = {
                                    mediaSpoken = it
                                    mappingError = null
                                },
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("Speak as (leave empty to silence)") },
                                placeholder = { Text("e.g. Poll or India") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                            )

                            Text(
                                text = "Match location",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )

                            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                                val targets = listOf(
                                    MatchTarget.BODY to "Body",
                                    MatchTarget.SENDER to "Sender",
                                    MatchTarget.BOTH to "Both",
                                )
                                targets.forEachIndexed { index, (target, label) ->
                                    val isSelected = mediaTarget == target
                                    SegmentedButton(
                                        selected = isSelected,
                                        onClick = { mediaTarget = target },
                                        shape = SegmentedButtonDefaults.itemShape(index = index, count = targets.size),
                                        icon = {},
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        )
                                    }
                                }
                            }

                            if (mappingError != null) {
                                Text(
                                    text = mappingError!!,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error,
                                )
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                val m = mediaMatch.trim()
                                val sp = mediaSpoken.trim()
                                if (m.isEmpty()) {
                                    mappingError = "Enter match text or symbol."
                                    return@TextButton
                                }
                                val duplicate = rules.any { existing ->
                                    existing.match.equals(m, ignoreCase = true) &&
                                        !existing.match.equals(editingMapping?.match, ignoreCase = true)
                                }
                                if (duplicate) {
                                    mappingError = "A mapping for this match text already exists."
                                    return@TextButton
                                }
                                onSetMessagingMediaMapping(editingMapping?.match, m, sp, mediaTarget)
                                mediaMatch = ""
                                mediaSpoken = ""
                                mediaTarget = MatchTarget.BODY
                                mappingError = null
                                editingMapping = null
                                showAddMappingDialog = false
                            },
                        ) { Text(if (editingMapping != null) "Save" else "Add") }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = {
                                showAddMappingDialog = false
                                mappingError = null
                                editingMapping = null
                            },
                        ) { Text("Cancel") }
                    },
                )
            }

            if (showImportDialog) {
                AlertDialog(
                    onDismissRequest = { showImportDialog = false },
                    title = { Text("Import preset replacements") },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Choose a preset to import replacements into this app. Existing rules are preserved.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.height(4.dp))
                            val presetChoices = listOf(
                                "WhatsApp (Polls & Media)" to IntelligencePresets.WHATSAPP_REPLACEMENTS,
                                "Outlook / Gmail (Re/Fwd & Sign-offs)" to IntelligencePresets.OUTLOOK_REPLACEMENTS,
                                "CREX (Cricket teams, codes, scores)" to IntelligencePresets.CREX_REPLACEMENTS,
                            )
                            presetChoices.forEach { (label, presetRules) ->
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            onImportMediaMappings(presetRules)
                                            showImportDialog = false
                                        },
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.onSurface,
                                            )
                                            Text(
                                                text = "${presetRules.size} rules",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary,
                                            )
                                        }
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                            }
                        }
                    },
                    confirmButton = {},
                    dismissButton = {
                        TextButton(onClick = { showImportDialog = false }) {
                            Text("Cancel")
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun SwipeableNoiseRuleRow(
    rule: SyncNoiseRule,
    onClick: () -> Unit,
    onDismiss: () -> Unit,
) {
    SwipeToDeleteContainer(
        onDelete = onDismiss,
        shape = RoundedCornerShape(12.dp),
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = rule.phrase,
                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                ) {
                    Text(
                        text = when (rule.target) {
                            MatchTarget.BODY -> "Body"
                            MatchTarget.SENDER -> "Sender"
                            MatchTarget.BOTH -> "Both"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun SwipeableReplacementRow(
    rule: MediaReplacementRule,
    onClick: () -> Unit,
    onDismiss: () -> Unit,
) {
    SwipeToDeleteContainer(
        onDelete = onDismiss,
        shape = RoundedCornerShape(12.dp),
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(
                        text = rule.match,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (rule.spokenPhrase.isEmpty()) "→ [Silenced]" else "→ ${rule.spokenPhrase}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                ) {
                    Text(
                        text = when (rule.target) {
                            MatchTarget.BODY -> "Body"
                            MatchTarget.SENDER -> "Sender"
                            MatchTarget.BOTH -> "Both"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
            }
        }
    }
}

/** One tab in the per-app detail screen. */
private data class AppDetailTab(
    val key: String,
    val label: String,
    val icon: ImageVector,
)
