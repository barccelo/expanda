package dev.diego.expanda.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.view.HapticFeedbackConstants
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.graphics.asImageBitmap
import dev.diego.expanda.data.SnippetImageFiles
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Accessibility
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.BatteryStd
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.FormatSize
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.LinkOff
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material.icons.outlined.ImportExport
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PauseCircle
import androidx.compose.material.icons.outlined.QueryStats
import androidx.compose.material.icons.outlined.Upload
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import dev.diego.expanda.service.SelectionControlShortcut
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.painterResource
import kotlin.math.atan2
import kotlin.math.min
import kotlin.math.roundToInt
import dev.diego.expanda.data.AppSettings
import dev.diego.expanda.data.ExampleSnippets
import dev.diego.expanda.data.MatchOptions
import dev.diego.expanda.data.MatchTrigger
import dev.diego.expanda.data.OnboardingStatus
import dev.diego.expanda.data.TextMatch
import dev.diego.expanda.engine.ActionEngine
import dev.diego.expanda.data.TriggerKind
import dev.diego.expanda.data.ThemeMode
import dev.diego.expanda.data.ColorSchemeMode
import dev.diego.expanda.data.DisplayLanguage
import dev.diego.expanda.data.SettingsRepository
import dev.diego.expanda.data.SelectionActionGroupConfig
import dev.diego.expanda.data.SelectionCustomWrapper
import dev.diego.expanda.data.SnippetSortMode
import dev.diego.expanda.data.TemplateSelectionMode
import dev.diego.expanda.data.TemplateVariable
import dev.diego.expanda.data.TriggerActivation
import dev.diego.expanda.data.UppercaseStyle
import dev.diego.expanda.engine.TemplateTokenEditor
import dev.diego.expanda.engine.TemplateTokenSpan
import dev.diego.expanda.ui.settings.SuggestionSettingsPanel
import dev.diego.expanda.service.ExpansionAccessibilityService
import dev.diego.expanda.ui.test.TestScreen
import dev.diego.expanda.ui.tutorial.WorkspaceOnboardingScreen
import dev.diego.expanda.ui.tutorial.TutorialScreen
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import dev.diego.expanda.R
import java.util.UUID

private enum class Destination(val label: String, val icon: ImageVector) {
    TEXT("Snippets", Icons.Outlined.TextFields),
    TEST("Playground", Icons.Outlined.EditNote),
    ACTION("Actions", Icons.Outlined.Bolt),
    VAULT("Vault", Icons.Outlined.Lock),
    SOURCE("Source", Icons.Outlined.Code),
    SETTINGS("Settings", Icons.Outlined.Settings),
}

private val PORTABLE_VARIABLE_TYPES = setOf("echo", "date", "choice", "random", "clipboard", "form", "match")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpandaApp(
    state: MainUiState,
    serviceEnabled: Boolean,
    backgroundAllowed: Boolean,
    viewModel: MainViewModel,
    snackbarHostState: SnackbarHostState,
    openNewSnippetRequest: Boolean = false,
    onNewSnippetRequestConsumed: () -> Unit = {},
    openSelectionToolbarSettingsRequest: Boolean = false,
    onSelectionToolbarSettingsRequestConsumed: () -> Unit = {},
    onOpenAccessibilitySettings: () -> Unit,
    onOpenBackgroundSettings: () -> Unit,
    needsRestrictedSettings: Boolean = false,
    onExportJson: () -> Unit,
    onExportCsv: () -> Unit,
    onExportEspanso: () -> Unit,
    onImport: () -> Unit,
    onChooseEspansoFolder: () -> Unit,
) {
    setUiDisplayLanguage(state.settings.displayLanguage)
    val pagerState = rememberPagerState(pageCount = { Destination.entries.size })
    val destination = Destination.entries[pagerState.currentPage]
    var editing by remember { mutableStateOf<TextMatch?>(null) }
    var creating by remember { mutableStateOf(false) }
    var showSnippetSearch by remember { mutableStateOf(false) }
    var selectedSnippetIds by remember { mutableStateOf<Set<Long>?>(null) }
    var confirmDelete by remember { mutableStateOf(false) }
    var confirmDeleteTags by remember { mutableStateOf(false) }
    var showTagEditor by remember { mutableStateOf(false) }
    var showAbout by remember { mutableStateOf(false) }
    var sourceInitialPath by remember { mutableStateOf<String?>(null) }
    var sourceInitialMatchIndex by remember { mutableStateOf<Int?>(null) }
    var sourceReturnPage by remember { mutableStateOf<Int?>(null) }
    val scope = rememberCoroutineScope()
    val vaultSaveErrorText = tr("Could not save vault entry", "No se pudo guardar la entrada")
    val rootFocusManager = LocalFocusManager.current
    val rootKeyboardController = LocalSoftwareKeyboardController.current
    var disclosureOverride by remember { mutableStateOf<Boolean?>(null) }
    val showDisclosure = disclosureOverride ?: !state.settings.consentAccepted
    val visibleIds = state.visibleMatches.map(TextMatch::id).toSet()
    val selectedVisibleIds = selectedSnippetIds.orEmpty() intersect visibleIds
    val selectedSnippets = state.visibleMatches.filter { it.id in selectedVisibleIds }
    val sourceFiles by viewModel.sourceFiles.collectAsState()

    fun exitSelection() { selectedSnippetIds = null }

    fun openSource(path: String? = null, matchIndex: Int? = null) {
        sourceReturnPage = pagerState.currentPage
        sourceInitialPath = path
        sourceInitialMatchIndex = matchIndex
        scope.launch { pagerState.animateScrollToPage(Destination.SOURCE.ordinal) }
    }

    fun leaveSource() {
        val returnPage = sourceReturnPage
        sourceReturnPage = null
        sourceInitialPath = null
        sourceInitialMatchIndex = null
        if (returnPage != null) {
            scope.launch { pagerState.animateScrollToPage(returnPage) }
        }
    }

    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }.distinctUntilChanged().collect { page ->
            if (page != Destination.TEST.ordinal) {
                rootFocusManager.clearFocus(force = true)
                rootKeyboardController?.hide()
            }
            if (page != Destination.TEXT.ordinal) {
                showSnippetSearch = false
                viewModel.setSearch("")
                exitSelection()
            }
            if (page != Destination.SOURCE.ordinal) {
                sourceInitialPath = null
                sourceInitialMatchIndex = null
                sourceReturnPage = null
            }
        }
    }
    LaunchedEffect(visibleIds) {
        selectedSnippetIds?.let { selectedSnippetIds = it intersect visibleIds }
    }
    BackHandler(enabled = selectedSnippetIds != null) { exitSelection() }
    BackHandler(enabled = destination == Destination.SOURCE && sourceReturnPage != null) {
        leaveSource()
    }

    LaunchedEffect(openNewSnippetRequest) {
        if (openNewSnippetRequest) {
            pagerState.scrollToPage(Destination.TEXT.ordinal)
            creating = true
            onNewSnippetRequestConsumed()
        }
    }
    LaunchedEffect(openSelectionToolbarSettingsRequest) {
        if (openSelectionToolbarSettingsRequest) {
            pagerState.scrollToPage(Destination.SETTINGS.ordinal)
        }
    }

    if (creating || editing != null) {
        SnippetEditorScreen(
            initial = editing,
            availableSnippets = state.matches,
            globalVariables = state.settings.globalVariables,
            onGlobalVariablesChanged = viewModel::setGlobalVariables,
            snackbarHostState = snackbarHostState,
            onDismiss = { creating = false; editing = null },
            onSave = { match ->
                viewModel.save(
                    match,
                    onSuccess = { creating = false; editing = null },
                    onError = { message -> scope.launch { snackbarHostState.showSnackbar(message) } },
                )
            },
        )
        return
    }

    if (state.matchesLoaded && state.onboarding.status == OnboardingStatus.ACTIVE) {
        TutorialScreen(
            step = state.onboarding.step,
            settings = state.settings,
            onStepChange = viewModel::setTutorialStep,
            onSuggestionEnabledChanged = viewModel::setSuggestionEnabled,
            onSuggestionCompactChanged = viewModel::setSuggestionCompactList,
            onSuggestionMinCharsChanged = viewModel::setSuggestionMinChars,
            onSuggestionMaxHeightChanged = viewModel::setSuggestionMaxHeightDp,
            onSuggestionWidthChanged = viewModel::setSuggestionWidthFraction,
            onSuggestionResizeHandleChanged = viewModel::setSuggestionResizeHandleEnabled,
            onDone = viewModel::completeTutorial,
        )
        return
    }

    if (state.matchesLoaded && !state.onboarding.workspaceReady) {
        WorkspaceOnboardingScreen(
            folderLinked = state.settings.espansoFolderUri != null,
            sourceFileCount = sourceFiles.size,
            matchCount = state.matches.count(TextMatch::runsOnAndroid),
            onChooseFolder = onChooseEspansoFolder,
            onDone = viewModel::finishWorkspaceSetup,
        )
        return
    }

    Scaffold(
        topBar = { TopAppBar(title = { ExpandaAppTitle(tr(destination.label)) { showAbout = true } }) },
        bottomBar = {
            Column {
                if (destination == Destination.TEXT && selectedSnippetIds != null) {
                    val enable = selectedSnippets.isNotEmpty() && !selectedSnippets.all(TextMatch::enabled)
                    SnippetSelectionBar(
                        selectedCount = selectedVisibleIds.size,
                        visibleCount = visibleIds.size,
                        enableSelected = enable,
                        onClose = ::exitSelection,
                        onSelectAll = { selectedSnippetIds = visibleIds },
                        onDeselectAll = { selectedSnippetIds = emptySet() },
                        onDuplicate = {
                            viewModel.duplicate(selectedVisibleIds)
                            exitSelection()
                        },
                        onDelete = {
                            if (selectedVisibleIds.size > 1) confirmDelete = true
                            else selectedVisibleIds.firstOrNull()?.let {
                                viewModel.delete(it)
                                exitSelection()
                            }
                        },
                        onToggleEnabled = {
                            viewModel.setEnabled(selectedVisibleIds, enable)
                            exitSelection()
                        },
                        onEditTags = { showTagEditor = true },
                        onDeleteTags = { confirmDeleteTags = true },
                    )
                }
                NavigationBar {
                    Destination.entries.forEach { item ->
                        NavigationBarItem(
                            selected = destination == item,
                            onClick = {
                                if (item == Destination.SOURCE) sourceReturnPage = null
                                scope.launch { pagerState.animateScrollToPage(item.ordinal) }
                            },
                            icon = { Icon(item.icon, null) },
                            label = { Text(tr(item.label)) },
                        )
                    }
                }
            }
        },
        floatingActionButton = {
            if (destination == Destination.TEXT) SnippetActionBar(
                sortMode = state.settings.snippetSortMode,
                onSearch = { showSnippetSearch = true },
                onSortModeChange = viewModel::setSnippetSort,
                onCreate = { creating = true },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize().padding(padding),
            beyondViewportPageCount = 1,
        ) { page ->
            when (Destination.entries[page]) {
                Destination.TEXT -> SnippetList(
                    state = state,
                    viewModel = viewModel,
                    serviceEnabled = serviceEnabled,
                    openSettings = onOpenAccessibilitySettings,
                    needsRestrictedSettings = needsRestrictedSettings,
                    showSearch = showSnippetSearch,
                    onHideSearch = { showSnippetSearch = false },
                    selectedIds = selectedSnippetIds,
                    onSelectedIdsChange = { selectedSnippetIds = it },
                    snackbarHostState = snackbarHostState,
                    onEdit = { match ->
                        if (match.canEditVisually && match.runsOnAndroid) {
                            editing = match
                        } else {
                            openSource(match.sourceFile, match.sourceMatchIndex)
                        }
                    },
                )
                Destination.TEST -> TestScreen(
                    serviceEnabled = serviceEnabled,
                    active = pagerState.settledPage == Destination.TEST.ordinal,
                )
                Destination.ACTION -> ActionCatalogScreen(
                    enabledIds = state.enabledActionIds,
                    triggerOverrides = state.actionTriggerOverrides,
                    suggestionEnabledIds = state.actionSuggestionEnabledIds,
                    onSetEnabled = viewModel::setActionEnabled,
                    onSetAllEnabled = viewModel::setAllActionsEnabled,
                    onSetSuggestionEnabled = viewModel::setActionSuggestionEnabled,
                    onSetTriggers = viewModel::setActionTriggers,
                    onResetTriggers = viewModel::resetActionTriggers,
                )
                Destination.VAULT -> VaultScreen(
                    entries = state.vaultEntries,
                    categories = state.vaultCategories,
                    onSave = { entry ->
                        viewModel.saveVaultEntry(entry) { result ->
                            result.exceptionOrNull()?.let { error ->
                                scope.launch {
                                    snackbarHostState.showSnackbar(
                                        error.message ?: vaultSaveErrorText,
                                    )
                                }
                            }
                        }
                    },
                    onDelete = viewModel::deleteVaultEntry,
                    onSaveCategory = { category ->
                        viewModel.saveVaultCategory(category) { result ->
                            result.exceptionOrNull()?.let { error ->
                                scope.launch {
                                    snackbarHostState.showSnackbar(
                                        error.message ?: vaultSaveErrorText,
                                    )
                                }
                            }
                        }
                    },
                    onDeleteCategory = { id ->
                        viewModel.deleteVaultCategory(id)
                    },
                    onMoveEntries = { ids, categoryName ->
                        viewModel.moveVaultEntries(ids, categoryName) { result ->
                            result.exceptionOrNull()?.let { error ->
                                scope.launch {
                                    snackbarHostState.showSnackbar(
                                        error.message ?: vaultSaveErrorText,
                                    )
                                }
                            }
                        }
                    },
                    onMoveTriggers = { triggers, categoryId, entryId ->
                        viewModel.moveVaultTriggers(
                            triggers = triggers,
                            targetCategoryId = categoryId,
                            targetEntryId = entryId,
                        ) { result ->
                            result.exceptionOrNull()?.let { error ->
                                scope.launch {
                                    snackbarHostState.showSnackbar(
                                        error.message ?: vaultSaveErrorText,
                                    )
                                }
                            }
                        }
                    },
                    onCopy = viewModel::copyVaultValue,
                    onUpdateFromClipboard = { entryId, fieldId, value ->
                        viewModel.updateVaultFieldFromClipboard(entryId, fieldId, value)
                    },
                )
                Destination.SOURCE -> SnippetSourceScreen(
                    files = sourceFiles,
                    linkedFolderUri = state.settings.espansoFolderUri,
                    initialPath = sourceInitialPath,
                    initialMatchIndex = sourceInitialMatchIndex,
                    embedded = true,
                    onDismiss = {},
                    onApply = viewModel::applySnippetSource,
                    onChooseFolder = onChooseEspansoFolder,
                    onSyncFolder = { callback ->
                        viewModel.syncEspansoFolder { result ->
                            callback(result.map { it.imported })
                        }
                    },
                )
                Destination.SETTINGS -> SettingsScreen(
                    state, serviceEnabled, backgroundAllowed, viewModel, onOpenAccessibilitySettings,
                    onOpenBackgroundSettings, onExportJson, onExportCsv, onExportEspanso, onImport,
                    onChooseEspansoFolder,
                    openSelectionToolbarSettingsRequest = openSelectionToolbarSettingsRequest,
                    onSelectionToolbarSettingsRequestConsumed =
                        onSelectionToolbarSettingsRequestConsumed,
                    onOpenAbout = { showAbout = true },
                    onOpenSnippetSource = { openSource() },
                    onOpenVault = {
                        scope.launch { pagerState.animateScrollToPage(Destination.VAULT.ordinal) }
                    },
                )
            }
        }
    }

    if (confirmDelete) AlertDialog(
        onDismissRequest = { confirmDelete = false },
        title = { Text(tr("Delete ${selectedVisibleIds.size} snippets?", "¿Eliminar ${selectedVisibleIds.size} fragmentos?")) },
        text = { Text(tr("This cannot be undone.", "Esto no se puede deshacer.")) },
        confirmButton = {
            Button(onClick = {
                viewModel.delete(selectedVisibleIds)
                confirmDelete = false
                exitSelection()
            }) { Text(tr("Delete")) }
        },
        dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text(tr("Cancel")) } },
    )
    if (confirmDeleteTags) AlertDialog(
        onDismissRequest = { confirmDeleteTags = false },
        title = { Text(tr("Delete tags from ${selectedVisibleIds.size} snippets?", "¿Eliminar etiquetas de ${selectedVisibleIds.size} fragmentos?")) },
        text = { Text(tr("The snippets will remain; only their tags will be removed.", "Los fragmentos permanecerán; sólo se eliminarán sus etiquetas.")) },
        confirmButton = {
            TextButton(onClick = {
                viewModel.clearTags(selectedVisibleIds)
                confirmDeleteTags = false
                exitSelection()
            }) { Text(tr("Delete tags")) }
        },
        dismissButton = { TextButton(onClick = { confirmDeleteTags = false }) { Text(tr("Cancel")) } },
    )
    if (showTagEditor) BulkTagEditorDialog(
        selected = selectedSnippets,
        allTags = state.tags,
        onDismiss = { showTagEditor = false },
        onApply = { add, remove ->
            viewModel.updateTags(selectedVisibleIds, add, remove)
            showTagEditor = false
            exitSelection()
        },
    )
    if (showAbout) AboutExpandaSheet(onDismiss = { showAbout = false })

    if (!state.settings.backgroundSetupAcknowledged) BackgroundSetupDialog(
        backgroundAllowed = backgroundAllowed,
        onOpenSettings = onOpenBackgroundSettings,
        onConfigured = viewModel::acknowledgeBackgroundSetup,
    ) else if (showDisclosure) AccessibilityDisclosure(
        needsRestrictedSettings = needsRestrictedSettings,
        onDismiss = { disclosureOverride = false },
        onAccept = {
            viewModel.acceptConsent()
            disclosureOverride = false
            onOpenAccessibilitySettings()
        },
    )
}

@Composable
private fun ExpandaAppTitle(section: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier.clickable(onClick = onClick).padding(end = 8.dp, top = 2.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            modifier = Modifier.width(34.dp).height(34.dp),
            shape = RoundedCornerShape(10.dp),
            color = Color.White,
            shadowElevation = 2.dp,
        ) {
            Image(
                painter = painterResource(R.drawable.ic_app_panda),
                contentDescription = "Expanda",
                modifier = Modifier.padding(4.dp),
            )
        }
        Spacer(Modifier.width(10.dp))
        Text("Expanda", fontWeight = FontWeight.Bold)
        Text("  ·  $section", color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun SnippetList(
    state: MainUiState,
    viewModel: MainViewModel,
    serviceEnabled: Boolean,
    openSettings: () -> Unit,
    needsRestrictedSettings: Boolean,
    showSearch: Boolean,
    onHideSearch: () -> Unit,
    selectedIds: Set<Long>?,
    onSelectedIdsChange: (Set<Long>?) -> Unit,
    snackbarHostState: SnackbarHostState,
    onEdit: (TextMatch) -> Unit,
) {
    val visibleIds = state.visibleMatches.map(TextMatch::id).toSet()
    val selectionMode = selectedIds != null
    val selectedVisibleIds = selectedIds.orEmpty() intersect visibleIds
    val searchFocusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val scope = rememberCoroutineScope()
    val sourceFiles by viewModel.sourceFiles.collectAsState()
    // Presence is decided by the dedicated `_examples.yml` source file, which is
    // created only by installExampleSnippets and never touched by the visual UI.
    val exampleSnippetsPresent = sourceFiles.any { it.relativePath == ExampleSnippets.EXAMPLES_FILE }
    var examplesInFlight by remember { mutableStateOf(false) }
    val installExamples: () -> Unit = {
        if (!examplesInFlight) {
            examplesInFlight = true
            viewModel.installExampleSnippets { result ->
                examplesInFlight = false
                result.onFailure { error ->
                    scope.launch {
                        snackbarHostState.showSnackbar(
                            error.message ?: "Could not add example snippets",
                        )
                    }
                }
            }
        }
    }
    val removeExamples: () -> Unit = {
        if (!examplesInFlight) {
            examplesInFlight = true
            viewModel.removeExampleSnippets { result ->
                examplesInFlight = false
                result.onFailure { error ->
                    scope.launch {
                        snackbarHostState.showSnackbar(
                            error.message ?: "Could not remove example snippets",
                        )
                    }
                }
            }
        }
    }
    LaunchedEffect(showSearch) {
        if (showSearch) {
            searchFocusRequester.requestFocus()
            keyboardController?.show()
        }
    }
    LaunchedEffect(state.tags, state.selectedTag) {
        val selectedTag = state.selectedTag ?: return@LaunchedEffect
        if (state.tags.none { it.equals(selectedTag, ignoreCase = true) }) viewModel.selectTag(null)
    }

    Column(Modifier.fillMaxSize()) {
        if (!serviceEnabled) Card(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(tr("Expansion service is off", "El servicio de expansión está desactivado"), fontWeight = FontWeight.SemiBold)
                    Text(
                        if (needsRestrictedSettings) {
                            tr(
                                "Enable Expanda in Accessibility settings. If the toggle stays greyed out, your phone may require Allow restricted settings in App info (⋮ menu).",
                                "Activa Expanda en los ajustes de Accesibilidad. Si el interruptor permanece deshabilitado, tu teléfono puede requerir Permitir ajustes restringidos en Información de la app (menú ⋮).",
                            )
                        } else {
                            tr("Enable it in Android Accessibility settings.", "Actívalo en los ajustes de Accesibilidad de Android.")
                        },
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                Button(onClick = openSettings) {
                    Text(tr("Enable"))
                }
            }
        }
        if (showSearch) {
            OutlinedTextField(
                value = state.search,
                onValueChange = viewModel::setSearch,
                modifier = Modifier.fillMaxWidth().padding(16.dp).focusRequester(searchFocusRequester),
                placeholder = { Text(tr("Search snippets", "Buscar fragmentos")) },
                leadingIcon = { Icon(Icons.Outlined.Search, null) },
                trailingIcon = {
                    IconButton(onClick = {
                        viewModel.setSearch("")
                        focusManager.clearFocus()
                        keyboardController?.hide()
                        onHideSearch()
                    }) {
                        Icon(Icons.Outlined.Close, tr("Close search", "Cerrar búsqueda"))
                    }
                },
                singleLine = true,
            )
        }
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                FilterChip(
                    selected = state.selectedTag == null,
                    onClick = { viewModel.selectTag(null) },
                    label = { Text(tr("All")) },
                )
            }
            items(state.tags) { tag ->
                FilterChip(
                    selected = state.selectedTag?.equals(tag, ignoreCase = true) == true,
                    onClick = { viewModel.selectTag(tag) },
                    label = { Text(tag) },
                )
            }
        }
        if (!state.matchesLoaded) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        } else if (state.visibleMatches.isEmpty()) {
            EmptyState(
                hasSnippets = state.matches.isNotEmpty(),
                inFlight = examplesInFlight,
                examplesPresent = exampleSnippetsPresent,
                onAddExamples = installExamples,
                onRemoveExamples = removeExamples,
            )
        } else LazyColumn(contentPadding = PaddingValues(bottom = 88.dp)) {
            items(state.visibleMatches, key = TextMatch::id) { match ->
                SnippetRow(
                    match = match,
                    viewModel = viewModel,
                    selectionMode = selectionMode,
                    selected = match.id in selectedVisibleIds,
                    onClick = {
                        if (selectionMode) {
                            val current = selectedIds.orEmpty()
                            onSelectedIdsChange(
                                if (match.id in current) current - match.id else current + match.id,
                            )
                        } else onEdit(match)
                    },
                    onLongClick = {
                        onSelectedIdsChange(selectedIds.orEmpty() + match.id)
                    },
                )
                HorizontalDivider()
            }
            item {
                ExampleSnippetsToggleButton(
                    compact = true,
                    inFlight = examplesInFlight,
                    examplesPresent = exampleSnippetsPresent,
                    onAdd = installExamples,
                    onRemove = removeExamples,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                )
            }
        }
    }

}

@Composable
private fun SnippetRow(
    match: TextMatch,
    viewModel: MainViewModel,
    selectionMode: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    ListItem(
        headlineContent = {
            Text(
                match.label.ifBlank { match.trigger },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
        },

        overlineContent = if (match.label.isNotBlank()) {
            {
                Text(
                    match.trigger,
                    style = MaterialTheme.typography.labelMedium,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f),
                )
            }
        } else {
            null
        },

        supportingContent = {
            Column {
                Text(
                    if (match.imagePngBase64 != null) tr("Image snippet", "Snippet de imagen") else match.replace,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (match.compatibilityWarnings.isNotEmpty()) {
                    Text(
                        "⚠ ${match.compatibilityWarnings.first()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.tertiary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (!match.runsOnAndroid || !match.canEditVisually) {
                    Text(
                        when {
                            !match.runsOnAndroid -> tr("Desktop only · kept inactive on Android", "Sólo escritorio · se mantiene inactivo en Android")
                            else -> tr("Source editing required", "Se requiere edición de fuente")
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                if (match.tags.isNotEmpty()) {
                    Text(
                        match.tags.sortedWith(String.CASE_INSENSITIVE_ORDER).joinToString("  ") { "#$it" },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        },
        leadingContent = if (selectionMode) ({ Checkbox(checked = selected, onCheckedChange = null) }) else null,
        trailingContent = {
            Switch(
                checked = match.enabled && match.runsOnAndroid,
                onCheckedChange = { viewModel.setSnippetEnabled(match.id, it) },
                enabled = match.runsOnAndroid,
            )
        },
        modifier = Modifier.combinedClickable(onClick = onClick, onLongClick = onLongClick),
    )
}

@Composable
private fun EmptyState(
    hasSnippets: Boolean,
    inFlight: Boolean,
    examplesPresent: Boolean,
    onAddExamples: () -> Unit,
    onRemoveExamples: () -> Unit,
) =
    Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Icon(Icons.Outlined.TextFields, null)
        Text(
            if (hasSnippets) tr("No matching snippets", "No hay fragmentos coincidentes")
            else tr("No snippets yet", "Aún no hay fragmentos"),
            style = MaterialTheme.typography.titleMedium,
        )
        Text(
            if (hasSnippets) tr("Try another search or tag.", "Prueba otra búsqueda o etiqueta.")
            else tr("Create your own snippet, or start with ready-made examples.", "Crea tu propio fragmento o comienza con ejemplos preparados."),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (!hasSnippets) {
            ExampleSnippetsToggleButton(
                compact = false,
                inFlight = inFlight,
                examplesPresent = examplesPresent,
                onAdd = onAddExamples,
                onRemove = onRemoveExamples,
            )
        }
    }
}

@Composable
private fun ExampleSnippetsToggleButton(
    compact: Boolean,
    inFlight: Boolean,
    examplesPresent: Boolean,
    onAdd: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val onClick = if (examplesPresent) onRemove else onAdd
    if (compact) {
        OutlinedButton(
            onClick = onClick,
            enabled = !inFlight,
            modifier = modifier,
        ) {
            ExampleSnippetsToggleContent(inFlight, examplesPresent, compact = true)
        }
    } else {
        Button(
            onClick = onClick,
            enabled = !inFlight,
            modifier = modifier,
        ) {
            ExampleSnippetsToggleContent(inFlight, examplesPresent, compact = false)
        }
    }
}

@Composable
private fun ExampleSnippetsToggleContent(inFlight: Boolean, examplesPresent: Boolean, compact: Boolean) {
    if (inFlight) {
        CircularProgressIndicator(
            modifier = Modifier.size(18.dp),
            strokeWidth = 2.dp,
            color = if (compact) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onPrimary,
        )
    } else {
        Text(
            if (examplesPresent) tr("Remove example snippets", "Eliminar fragmentos de ejemplo")
            else tr("Add example snippets", "Agregar fragmentos de ejemplo"),
        )
    }
}

@Composable private fun StatsScreen(viewModel: MainViewModel) {
    val stats = viewModel.stats()
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { StatCard(tr("Expansions", "Expansiones"), stats.totalExpansions.toString()) }
        item { StatCard(tr("Characters saved", "Caracteres ahorrados"), stats.estimatedCharactersSaved.toString()) }
        item { StatCard(tr("Estimated time saved", "Tiempo estimado ahorrado"), "${stats.estimatedSecondsSaved / 60}m ${stats.estimatedSecondsSaved % 60}s") }
    }
}

@Composable private fun StatCard(label: String, value: String) = Card(Modifier.fillMaxWidth()) {
    Column(Modifier.padding(20.dp)) {
        Text(value, style = MaterialTheme.typography.headlineMedium)
        Text(label, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun SettingsScreen(
    state: MainUiState,
    serviceEnabled: Boolean,
    backgroundAllowed: Boolean,
    viewModel: MainViewModel,
    openAccessibility: () -> Unit,
    openBackgroundSettings: () -> Unit,
    onExportJson: () -> Unit,
    onExportCsv: () -> Unit,
    onExportEspanso: () -> Unit,
    onImport: () -> Unit,
    onChooseEspansoFolder: () -> Unit,
    openSelectionToolbarSettingsRequest: Boolean = false,
    onSelectionToolbarSettingsRequestConsumed: () -> Unit = {},
    onOpenAbout: () -> Unit,
    onOpenSnippetSource: () -> Unit,
    onOpenVault: () -> Unit,
) {
    var showGlobalAppPicker by remember { mutableStateOf(false) }
    var confirmClearClipboard by remember { mutableStateOf(false) }
    var confirmResetStatistics by remember { mutableStateOf(false) }
    var confirmResetAll by remember { mutableStateOf(false) }
    var diagnosticsCopied by remember { mutableStateOf(false) }
    var folderStatus by remember { mutableStateOf<String?>(null) }
    var showSelectionToolbarSettings by remember { mutableStateOf(false) }
    var showGestureSelectorSettings by remember { mutableStateOf(false) }
    var showSuggestionOverlaySettings by remember { mutableStateOf(false) }
    var showSnippetSuggestionSettings by remember { mutableStateOf(false) }
    var showActionSuggestionSettings by remember { mutableStateOf(false) }
    val context = LocalContext.current

    LaunchedEffect(openSelectionToolbarSettingsRequest) {
        if (openSelectionToolbarSettingsRequest) {
            showSelectionToolbarSettings = true
            onSelectionToolbarSettingsRequestConsumed()
        }
    }

    Box(Modifier.fillMaxSize()) {
        LazyColumn {
        item { SettingsSectionHeader(Icons.Outlined.Settings, tr("General", "General")) }
        item {
            ListItem(
                headlineContent = { Text(tr("About Expanda")) },
                supportingContent = { Text(tr("Project, source code and contact links")) },
                leadingContent = { Icon(Icons.Outlined.Info, null) },
                modifier = Modifier.selectable(false, onClick = onOpenAbout),
            )
        }
        item {
            ListItem(
                headlineContent = { Text(tr("Learn Expanda")) },
                leadingContent = { Icon(Icons.Outlined.AutoAwesome, null) },
                supportingContent = { Text(tr("Reopen the animated introduction")) },
                modifier = Modifier.selectable(false, onClick = viewModel::showTutorial),
            )
        }
        item {
            ListItem(
                headlineContent = { Text(tr("Text expansion")) },
                leadingContent = { Icon(Icons.Outlined.Lightbulb, null) },
                supportingContent = { Text(if (serviceEnabled) tr("Accessibility service enabled", "Servicio de accesibilidad activado") else tr("Service disabled", "Servicio desactivado")) },
                trailingContent = { Switch(state.settings.expansionEnabled, viewModel::setExpansionEnabled) },
            )
        }
        item { ListItem(leadingContent = { Icon(Icons.Outlined.Accessibility, null) }, headlineContent = { Text(tr("Accessibility service")) }, modifier = Modifier.selectable(false, onClick = openAccessibility)) }
        item {
            ListItem(
                headlineContent = { Text(tr("Run reliably in background")) },
                leadingContent = { Icon(Icons.Outlined.BatteryStd, null) },
                supportingContent = {
                    Text(
                        if (backgroundAllowed) tr("Battery optimization exemption granted", "Exención de optimización de batería concedida")
                        else tr("Open battery settings and choose No restrictions for Expanda", "Abre los ajustes de batería y elige Sin restricciones para Expanda"),
                    )
                },
                trailingContent = { Text(if (backgroundAllowed) tr("Ready") else tr("Required")) },
                modifier = Modifier.selectable(false, onClick = openBackgroundSettings),
            )
        }
        item {
            ListItem(
                headlineContent = { Text(if (state.settings.isPaused) tr("Resume now") else tr("Pause for one hour")) },
                leadingContent = { Icon(Icons.Outlined.PauseCircle, null) },
                modifier = Modifier.selectable(false) {
                    if (state.settings.isPaused) viewModel.resume() else viewModel.pauseFor(60 * 60 * 1000L)
                }
            )
        }
        item {
            ListItem(
                headlineContent = { Text(tr("Excluded apps")) },
                leadingContent = { Icon(Icons.Outlined.Apps, null) },
                supportingContent = {
                    Text(
                        if (state.settings.globallyExcludedPackages.isEmpty()) {
                            tr("Expanda is available in every app", "Expanda está disponible en todas las aplicaciones")
                        } else {
                            tr(
                                "${state.settings.globallyExcludedPackages.size} apps excluded globally",
                                "${state.settings.globallyExcludedPackages.size} aplicaciones excluidas globalmente",
                            )
                        },
                    )
                },
                modifier = Modifier.clickable { showGlobalAppPicker = true },
            )
        }
        item { HorizontalDivider() }
        item { SettingsSectionHeader(Icons.Outlined.Tune, tr("Interaction", "Interacción")) }
        item {
            ListItem(
                headlineContent = { Text(tr("Clipboard history")) },
                leadingContent = { Icon(Icons.Outlined.ContentPaste, null) },
                supportingContent = { Text(tr("Save copied text for clipboard snippets in other apps")) },
                trailingContent = { Switch(state.settings.clipboardHistoryEnabled, viewModel::setClipboardHistoryEnabled) },
            )
        }
        item {
            ListItem(
                headlineContent = { Text(tr("Haptic feedback")) },
                leadingContent = { Icon(Icons.Outlined.Vibration, null) },
                trailingContent = { Switch(state.settings.hapticFeedback, viewModel::setHapticFeedback) },
            )
        }
        item {
            ListItem(
                headlineContent = { Text(tr("Compatibility paste fallback")) },
                leadingContent = { Icon(Icons.Outlined.Build, null) },
                supportingContent = { Text(tr("For editors that reject direct replacement. Temporarily uses and restores the clipboard.")) },
                trailingContent = { Switch(state.settings.pasteFallbackEnabled, viewModel::setPasteFallbackEnabled) },
            )
        }

        item { HorizontalDivider() }
        item {
            SettingsSectionHeader(
                Icons.Outlined.AutoAwesome,
                tr("Advanced features", "Funciones avanzadas"),
            )
        }
        item {
            ListItem(
                headlineContent = { Text(tr("Vault", "Bóveda")) },
                supportingContent = {
                    Text(
                        tr(
                            "Secure categories, entries and reusable fields",
                            "Categorías, entradas y campos reutilizables protegidos",
                        ),
                    )
                },
                leadingContent = { Icon(Icons.Outlined.Lock, null) },
                trailingContent = { SettingsChevron() },
                modifier = Modifier.clickable(onClick = onOpenVault),
            )
        }
        item {
            ListItem(
                headlineContent = { Text(tr("Editing toolbar", "Barra de edición")) },
                leadingContent = { Icon(Icons.Outlined.TextFields, null) },
                supportingContent = {
                    Text(
                        if (state.settings.selectionToolbarEnabled) {
                            tr(
                                "Enabled · ${state.settings.selectionToolbarQuickActionIds.size} quick actions",
                                "Activada · ${state.settings.selectionToolbarQuickActionIds.size} accesos rápidos",
                            )
                        } else {
                            tr("Disabled", "Desactivada")
                        },
                    )
                },
                trailingContent = { SettingsChevron() },
                modifier = Modifier.clickable { showSelectionToolbarSettings = true },
            )
        }
        item {
            ListItem(
                headlineContent = { Text(tr("Gesture selector", "Selector gestual")) },
                leadingContent = { Icon(Icons.Outlined.Accessibility, null) },
                supportingContent = {
                    Text(
                        if (state.settings.selectionGestureHotspotEnabled) {
                            tr(
                                "Enabled · Shift + two-thumb trackpad",
                                "Activado · Shift + trackpad de dos pulgares",
                            )
                        } else {
                            tr("Disabled", "Desactivado")
                        },
                    )
                },
                trailingContent = { SettingsChevron() },
                modifier = Modifier.clickable { showGestureSelectorSettings = true },
            )
        }
        item {
            ListItem(
                headlineContent = {
                    Text(tr("Smart cursor capitalization", "Capitalización inteligente del cursor"))
                },
                leadingContent = { Icon(Icons.Outlined.TextFields, null) },
                supportingContent = {
                    Text(
                        tr(
                            "Correct automatic capitalization when a snippet leaves the cursor inside punctuation.",
                            "Corrige la mayúscula automática cuando un fragmento deja el cursor dentro de signos.",
                        ),
                    )
                },
                trailingContent = {
                    Switch(
                        state.settings.smartCursorCaseEnabled,
                        viewModel::setSmartCursorCaseEnabled,
                    )
                },
            )
        }
        item {
            ListItem(
                headlineContent = {
                    Text(tr("Keep space after mn / my / nc", "Conservar espacio tras mn / my / nc"))
                },
                leadingContent = { Icon(Icons.Outlined.TextFields, null) },
                supportingContent = {
                    Text(
                        tr(
                            "Keep the trigger's leading space after changing the previous word and after Backspace undo.",
                            "Conserva el espacio inicial del trigger al cambiar la palabra anterior y también al deshacer con Backspace.",
                        ),
                    )
                },
                trailingContent = {
                    Switch(
                        state.settings.preservePreviousWordActionSpace,
                        viewModel::setPreservePreviousWordActionSpace,
                    )
                },
            )
        }
        item {
            ListItem(
                headlineContent = { Text(tr("Suggestions", "Sugerencias")) },
                leadingContent = { Icon(Icons.Outlined.Lightbulb, null) },
                supportingContent = {
                    Text(
                        if (state.settings.suggestionEnabled) {
                            tr("Enabled · snippets, actions and Vault", "Activadas · snippets, acciones y Bóveda")
                        } else {
                            tr("Disabled", "Desactivadas")
                        },
                    )
                },
                trailingContent = { SettingsChevron() },
                modifier = Modifier.clickable { showSuggestionOverlaySettings = true },
            )
        }

        item { SettingsSectionHeader(Icons.Outlined.QueryStats, tr("Statistics")) }
        item {
            val stats = viewModel.stats()
            ListItem(
                headlineContent = { Text(tr("${stats.estimatedCharactersSaved} characters saved", "${stats.estimatedCharactersSaved} caracteres ahorrados")) },
                leadingContent = { Icon(Icons.Outlined.QueryStats, null) },
                supportingContent = { Text(tr("${stats.totalExpansions} expansions", "${stats.totalExpansions} expansiones")) },
                trailingContent = { Switch(state.settings.statisticsEnabled, viewModel::setStatisticsEnabled) },
            )
        }
        item { HorizontalDivider() }
        item { SettingsSectionHeader(Icons.Outlined.Palette, tr("Appearance")) }
        item {
            Card(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                Column(Modifier.padding(vertical = 8.dp)) {
                    CompactChoiceSetting(
                        icon = Icons.Outlined.TextFields,
                        title = tr("Display language"),
                        options = DisplayLanguage.entries,
                        selected = state.settings.displayLanguage,
                        label = DisplayLanguage::label,
                        onSelected = viewModel::setDisplayLanguage,
                    )
                    HorizontalDivider(Modifier.padding(horizontal = 16.dp))
                    CompactChoiceSetting(
                        icon = Icons.Outlined.Palette,
                        title = tr("Color scheme"),
                        options = ColorSchemeMode.entries,
                        selected = state.settings.colorSchemeMode,
                        label = ColorSchemeMode::label,
                        onSelected = viewModel::setColorScheme,
                    )
                    if (state.settings.colorSchemeMode == ColorSchemeMode.CUSTOM) {
                        Column(Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                            Text(
                                tr("Custom Material color", "Color Material personalizado"),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            ColorPickerWheel(state.settings.customColor, viewModel::setCustomColor)
                        }
                    }
                    HorizontalDivider(Modifier.padding(horizontal = 16.dp))
                    TextScaleSetting(
                        value = state.settings.textScale,
                        onValueChanged = viewModel::setTextScale,
                    )
                    HorizontalDivider(Modifier.padding(horizontal = 16.dp))
                    CompactChoiceSetting(
                        icon = Icons.Outlined.DarkMode,
                        title = tr("Theme mode"),
                        options = ThemeMode.entries,
                        selected = state.settings.themeMode,
                        label = ThemeMode::label,
                        onSelected = viewModel::setTheme,
                    )
                }
            }
        }
        item { Spacer(Modifier.height(10.dp)) }
        item { SettingsSectionHeader(Icons.Outlined.ImportExport, tr("Import & export")) }
        item {
            Card(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.ImportExport, null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("Espanso", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Text(
                                tr(
                                "Plain-text Espanso .yml files. Keep them in Expanda, or link a folder to sync with desktop.",
                                "Archivos .yml de Espanso en texto plano. Consérvalos en Expanda o vincula una carpeta para sincronizar con el escritorio.",
                            ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = onImport, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Outlined.Upload, null)
                            Text("  " + tr("Import"))
                        }
                        OutlinedButton(onClick = onExportEspanso, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Outlined.Download, null)
                            Text("  " + tr("Export"))
                        }
                    }
                    OutlinedButton(
                        onClick = onChooseEspansoFolder,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(Icons.Outlined.Folder, null)
                        Text(
                            if (state.settings.espansoFolderUri == null) "  " + tr("Link match folder", "Vincular carpeta de coincidencias")
                            else "  " + tr("Change match folder", "Cambiar carpeta de coincidencias"),
                        )
                    }
                    if (state.settings.espansoFolderUri != null) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = {
                                    folderStatus = uiText("Syncing…", "Sincronizando…")
                                    viewModel.syncEspansoFolder { result ->
                                        folderStatus = result.fold(
                                            onSuccess = { uiText("Synced ${it.imported} matches", "Se sincronizaron ${it.imported} coincidencias") },
                                            onFailure = { uiText("Sync failed: ${it.message}", "Error de sincronización: ${it.message}") },
                                        )
                                    }
                                },
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(Icons.Outlined.Sync, null)
                                Text("  " + tr("Sync now"))
                            }
                            TextButton(
                                onClick = {
                                    viewModel.unlinkEspansoFolder()
                                    folderStatus = uiText("Folder unlinked; its files were not deleted.", "Carpeta desvinculada; sus archivos no fueron eliminados.")
                                },
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(Icons.Outlined.LinkOff, null)
                                Text("  " + tr("Unlink"))
                            }
                        }
                    }
                    folderStatus?.let {
                        Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    OutlinedButton(
                        onClick = onOpenSnippetSource,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(Icons.Outlined.Code, null)
                        Text("  " + tr("Open Espanso source files"))
                    }
                }
            }
        }
        item {
            Text(
                tr("Expanda backup", "Copia de seguridad de Expanda"),
                modifier = Modifier.padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 4.dp),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        item {
            Card(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(tr("Full app backup"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(
                        tr(
                        "Restores snippets, variables, settings, exclusions and actions. Clipboard contents and device permissions are not included.",
                        "Restaura fragmentos, variables, ajustes, exclusiones y acciones. No incluye el contenido del portapapeles ni los permisos del dispositivo.",
                    ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = onImport, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Outlined.Upload, null)
                            Text("  " + tr("Restore"))
                        }
                        Button(onClick = onExportJson, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Outlined.Download, null)
                            Text("  " + tr("Back up"))
                        }
                    }
                }
            }
        }
        item {
            Text(
                "CSV",
                modifier = Modifier.padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 4.dp),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        item { ListItem(leadingContent = { Icon(Icons.Outlined.Upload, null) }, headlineContent = { Text(tr("Import snippets from CSV")) }, modifier = Modifier.selectable(false, onClick = onImport)) }
        item { ListItem(leadingContent = { Icon(Icons.Outlined.Download, null) }, headlineContent = { Text(tr("Export snippets as CSV")) }, modifier = Modifier.selectable(false, onClick = onExportCsv)) }
        item { HorizontalDivider() }
        item { SettingsSectionHeader(Icons.Outlined.Security, tr("Privacy & data", "Privacidad y datos")) }
        item {
            ListItem(
                leadingContent = { Icon(Icons.Outlined.Security, null) },
                headlineContent = { Text(tr("Privacy")) },
                supportingContent = { Text(tr("All snippets stay on this device. Password fields are ignored. No analytics or network access.")) },
            )
        }
        item {
            ListItem(
                leadingContent = { Icon(Icons.Outlined.ContentPaste, null) },
                headlineContent = { Text(tr("Clear clipboard history")) },
                supportingContent = { Text(tr("${state.clipboardEntries.size} saved entries", "${state.clipboardEntries.size} entradas guardadas")) },
                modifier = Modifier.clickable(enabled = state.clipboardEntries.isNotEmpty()) {
                    confirmClearClipboard = true
                },
            )
        }
        item {
            val stats = viewModel.stats()
            ListItem(
                leadingContent = { Icon(Icons.Outlined.QueryStats, null) },
                headlineContent = { Text(tr("Reset usage statistics")) },
                supportingContent = { Text(tr("Clears ${stats.totalExpansions} expansion counts and local usage records", "Borra ${stats.totalExpansions} conteos de expansión y registros locales de uso")) },
                modifier = Modifier.clickable(enabled = stats.totalExpansions > 0) {
                    confirmResetStatistics = true
                },
            )
        }
        item {
            ListItem(
                leadingContent = { Icon(Icons.Outlined.Info, null) },
                headlineContent = { Text(if (diagnosticsCopied) tr("Diagnostics copied") else tr("Copy diagnostics")) },
                supportingContent = { Text(tr("Version and device state only; no text, clipboard or app names")) },
                modifier = Modifier.clickable {
                    val clipboard = context.getSystemService(ClipboardManager::class.java)
                    clipboard.setPrimaryClip(
                        ClipData.newPlainText("Expanda diagnostics", viewModel.diagnostics(serviceEnabled, backgroundAllowed)),
                    )
                    diagnosticsCopied = true
                },
            )
        }
        item {
            ListItem(
                leadingContent = { Icon(Icons.Outlined.Delete, null, tint = MaterialTheme.colorScheme.error) },
                headlineContent = { Text(tr("Reset Expanda"), color = MaterialTheme.colorScheme.error) },
                supportingContent = { Text(tr("Delete local data and return to the first-run tutorial")) },
                modifier = Modifier.clickable { confirmResetAll = true },
            )
        }
        }

        if (showSuggestionOverlaySettings) {
            SuggestionOverlaySettingsDialog(
                settings = state.settings,
                onDismiss = { showSuggestionOverlaySettings = false },
                onEnabledChanged = viewModel::setSuggestionEnabled,
                onCompactChanged = viewModel::setSuggestionCompactList,
                onMinCharsChanged = viewModel::setSuggestionMinChars,
                onMaxHeightChanged = viewModel::setSuggestionMaxHeightDp,
                onWidthChanged = viewModel::setSuggestionWidthFraction,
                onResizeHandleChanged = viewModel::setSuggestionResizeHandleEnabled,
                onShowActionsChanged = viewModel::setSuggestionShowActions,
                onShowVaultChanged = viewModel::setSuggestionShowVault,
                snippetSuggestionCount = state.matches.count(TextMatch::suggestionEnabled),
                snippetCount = state.matches.size,
                onConfigureSnippetSuggestions = { showSnippetSuggestionSettings = true },
                actionSuggestionCount = state.actionSuggestionEnabledIds.size,
                actionCount = ActionEngine.definitions.size,
                onConfigureActionSuggestions = { showActionSuggestionSettings = true },
                onMatchFromBeginningChanged = viewModel::setMatchFromBeginning,
            )
        }
        if (showGestureSelectorSettings) {
            GestureSelectorSettingsDialog(
                settings = state.settings,
                onDismiss = { showGestureSelectorSettings = false },
                onEnabledChanged = viewModel::setSelectionGestureHotspotEnabled,
                onLongPressChanged = { viewModel.setSelectionGestureLongPressMs(it) },
                onLayoutChanged = viewModel::setSelectionGestureHotspotLayout,
                onShortcutChanged = { action, key -> viewModel.setSelectionControlShortcut(action, key) },
                onResetShortcuts = { viewModel.resetSelectionControlShortcuts() },
            )
        }
        if (showSnippetSuggestionSettings) {
            SnippetSuggestionSettingsDialog(
                matches = state.matches,
                onDismiss = { showSnippetSuggestionSettings = false },
                onSetEnabled = viewModel::setSnippetSuggestionEnabled,
            )
        }
        if (showActionSuggestionSettings) {
            ActionSuggestionSettingsDialog(
                suggestionEnabledIds = state.actionSuggestionEnabledIds,
                onDismiss = { showActionSuggestionSettings = false },
                onSetEnabled = viewModel::setActionSuggestionEnabled,
                onSetAllEnabled = viewModel::setAllActionSuggestionsEnabled,
            )
        }
        if (showSelectionToolbarSettings) {
            SelectionToolbarSettingsDialog(
                settings = state.settings,
                onDismiss = { showSelectionToolbarSettings = false },
                onEnabledChanged = viewModel::setSelectionToolbarEnabled,
                onWidthChanged = viewModel::setSelectionToolbarWidthFraction,
                onHeightChanged = viewModel::setSelectionToolbarHeightDp,
                onResetLayout = viewModel::resetSelectionToolbarLayout,
                onQuickActionsChanged = viewModel::setSelectionToolbarQuickActionIds,
                onGroupConfigChanged = viewModel::setSelectionActionGroupConfig,
                onResetGroupConfig = viewModel::resetSelectionActionGroupConfig,
            )
        }
        if (showGlobalAppPicker) AppExclusionPicker(
            title = tr("Exclude Expanda from apps", "Excluir Expanda de aplicaciones"),
            selectedPackages = state.settings.globallyExcludedPackages,
            onDismiss = { showGlobalAppPicker = false },
            onSave = {
                viewModel.setGloballyExcludedPackages(it)
                showGlobalAppPicker = false
            },
        )
        if (confirmClearClipboard) ConfirmationDialog(
            title = tr("Clear clipboard history?", "¿Limpiar historial del portapapeles?"),
            text = tr("All locally saved clipboard entries will be deleted.", "Se eliminarán todas las entradas guardadas localmente del portapapeles."),
            confirmLabel = tr("Clear"),
            destructive = true,
            onDismiss = { confirmClearClipboard = false },
            onConfirm = {
                viewModel.clearClipboard()
                confirmClearClipboard = false
            },
        )
        if (confirmResetStatistics) ConfirmationDialog(
            title = tr("Reset usage statistics?", "¿Restablecer estadísticas de uso?"),
            text = tr("Expansion counters and local usage records will return to zero.", "Los contadores de expansión y registros locales de uso volverán a cero."),
            confirmLabel = tr("Reset"),
            destructive = true,
            onDismiss = { confirmResetStatistics = false },
            onConfirm = {
                viewModel.resetStatistics()
                confirmResetStatistics = false
            },
        )
        if (confirmResetAll) ConfirmationDialog(
            title = tr("Reset Expanda?", "¿Restablecer Expanda?"),
            text = tr(
                "Snippets, variables, settings, actions, statistics and clipboard history will be deleted. Default examples and the tutorial will return.",
                "Se eliminarán fragmentos, variables, ajustes, acciones, estadísticas e historial del portapapeles. Volverán los ejemplos predeterminados y el tutorial.",
            ),
            confirmLabel = tr("Reset everything", "Restablecer todo"),
            destructive = true,
            onDismiss = { confirmResetAll = false },
            onConfirm = {
                confirmResetAll = false
                viewModel.resetAllData()
            },
        )
    }
}

@Composable
private fun ActionSuggestionSettingsDialog(
    suggestionEnabledIds: Set<String>,
    onDismiss: () -> Unit,
    onSetEnabled: (String, Boolean) -> Unit,
    onSetAllEnabled: (Boolean) -> Unit,
) {
    var query by remember { mutableStateOf("") }
    val definitions = remember(query) {
        val needle = query.trim()
        ActionEngine.definitions
            .filter { definition ->
                needle.isBlank() ||
                    definition.title.contains(needle, ignoreCase = true) ||
                    definition.triggers.any { it.contains(needle, ignoreCase = true) }
            }
            .sortedBy { it.title.lowercase() }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr("Action suggestions", "Sugerencias de Actions")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    tr(
                        "Choose which enabled Actions may appear in the floating suggestion panel.",
                        "Elige qué Actions activadas pueden aparecer en el panel flotante de sugerencias.",
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                )
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    TextButton(
                        onClick = { onSetAllEnabled(true) },
                        modifier = Modifier.weight(1f),
                    ) { Text(tr("Select all", "Marcar todas")) }
                    TextButton(
                        onClick = { onSetAllEnabled(false) },
                        modifier = Modifier.weight(1f),
                    ) { Text(tr("Clear all", "Desmarcar todas")) }
                }
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Outlined.Search, null) },
                    placeholder = { Text(tr("Search actions", "Buscar Actions")) },
                )
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().heightIn(max = 420.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    items(definitions, key = { it.id }) { definition ->
                        val checked = definition.id in suggestionEnabledIds
                        ListItem(
                            headlineContent = { Text(tr(definition.title)) },
                            supportingContent = {
                                Text(
                                    definition.triggers.joinToString(" · "),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            },
                            trailingContent = {
                                Checkbox(
                                    checked = checked,
                                    onCheckedChange = { onSetEnabled(definition.id, it) },
                                )
                            },
                            modifier = Modifier.clickable {
                                onSetEnabled(definition.id, !checked)
                            },
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(tr("Done", "Listo")) }
        },
    )
}

@Composable
private fun SnippetSuggestionSettingsDialog(
    matches: List<TextMatch>,
    onDismiss: () -> Unit,
    onSetEnabled: (Set<Long>, Boolean) -> Unit,
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(matches, query) {
        val needle = query.trim()
        if (needle.isBlank()) {
            matches.sortedBy { it.label.ifBlank { it.trigger }.lowercase() }
        } else {
            matches.filter { match ->
                match.label.contains(needle, ignoreCase = true) ||
                    match.textTriggers().any { it.contains(needle, ignoreCase = true) }
            }.sortedBy { it.label.ifBlank { it.trigger }.lowercase() }
        }
    }
    val allIds = matches.mapTo(linkedSetOf(), TextMatch::id)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr("Snippet suggestions", "Sugerencias de snippets")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    tr(
                        "Choose which snippets may appear in the floating suggestion panel.",
                        "Elige qué snippets pueden aparecer en el panel flotante de sugerencias.",
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                )
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    TextButton(
                        onClick = { onSetEnabled(allIds, true) },
                        modifier = Modifier.weight(1f),
                    ) { Text(tr("Select all", "Marcar todos")) }
                    TextButton(
                        onClick = { onSetEnabled(allIds, false) },
                        modifier = Modifier.weight(1f),
                    ) { Text(tr("Clear all", "Desmarcar todos")) }
                }
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Outlined.Search, null) },
                    placeholder = { Text(tr("Search snippets", "Buscar snippets")) },
                )
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().heightIn(max = 420.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    items(filtered, key = TextMatch::id) { match ->
                        ListItem(
                            headlineContent = {
                                Text(match.label.ifBlank { match.trigger })
                            },
                            supportingContent = {
                                Text(
                                    match.textTriggers().joinToString(" · "),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            },
                            trailingContent = {
                                Checkbox(
                                    checked = match.suggestionEnabled,
                                    onCheckedChange = { checked ->
                                        onSetEnabled(setOf(match.id), checked)
                                    },
                                )
                            },
                            modifier = Modifier.clickable {
                                onSetEnabled(setOf(match.id), !match.suggestionEnabled)
                            },
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(tr("Done", "Listo")) }
        },
    )
}

@Composable
private fun ConfirmationDialog(
    title: String,
    text: String,
    confirmLabel: String,
    destructive: Boolean,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(text) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(confirmLabel, color = if (destructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(tr("Cancel")) } },
    )
}

@Composable
private fun SettingsChevron() {
    Text(
        "›",
        style = MaterialTheme.typography.headlineSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun SettingsSectionHeader(icon: ImageVector, title: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.primary)
        Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun <T> CompactChoiceSetting(
    icon: ImageVector,
    title: String,
    options: List<T>,
    selected: T,
    label: (T) -> String,
    onSelected: (T) -> Unit,
) {
    Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(title, style = MaterialTheme.typography.titleSmall)
        }
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(options) { option ->
                FilterChip(
                    selected = option == selected,
                    onClick = { onSelected(option) },
                    label = { Text(label(option)) },
                )
            }
        }
    }
}

@Composable
private fun SuggestionOverlaySettingsDialog(
    settings: AppSettings,
    onDismiss: () -> Unit,
    onEnabledChanged: (Boolean) -> Unit,
    onCompactChanged: (Boolean) -> Unit,
    onMinCharsChanged: (Int) -> Unit,
    onMaxHeightChanged: (Int) -> Unit,
    onWidthChanged: (Float) -> Unit,
    onResizeHandleChanged: (Boolean) -> Unit,
    onShowActionsChanged: (Boolean) -> Unit,
    onShowVaultChanged: (Boolean) -> Unit,
    snippetSuggestionCount: Int,
    snippetCount: Int,
    onConfigureSnippetSuggestions: () -> Unit,
    actionSuggestionCount: Int,
    actionCount: Int,
    onConfigureActionSuggestions: () -> Unit,
    onMatchFromBeginningChanged: (Boolean) -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .heightIn(max = 760.dp),
            shape = RoundedCornerShape(24.dp),
            tonalElevation = 6.dp,
        ) {
            Column {
                SettingsDialogHeader(
                    title = tr("Suggestions", "Sugerencias"),
                    subtitle = tr(
                        "Configure the floating suggestion panel.",
                        "Configura el panel flotante de sugerencias.",
                    ),
                    onClose = onDismiss,
                )
                HorizontalDivider()
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().heightIn(max = 680.dp),
                    contentPadding = PaddingValues(bottom = 12.dp),
                ) {
                    item {
                        SuggestionSettingsPanel(
                            settings = settings,
                            onEnabledChanged = onEnabledChanged,
                            onCompactChanged = onCompactChanged,
                            onMinCharsChanged = onMinCharsChanged,
                            onMaxHeightChanged = onMaxHeightChanged,
                            onWidthChanged = onWidthChanged,
                            onResizeHandleChanged = onResizeHandleChanged,
                            showAdditionalOptions = true,
                            onShowActionsChanged = onShowActionsChanged,
                            onShowVaultChanged = onShowVaultChanged,
                            snippetSuggestionCount = snippetSuggestionCount,
                            snippetCount = snippetCount,
                            onConfigureSnippetSuggestions = onConfigureSnippetSuggestions,
                            actionSuggestionCount = actionSuggestionCount,
                            actionCount = actionCount,
                            onConfigureActionSuggestions = onConfigureActionSuggestions,
                            onMatchFromBeginningChanged = onMatchFromBeginningChanged,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GestureSelectorSettingsDialog(
    settings: AppSettings,
    onDismiss: () -> Unit,
    onEnabledChanged: (Boolean) -> Unit,
    onLayoutChanged: (Float, Float, Float, Float) -> Unit,
    onLongPressChanged: (Int) -> Unit,
    onShortcutChanged: (String, String) -> Unit,
    onResetShortcuts: () -> Unit,
) {
    var showControlShortcuts by remember { mutableStateOf(false) }
    var calibrating by remember { mutableStateOf(false) }
    var calibrationText by remember {
        mutableStateOf("Expanda · selecciona este texto para probar el gesto")
    }
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    val es = usesSpanish(settings.displayLanguage)

    DisposableEffect(calibrating) {
        if (calibrating) {
            ExpansionAccessibilityService.requestSelectionGestureCalibration(true)
        }
        onDispose {
            if (calibrating) {
                ExpansionAccessibilityService.requestSelectionGestureCalibration(false)
            }
        }
    }

    LaunchedEffect(calibrating) {
        if (calibrating) {
            delay(140L)
            focusRequester.requestFocus()
            keyboardController?.show()
        }
    }

    fun close() {
        calibrating = false
        ExpansionAccessibilityService.requestSelectionGestureCalibration(false)
        onDismiss()
    }

    BackHandler {
        if (showControlShortcuts) {
            showControlShortcuts = false
        } else if (calibrating) {
            calibrating = false
        } else {
            close()
        }
    }

    Dialog(
        onDismissRequest = ::close,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .heightIn(max = 760.dp),
            shape = RoundedCornerShape(24.dp),
            tonalElevation = 6.dp,
        ) {
            Column {
                SettingsDialogHeader(
                    title = if (showControlShortcuts) {
                        if (es) "Atajos Ctrl" else "Ctrl shortcuts"
                    } else if (es) "Selector gestual" else "Gesture selector",
                    subtitle = if (showControlShortcuts) {
                        if (es) "Personaliza las combinaciones del selector." else "Customize selector key combinations."
                    } else if (es) {
                        "Configura el selector y el trackpad de dos pulgares."
                    } else {
                        "Configure the hotspot and two-thumb trackpad."
                    },
                    onClose = ::close,
                )
                HorizontalDivider()
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().heightIn(max = 680.dp),
                    contentPadding = PaddingValues(vertical = 12.dp),
                ) {
                    if (showControlShortcuts) {
                        item {
                            Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                                TextButton(onClick = { showControlShortcuts = false }) {
                                    Icon(Icons.AutoMirrored.Outlined.ArrowBack, null, modifier = Modifier.size(18.dp))
                                    Text(if (es) "  Selector gestual" else "  Gesture selector")
                                }
                                Text(
                                    if (es) "Mantén el selector y toca la tecla asignada. Si eliges una tecla ya asignada, se libera el atajo anterior."
                                    else "Hold the selector and tap the assigned key. Reusing a key clears its previous shortcut.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        items(SelectionControlShortcut.entries, key = { it.name }) { action ->
                            var menuOpen by remember { mutableStateOf(false) }
                            val assigned = settings.selectionControlShortcuts[action.name].orEmpty()
                            val title = when (action) {
                                SelectionControlShortcut.END -> if (es) "Final del texto" else "End of text"
                                SelectionControlShortcut.START -> if (es) "Inicio del texto" else "Start of text"
                                SelectionControlShortcut.SELECT_ALL -> if (es) "Seleccionar todo" else "Select all"
                                SelectionControlShortcut.UNDO -> if (es) "Deshacer" else "Undo"
                                SelectionControlShortcut.REDO -> if (es) "Rehacer" else "Redo"
                                SelectionControlShortcut.COPY -> if (es) "Copiar" else "Copy"
                                SelectionControlShortcut.CUT -> if (es) "Cortar" else "Cut"
                                SelectionControlShortcut.PASTE -> if (es) "Pegar" else "Paste"
                                SelectionControlShortcut.FIND -> if (es) "Buscar y reemplazar" else "Find and replace"
                            }
                            fun keyLabel(value: String): String = when (value) {
                                "" -> if (es) "Sin asignar" else "Unassigned"
                                "space" -> if (es) "Espacio" else "Space"
                                else -> value.uppercase()
                            }
                            ListItem(
                                headlineContent = { Text(title) },
                                trailingContent = {
                                    Box {
                                        OutlinedButton(onClick = { menuOpen = true }) {
                                            Text(if (assigned.isEmpty()) keyLabel(assigned) else "Ctrl + ${keyLabel(assigned)}")
                                        }
                                        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                                            (listOf("") + SelectionControlShortcut.availableKeys).forEach { keyValue ->
                                                DropdownMenuItem(
                                                    text = { Text(keyLabel(keyValue)) },
                                                    onClick = {
                                                        menuOpen = false
                                                        onShortcutChanged(action.name, keyValue)
                                                    },
                                                )
                                            }
                                        }
                                    }
                                },
                            )
                        }
                        item {
                            TextButton(
                                onClick = onResetShortcuts,
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                            ) { Text(if (es) "Restablecer atajos predeterminados" else "Restore default shortcuts") }
                        }
                    } else item {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(if (es) "Activado" else "Enabled")
                                Switch(
                                    checked = settings.selectionGestureHotspotEnabled,
                                    onCheckedChange = onEnabledChanged,
                                )
                            }

                            if (calibrating) {
                                Text(
                                    if (es) {
                                        "Arrastra la zona violeta directamente sobre el teclado hasta colocarla sobre Shift. Suelta para guardar."
                                    } else {
                                        "Drag the violet hotspot directly over the keyboard until it sits over Shift. Release to save."
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                                OutlinedTextField(
                                    value = calibrationText,
                                    onValueChange = { calibrationText = it },
                                    modifier = Modifier.fillMaxWidth().focusRequester(focusRequester),
                                    label = { Text(if (es) "Campo de prueba" else "Test field") },
                                    singleLine = true,
                                )
                                Text(
                                    if (es) {
                                        "El teclado debe permanecer abierto mientras posicionas la zona."
                                    } else {
                                        "Keep the keyboard open while positioning the hotspot."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Button(
                                    onClick = {
                                        calibrating = false
                                        keyboardController?.hide()
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text(if (es) "Listo" else "Done")
                                }
                            } else {
                                Text(
                                    if (es) {
                                        "La zona es invisible durante el uso normal. Un toque mantiene el comportamiento de Shift; mantener pulsado activa el selector."
                                    } else {
                                        "The hotspot is invisible during normal use. A tap preserves Shift behavior; holding it arms the selector."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Button(
                                    onClick = { calibrating = true },
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text(
                                        if (es) "Posicionar sobre el teclado"
                                        else "Position over keyboard",
                                    )
                                }
                                OutlinedButton(
                                    onClick = {
                                        onLayoutChanged(
                                            SettingsRepository.DEFAULT_SELECTION_GESTURE_X,
                                            SettingsRepository.DEFAULT_SELECTION_GESTURE_Y,
                                            settings.selectionGestureHotspotWidthFraction,
                                            settings.selectionGestureHotspotHeightFraction,
                                        )
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text(
                                        if (es) "Restablecer posición sobre Shift"
                                        else "Reset position over Shift",
                                    )
                                }

                                HorizontalDivider()
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        if (es) "Pulsación prolongada" else "Long-press duration",
                                        style = MaterialTheme.typography.titleSmall,
                                    )
                                    Text("${settings.selectionGestureLongPressMs} ms")
                                }
                                Slider(
                                    value = settings.selectionGestureLongPressMs.toFloat(),
                                    onValueChange = { value ->
                                        val step = SettingsRepository.SELECTION_GESTURE_LONG_PRESS_STEP_MS
                                        onLongPressChanged((value / step).roundToInt() * step)
                                    },
                                    valueRange = SettingsRepository.MIN_SELECTION_GESTURE_LONG_PRESS_MS.toFloat()..
                                        SettingsRepository.MAX_SELECTION_GESTURE_LONG_PRESS_MS.toFloat(),
                                    steps = (SettingsRepository.MAX_SELECTION_GESTURE_LONG_PRESS_MS -
                                        SettingsRepository.MIN_SELECTION_GESTURE_LONG_PRESS_MS) /
                                        SettingsRepository.SELECTION_GESTURE_LONG_PRESS_STEP_MS - 1,
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        if (es) "Menos tiempo = activación más rápida" else "Less time = faster activation",
                                        modifier = Modifier.weight(1f),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    TextButton(onClick = {
                                        onLongPressChanged(SettingsRepository.DEFAULT_SELECTION_GESTURE_LONG_PRESS_MS)
                                    }) {
                                        Text(if (es) "Restablecer" else "Reset")
                                    }
                                }
                                HorizontalDivider()
                                Text(
                                    if (es) "Tamaño de la zona" else "Hotspot size",
                                    style = MaterialTheme.typography.titleSmall,
                                )
                                Text(if (es) "Ancho" else "Width")
                                Slider(
                                    value = settings.selectionGestureHotspotWidthFraction,
                                    onValueChange = {
                                        onLayoutChanged(
                                            settings.selectionGestureHotspotXFraction,
                                            settings.selectionGestureHotspotYFraction,
                                            it,
                                            settings.selectionGestureHotspotHeightFraction,
                                        )
                                    },
                                    valueRange = SettingsRepository.MIN_SELECTION_GESTURE_SIZE..
                                        SettingsRepository.MAX_SELECTION_GESTURE_SIZE,
                                )
                                Text(if (es) "Alto" else "Height")
                                Slider(
                                    value = settings.selectionGestureHotspotHeightFraction,
                                    onValueChange = {
                                        onLayoutChanged(
                                            settings.selectionGestureHotspotXFraction,
                                            settings.selectionGestureHotspotYFraction,
                                            settings.selectionGestureHotspotWidthFraction,
                                            it,
                                        )
                                    },
                                    valueRange = SettingsRepository.MIN_SELECTION_GESTURE_SIZE..
                                        SettingsRepository.MAX_SELECTION_GESTURE_SIZE,
                                )
                                HorizontalDivider()
                                ListItem(
                                    headlineContent = { Text(if (es) "Atajos Ctrl" else "Ctrl shortcuts") },
                                    supportingContent = {
                                        Text(if (es) "Ver y editar combinaciones" else "View and edit combinations")
                                    },
                                    trailingContent = { SettingsChevron() },
                                    modifier = Modifier.clickable { showControlShortcuts = true },
                                )
                                Text(
                                    if (es) {
                                        "Mantén el selector con un pulgar. Desliza el otro para seleccionar o toca una tecla asignada. Los atajos dependen de las teclas accesibles y del editor."
                                    } else {
                                        "Hold the selector with one thumb. Drag with the other to select or tap an assigned key. Shortcuts depend on accessible keys and editor support."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsDialogHeader(
    title: String,
    subtitle: String,
    onClose: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, top = 12.dp, end = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        IconButton(onClick = onClose) {
            Icon(Icons.Outlined.Close, tr("Close"))
        }
    }
}

private sealed interface SelectionToolbarSettingsPage {
    data object Overview : SelectionToolbarSettingsPage
    data object Size : SelectionToolbarSettingsPage
    data object QuickActions : SelectionToolbarSettingsPage
    data class Group(val id: String) : SelectionToolbarSettingsPage
}

@Composable
private fun SelectionToolbarSettingsDialog(
    settings: AppSettings,
    onDismiss: () -> Unit,
    onEnabledChanged: (Boolean) -> Unit,
    onWidthChanged: (Float) -> Unit,
    onHeightChanged: (Int) -> Unit,
    onResetLayout: () -> Unit,
    onQuickActionsChanged: (List<String>) -> Unit,
    onGroupConfigChanged: (String, SelectionActionGroupConfig) -> Unit,
    onResetGroupConfig: (String) -> Unit,
) {
    var page by remember {
        mutableStateOf<SelectionToolbarSettingsPage>(SelectionToolbarSettingsPage.Overview)
    }
    val es = usesSpanish(settings.displayLanguage)

    fun goBack() {
        page = when (page) {
            is SelectionToolbarSettingsPage.Group -> SelectionToolbarSettingsPage.QuickActions
            SelectionToolbarSettingsPage.Overview -> SelectionToolbarSettingsPage.Overview
            else -> SelectionToolbarSettingsPage.Overview
        }
    }

    BackHandler {
        if (page == SelectionToolbarSettingsPage.Overview) {
            onDismiss()
        } else {
            goBack()
        }
    }

    val title = when (val current = page) {
        SelectionToolbarSettingsPage.Overview ->
            if (es) "Barra de edición" else "Editing toolbar"
        SelectionToolbarSettingsPage.Size ->
            if (es) "Tamaño y posición" else "Size and position"
        SelectionToolbarSettingsPage.QuickActions ->
            if (es) "Accesos rápidos" else "Quick actions"
        is SelectionToolbarSettingsPage.Group ->
            selectionActionGroupSettingsTitle(current.id, settings.displayLanguage)
    }
    val subtitle = when (page) {
        SelectionToolbarSettingsPage.Overview ->
            if (es) {
                "Configura únicamente la barra que aparece sobre una selección."
            } else {
                "Configure only the toolbar shown over a text selection."
            }
        SelectionToolbarSettingsPage.Size ->
            if (es) "Ajusta las dimensiones de la barra." else "Adjust the toolbar dimensions."
        SelectionToolbarSettingsPage.QuickActions ->
            if (es) "Elige, ordena y configura las herramientas." else "Choose, reorder and configure tools."
        is SelectionToolbarSettingsPage.Group ->
            if (es) "Personaliza este grupo y sus opciones." else "Customize this group and its options."
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .heightIn(max = 760.dp),
            shape = RoundedCornerShape(24.dp),
            tonalElevation = 6.dp,
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 8.dp, top = 12.dp, end = 8.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (page != SelectionToolbarSettingsPage.Overview) {
                        IconButton(onClick = ::goBack) {
                            Icon(Icons.AutoMirrored.Outlined.ArrowBack, tr("Back"))
                        }
                    } else {
                        Spacer(Modifier.width(12.dp))
                    }
                    Column(Modifier.weight(1f)) {
                        Text(
                            title,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Outlined.Close, tr("Close"))
                    }
                }
                HorizontalDivider()

                when (val current = page) {
                    SelectionToolbarSettingsPage.Overview -> {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 680.dp),
                            contentPadding = PaddingValues(bottom = 12.dp),
                        ) {
                            item {
                                ListItem(
                                    headlineContent = { Text(tr("Editing toolbar", "Barra de edición")) },
                                    supportingContent = {
                                        Text(tr("Show quick text transformations when you select editable text"))
                                    },
                                    leadingContent = { Icon(Icons.Outlined.TextFields, null) },
                                    trailingContent = {
                                        Switch(
                                            checked = settings.selectionToolbarEnabled,
                                            onCheckedChange = onEnabledChanged,
                                        )
                                    },
                                )
                            }
                            if (settings.selectionToolbarEnabled) {
                                item { HorizontalDivider() }
                                item {
                                    ListItem(
                                        headlineContent = {
                                            Text(if (es) "Tamaño y posición" else "Size and position")
                                        },
                                        supportingContent = {
                                            Text(
                                                "${(settings.selectionToolbarWidthFraction * 100).roundToInt()}% · " +
                                                    "${settings.selectionToolbarHeightDp} dp",
                                            )
                                        },
                                        leadingContent = { Icon(Icons.Outlined.Tune, null) },
                                        trailingContent = { SettingsChevron() },
                                        modifier = Modifier.clickable {
                                            page = SelectionToolbarSettingsPage.Size
                                        },
                                    )
                                }
                                item {
                                    val summary = settings.selectionToolbarQuickActionIds
                                        .joinToString(" · ") { id ->
                                            toolbarQuickActionLabel(
                                                id,
                                                settings.displayLanguage,
                                                settings.selectionActionGroupConfigs,
                                            )
                                        }
                                        .ifBlank {
                                            if (es) "Sin accesos rápidos" else "No quick actions"
                                        }
                                    ListItem(
                                        headlineContent = {
                                            Text(if (es) "Accesos rápidos" else "Quick actions")
                                        },
                                        supportingContent = { Text(summary) },
                                        leadingContent = { Icon(Icons.Outlined.Settings, null) },
                                        trailingContent = { SettingsChevron() },
                                        modifier = Modifier.clickable {
                                            page = SelectionToolbarSettingsPage.QuickActions
                                        },
                                    )
                                }
                            }
                        }
                    }

                    SelectionToolbarSettingsPage.Size -> {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 680.dp),
                            contentPadding = PaddingValues(vertical = 12.dp),
                        ) {
                            item {
                                SelectionToolbarSizeSetting(
                                    widthFraction = settings.selectionToolbarWidthFraction,
                                    heightDp = settings.selectionToolbarHeightDp,
                                    onWidthChanged = onWidthChanged,
                                    onHeightChanged = onHeightChanged,
                                    onReset = onResetLayout,
                                )
                            }
                        }
                    }

                    SelectionToolbarSettingsPage.QuickActions -> {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 680.dp),
                            contentPadding = PaddingValues(vertical = 12.dp),
                        ) {
                            item {
                                SelectionToolbarQuickActionsSetting(
                                    actionIds = settings.selectionToolbarQuickActionIds,
                                    groupConfigs = settings.selectionActionGroupConfigs,
                                    language = settings.displayLanguage,
                                    hapticEnabled = settings.hapticFeedback,
                                    onChanged = onQuickActionsChanged,
                                    onOpenGroup = { groupId ->
                                        page = SelectionToolbarSettingsPage.Group(groupId)
                                    },
                                )
                            }
                        }
                    }

                    is SelectionToolbarSettingsPage.Group -> {
                        val groupConfig = settings.selectionActionGroupConfigs[current.id]
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 680.dp),
                            contentPadding = PaddingValues(vertical = 12.dp),
                        ) {
                            if (groupConfig != null) {
                                item {
                                    SelectionActionGroupSetting(
                                        groupId = current.id,
                                        config = groupConfig,
                                        language = settings.displayLanguage,
                                        hapticEnabled = settings.hapticFeedback,
                                        onChanged = { updated ->
                                            onGroupConfigChanged(current.id, updated)
                                        },
                                        onReset = { onResetGroupConfig(current.id) },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SelectionToolbarSizeSetting(
    widthFraction: Float,
    heightDp: Int,
    onWidthChanged: (Float) -> Unit,
    onHeightChanged: (Int) -> Unit,
    onReset: () -> Unit,
) {
    var widthDraft by remember(widthFraction) { mutableFloatStateOf(widthFraction) }
    var heightDraft by remember(heightDp) { mutableFloatStateOf(heightDp.toFloat()) }

    Card(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(tr("Editing toolbar size", "Tamaño de la barra de edición"), style = MaterialTheme.typography.titleSmall)
                    Text(
                        tr(
                            "Drag ⠿ to move. Long-press ⠿ and drag to resize directly.",
                            "Arrastra ⠿ para mover. Mantén pulsado ⠿ y arrastra para redimensionar.",
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                TextButton(
                    onClick = {
                        widthDraft = SettingsRepository.DEFAULT_SELECTION_TOOLBAR_WIDTH
                        heightDraft = SettingsRepository.DEFAULT_SELECTION_TOOLBAR_HEIGHT_DP.toFloat()
                        onReset()
                    },
                ) {
                    Text(tr("Reset layout"))
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(tr("Width"), modifier = Modifier.weight(1f))
                Text("${(widthDraft * 100).roundToInt()}%", color = MaterialTheme.colorScheme.primary)
            }
            Slider(
                value = widthDraft,
                onValueChange = { widthDraft = it },
                onValueChangeFinished = { onWidthChanged(widthDraft) },
                valueRange = SettingsRepository.MIN_SELECTION_TOOLBAR_WIDTH..
                    SettingsRepository.MAX_SELECTION_TOOLBAR_WIDTH,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(tr("Height"), modifier = Modifier.weight(1f))
                Text("${heightDraft.roundToInt()} dp", color = MaterialTheme.colorScheme.primary)
            }
            Slider(
                value = heightDraft,
                onValueChange = { heightDraft = it },
                onValueChangeFinished = { onHeightChanged(heightDraft.roundToInt()) },
                valueRange = SettingsRepository.MIN_SELECTION_TOOLBAR_HEIGHT_DP.toFloat()..
                    SettingsRepository.MAX_SELECTION_TOOLBAR_HEIGHT_DP.toFloat(),
            )
        }
    }
}

@Composable
private fun SelectionToolbarQuickActionsSetting(
    actionIds: List<String>,
    groupConfigs: Map<String, SelectionActionGroupConfig>,
    language: DisplayLanguage,
    hapticEnabled: Boolean,
    onChanged: (List<String>) -> Unit,
    onOpenGroup: (String) -> Unit,
) {
    var workingOrder by remember(actionIds) { mutableStateOf(actionIds) }
    var draggingId by remember { mutableStateOf<String?>(null) }
    val reorderThresholdPx = with(LocalDensity.current) { 32.dp.toPx() }
    val localView = LocalView.current
    val es = usesSpanish(language)

    Card(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)) {
        Column(Modifier.padding(vertical = 8.dp)) {
            Text(
                if (es) "Accesos rápidos" else "Quick actions",
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
            )
            Text(
                if (es)
                    "Elige hasta ${SettingsRepository.MAX_SELECTION_TOOLBAR_QUICK_ACTIONS}. ↶, ↔ y ⋯ permanecen siempre."
                else
                    "Choose up to ${SettingsRepository.MAX_SELECTION_TOOLBAR_QUICK_ACTIONS}. ↶, ↔ and ⋯ always stay visible.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp),
            )

            if (workingOrder.isNotEmpty()) {
                Spacer(Modifier.height(14.dp))
                Text(
                    if (es) "Orden en la barra" else "Toolbar order",
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                )
                Text(
                    if (es) "Mantén pulsado y arrastra para reordenar." else "Long-press and drag to reorder.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp),
                )
                workingOrder.forEach { id ->
                    key(id) {
                        var dragDistance by remember(id) { mutableFloatStateOf(0f) }
                        var dragDirection by remember(id) { mutableStateOf(0) }
                        val isDragging = draggingId == id
                        val actionLabel = toolbarQuickActionLabel(id, language, groupConfigs)
                        val dragHandleModifier = Modifier
                            .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                            .semantics {
                                contentDescription = if (es) {
                                    "Reordenar $actionLabel"
                                } else {
                                    "Reorder $actionLabel"
                                }
                            }
                            .pointerInput(id, workingOrder.size) {
                            detectDragGesturesAfterLongPress(
                                onDragStart = {
                                    dragDistance = 0f
                                    dragDirection = 0
                                    draggingId = id
                                    if (hapticEnabled) {
                                        localView.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                                    }
                                },
                                onDragCancel = {
                                    dragDistance = 0f
                                    dragDirection = 0
                                    onChanged(workingOrder)
                                    draggingId = null
                                },
                                onDragEnd = {
                                    dragDistance = 0f
                                    dragDirection = 0
                                    onChanged(workingOrder)
                                    draggingId = null
                                },
                                onDrag = { _, dragAmount ->
                                    dragDirection = when {
                                        dragAmount.y > 0f -> 1
                                        dragAmount.y < 0f -> -1
                                        else -> dragDirection
                                    }
                                    dragDistance += dragAmount.y
                                    val index = workingOrder.indexOf(id)
                                    when {
                                        dragDistance > reorderThresholdPx &&
                                            index >= 0 &&
                                            index < workingOrder.lastIndex -> {
                                            val reordered = workingOrder.toMutableList()
                                            val next = reordered[index + 1]
                                            reordered[index + 1] = id
                                            reordered[index] = next
                                            workingOrder = reordered
                                            if (hapticEnabled) {
                                                localView.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                            }
                                            dragDistance -= reorderThresholdPx
                                        }

                                        dragDistance < -reorderThresholdPx && index > 0 -> {
                                            val reordered = workingOrder.toMutableList()
                                            val previous = reordered[index - 1]
                                            reordered[index - 1] = id
                                            reordered[index] = previous
                                            workingOrder = reordered
                                            if (hapticEnabled) {
                                                localView.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                            }
                                            dragDistance += reorderThresholdPx
                                        }
                                    }
                                },
                            )
                        }
                        if (isDragging && dragDirection < 0) {
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                thickness = 3.dp,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        ListItem(
                            leadingContent = {
                                Box(
                                    modifier = dragHandleModifier,
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_drag_handle_fine),
                                        contentDescription = null,
                                        tint = if (isDragging) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            },
                            headlineContent = {
                                ToolbarQuickActionSettingsHeadline(id, language, groupConfigs)
                            },
                            supportingContent = {
                                Text(
                                    if (isDragging) {
                                        if (es) "Moviendo… suelta para colocar"
                                        else "Moving… release to place"
                                    } else {
                                        if (es) "Mantén pulsado el control y arrastra"
                                        else "Long-press the handle and drag"
                                    },
                                )
                            },
                            colors = ListItemDefaults.colors(
                                containerColor = if (isDragging) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                } else {
                                    MaterialTheme.colorScheme.surface
                                },
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = if (isDragging) 6.dp else 0.dp)
                                .graphicsLayer {
                                    translationY = if (isDragging) dragDistance else 0f
                                },
                        )
                        if (isDragging && dragDirection > 0) {
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                thickness = 3.dp,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    if (es) "Herramientas disponibles" else "Available tools",
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                )
            }

            SettingsRepository.AVAILABLE_SELECTION_TOOLBAR_QUICK_ACTIONS.forEach { id ->
                val checked = id in workingOrder
                val canEnable = checked ||
                    workingOrder.size < SettingsRepository.MAX_SELECTION_TOOLBAR_QUICK_ACTIONS
                val groupConfig = groupConfigs[id]
                ListItem(
                    headlineContent = {
                        ToolbarQuickActionSettingsHeadline(id, language, groupConfigs)
                    },
                    supportingContent = {
                        val description = toolbarQuickActionDescription(id, language)
                        if (groupConfig == null) {
                            Text(description)
                        } else {
                            val total = groupConfig.actionOrder.size
                            val active = groupConfig.enabledActionIds.size
                            Text(
                                description + " · " + if (es) {
                                    "$active/$total activas"
                                } else {
                                    "$active/$total active"
                                },
                            )
                        }
                    },
                    trailingContent = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            if (groupConfig != null) {
                                IconButton(onClick = { onOpenGroup(id) }) {
                                    Icon(
                                        Icons.Outlined.Settings,
                                        if (es) "Configurar grupo" else "Configure group",
                                    )
                                }
                            }
                            Switch(
                                checked = checked,
                                enabled = canEnable,
                                onCheckedChange = { enabled ->
                                    val updated = if (enabled) {
                                        (workingOrder + id).distinct()
                                            .take(SettingsRepository.MAX_SELECTION_TOOLBAR_QUICK_ACTIONS)
                                    } else {
                                        workingOrder.filterNot { it == id }
                                    }
                                    workingOrder = updated
                                    onChanged(updated)
                                },
                            )
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun SelectionActionGroupSetting(
    groupId: String,
    config: SelectionActionGroupConfig,
    language: DisplayLanguage,
    hapticEnabled: Boolean,
    onChanged: (SelectionActionGroupConfig) -> Unit,
    onReset: () -> Unit,
    nested: Boolean = false,
) {
    val defaults = SettingsRepository.DEFAULT_SELECTION_ACTION_GROUP_CONFIGS[groupId] ?: return
    val available = SettingsRepository.AVAILABLE_SELECTION_ACTION_GROUP_ACTIONS[groupId].orEmpty()
    if (available.isEmpty()) return

    var workingOrder by remember(config.actionOrder) { mutableStateOf(config.actionOrder) }
    var groupLabelDraft by remember(config.label) { mutableStateOf(config.label) }
    var draggingActionId by remember { mutableStateOf<String?>(null) }
    var showAddWrapperDialog by remember { mutableStateOf(false) }
    var newWrapperLabel by remember { mutableStateOf("") }
    var newWrapperPrefix by remember { mutableStateOf("") }
    var newWrapperSuffix by remember { mutableStateOf("") }
    val reorderThresholdPx = with(LocalDensity.current) { 32.dp.toPx() }
    val localView = LocalView.current
    val es = usesSpanish(language)
    val adaptiveButton =
        groupId == SettingsRepository.SELECTION_CASE_GROUP_ID ||
            groupId == SettingsRepository.SELECTION_CLIPBOARD_GROUP_ID

    Card(
        Modifier
            .fillMaxWidth()
            .padding(
                start = if (nested) 28.dp else 16.dp,
                end = if (nested) 12.dp else 16.dp,
                top = 4.dp,
                bottom = 8.dp,
            ),
    ) {
        Column(Modifier.padding(vertical = 10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        selectionActionGroupSettingsTitle(groupId, language),
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Text(
                        when {
                            groupId == SettingsRepository.SELECTION_CLIPBOARD_GROUP_ID && es ->
                                "Personaliza el orden y qué opciones aparecen."
                            groupId == SettingsRepository.SELECTION_CLIPBOARD_GROUP_ID ->
                                "Customize the order and which options appear."
                            es ->
                                "Personaliza el botón, el orden, los nombres y qué opciones aparecen."
                            else ->
                                "Customize the button, order, labels and which options appear."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                TextButton(onClick = onReset) {
                    Text(if (es) "Restablecer" else "Reset")
                }
            }

            if (adaptiveButton) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        Icons.Outlined.TouchApp,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        if (es)
                            "El botón muestra la última opción elegida con pulsación larga. Un toque corto repite esa acción."
                        else
                            "The button shows the last option chosen with a long press. A short tap repeats that action.",
                        modifier = Modifier.padding(start = 12.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                OutlinedTextField(
                    value = groupLabelDraft,
                    onValueChange = { value ->
                        val updated = value.take(SettingsRepository.MAX_SELECTION_GROUP_LABEL_LENGTH)
                        groupLabelDraft = updated
                        if (updated.isNotBlank()) {
                            onChanged(config.copy(label = updated))
                        }
                    },
                    label = { Text(if (es) "Texto del botón principal" else "Main button label") },
                    supportingText = {
                        Text(
                            if (es)
                                "Puede ser texto, un carácter o un símbolo."
                            else
                                "Use text, a character or a symbol.",
                        )
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                )
            }

            Spacer(Modifier.height(14.dp))
            Text(
                if (es) "Elementos del submenú" else "Submenu items",
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            )
            Text(
                when {
                    groupId == SettingsRepository.SELECTION_CLIPBOARD_GROUP_ID && es ->
                        "Mantén pulsado y arrastra para reordenar. Puedes ocultar cada acción."
                    groupId == SettingsRepository.SELECTION_CLIPBOARD_GROUP_ID ->
                        "Long-press and drag to reorder. Each action can be hidden."
                    es ->
                        "Mantén pulsado y arrastra para reordenar. Puedes ocultar o renombrar cada acción."
                    else ->
                        "Long-press and drag to reorder. Each action can be hidden or renamed."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp),
            )
            if (config.enabledActionIds.isEmpty()) {
                Text(
                    if (es)
                        "No hay opciones activas. El botón del grupo aparecerá deshabilitado en la barra."
                    else
                        "No options are active. The group button will appear disabled in the toolbar.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.tertiary,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                )
            }

            workingOrder.forEach { actionId ->
                key(actionId) {
                    var dragDistance by remember(actionId) { mutableFloatStateOf(0f) }
                    var dragDirection by remember(actionId) { mutableStateOf(0) }
                    val enabled = actionId in config.enabledActionIds
                    val displayLabel = config.actionLabels[actionId]
                        ?: defaults.actionLabels[actionId].orEmpty()
                    var labelDraft by remember(actionId, displayLabel) { mutableStateOf(displayLabel) }
                    val isDragging = draggingActionId == actionId
                    val customWrapper = config.customWraps[actionId]
                    val actionTitle = customWrapper?.let {
                        config.actionLabels[actionId]
                            ?.takeIf(String::isNotBlank)
                            ?: if (es) "Envoltorio personalizado" else "Custom wrapper"
                    } ?: toolbarQuickActionLabel(actionId, language)
                    val actionDescription = customWrapper?.let {
                        "${it.prefix}texto${it.suffix}"
                    } ?: toolbarQuickActionDescription(actionId, language)
                    val dragHandleModifier = Modifier
                        .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                        .semantics {
                            contentDescription = if (es) {
                                "Reordenar $actionTitle"
                            } else {
                                "Reorder $actionTitle"
                            }
                        }
                        .pointerInput(
                            actionId,
                            workingOrder.size,
                        ) {
                        detectDragGesturesAfterLongPress(
                            onDragStart = {
                                dragDistance = 0f
                                dragDirection = 0
                                draggingActionId = actionId
                                if (hapticEnabled) {
                                    localView.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                                }
                            },
                            onDragCancel = {
                                dragDistance = 0f
                                dragDirection = 0
                                onChanged(config.copy(actionOrder = workingOrder))
                                draggingActionId = null
                            },
                            onDragEnd = {
                                dragDistance = 0f
                                dragDirection = 0
                                onChanged(config.copy(actionOrder = workingOrder))
                                draggingActionId = null
                            },
                            onDrag = { _, dragAmount ->
                                dragDirection = when {
                                    dragAmount.y > 0f -> 1
                                    dragAmount.y < 0f -> -1
                                    else -> dragDirection
                                }
                                dragDistance += dragAmount.y
                                val index = workingOrder.indexOf(actionId)
                                when {
                                    dragDistance > reorderThresholdPx &&
                                        index >= 0 &&
                                        index < workingOrder.lastIndex -> {
                                        val reordered = workingOrder.toMutableList()
                                        reordered[index] = reordered[index + 1]
                                        reordered[index + 1] = actionId
                                        workingOrder = reordered
                                        if (hapticEnabled) {
                                            localView.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                        }
                                        dragDistance -= reorderThresholdPx
                                    }
                                    dragDistance < -reorderThresholdPx && index > 0 -> {
                                        val reordered = workingOrder.toMutableList()
                                        reordered[index] = reordered[index - 1]
                                        reordered[index - 1] = actionId
                                        workingOrder = reordered
                                        if (hapticEnabled) {
                                            localView.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                        }
                                        dragDistance += reorderThresholdPx
                                    }
                                }
                            },
                        )
                    }
                    if (isDragging && dragDirection < 0) {
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            thickness = 3.dp,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = if (isDragging) 6.dp else 0.dp)
                            .graphicsLayer {
                                translationY = if (isDragging) dragDistance else 0f
                            },
                    ) {
                        ListItem(
                            headlineContent = {
                                Column {
                                    Text(
                                        actionTitle,
                                        style = MaterialTheme.typography.labelLarge,
                                    )
                                    Text(
                                        if (isDragging) {
                                            if (es) "Moviendo… suelta para colocar"
                                            else "Moving… release to place"
                                        } else {
                                            actionDescription
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            },
                            leadingContent = {
                                Box(
                                    modifier = dragHandleModifier,
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_drag_handle_fine),
                                        contentDescription = null,
                                        tint = if (isDragging) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            },
                            trailingContent = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (customWrapper != null) {
                                        IconButton(
                                            onClick = {
                                                val updatedOrder = workingOrder.filterNot { it == actionId }
                                                workingOrder = updatedOrder
                                                onChanged(
                                                    config.copy(
                                                        actionOrder = updatedOrder,
                                                        enabledActionIds = config.enabledActionIds - actionId,
                                                        actionLabels = config.actionLabels - actionId,
                                                        customWraps = config.customWraps - actionId,
                                                    ),
                                                )
                                            },
                                        ) {
                                            Icon(
                                                Icons.Outlined.Delete,
                                                if (es) "Eliminar envoltorio" else "Delete wrapper",
                                            )
                                        }
                                    }
                                    Switch(
                                        checked = enabled,
                                        onCheckedChange = { checked ->
                                            val enabledIds = config.enabledActionIds.toMutableSet()
                                            if (checked) enabledIds += actionId else enabledIds -= actionId
                                            onChanged(config.copy(enabledActionIds = enabledIds))
                                        },
                                    )
                                }
                            },
                            colors = ListItemDefaults.colors(
                                containerColor = if (isDragging) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                } else {
                                    MaterialTheme.colorScheme.surface
                                },
                            ),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        if (groupId != SettingsRepository.SELECTION_CLIPBOARD_GROUP_ID) {
                            OutlinedTextField(
                                value = labelDraft,
                                onValueChange = { value ->
                                    val updated = value.take(SettingsRepository.MAX_SELECTION_GROUP_LABEL_LENGTH)
                                    labelDraft = updated
                                    if (updated.isNotBlank()) {
                                        val labels = config.actionLabels.toMutableMap()
                                        labels[actionId] = updated
                                        onChanged(config.copy(actionLabels = labels))
                                    }
                                },
                                label = { Text(if (es) "Etiqueta visible" else "Visible label") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 52.dp, end = 16.dp, bottom = 8.dp),
                            )
                        }
                    }
                    if (isDragging && dragDirection > 0) {
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            thickness = 3.dp,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }

            if (groupId == SettingsRepository.SELECTION_WRAP_GROUP_ID) {
                OutlinedButton(
                    onClick = {
                        newWrapperLabel = ""
                        newWrapperPrefix = ""
                        newWrapperSuffix = ""
                        showAddWrapperDialog = true
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = null)
                    Text(
                        if (es) "Agregar envoltorio" else "Add wrapper",
                        modifier = Modifier.padding(start = 8.dp),
                    )
                }
            }
        }
    }

    if (showAddWrapperDialog) {
        AlertDialog(
            onDismissRequest = { showAddWrapperDialog = false },
            title = { Text(if (es) "Nuevo envoltorio" else "New wrapper") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        if (es)
                            "Define lo que irá antes y después del texto seleccionado."
                        else
                            "Define what goes before and after the selected text.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    OutlinedTextField(
                        value = newWrapperLabel,
                        onValueChange = {
                            newWrapperLabel = it.take(SettingsRepository.MAX_SELECTION_GROUP_LABEL_LENGTH)
                        },
                        label = { Text(if (es) "Etiqueta visible" else "Visible label") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = newWrapperPrefix,
                            onValueChange = {
                                newWrapperPrefix = it.take(SettingsRepository.MAX_CUSTOM_WRAP_AFFIX_LENGTH)
                            },
                            label = { Text(if (es) "Antes" else "Before") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = newWrapperSuffix,
                            onValueChange = {
                                newWrapperSuffix = it.take(SettingsRepository.MAX_CUSTOM_WRAP_AFFIX_LENGTH)
                            },
                            label = { Text(if (es) "Después" else "After") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    if (newWrapperPrefix.isNotEmpty() || newWrapperSuffix.isNotEmpty()) {
                        Text(
                            "${newWrapperPrefix}texto${newWrapperSuffix}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = newWrapperPrefix.isNotEmpty() || newWrapperSuffix.isNotEmpty(),
                    onClick = {
                        val id = SettingsRepository.CUSTOM_SELECTION_WRAP_PREFIX + UUID.randomUUID()
                        val fallbackLabel = "${newWrapperPrefix} ${newWrapperSuffix}"
                            .trim()
                            .take(SettingsRepository.MAX_SELECTION_GROUP_LABEL_LENGTH)
                            .ifBlank { "• •" }
                        val label = newWrapperLabel.trim().ifBlank { fallbackLabel }
                        val updatedOrder = workingOrder + id
                        workingOrder = updatedOrder
                        onChanged(
                            config.copy(
                                actionOrder = updatedOrder,
                                enabledActionIds = config.enabledActionIds + id,
                                actionLabels = config.actionLabels + (id to label),
                                customWraps = config.customWraps + (
                                    id to SelectionCustomWrapper(
                                        prefix = newWrapperPrefix,
                                        suffix = newWrapperSuffix,
                                    )
                                ),
                            ),
                        )
                        showAddWrapperDialog = false
                    },
                ) {
                    Text(if (es) "Agregar" else "Add")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddWrapperDialog = false }) {
                    Text(if (es) "Cancelar" else "Cancel")
                }
            },
        )
    }
}

private fun selectionActionGroupSettingsTitle(
    groupId: String,
    language: DisplayLanguage,
): String {
    val es = usesSpanish(language)
    return when (groupId) {
        SettingsRepository.SELECTION_CASE_GROUP_ID -> if (es) "Grupo Case" else "Case group"
        SettingsRepository.SELECTION_WRAP_GROUP_ID -> if (es) "Grupo Envolver" else "Wrap group"
        SettingsRepository.SELECTION_CLIPBOARD_GROUP_ID ->
            if (es) "Grupo Portapapeles" else "Clipboard group"
        else -> if (es) "Grupo de acciones" else "Action group"
    }
}

@Composable
private fun ToolbarQuickActionSettingsHeadline(
    id: String,
    language: DisplayLanguage,
    groupConfigs: Map<String, SelectionActionGroupConfig>,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (id == SettingsRepository.SELECTION_CLIPBOARD_GROUP_ID) {
            Icon(
                painter = painterResource(R.drawable.ic_copy_fine),
                contentDescription = null,
                modifier = Modifier.size(19.dp),
                tint = MaterialTheme.colorScheme.onSurface,
            )
        }
        Text(toolbarQuickActionLabel(id, language, groupConfigs))
    }
}

private fun toolbarQuickActionLabel(
    id: String,
    language: DisplayLanguage,
    groupConfigs: Map<String, SelectionActionGroupConfig> = emptyMap(),
): String {
    val es = usesSpanish(language)
    return when (id) {
        SettingsRepository.SELECTION_CASE_GROUP_ID ->
            groupConfigs[id]?.label ?: if (es) "Mayúsculas/minúsculas" else "Letter case"
        SettingsRepository.SELECTION_WRAP_GROUP_ID ->
            groupConfigs[id]?.label ?: if (es) "Envolver" else "Wrap"
        SettingsRepository.SELECTION_CLIPBOARD_GROUP_ID -> {
            val configured = groupConfigs[id]?.label
            if (configured.isNullOrBlank() || configured == "⧉" || configured == "▣") {
                if (es) "Portapapeles" else "Clipboard"
            } else {
                configured
            }
        }
        "wrap_guillemets" -> if (es) "Comillas angulares" else "Guillemets"
        "wrap_parentheses" -> if (es) "Paréntesis" else "Parentheses"
        "wrap_question" -> if (es) "Interrogación" else "Question marks"
        "wrap_exclamation" -> if (es) "Exclamación" else "Exclamation marks"
        "wrap_brackets" -> if (es) "Corchetes" else "Brackets"
        "wrap_double_asterisk" -> if (es) "Doble asterisco" else "Double asterisk"
        "wrap_double_underscore" -> if (es) "Doble guion bajo" else "Double underscore"
        "uppercase" -> if (es) "Mayúsculas" else "Uppercase"
        "lowercase" -> if (es) "Minúsculas" else "Lowercase"
        "sentence_case" -> if (es) "Tipo oración" else "Sentence case"
        "title_case" -> if (es) "Capitalizar palabras" else "Capitalize words"
        "clipboard_cut" -> if (es) "Cortar" else "Cut"
        "clipboard_copy" -> if (es) "Copiar" else "Copy"
        "clipboard_paste" -> if (es) "Pegar" else "Paste"
        "find_replace" -> if (es) "Buscar y reemplazar" else "Find & replace"
        "sort_lines" -> if (es) "Ordenar líneas" else "Sort lines"
        "remove_duplicate_lines" -> if (es) "Eliminar líneas duplicadas" else "Remove duplicate lines"
        "remove_all_spaces" -> if (es) "Eliminar todos los espacios" else "Remove all spaces"
        "reverse_text" -> if (es) "Invertir texto" else "Reverse text"
        "number_lines" -> if (es) "Numerar líneas" else "Number lines"
        "text_counter" -> if (es) "Contador de texto" else "Text counter"
        "repeat_text" -> if (es) "Repetir texto" else "Repeat text"
        "trim_spaces" -> if (es) "Quitar espacios de los extremos" else "Trim spaces"
        "delete_blank_lines" -> if (es) "Eliminar líneas vacías" else "Delete blank lines"
        "remove_duplicate_words" -> if (es) "Eliminar palabras duplicadas" else "Remove duplicate words"
        "remove_line_breaks" -> if (es) "Quitar saltos de línea" else "Remove line breaks"
        "prefix_suffix" -> if (es) "Prefijo / Sufijo" else "Prefix / Suffix"
        "reverse_lines" -> if (es) "Invertir líneas" else "Reverse lines"
        "reverse_words" -> if (es) "Invertir palabras" else "Reverse words"
        "remove_diacritics" -> if (es) "Quitar diacríticos" else "Remove diacritics"
        "space_underscore" -> if (es) "Espacios → _" else "Spaces → _"
        "space_dash" -> if (es) "Espacios → -" else "Spaces → -"
        "underscore_space" -> if (es) "_ → espacios" else "_ → spaces"
        "dash_space" -> if (es) "- → espacios" else "- → spaces"
        "math_replace" -> if (es) "Calcular expresión" else "Calculate expression"
        "math_append" -> if (es) "Calcular y añadir" else "Calculate and append"
        "number_space" -> if (es) "Miles con espacios" else "Space thousands"
        "number_period" -> if (es) "Miles con punto" else "Period thousands"
        "number_comma" -> if (es) "Miles con coma" else "Comma thousands"
        else -> id
    }
}

private fun toolbarQuickActionDescription(id: String, language: DisplayLanguage): String {
    val es = usesSpanish(language)
    return when (id) {
        SettingsRepository.SELECTION_CASE_GROUP_ID -> if (es)
            "Agrupa MAYÚSCULAS, minúsculas, tipo oración y capitalización"
        else
            "Groups uppercase, lowercase, sentence case and capitalization"
        SettingsRepository.SELECTION_WRAP_GROUP_ID -> if (es)
            "Envuelve la selección con signos o marcadores"
        else
            "Wrap the selection with punctuation or markers"
        SettingsRepository.SELECTION_CLIPBOARD_GROUP_ID -> if (es)
            "Agrupa Cortar, Copiar y Pegar en un solo botón"
        else
            "Groups Cut, Copy and Paste in one button"
        "wrap_guillemets" -> "« texto »"
        "wrap_parentheses" -> "(texto)"
        "wrap_question" -> "¿texto?"
        "wrap_exclamation" -> "¡texto!"
        "wrap_brackets" -> "[texto]"
        "wrap_double_asterisk" -> "*texto*"
        "wrap_double_underscore" -> "_texto_"
        "clipboard_cut" -> if (es) "Corta la selección al portapapeles" else "Cut the selection to the clipboard"
        "clipboard_copy" -> if (es) "Copia la selección al portapapeles" else "Copy the selection to the clipboard"
        "clipboard_paste" -> if (es) "Pega sobre la selección" else "Paste over the selection"
        "find_replace" -> if (es) "Abre el panel Buscar/Reemplazar" else "Open the Find/Replace panel"
        "sort_lines" -> if (es) "Ordena alfabéticamente la selección" else "Sort the selection alphabetically"
        "remove_duplicate_lines" -> if (es) "Conserva una sola copia de cada línea" else "Keep one copy of each line"
        "remove_all_spaces" -> if (es) "Elimina todos los espacios y saltos" else "Delete every whitespace character"
        "reverse_text" -> if (es) "Invierte los caracteres seleccionados" else "Reverse selected characters"
        "number_lines" -> if (es) "Agrega 1., 2., 3.…" else "Add 1., 2., 3.…"
        "text_counter" -> if (es) "Cuenta caracteres, palabras y líneas" else "Count characters, words and lines"
        "repeat_text" -> if (es) "Repite la selección varias veces" else "Repeat the selection several times"
        "trim_spaces" -> if (es) "Quita espacios al inicio y al final" else "Remove leading and trailing spaces"
        "delete_blank_lines" -> if (es) "Elimina líneas vacías" else "Remove empty lines"
        "remove_duplicate_words" -> if (es) "Conserva una sola copia de cada palabra" else "Keep one copy of each word"
        "remove_line_breaks" -> if (es) "Une las líneas con espacios" else "Join lines with spaces"
        "prefix_suffix" -> if (es) "Agrega texto antes y después" else "Add text before and after"
        "reverse_lines" -> if (es) "Invierte el orden de las líneas" else "Reverse line order"
        "reverse_words" -> if (es) "Invierte el orden de las palabras" else "Reverse word order"
        "remove_diacritics" -> if (es) "Convierte á, é, ñ, etc. a caracteres simples" else "Convert accented characters"
        else -> if (es) "Acción de texto rápida" else "Quick text action"
    }
}

@Composable
private fun TextScaleSetting(value: Float, onValueChanged: (Float) -> Unit) {
    var draft by remember(value) { mutableFloatStateOf(value) }
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(Icons.Outlined.FormatSize, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(tr("Text size"), style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
            Text("${(draft * 100).roundToInt()}%", color = MaterialTheme.colorScheme.primary)
            TextButton(
                onClick = {
                    draft = SettingsRepository.DEFAULT_TEXT_SCALE
                    onValueChanged(draft)
                },
                enabled = draft != SettingsRepository.DEFAULT_TEXT_SCALE,
            ) { Text(tr("Reset")) }
        }
        Slider(
            value = draft,
            onValueChange = { draft = it },
            onValueChangeFinished = { onValueChanged(draft) },
            valueRange = SettingsRepository.MIN_TEXT_SCALE..SettingsRepository.MAX_TEXT_SCALE,
            steps = 14,
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(tr("Smaller"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(tr("Larger"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

private fun ColorSchemeMode.label(): String = when (this) {
    ColorSchemeMode.WALLPAPER -> uiText("Wallpaper", "Fondo de pantalla")
    ColorSchemeMode.DEFAULT -> uiText("Default", "Predeterminado")
    ColorSchemeMode.CUSTOM -> uiText("Custom", "Personalizado")
}

private fun DisplayLanguage.label(): String = when (this) {
    DisplayLanguage.SYSTEM -> uiText("System", "Sistema")
    DisplayLanguage.ENGLISH -> "English"
    DisplayLanguage.SPANISH -> "Español"
}

private fun ThemeMode.label(): String = when (this) {
    ThemeMode.SYSTEM -> uiText("System", "Sistema")
    ThemeMode.LIGHT -> uiText("Light", "Claro")
    ThemeMode.DARK -> uiText("Dark", "Oscuro")
    ThemeMode.AMOLED -> "AMOLED"
}

@Composable
private fun ColorPickerWheel(selectedColor: Int, onColorSelected: (Int) -> Unit) {
    val hues = listOf(Color.Red, Color.Yellow, Color.Green, Color.Cyan, Color.Blue, Color.Magenta, Color.Red)
    val selected = Color(selectedColor)
    var wheelSize by remember { mutableStateOf(IntSize.Zero) }
    fun selectAt(position: Offset) {
        val center = Offset(wheelSize.width / 2f, wheelSize.height / 2f)
        val angle = ((Math.toDegrees(atan2(position.y - center.y, position.x - center.x).toDouble()) + 360.0) % 360.0).toFloat()
        onColorSelected(Color.hsv(angle, 0.78f, 0.92f).toArgb())
    }
    Canvas(
        Modifier.fillMaxWidth().height(220.dp)
            .onSizeChanged { wheelSize = it }
            .pointerInput(wheelSize) {
                detectTapGestures(onTap = ::selectAt)
            }
            .pointerInput(wheelSize) {
                detectDragGestures(
                    onDragStart = { selectAt(it) },
                    onDrag = { change, _ -> selectAt(change.position) },
                )
            },
    ) {
        val radius = min(size.width, size.height) / 2f - 24.dp.toPx()
        val center = Offset(size.width / 2f, size.height / 2f)
        drawCircle(
            brush = Brush.sweepGradient(hues),
            radius = radius,
            center = center,
            style = Stroke(width = 32.dp.toPx(), cap = StrokeCap.Round),
        )
        drawCircle(color = selected, radius = radius - 30.dp.toPx(), center = center)
        drawCircle(color = Color.White, radius = 13.dp.toPx(), center = center, style = Stroke(width = 3.dp.toPx()))
    }
}

private data class VariableEditTarget(
    val variable: TemplateVariable,
    val global: Boolean,
)

private data class RegexCaptureEditTarget(
    val replacementIndex: Int,
    val span: TemplateTokenSpan,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SnippetEditorScreen(
    initial: TextMatch?,
    availableSnippets: List<TextMatch>,
    globalVariables: List<TemplateVariable>,
    onGlobalVariablesChanged: (List<TemplateVariable>) -> Unit,
    snackbarHostState: SnackbarHostState,
    onDismiss: () -> Unit,
    onSave: (TextMatch) -> Unit,
) {
    var triggerText by remember(initial) { mutableStateOf(initial?.trigger.orEmpty()) }
    var triggerKind by remember(initial) { mutableStateOf(initial?.triggers?.firstOrNull()?.kind ?: TriggerKind.TEXT) }
    var otherTriggers by remember(initial) {
        mutableStateOf(initial?.triggers?.drop(1)?.joinToString("\n") {
            if (it.kind == TriggerKind.REGEX) "regex:${it.pattern}" else it.pattern
        }.orEmpty())
    }
    var imageMode by remember(initial) { mutableStateOf(initial?.imagePngBase64 != null) }
    var imagePayload by remember(initial) { mutableStateOf(initial?.imagePngBase64) }
    var imageLoading by remember(initial) { mutableStateOf(false) }
    val imageContext = LocalContext.current
    val imageScope = rememberCoroutineScope()
    val imageReadError = tr("Could not import the image.", "No se pudo importar la imagen.")
    fun importImage(uri: android.net.Uri?) {
        if (uri == null) return
        imageLoading = true
        imageScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching { SnippetImageFiles.importPng(imageContext, uri) }
            }
            result.onSuccess { imagePayload = it; imageMode = true }
            imageLoading = false
            if (result.isFailure) snackbarHostState.showSnackbar(imageReadError)
        }
    }
    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri -> importImage(uri) }
    var replacementFields by remember(initial) {
        mutableStateOf(
            initial?.replacements.orEmpty().ifEmpty { listOf("") }
                .map(::TextFieldValue),
        )
    }
    var selectionMode by remember(initial) { mutableStateOf(initial?.selectionMode ?: TemplateSelectionMode.FIRST) }
    var label by remember(initial) { mutableStateOf(initial?.label.orEmpty()) }
    var tags by remember(initial) { mutableStateOf(initial?.tags.orEmpty()) }
    var activation by remember(initial) {
        mutableStateOf(initial?.options?.activation ?: TriggerActivation.IMMEDIATE)
    }
    var caseSensitive by remember(initial) { mutableStateOf(initial?.options?.caseSensitive ?: true) }
    var leftWord by remember(initial) { mutableStateOf(initial?.options?.leftWord ?: false) }
    var rightWord by remember(initial) { mutableStateOf(initial?.options?.rightWord ?: false) }
    var propagateCase by remember(initial) { mutableStateOf(initial?.options?.propagateCase ?: false) }
    var uppercaseStyle by remember(initial) {
        mutableStateOf(initial?.options?.uppercaseStyle ?: UppercaseStyle.CAPITALIZE)
    }
    var delimiters by remember(initial) { mutableStateOf(initial?.options?.delimiters ?: " \n\t.,!?;:") }
    var excludedPackages by remember(initial) { mutableStateOf(initial?.excludedPackages.orEmpty()) }
    var showExcludedApps by remember(initial) { mutableStateOf(false) }
    var searchTerms by remember(initial) { mutableStateOf(initial?.searchTerms?.joinToString(", ").orEmpty()) }
    var variables by remember(initial) { mutableStateOf(initial?.vars.orEmpty()) }
    var variableEditTarget by remember(initial) { mutableStateOf<VariableEditTarget?>(null) }
    var captureEditTarget by remember(initial) { mutableStateOf<RegexCaptureEditTarget?>(null) }
    var showAdvanced by remember(initial) { mutableStateOf(false) }
    var activeTemplateIndex by remember(initial) { mutableStateOf<Int?>(null) }
    val compatibilityWarnings = (
        initial?.compatibilityWarnings.orEmpty().filterNot { warning ->
            warning.startsWith("Variable type '") &&
                warning.contains("not executed", ignoreCase = true)
        } + variables.filterNot { it.type.lowercase() in PORTABLE_VARIABLE_TYPES }.map { variable ->
            "Variable type '${variable.type}' is retained but is not executed on Android."
        }
    ).distinct()
    LaunchedEffect(caseSensitive) {
        if (caseSensitive) propagateCase = false
    }
    LaunchedEffect(propagateCase) {
        if (propagateCase) caseSensitive = false
    }
    val focusManager = LocalFocusManager.current
    val captureCatalog = remember(triggerKind, triggerText) {
        if (triggerKind == TriggerKind.REGEX) regexCaptureCatalog(triggerText) else null
    }
    val availableTags = availableSnippets
        .flatMap { it.tags }
        .distinctBy(String::lowercase)
        .sortedWith(String.CASE_INSENSITIVE_ORDER)
    val showReplacementSelection = hasMultipleConfiguredReplacements(
        replacementFields.map(TextFieldValue::text),
    )

    BackHandler(onBack = onDismiss)

    LaunchedEffect(showReplacementSelection) {
        if (!showReplacementSelection) selectionMode = TemplateSelectionMode.FIRST
    }

    fun updateReplacement(index: Int, value: TextFieldValue) {
        replacementFields = replacementFields.toMutableList().also { it[index] = value }
    }

    fun insertIntoActiveReplacement(token: String) {
        val index = activeTemplateIndex ?: 0
        val current = replacementFields.getOrNull(index) ?: return
        val result = TemplateTokenEditor.insert(
            current.text, current.selection.start, current.selection.end, token,
        )
        updateReplacement(index, TextFieldValue(result.text, TextRange(result.cursor)))
    }

    fun rewriteVariableReferences(oldName: String, newName: String?) {
        replacementFields = replacementFields.map { field ->
            val rewritten = TemplateTokenEditor.rewriteVariableReferences(
                text = field.text,
                oldName = oldName,
                newName = newName,
                selectionStart = field.selection.start,
                selectionEnd = field.selection.end,
            )
            TextFieldValue(
                text = rewritten.text,
                selection = TextRange(rewritten.selectionStart, rewritten.selectionEnd),
            )
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            Column(
                Modifier.fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                ) {
                    Row(
                        Modifier.fillMaxWidth().heightIn(min = 64.dp).padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(onClick = onDismiss) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Back") }
                        Text(
                            if (initial == null) "Create snippet" else "Edit snippet",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            Surface(tonalElevation = 3.dp) {
                Column(Modifier.fillMaxWidth().imePadding()) {
                    activeTemplateIndex?.takeUnless { imageMode }?.let { activeIndex ->
                        Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp)) {
                            Text(tr("Insert into replacement"), style = MaterialTheme.typography.labelLarge)
                            TemplateTokenToolbar(
                                modifier = Modifier.fillMaxWidth(),
                                snippets = availableSnippets.filterNot { it.id == initial?.id },
                                variables = variables,
                                globalVariables = globalVariables,
                                onVariablesChanged = { variables = it },
                                onGlobalVariablesChanged = onGlobalVariablesChanged,
                                onVariableReferencesChanged = ::rewriteVariableReferences,
                                regexPattern = triggerText.takeIf { triggerKind == TriggerKind.REGEX },
                                onInsert = ::insertIntoActiveReplacement,
                            )
                        }
                    }
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.End),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TextButton(onClick = onDismiss) { Text(tr("Cancel")) }
                        Button(
                            enabled = !imageLoading && triggerText.isNotBlank() &&
                                (if (imageMode) imagePayload != null else replacementFields.firstOrNull()?.text?.isNotEmpty() == true),
                            onClick = {
                                val replacements = if (imageMode) listOf("") else replacementFields.map { it.text }
                                val caseOptions = MatchOptions(
                                    activation = activation,
                                    delimiters = delimiters,
                                    caseSensitive = caseSensitive,
                                    leftWord = leftWord,
                                    rightWord = rightWord,
                                    propagateCase = propagateCase,
                                    uppercaseStyle = uppercaseStyle,
                                ).normalizedCase()
                                onSave((initial ?: TextMatch(
                                    triggers = listOf(MatchTrigger(triggerText.trim())),
                                    replacements = replacements,
                                )).copy(
                                    triggers = buildList {
                                        add(MatchTrigger(triggerText.trim(), triggerKind))
                                        otherTriggers.lineSequence().map(String::trim).filter(String::isNotBlank)
                                            .forEach { value ->
                                                if (value.startsWith("regex:")) {
                                                    value.removePrefix("regex:").takeIf(String::isNotBlank)
                                                        ?.let { add(MatchTrigger(it, TriggerKind.REGEX)) }
                                                } else {
                                                    add(MatchTrigger(value, TriggerKind.TEXT))
                                                }
                                            }
                                    },
                                    replacements = replacements,
                                    imagePngBase64 = if (imageMode) imagePayload else null,
                                    selectionMode = if (!imageMode && showReplacementSelection) {
                                        selectionMode
                                    } else {
                                        TemplateSelectionMode.FIRST
                                    },
                                    label = label, tags = tags,
                                    searchTerms = searchTerms.split(',').map(String::trim).filter(String::isNotBlank).toSet(),
                                    vars = if (imageMode) emptyList() else variables,
                                    compatibilityWarnings = compatibilityWarnings,
                                    excludedPackages = excludedPackages,
                                    options = caseOptions,
                                ))
                            },
                        ) {
                            Icon(Icons.Outlined.Check, null)
                            Text(tr("Save"))
                        }
                    }
                }
            }
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (compatibilityWarnings.isNotEmpty()) {
                item {
                    Card(Modifier.fillMaxWidth()) {
                        Column(
                            Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                "Espanso compatibility warning",
                                color = MaterialTheme.colorScheme.tertiary,
                                fontWeight = FontWeight.SemiBold,
                            )
                            compatibilityWarnings.forEach { warning ->
                                Text(
                                    "• $warning",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.tertiary,
                                )
                            }
                        }
                    }
                }
            }
            item {
                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    modifier = Modifier.fillMaxWidth().onFocusChanged {
                        if (it.isFocused) activeTemplateIndex = null
                    },
                    label = { Text(tr("Name (optional)")) },
                    singleLine = true,
                )
            }
            item {
                OutlinedTextField(
                    value = triggerText,
                    onValueChange = { triggerText = it },
                    modifier = Modifier.fillMaxWidth().onFocusChanged { if (it.isFocused) activeTemplateIndex = null },
                    label = { Text(if (triggerKind == TriggerKind.REGEX) tr("Regex trigger") else tr("Trigger")) },
                    singleLine = true,
                    trailingIcon = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TooltipBox(
                                positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
                                tooltip = { PlainTooltip { Text(tr("Use regular expression matching")) } },
                                state = rememberTooltipState(),
                            ) {
                                IconButton(
                                    onClick = {
                                        triggerKind = if (triggerKind == TriggerKind.REGEX) TriggerKind.TEXT else TriggerKind.REGEX
                                        if (triggerKind == TriggerKind.REGEX) activation = TriggerActivation.IMMEDIATE
                                    },
                                    modifier = Modifier.semantics {
                                        contentDescription = if (triggerKind == TriggerKind.REGEX) {
                                            "Regular expression trigger enabled"
                                        } else {
                                            "Use a regular expression trigger"
                                        }
                                    },
                                ) {
                                    Text(
                                        ".*",
                                        color = if (triggerKind == TriggerKind.REGEX) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = if (triggerKind == TriggerKind.REGEX) FontWeight.Bold else FontWeight.Normal,
                                    )
                                }
                            }
                            /*
                            TooltipBox(
                                positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
                                tooltip = { PlainTooltip { Text(tr("Match uppercase and lowercase exactly")) } },
                                state = rememberTooltipState(),
                            ) {
                                IconButton(
                                    onClick = { caseSensitive = !caseSensitive },
                                    modifier = Modifier.semantics {
                                        contentDescription = if (caseSensitive) {
                                            "Match case enabled"
                                        } else {
                                            "Enable match case"
                                        }
                                    },
                                ) {
                                    Text(
                                        "Aa",
                                        color = if (caseSensitive) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = if (caseSensitive) FontWeight.Bold else FontWeight.Normal,
                                    )
                                }
                            }
                            */
                            IconButton(onClick = {
                                focusManager.clearFocus()
                                activeTemplateIndex = null
                                showAdvanced = !showAdvanced
                            }) {
                                Icon(
                                    if (showAdvanced) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                                    if (showAdvanced) "Hide matching options" else "Show matching options",
                                )
                            }
                        }
                    },
                )
            }
            if (showAdvanced) {
                item {
                    SnippetMatchingOptionsCard(
                        activation = activation,
                        onActivationChanged = { activation = it },
                        delimiters = delimiters,
                        onDelimitersChanged = { delimiters = it },
                        alternativeTriggers = otherTriggers,
                        onAlternativeTriggersChanged = { otherTriggers = it },
                        caseSensitive = caseSensitive,
                        onCaseSensitiveChanged = { enabled ->
                            caseSensitive = enabled
                            if (!enabled) propagateCase = true
                        },
                        leftWord = leftWord,
                        onLeftWordChanged = { leftWord = it },
                        rightWord = rightWord,
                        onRightWordChanged = { rightWord = it },
                        propagateCase = propagateCase,
                        onPropagateCaseChanged = { enabled ->
                            propagateCase = enabled
                            if (!enabled) caseSensitive = true
                        },
                        uppercaseStyle = uppercaseStyle,
                        onUppercaseStyleChanged = { uppercaseStyle = it },
                        searchTerms = searchTerms,
                        onSearchTermsChanged = { searchTerms = it },
                        excludedAppCount = excludedPackages.size,
                        onOpenExcludedApps = {
                            focusManager.clearFocus()
                            showExcludedApps = true
                        },
                    )
                }
            }

            item {
                TagEditor(
                    resetKey = initial?.id,
                    availableTags = availableTags,
                    selectedTags = tags,
                    onTagsChanged = { tags = it },
                    onFocus = { activeTemplateIndex = null },
                )
            }

            item {
                Text(tr("Content type", "Tipo de contenido"), style = MaterialTheme.typography.titleSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = !imageMode, onClick = { imageMode = false },
                        label = { Text(tr("Text", "Texto")) })
                    FilterChip(selected = imageMode, onClick = {
                        imageMode = true
                        activeTemplateIndex = null
                        focusManager.clearFocus()
                    }, label = { Text(tr("Image", "Imagen")) })
                }
            }
            if (imageMode) {
                item {
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            val preview = remember(imagePayload) {
                                imagePayload?.let { runCatching { SnippetImageFiles.preview(it) }.getOrNull() }
                            }
                            if (preview != null) {
                                Image(
                                    bitmap = preview.asImageBitmap(),
                                    contentDescription = tr("Image preview", "Vista previa de la imagen"),
                                    modifier = Modifier.fillMaxWidth().heightIn(max = 200.dp),
                                )
                            } else {
                                Text(tr("Add an image to this snippet", "Agrega una imagen a este snippet"))
                            }
                            if (imageLoading) CircularProgressIndicator(Modifier.size(24.dp))
                            OutlinedButton(
                                enabled = !imageLoading,
                                onClick = { imagePicker.launch("image/*") },
                                modifier = Modifier.fillMaxWidth(),
                            ) { Text(tr("Choose from gallery", "Elegir de la galería")) }
                            OutlinedButton(
                                enabled = !imageLoading,
                                onClick = {
                                    val clipboard = imageContext.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    val clip = runCatching { clipboard.primaryClip }.getOrNull()
                                    val uri = clip?.let { if (it.itemCount > 0) it.getItemAt(0).uri else null }
                                    if (uri != null) importImage(uri)
                                    else imageScope.launch { snackbarHostState.showSnackbar(imageReadError) }
                                },
                                modifier = Modifier.fillMaxWidth(),
                            ) { Text(tr("Paste image", "Pegar imagen")) }
                            if (imagePayload != null) TextButton(onClick = { imagePayload = null }) {
                                Text(tr("Remove image", "Eliminar imagen"))
                            }
                            Text(
                                tr("Images are saved in the backup. Insertion depends on the receiving app.",
                                    "Las imágenes se guardan en el respaldo. La inserción depende de la aplicación receptora."),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            } else {
            item {
                Text(tr("Replacements"), style = MaterialTheme.typography.titleSmall)
            }
            itemsIndexed(replacementFields, key = { index, _ -> "replacement-$index" }) { index, replacement ->
                OutlinedTextField(
                    value = replacement,
                    onValueChange = { nextValue ->
                        val updated = atomicTemplateValueChange(replacement, nextValue)
                        updateReplacement(index, updated)
                        if (
                            updated.text == replacement.text &&
                            updated.selection.collapsed &&
                            updated.selection != replacement.selection
                        ) {
                            val name = TemplateTokenEditor.variableNameAt(updated.text, updated.selection.end)
                            val localVariable = variables.firstOrNull { it.name == name }
                            val globalVariable = globalVariables.firstOrNull { it.name == name }
                            val capture = if (triggerKind == TriggerKind.REGEX) {
                                TemplateTokenEditor.captureReferenceAt(
                                    updated.text,
                                    updated.selection.end,
                                    captureCatalog?.namedCaptures.orEmpty(),
                                )
                            } else null
                            when {
                                localVariable != null -> variableEditTarget = VariableEditTarget(localVariable, global = false)
                                globalVariable != null -> variableEditTarget = VariableEditTarget(globalVariable, global = true)
                                capture != null -> captureEditTarget = RegexCaptureEditTarget(index, capture)
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                        .onFocusChanged { if (it.isFocused) activeTemplateIndex = index }
                        .onPreviewKeyEvent { event ->
                            if (event.type != KeyEventType.KeyDown || !replacement.selection.collapsed) return@onPreviewKeyEvent false
                            val result = when (event.key) {
                                Key.Backspace -> TemplateTokenEditor.deleteBackward(replacement.text, replacement.selection.end)
                                Key.Delete -> TemplateTokenEditor.deleteForward(replacement.text, replacement.selection.end)
                                else -> return@onPreviewKeyEvent false
                            }
                            if (result.text == replacement.text) false else {
                                updateReplacement(index, TextFieldValue(result.text, TextRange(result.cursor)))
                                true
                            }
                        },
                    label = { Text(tr("Replacement #${index + 1}", "Reemplazo #${index + 1}")) },
                    minLines = 3,
                    visualTransformation = templateTokenVisualTransformation(
                        variables,
                        globalVariables,
                        captureCatalog?.namedCaptures.orEmpty(),
                    ),
                    trailingIcon = if (replacementFields.size > 1) ({
                        IconButton(onClick = {
                            replacementFields = replacementFields.toMutableList().also { it.removeAt(index) }
                            activeTemplateIndex = null
                        }) { Icon(Icons.Outlined.Delete, "Delete replacement") }
                    }) else null,
                )
            }
            item {
                OutlinedButton(onClick = {
                    replacementFields = replacementFields + TextFieldValue("")
                    activeTemplateIndex = null
                }) {
                    Icon(Icons.Outlined.Add, null)
                    Text(tr("Add replacement"))
                }
            }
            if (showReplacementSelection) {
                item {
                    ReplacementSelectionCard(
                        selectionMode = selectionMode,
                        onSelectionModeChanged = { selectionMode = it },
                    )
                }
            }
            }
        }
    }

    variableEditTarget?.let { target ->
        TemplateVariableEditorDialog(
            variable = target.variable,
            initialGlobal = target.global,
            reservedVariables = variables + globalVariables,
            snippets = availableSnippets.filterNot { it.id == initial?.id },
            onDismiss = {
                variableEditTarget = null
            },
            onSave = { original, updated, saveAsGlobal ->
                when {
                    // Was global and stays global
                    target.global && saveAsGlobal -> {
                        onGlobalVariablesChanged(
                            globalVariables.map {
                                if (it.name == original?.name) updated else it
                            },
                        )
                    }

                    // Was local and stays local
                    !target.global && !saveAsGlobal -> {
                        variables = variables.map {
                            if (it.name == original?.name) updated else it
                        }
                    }

                    // Global -> local
                    target.global && !saveAsGlobal -> {
                        onGlobalVariablesChanged(
                            globalVariables.filterNot {
                                it.name == original?.name
                            },
                        )

                        variables = variables + updated
                    }

                    // Local -> global
                    !target.global && saveAsGlobal -> {
                        variables = variables.filterNot {
                            it.name == original?.name
                        }

                        onGlobalVariablesChanged(
                            globalVariables + updated,
                        )
                    }
                }

                if (
                    original != null &&
                    original.name != updated.name
                ) {
                    rewriteVariableReferences(
                        original.name,
                        updated.name,
                    )
                }

                variableEditTarget = null
            },
            onDelete = {
                if (target.global) {
                    onGlobalVariablesChanged(
                        globalVariables.filterNot {
                            it.name == target.variable.name
                        },
                    )
                } else {
                    variables = variables.filterNot {
                        it.name == target.variable.name
                    }
                }

                rewriteVariableReferences(
                    target.variable.name,
                    null,
                )

                variableEditTarget = null
            },
        )
    }

    captureEditTarget?.let { target ->
        val reference = target.span.token.removePrefix("{{").removeSuffix("}}")
        RegexCaptureEditorDialog(
            pattern = triggerText,
            initialReference = reference,
            onDismiss = { captureEditTarget = null },
            onSave = { updatedReference ->
                val field = replacementFields.getOrNull(target.replacementIndex)
                if (field != null && target.span.endExclusive <= field.text.length) {
                    val token = "{{$updatedReference}}"
                    val text = field.text.replaceRange(target.span.start, target.span.endExclusive, token)
                    updateReplacement(
                        target.replacementIndex,
                        TextFieldValue(text, TextRange(target.span.start + token.length)),
                    )
                }
                captureEditTarget = null
            },
            onDelete = {
                val field = replacementFields.getOrNull(target.replacementIndex)
                if (field != null && target.span.endExclusive <= field.text.length) {
                    val text = field.text.removeRange(target.span.start, target.span.endExclusive)
                    updateReplacement(
                        target.replacementIndex,
                        TextFieldValue(text, TextRange(target.span.start)),
                    )
                }
                captureEditTarget = null
            },
        )
    }
    if (showExcludedApps) {
        AppExclusionPicker(
            title = tr("Exclude this snippet from apps", "Excluir este fragmento de aplicaciones"),
            selectedPackages = excludedPackages,
            onDismiss = { showExcludedApps = false },
            onSave = {
                excludedPackages = it
                showExcludedApps = false
            },
        )
    }
}

@Composable
private fun templateTokenVisualTransformation(
    variables: List<TemplateVariable>,
    globalVariables: List<TemplateVariable>,
    namedCaptures: Set<String> = emptySet(),
): VisualTransformation {
    val colors = MaterialTheme.colorScheme
    return VisualTransformation { text ->
        val display = text.text.toCharArray()
        val tokenMatches = Regex("\\$\\|\\$|\\{\\{[^{}]+\\}\\}|\\{[^{}]+\\}").findAll(text.text).toList()
        tokenMatches.forEach { match ->
            if (match.value.startsWith("{{")) {
                val expression = match.value.removePrefix("{{").removeSuffix("}}")
                val name = expression.substringBefore('.')
                val variable = variables.firstOrNull { it.name == name }
                    ?: globalVariables.firstOrNull { it.name == name }
                if (variable != null) {
                    val label = "${variableTypeGlyph(variable.type)} $expression"
                        .padEnd(match.value.length)
                        .take(match.value.length)
                    label.forEachIndexed { index, char -> display[match.range.first + index] = char }
                } else if (expression.toIntOrNull() != null || expression in namedCaptures) {
                    val label = "# $expression".padEnd(match.value.length).take(match.value.length)
                    label.forEachIndexed { index, char -> display[match.range.first + index] = char }
                }
            }
        }
        val highlighted = AnnotatedString.Builder(String(display))
        tokenMatches.forEach { match ->
            if (TemplateTokenEditor.isTemplateToken(match.value)) {
                val expression = match.value.removePrefix("{{").removeSuffix("}}")
                val name = expression.substringBefore('.')
                val global = globalVariables.any { it.name == name } && variables.none { it.name == name }
                highlighted.addStyle(
                    SpanStyle(
                        color = if (global) colors.onTertiaryContainer else colors.onSecondaryContainer,
                        background = if (global) colors.tertiaryContainer else colors.secondaryContainer,
                    ),
                    match.range.first,
                    match.range.last + 1,
                )
            }
        }
        TransformedText(highlighted.toAnnotatedString(), OffsetMapping.Identity)
    }
}

private fun variableTypeGlyph(type: String): String = when (type.lowercase()) {
    "echo" -> "T"
    "date" -> "◷"
    "clipboard" -> "▣"
    "random" -> "⤨"
    "choice" -> "≡"
    "form" -> "□"
    "match" -> "↪"
    else -> "!"
}

@Composable
private fun TagEditor(
    resetKey: Long?,
    availableTags: List<String>,
    selectedTags: Set<String>,
    onTagsChanged: (Set<String>) -> Unit,
    onFocus: () -> Unit,
) {
    var input by remember(resetKey) { mutableStateOf("") }
    var inputVisible by remember(resetKey) { mutableStateOf(false) }
    val focusRequester = remember(resetKey) { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val suggestions = availableTags
        .filterNot { candidate -> selectedTags.any { it.equals(candidate, ignoreCase = true) } }
        .filter { input.isBlank() || it.contains(input.trim(), ignoreCase = true) }
        .take(8)

    fun closeInput() {
        inputVisible = false
        input = ""
        focusManager.clearFocus(force = true)
        keyboardController?.hide()
    }

    fun addTag(raw: String) {
        val normalized = raw.trim().removePrefix("#").trim()
        if (normalized.isBlank()) return
        val canonical = availableTags.firstOrNull { it.equals(normalized, ignoreCase = true) } ?: normalized
        onTagsChanged(selectedTags.filterNot { it.equals(canonical, ignoreCase = true) }.toSet() + canonical)
        closeInput()
    }

    BackHandler(enabled = inputVisible) { closeInput() }
    LaunchedEffect(inputVisible) {
        if (inputVisible) focusRequester.requestFocus()
    }

    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "Tags",
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(end = 8.dp),
            )
            LazyRow(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                contentPadding = PaddingValues(vertical = 2.dp),
            ) {
                items(selectedTags.sortedWith(String.CASE_INSENSITIVE_ORDER)) { tag ->
                    InputChip(
                        selected = true,
                        onClick = { onTagsChanged(selectedTags.filterNot { it.equals(tag, ignoreCase = true) }.toSet()) },
                        modifier = Modifier
                            .heightIn(min = 32.dp)
                            .semantics { contentDescription = uiText("Remove tag $tag", "Quitar etiqueta $tag") },
                        label = { Text(tag, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        trailingIcon = { Icon(Icons.Outlined.Close, null) },
                    )
                }
            }
            if (!inputVisible) {
                IconButton(
                    onClick = { inputVisible = true },
                    modifier = Modifier.semantics { contentDescription = uiText("Add tag", "Agregar etiqueta") },
                ) {
                    Icon(Icons.Outlined.Add, null)
                }
            }
        }
        if (inputVisible) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    modifier = Modifier
                        .weight(1f)
                        .focusRequester(focusRequester)
                        .onFocusChanged { if (it.isFocused) onFocus() },
                    label = { Text(tr("Add tag")) },
                    placeholder = { Text(tr("Existing or new tag")) },
                    leadingIcon = { Text("#") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { addTag(input) }),
                )
                IconButton(
                    onClick = { addTag(input) },
                    enabled = input.trim().removePrefix("#").isNotBlank(),
                    modifier = Modifier.semantics { contentDescription = uiText("Save tag", "Guardar etiqueta") },
                ) {
                    Icon(Icons.Outlined.Check, null)
                }
                IconButton(
                    onClick = ::closeInput,
                    modifier = Modifier.semantics { contentDescription = uiText("Cancel adding tag", "Cancelar agregar etiqueta") },
                ) {
                    Icon(Icons.Outlined.Close, null)
                }
            }
            if (suggestions.isNotEmpty()) {
                LazyRow(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    items(suggestions) { tag ->
                        AssistChip(
                            onClick = { addTag(tag) },
                            label = { Text(tag, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        )
                    }
                }
            }
        }
    }
}

private fun atomicTemplateValueChange(old: TextFieldValue, next: TextFieldValue): TextFieldValue {
    val oldCursor = old.selection.end
    val deletedBackwards = old.selection.collapsed && next.text.length == old.text.length - 1 &&
        next.selection.end == oldCursor - 1
    if (deletedBackwards && TemplateTokenEditor.tokenBefore(old.text, oldCursor) != null) {
        val result = TemplateTokenEditor.deleteBackward(old.text, oldCursor)
        return TextFieldValue(result.text, TextRange(result.cursor))
    }
    return next
}

@Composable
private fun BackgroundSetupDialog(
    backgroundAllowed: Boolean,
    onOpenSettings: () -> Unit,
    onConfigured: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = {},
        title = { Text(tr("Allow Expanda to run in background")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(tr(
                    "Android or the phone's battery saver may stop Expanda after it has been in the background. That can make expansion appear to fail intermittently.",
                    "Android o el ahorro de batería del teléfono pueden detener Expanda tras permanecer en segundo plano. Eso puede hacer que la expansión parezca fallar de forma intermitente.",
                ))
                Text(tr(
                    "Open battery settings and set Expanda to No restrictions (or allow unrestricted background use).",
                    "Abre los ajustes de batería y configura Expanda como Sin restricciones (o permite uso en segundo plano sin restricciones).",
                ))
                Text(
                    if (backgroundAllowed) "Android battery optimization exemption: granted."
                    else "Android battery optimization exemption: not detected yet.",
                    fontWeight = FontWeight.SemiBold,
                )
            }
        },
        confirmButton = {
            Button(onClick = onOpenSettings) { Text(tr("Open battery settings")) }
        },
        dismissButton = {
            TextButton(onClick = onConfigured) { Text(tr("I've configured it")) }
        },
    )
}

@Composable
private fun AccessibilityDisclosure(
    needsRestrictedSettings: Boolean,
    onDismiss: () -> Unit,
    onAccept: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr("How text expansion works")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(tr(
                    "Expanda uses Android's Accessibility service to read changes in editable fields, detect shortcuts, and replace them with your snippets. Text is processed on-device and is never sent anywhere. Password fields are ignored. You can disable the service at any time in Android Settings.",
                    "Expanda usa el servicio de Accesibilidad de Android para leer cambios en campos editables, detectar atajos y reemplazarlos por tus fragmentos. El texto se procesa en el dispositivo y nunca se envía a ningún lugar. Los campos de contraseña se ignoran. Puedes desactivar el servicio en cualquier momento desde los ajustes de Android.",
                ))
                if (needsRestrictedSettings) {
                    Text(
                        "This APK was installed outside Google Play. On some phones the Accessibility toggle stays greyed out until you allow restricted settings in App info (⋮ menu). Many installs work without that step — we'll open Accessibility settings next.",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        },
        confirmButton = { Button(onClick = onAccept) { Text(tr("Continue")) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(tr("Not now")) } },
    )
}

@Composable
fun AccessibilitySetupHelpDialog(
    onOpenAppInfo: () -> Unit,
    onOpenAccessibility: () -> Unit,
    onCantEnable: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr("Couldn't enable Accessibility?")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "If Expanda's toggle is greyed out, open App info, tap the menu (⋮), and look for " +
                            "\"Allow restricted settings\".",
                    )
                    Text(
                        "That option does not appear on every phone, and many sideloaded installs work without it.",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Button(
                        onClick = onOpenAppInfo,
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text(tr("Open App info")) }
                    TextButton(
                        onClick = onOpenAccessibility,
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text(tr("Open Accessibility again")) }
                    TextButton(
                        onClick = onCantEnable,
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text(tr("I don't have that option")) }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(tr("Not now")) }
        },
    )
}
