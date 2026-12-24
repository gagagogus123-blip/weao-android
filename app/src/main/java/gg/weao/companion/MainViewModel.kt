package gg.weao.companion

import androidx.core.content.edit
import android.app.Application
import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import gg.weao.companion.data.AppLanguage
import gg.weao.companion.data.AppTextSize
import gg.weao.companion.data.CacheStore
import gg.weao.companion.data.CatalogFilters
import gg.weao.companion.data.CatalogScript
import gg.weao.companion.data.ChangelogEntry
import gg.weao.companion.data.Exploit
import gg.weao.companion.data.ExploitFilters
import gg.weao.companion.data.ExploitNotesStore
import gg.weao.companion.data.FunPayLot
import gg.weao.companion.data.FunPaySeller
import gg.weao.companion.data.RobloxVersions
import gg.weao.companion.data.SavedScript
import gg.weao.companion.data.SavedScriptsStore
import gg.weao.companion.data.ScriptCatalogApi
import gg.weao.companion.data.ScriptCatalogHttpException
import gg.weao.companion.data.ScriptCategory
import gg.weao.companion.data.ScriptTemplate
import gg.weao.companion.data.UpdateChecker
import gg.weao.companion.data.UiMode
import gg.weao.companion.data.UpdateInfo
import gg.weao.companion.data.VersionKind
import gg.weao.companion.data.WeaoApi
import gg.weao.companion.data.WeaoHttpException
import gg.weao.companion.ui.theme.AppTheme
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.util.UUID
import java.util.concurrent.atomic.AtomicBoolean

private const val UPDATE_CHECK_INTERVAL_MS = 6 * 60 * 60_000L

internal fun shouldCheckForUpdates(now: Long, lastCheck: Long, force: Boolean): Boolean =
    force || lastCheck <= 0L || now < lastCheck || now - lastCheck >= UPDATE_CHECK_INTERVAL_MS

data class ExploitsUiState(
    val exploits: List<Exploit> = emptyList(),
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val error: String? = null,
    val lastSync: Long? = null,
    val fromCache: Boolean = false
)

data class VersionsUiState(
    val current: RobloxVersions? = null,
    val future: RobloxVersions? = null,
    val past: RobloxVersions? = null,
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val error: String? = null,
    val lastSync: Long? = null,
    val fromCache: Boolean = false
)

data class FunPaySellerState(
    val isLoading: Boolean = false,
    val lots: List<FunPayLot> = FunPaySeller.lots,
    val stock: Map<String, Int> = emptyMap(),
    val parsedLots: Int = 0,
    val checkedAt: Long? = null,
    val error: Boolean = false
)

data class UpdateUiState(
    val isChecking: Boolean = false,
    val available: Boolean = false,
    val info: UpdateInfo? = null,
    val isDownloading: Boolean = false,
    val progress: Float = 0f,
    val downloadedPath: String? = null,
    val error: Boolean = false,
    val checkCompleted: Boolean = false,
    val lastChecked: Long? = null
)

data class ScriptCatalogUiState(
    val items: List<CatalogScript> = emptyList(),
    val query: String = "",
    val filters: CatalogFilters = CatalogFilters(),
    val page: Int = 1,
    val totalPages: Int = 1,
    val hasMore: Boolean = false,
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val isLoadingMore: Boolean = false,
    val error: String? = null
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val api = WeaoApi(application)
    private val catalogApi = ScriptCatalogApi()
    private var catalogJob: Job? = null
    private val prefs = application.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private val _theme = MutableStateFlow(AppTheme.fromKey(prefs.getString(KEY_THEME, null)))
    val theme: StateFlow<AppTheme> = _theme.asStateFlow()

    private val _appLanguage = MutableStateFlow(
        AppLanguage.fromTag(prefs.getString(KEY_APP_LANGUAGE, ""))
    )
    val appLanguage: StateFlow<AppLanguage> = _appLanguage.asStateFlow()

    private val _textSize = MutableStateFlow(
        AppTextSize.fromKey(prefs.getString(KEY_TEXT_SIZE, null))
    )
    val textSize: StateFlow<AppTextSize> = _textSize.asStateFlow()

    private val _reduceMotion = MutableStateFlow(prefs.getBoolean(KEY_REDUCE_MOTION, false))
    val reduceMotion: StateFlow<Boolean> = _reduceMotion.asStateFlow()

    private val _uiMode = MutableStateFlow(
        UiMode.fromKey(prefs.getString(KEY_UI_MODE, null))
    )
    val uiMode: StateFlow<UiMode> = _uiMode.asStateFlow()

    private val _exploits = MutableStateFlow(ExploitsUiState(isLoading = true))
    val exploits: StateFlow<ExploitsUiState> = _exploits.asStateFlow()

    private val _versions = MutableStateFlow(VersionsUiState(isLoading = true))
    val versions: StateFlow<VersionsUiState> = _versions.asStateFlow()

    private val _filters = MutableStateFlow(ExploitFilters())
    val filters: StateFlow<ExploitFilters> = _filters.asStateFlow()

    private val _favorites = MutableStateFlow(loadFavorites())
    val favorites: StateFlow<Set<String>> = _favorites.asStateFlow()

    private val _recentSearches = MutableStateFlow(loadRecentSearches())
    val recentSearches: StateFlow<List<String>> = _recentSearches.asStateFlow()

    private val _recentlyViewed = MutableStateFlow(loadRecentlyViewed())
    val recentlyViewed: StateFlow<List<String>> = _recentlyViewed.asStateFlow()

    private val _funPaySeller = MutableStateFlow(FunPaySellerState())
    val funPaySeller: StateFlow<FunPaySellerState> = _funPaySeller.asStateFlow()
    private var sellerRefreshInFlight = false

    private val _savedScripts = MutableStateFlow(SavedScriptsStore.load(prefs))
    val savedScripts: StateFlow<List<SavedScript>> = _savedScripts.asStateFlow()

    private val _scriptCatalog = MutableStateFlow(ScriptCatalogUiState())
    val scriptCatalog: StateFlow<ScriptCatalogUiState> = _scriptCatalog.asStateFlow()

    private val _exploitNotes = MutableStateFlow(ExploitNotesStore.load(prefs))
    val exploitNotes: StateFlow<Map<String, String>> = _exploitNotes.asStateFlow()

    private var lastUpdateCheck = prefs.getLong(KEY_LAST_UPDATE_CHECK, 0L)
    private val _updateState = MutableStateFlow(restoreUpdateState())

    private fun restoreUpdateState(): UpdateUiState {
        if (shouldCheckForUpdates(System.currentTimeMillis(), lastUpdateCheck, false)) {
            return UpdateUiState()
        }
        val pending = prefs.getString(KEY_PENDING_UPDATE, null)?.let { raw ->
            runCatching { UpdateChecker.parseManifest(raw) }.getOrNull()
                ?.takeIf { it.versionCode > BuildConfig.VERSION_CODE }
        }
        return UpdateUiState(
            available = pending != null,
            info = pending,
            checkCompleted = true,
            lastChecked = lastUpdateCheck
        )
    }

    val updateState: StateFlow<UpdateUiState> = _updateState.asStateFlow()

    private val _showUpdateSheet = MutableStateFlow(false)
    val showUpdateSheet: StateFlow<Boolean> = _showUpdateSheet.asStateFlow()

    private val _autoUpdate = MutableStateFlow(prefs.getBoolean(KEY_AUTO_UPDATE, true))
    val autoUpdate: StateFlow<Boolean> = _autoUpdate.asStateFlow()
    private var updateCheckInFlight = false

    private val _showWhatsNew = MutableStateFlow(
        prefs.getInt(KEY_LAST_SEEN_VERSION, 0) < BuildConfig.VERSION_CODE
    )
    val showWhatsNew: StateFlow<Boolean> = _showWhatsNew.asStateFlow()

    private val exploitsMutex = Mutex()
    private val versionsMutex = Mutex()
    private val appActive = AtomicBoolean(true)

    init {
        viewModelScope.launch {
            loadExploitsCache()
            refreshExploitsNow()
        }
        viewModelScope.launch {
            loadVersionsCache()
            refreshVersionsNow()
        }
        viewModelScope.launch {
            delay(1600)
            if (_autoUpdate.value) {
                checkForUpdates(force = false, showSheet = false)
            }
        }
        viewModelScope.launch {
            while (true) {
                delay(AUTO_REFRESH_MS)
                if (appActive.get()) {
                    refreshIfStale()
                }
            }
        }
    }

    private suspend fun loadExploitsCache() {
        val cached = api.cachedExploits() ?: return
        _exploits.update { current ->
            if (current.exploits.isNotEmpty() || current.lastSync != null) {
                current
            } else {
                current.copy(
                    exploits = cached.value,
                    isLoading = false,
                    lastSync = cached.savedAt,
                    fromCache = true
                )
            }
        }
    }

    private suspend fun refreshExploitsNow() {
        if (!exploitsMutex.tryLock()) return
        try {
            _exploits.update {
                it.copy(
                    isLoading = it.exploits.isEmpty(),
                    isRefreshing = it.exploits.isNotEmpty(),
                    error = null
                )
            }
            try {
                val list = api.fetchExploits()
                _exploits.value = ExploitsUiState(
                    exploits = list,
                    isLoading = false,
                    isRefreshing = false,
                    lastSync = System.currentTimeMillis(),
                    fromCache = false
                )
            } catch (t: Throwable) {
                if (t is CancellationException) throw t
                val retry = try {
                    delay(2500)
                    api.fetchExploits()
                } catch (retryError: Throwable) {
                    if (retryError is CancellationException) throw retryError
                    null
                }
                if (retry != null) {
                    _exploits.value = ExploitsUiState(
                        exploits = retry,
                        isLoading = false,
                        isRefreshing = false,
                        lastSync = System.currentTimeMillis(),
                        fromCache = false
                    )
                } else {
                    _exploits.update { current ->
                        if (current.exploits.isNotEmpty()) {
                            current.copy(
                                isLoading = false,
                                isRefreshing = false,
                                error = null,
                                fromCache = true
                            )
                        } else {
                            current.copy(
                                isLoading = false,
                                isRefreshing = false,
                                error = errorMessage(t),
                                fromCache = false
                            )
                        }
                    }
                }
            }
        } finally {
            exploitsMutex.unlock()
        }
    }

    private suspend fun loadVersionsCache() {
        val current = api.cachedVersions(VersionKind.CURRENT)
        val future = api.cachedVersions(VersionKind.FUTURE)
        val past = api.cachedVersions(VersionKind.PAST)
        if (current == null && future == null && past == null) return
        _versions.update { state ->
            if (state.current != null || state.future != null || state.past != null) {
                state
            } else {
                state.copy(
                    current = current?.value,
                    future = future?.value,
                    past = past?.value,
                    isLoading = false,
                    lastSync = listOfNotNull(current, future, past).maxOfOrNull { it.savedAt },
                    fromCache = true
                )
            }
        }
    }

    private suspend fun refreshVersionsNow() {
        if (!versionsMutex.tryLock()) return
        try {
            _versions.update {
                it.copy(
                    isLoading = it.current == null,
                    isRefreshing = it.current != null,
                    error = null
                )
            }
            val results = withContext(Dispatchers.IO) {
                VersionKind.entries.map { kind ->
                    val result = try {
                        api.fetchVersions(kind)
                    } catch (t: Throwable) {
                        if (t is CancellationException) throw t
                        null
                    }
                    kind to result
                }
            }
            var successful = results.mapNotNull { (kind, value) -> value?.let { kind to it } }.toMap()
            if (successful.isEmpty()) {
                delay(2500)
                val retryResults = withContext(Dispatchers.IO) {
                    VersionKind.entries.map { kind ->
                        val result = try {
                            api.fetchVersions(kind)
                        } catch (t: Throwable) {
                            if (t is CancellationException) throw t
                            null
                        }
                        kind to result
                    }
                }
                successful = retryResults.mapNotNull { (kind, value) -> value?.let { kind to it } }.toMap()
            }
            if (successful.isEmpty()) {
                _versions.update { current ->
                    val hasData = current.current != null || current.future != null || current.past != null
                    if (hasData) {
                        current.copy(
                            isLoading = false,
                            isRefreshing = false,
                            error = null,
                            fromCache = true
                        )
                    } else {
                        current.copy(
                            isLoading = false,
                            isRefreshing = false,
                            error = errorMessage(IOException()),
                            fromCache = false
                        )
                    }
                }
                return
            }
            _versions.update { state ->
                state.copy(
                    current = successful[VersionKind.CURRENT] ?: state.current,
                    future = successful[VersionKind.FUTURE] ?: state.future,
                    past = successful[VersionKind.PAST] ?: state.past,
                    isLoading = false,
                    isRefreshing = false,
                    error = null,
                    lastSync = System.currentTimeMillis(),
                    fromCache = false
                )
            }
        } finally {
            versionsMutex.unlock()
        }
    }

    fun refreshExploits() {
        viewModelScope.launch { refreshExploitsNow() }
    }

    fun refreshVersions() {
        viewModelScope.launch { refreshVersionsNow() }
    }

    fun setAppActive(active: Boolean) {
        appActive.set(active)
    }

    fun refreshIfStale() {
        val now = System.currentTimeMillis()
        if (now - (_exploits.value.lastSync ?: 0L) > EXPLOITS_STALE_AFTER_MS) refreshExploits()
        if (now - (_versions.value.lastSync ?: 0L) > VERSIONS_STALE_AFTER_MS) refreshVersions()
    }

    fun refreshFunPaySeller(force: Boolean = false) {
        val current = _funPaySeller.value
        val now = System.currentTimeMillis()
        if (!force &&
            !current.error &&
            current.checkedAt != null &&
            now - current.checkedAt < SELLER_STALE_AFTER_MS
        ) {
            return
        }
        if (sellerRefreshInFlight || current.isLoading) return
        sellerRefreshInFlight = true
        _funPaySeller.update { it.copy(isLoading = true, error = false) }
        viewModelScope.launch {
            try {
                val knownTitles = (
                    _exploits.value.exploits.map { it.title } +
                        FunPaySeller.lots.mapNotNull { it.exploitTitle }
                    ).distinctBy { it.lowercase() }
                val availability = FunPaySeller.fetchAvailability(knownTitles)
                _funPaySeller.value = FunPaySellerState(
                    isLoading = false,
                    lots = availability.lots,
                    stock = availability.stock,
                    parsedLots = availability.parsedLots,
                    checkedAt = System.currentTimeMillis(),
                    error = false
                )
            } catch (t: Throwable) {
                if (t is CancellationException) throw t
                _funPaySeller.update { it.copy(isLoading = false, error = true) }
            } finally {
                sellerRefreshInFlight = false
            }
        }
    }

    fun setFilters(filters: ExploitFilters) {
        _filters.value = filters
    }

    fun resetFilters() {
        _filters.value = ExploitFilters()
    }

    fun toggleFavorite(id: String) {
        if (id.isBlank()) return
        val updated = _favorites.value.toMutableSet()
        if (!updated.add(id)) updated.remove(id)
        _favorites.value = updated
        prefs.edit { putStringSet(KEY_FAVORITES, updated) }
    }

    fun setExploitNote(id: String, rawNote: String) {
        if (id.isBlank()) return
        val note = rawNote.trim()
        val updated = _exploitNotes.value.toMutableMap()
        if (note.isEmpty()) updated.remove(id) else updated[id] = note
        _exploitNotes.value = updated
        ExploitNotesStore.save(prefs, updated)
    }

    fun setAutoUpdate(enabled: Boolean) {
        _autoUpdate.value = enabled
        prefs.edit { putBoolean(KEY_AUTO_UPDATE, enabled) }
        if (enabled) {
            checkForUpdates(force = false, showSheet = false)
        }
    }

    fun checkForUpdates(force: Boolean = false, showSheet: Boolean = true) {
        val now = System.currentTimeMillis()
        if (!shouldCheckForUpdates(now, lastUpdateCheck, force)) {
            if (_updateState.value.available && showSheet) {
                _showUpdateSheet.value = true
            }
            return
        }
        if (updateCheckInFlight) {
            if (showSheet) _showUpdateSheet.value = true
            return
        }
        updateCheckInFlight = true
        if (showSheet) _showUpdateSheet.value = true
        _updateState.update {
            it.copy(
                isChecking = true,
                error = false,
                checkCompleted = false
            )
        }
        viewModelScope.launch {
            try {
                val info = UpdateChecker.fetchUpdateInfo()
                val available = info.versionCode > BuildConfig.VERSION_CODE
                lastUpdateCheck = System.currentTimeMillis()
                prefs.edit {
                    putLong(KEY_LAST_UPDATE_CHECK, lastUpdateCheck)
                    putString(KEY_PENDING_UPDATE, if (available) info.toJson() else null)
                }
                if (available) {
                    _updateState.value = UpdateUiState(
                        isChecking = false,
                        available = true,
                        info = info,
                        checkCompleted = true,
                        lastChecked = lastUpdateCheck
                    )
                    _showUpdateSheet.value = true
                    if (_autoUpdate.value) downloadUpdate()
                } else {
                    _updateState.value = UpdateUiState(
                        isChecking = false,
                        available = false,
                        checkCompleted = true,
                        lastChecked = lastUpdateCheck
                    )
                    if (showSheet) _showUpdateSheet.value = true
                }
            } catch (t: Throwable) {
                if (t is CancellationException) throw t
                _updateState.update {
                    it.copy(
                        isChecking = false,
                        error = true,
                        checkCompleted = true
                    )
                }
                if (showSheet) _showUpdateSheet.value = true
            } finally {
                updateCheckInFlight = false
            }
        }
    }

    fun downloadUpdate() {
        val info = _updateState.value.info ?: return
        if (_updateState.value.isDownloading) return
        val destination = UpdateChecker.updateFile(getApplication(), info.versionCode)
        _updateState.update {
            it.copy(
                isDownloading = true,
                progress = 0f,
                error = false,
                downloadedPath = null
            )
        }
        _showUpdateSheet.value = true
        viewModelScope.launch {
            try {
                val expected = info.sha256
                if (destination.exists() &&
                    !expected.isNullOrBlank() &&
                    UpdateChecker.sha256(destination).equals(expected, ignoreCase = true)
                ) {
                    _updateState.update {
                        it.copy(
                            isDownloading = false,
                            progress = 1f,
                            downloadedPath = destination.absolutePath
                        )
                    }
                    return@launch
                }
                destination.delete()
                val file = UpdateChecker.downloadUpdate(info, destination) { progress ->
                    _updateState.update { it.copy(progress = progress) }
                }
                _updateState.update {
                    it.copy(
                        isDownloading = false,
                        progress = 1f,
                        downloadedPath = file.absolutePath
                    )
                }
            } catch (t: Throwable) {
                if (t is CancellationException) throw t
                destination.delete()
                _updateState.update {
                    it.copy(
                        isDownloading = false,
                        progress = 0f,
                        error = true
                    )
                }
            }
        }
    }

    fun dismissUpdateSheet() {
        _showUpdateSheet.value = false
    }

    fun saveScript(
        id: String?,
        title: String,
        code: String,
        note: String?,
        category: ScriptCategory = ScriptCategory.GENERAL,
        tags: List<String> = emptyList(),
        pinned: Boolean = false,
        gameName: String? = null
    ) {
        val cleanTitle = title.trim()
        val cleanCode = code.trim()
        if (cleanTitle.isBlank() || cleanCode.isBlank()) return
        val now = System.currentTimeMillis()
        val existing = id?.let { scriptId -> _savedScripts.value.firstOrNull { it.id == scriptId } }
        val cleanNote = note?.trim()?.takeIf { it.isNotBlank() }
        val cleanGame = gameName?.trim()?.takeIf { it.isNotBlank() }
        val cleanTags = tags.map { it.trim().lowercase() }.filter { it.isNotBlank() }.distinct().take(8)
        val script = if (existing != null) {
            existing.copy(
                title = cleanTitle,
                code = cleanCode,
                note = cleanNote,
                category = category,
                tags = cleanTags,
                pinned = pinned,
                gameName = cleanGame,
                updatedAt = now
            )
        } else {
            SavedScript(
                id = UUID.randomUUID().toString(),
                title = cleanTitle,
                code = cleanCode,
                note = cleanNote,
                createdAt = now,
                updatedAt = now,
                category = category,
                tags = cleanTags,
                pinned = pinned,
                copyCount = 0,
                gameName = cleanGame
            )
        }
        persistScripts(listOf(script) + _savedScripts.value.filterNot { it.id == script.id })
    }

    fun togglePinScript(id: String) {
        val updated = _savedScripts.value.map {
            if (it.id == id) it.copy(pinned = !it.pinned) else it
        }
        persistScripts(updated)
    }

    fun duplicateScript(id: String) {
        val source = _savedScripts.value.firstOrNull { it.id == id } ?: return
        val now = System.currentTimeMillis()
        val copy = source.copy(
            id = UUID.randomUUID().toString(),
            title = "${source.title} (Copy)",
            pinned = false,
            copyCount = 0,
            createdAt = now,
            updatedAt = now
        )
        persistScripts(listOf(copy) + _savedScripts.value)
    }

    fun incrementScriptCopy(id: String) {
        val updated = _savedScripts.value.map {
            if (it.id == id) it.copy(copyCount = it.copyCount + 1) else it
        }
        persistScripts(updated)
    }

    fun addScriptFromTemplate(template: ScriptTemplate) {
        val now = System.currentTimeMillis()
        val script = SavedScript(
            id = UUID.randomUUID().toString(),
            title = template.title,
            code = template.code,
            note = template.description,
            createdAt = now,
            updatedAt = now,
            category = template.category,
            tags = template.tags,
            pinned = false,
            copyCount = 0,
            gameName = template.gameName
        )
        persistScripts(listOf(script) + _savedScripts.value)
    }

    fun importScriptsBackup(rawJson: String): Int {
        val imported = SavedScriptsStore.parseList(rawJson)
        if (imported.isEmpty()) return 0
        val existingIds = _savedScripts.value.map { it.id }.toSet()
        val now = System.currentTimeMillis()
        val merged = imported.mapIndexed { idx, s ->
            if (s.id in existingIds) s.copy(id = UUID.randomUUID().toString(), updatedAt = now - idx)
            else s
        }
        persistScripts(merged + _savedScripts.value)
        return merged.size
    }

    fun deleteScript(id: String) {
        persistScripts(_savedScripts.value.filterNot { it.id == id })
    }

    fun searchScriptCatalog(query: String) {
        val clean = query.trim()
        val current = _scriptCatalog.value
        val nextFilters = if (clean.isNotBlank() && current.filters.trendingOnly) {
            current.filters.copy(trendingOnly = false)
        } else {
            current.filters
        }
        _scriptCatalog.update { it.copy(query = clean, filters = nextFilters) }
        loadScriptCatalogPage(page = 1, refresh = false)
    }

    fun setCatalogFilters(filters: CatalogFilters) {
        _scriptCatalog.update { it.copy(filters = filters) }
        loadScriptCatalogPage(page = 1, refresh = false)
    }

    fun resetCatalogFilters() {
        _scriptCatalog.update { it.copy(query = "", filters = CatalogFilters()) }
        loadScriptCatalogPage(page = 1, refresh = false)
    }

    fun refreshScriptCatalog() {
        loadScriptCatalogPage(page = 1, refresh = _scriptCatalog.value.items.isNotEmpty())
    }

    fun loadMoreCatalogScripts() {
        val state = _scriptCatalog.value
        if (state.isLoading || state.isLoadingMore || !state.hasMore) return
        loadScriptCatalogPage(page = state.page + 1, refresh = false)
    }

    private fun loadScriptCatalogPage(page: Int, refresh: Boolean) {
        catalogJob?.cancel()
        val snapshot = _scriptCatalog.value
        val isFirstPage = page <= 1
        _scriptCatalog.update {
            if (isFirstPage) {
                it.copy(
                    isLoading = !refresh && it.items.isEmpty(),
                    isRefreshing = refresh || it.items.isNotEmpty(),
                    isLoadingMore = false,
                    error = null
                )
            } else {
                it.copy(isLoadingMore = true, error = null)
            }
        }
        catalogJob = viewModelScope.launch {
            try {
                val result = catalogApi.fetchPage(
                    query = snapshot.query,
                    filters = snapshot.filters,
                    page = page
                )
                _scriptCatalog.update { state ->
                    val merged = if (isFirstPage) {
                        result.scripts
                    } else {
                        val seen = state.items.mapTo(HashSet()) { it.id }
                        state.items + result.scripts.filter { it.id !in seen }
                    }
                    state.copy(
                        items = merged,
                        page = result.page,
                        totalPages = result.totalPages,
                        hasMore = result.hasMore,
                        isLoading = false,
                        isRefreshing = false,
                        isLoadingMore = false,
                        error = null
                    )
                }
            } catch (t: Throwable) {
                if (t is CancellationException) throw t
                val context = getApplication<Application>()
                val msg = when {
                    t is ScriptCatalogHttpException && t.code == 429 ->
                        context.getString(R.string.error_rate_limited)
                    t is IOException -> context.getString(R.string.error_network)
                    else -> context.getString(R.string.error_generic)
                }
                _scriptCatalog.update {
                    it.copy(
                        isLoading = false,
                        isRefreshing = false,
                        isLoadingMore = false,
                        error = msg
                    )
                }
            }
        }
    }

    suspend fun fetchCatalogScriptCode(slug: String): String? = try {
        catalogApi.fetchScriptCode(slug)
    } catch (t: Throwable) {
        if (t is CancellationException) throw t
        null
    }

    fun saveCatalogScript(script: CatalogScript): Boolean {
        val candidateId = "sb_${script.id}"
        if (_savedScripts.value.any { it.id == candidateId }) return false
        persistScripts(listOf(script.toSavedScript()) + _savedScripts.value)
        return true
    }

    private fun persistScripts(items: List<SavedScript>) {
        val sorted = items.sortedWith(
            compareByDescending<SavedScript> { it.pinned }.thenByDescending { it.updatedAt }
        )
        _savedScripts.value = sorted
        SavedScriptsStore.save(prefs, sorted)
    }

    fun rememberSearch(raw: String) {
        val query = raw.trim()
        if (query.length < 2) return
        val updated = (listOf(query) + _recentSearches.value.filterNot {
            it.equals(query, ignoreCase = true)
        }).take(MAX_RECENT_SEARCHES)
        _recentSearches.value = updated
        prefs.edit { putString(KEY_RECENT_SEARCHES, updated.joinToString(SEARCH_SEPARATOR)) }
    }

    fun clearRecentSearches() {
        _recentSearches.value = emptyList()
        prefs.edit { remove(KEY_RECENT_SEARCHES) }
    }

    fun markViewed(id: String) {
        if (id.isBlank()) return
        val updated = (listOf(id) + _recentlyViewed.value.filterNot { it == id })
            .take(MAX_RECENTLY_VIEWED)
        _recentlyViewed.value = updated
        prefs.edit {
            putString(KEY_RECENTLY_VIEWED, updated.joinToString(SEARCH_SEPARATOR))
        }
    }

    fun clearRecentlyViewed() {
        _recentlyViewed.value = emptyList()
        prefs.edit { remove(KEY_RECENTLY_VIEWED) }
    }

    fun dismissWhatsNew() {
        prefs.edit { putInt(KEY_LAST_SEEN_VERSION, BuildConfig.VERSION_CODE) }
        _showWhatsNew.value = false
    }

    private fun loadFavorites(): Set<String> =
        prefs.getStringSet(KEY_FAVORITES, emptySet()).orEmpty().toSet()

    private fun loadRecentSearches(): List<String> =
        prefs.getString(KEY_RECENT_SEARCHES, "")
            .orEmpty()
            .split(SEARCH_SEPARATOR)
            .filter { it.isNotBlank() }

    private fun loadRecentlyViewed(): List<String> =
        prefs.getString(KEY_RECENTLY_VIEWED, "")
            .orEmpty()
            .split(SEARCH_SEPARATOR)
            .filter { it.isNotBlank() }

    fun setTheme(theme: AppTheme) {
        _theme.value = theme
        prefs.edit { putString(KEY_THEME, theme.key) }
    }

    fun setAppLanguage(language: AppLanguage) {
        val selected = AppLanguage.fromTag(language.tag)
        if (selected == _appLanguage.value) return
        _appLanguage.value = selected
        prefs.edit { putString(KEY_APP_LANGUAGE, selected.tag) }
        val locales = if (selected.isSystem) {
            LocaleListCompat.getEmptyLocaleList()
        } else {
            LocaleListCompat.forLanguageTags(selected.tag)
        }
        AppCompatDelegate.setApplicationLocales(locales)
    }

    fun setTextSize(textSize: AppTextSize) {
        _textSize.value = textSize
        prefs.edit { putString(KEY_TEXT_SIZE, textSize.key) }
    }

    fun setReduceMotion(enabled: Boolean) {
        _reduceMotion.value = enabled
        prefs.edit { putBoolean(KEY_REDUCE_MOTION, enabled) }
    }

    fun setUiMode(mode: UiMode) {
        _uiMode.value = mode
        prefs.edit { putString(KEY_UI_MODE, mode.name) }
    }

    fun clearCache() {
        viewModelScope.launch {
            withContext(Dispatchers.IO) { CacheStore.clear(getApplication()) }
            _exploits.update { it.copy(fromCache = false) }
            _versions.update { it.copy(fromCache = false) }
        }
    }

    suspend fun loadChangelogs(key: String): List<ChangelogEntry> {
        return try {
            api.fetchChangelogs(key)
        } catch (t: Throwable) {
            if (t is CancellationException) throw t
            emptyList()
        }
    }

    private fun errorMessage(throwable: Throwable): String {
        val context = getApplication<Application>()
        return when {
            throwable is WeaoHttpException && throwable.code == 429 ->
                context.getString(R.string.error_rate_limited)
            throwable is IOException -> context.getString(R.string.error_network)
            else -> context.getString(R.string.error_generic)
        }
    }

    private companion object {
        const val PREFS = "weao_prefs"
        const val KEY_THEME = "theme"
        const val KEY_APP_LANGUAGE = "app_language"
        const val KEY_TEXT_SIZE = "text_size"
        const val KEY_REDUCE_MOTION = "reduce_motion"
        const val KEY_UI_MODE = "ui_mode"
        const val KEY_FAVORITES = "favorites"
        const val KEY_RECENT_SEARCHES = "recent_searches"
        const val KEY_RECENTLY_VIEWED = "recently_viewed"
        const val KEY_LAST_SEEN_VERSION = "last_seen_version"
        const val KEY_LAST_UPDATE_CHECK = "last_update_check"
        const val KEY_AUTO_UPDATE = "auto_update"
        const val SEARCH_SEPARATOR = "\u001F"
        const val MAX_RECENT_SEARCHES = 6
        const val MAX_RECENTLY_VIEWED = 8
        const val EXPLOITS_STALE_AFTER_MS = 90_000L
        const val VERSIONS_STALE_AFTER_MS = 10 * 60_000L
        const val AUTO_REFRESH_MS = 90_000L
        const val SELLER_STALE_AFTER_MS = 5 * 60_000L
        const val KEY_PENDING_UPDATE = "pending_update"
    }
}
