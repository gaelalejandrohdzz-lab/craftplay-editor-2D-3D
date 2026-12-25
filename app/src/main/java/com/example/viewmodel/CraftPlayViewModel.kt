package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CraftPlayRepository
import com.example.model.ActiveScreen
import com.example.model.CommunityPost
import com.example.model.EntityKind
import com.example.model.GameJsonCodec
import com.example.model.GameMode
import com.example.model.GameProject
import com.example.model.LogicAction
import com.example.model.LogicEvent
import com.example.model.LogicRule
import com.example.model.MarketCategory
import com.example.model.MarketItem
import com.example.model.PostCategory
import com.example.model.SceneEntity
import com.example.model.SearchFilter
import com.example.model.SkyTheme
import com.example.model.StarterContent
import com.example.model.StudioTab
import com.example.model.ToolCategory
import com.example.model.UiConfig
import com.example.model.UserProfile
import com.example.model.VisitMilestones
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class EditorState(
    val project: GameProject? = null,
    val undoStack: List<List<SceneEntity>> = emptyList(),
    val activeCategory: ToolCategory = ToolCategory.BLOCKS,
    val selectedKind: EntityKind = EntityKind.GRASS,
    val eraseMode: Boolean = false,
    val activeLayerY: Int = 1,
    val isoRotationSteps: Int = 0, // 0,1,2,3 -> 0°,90°,180°,270°
    val enemySpeed: Int = 1,
    val enemyDamage: Int = 1,
    val hasUnsavedChanges: Boolean = false
)

data class CraftPlayUiState(
    val currentUser: UserProfile? = null,
    val activeScreen: ActiveScreen = ActiveScreen.Auth,
    val projects: List<GameProject> = emptyList(),
    val posts: List<CommunityPost> = emptyList(),
    val marketItems: List<MarketItem> = emptyList(),
    val editor: EditorState = EditorState(),
    val showNormalLoginDialog: Boolean = false,
    val statusMessage: String? = null,
    val selectedPostCategory: PostCategory = PostCategory.ALL,
    val selectedMarketCategory: MarketCategory = MarketCategory.ALL,
    val searchQuery: String = "",
    val selectedSearchFilter: SearchFilter = SearchFilter.ALL
)

class CraftPlayViewModel(
    private val repository: CraftPlayRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CraftPlayUiState())
    val uiState: StateFlow<CraftPlayUiState> = _uiState.asStateFlow()

    private var profileJob: Job? = null
    private var projectsJob: Job? = null

    init {
        viewModelScope.launch {
            repository.ensureCommunitySeeded()
        }
        viewModelScope.launch {
            repository.observePosts().collect { posts ->
                _uiState.update { it.copy(posts = posts) }
            }
        }
        viewModelScope.launch {
            repository.observeMarketItems().collect { items ->
                _uiState.update { it.copy(marketItems = items) }
            }
        }
    }

    fun requestNormalLogin() {
        _uiState.update { it.copy(showNormalLoginDialog = true) }
    }

    fun dismissNormalLoginDialog() {
        _uiState.update { it.copy(showNormalLoginDialog = false) }
    }

    fun signInNormal(displayName: String) {
        viewModelScope.launch {
            val user = repository.signInNormal(displayName)
            attachUserStreams(user.id)
            _uiState.update {
                it.copy(
                    currentUser = user,
                    showNormalLoginDialog = false,
                    activeScreen = ActiveScreen.Main(StudioTab.STUDIO),
                    statusMessage = "Sesión activa como ${user.displayName}"
                )
            }
        }
    }

    fun signOut() {
        profileJob?.cancel()
        projectsJob?.cancel()
        _uiState.update {
            it.copy(
                currentUser = null,
                projects = emptyList(),
                editor = EditorState(),
                activeScreen = ActiveScreen.Auth,
                statusMessage = null
            )
        }
    }

    private fun attachUserStreams(userId: String) {
        profileJob?.cancel()
        projectsJob?.cancel()
        profileJob = viewModelScope.launch {
            repository.observeProfile(userId).collect { profile ->
                if (profile != null) {
                    _uiState.update { it.copy(currentUser = profile) }
                }
            }
        }
        projectsJob = viewModelScope.launch {
            repository.observeProjects(userId).collect { list ->
                _uiState.update { it.copy(projects = list) }
            }
        }
    }

    fun selectTab(tab: StudioTab) {
        _uiState.update { it.copy(activeScreen = ActiveScreen.Main(tab)) }
    }

    fun clearStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    fun postStatusMessage(msg: String) {
        _uiState.update { it.copy(statusMessage = msg) }
    }

    fun setPostCategoryFilter(category: PostCategory) {
        _uiState.update { it.copy(selectedPostCategory = category) }
    }

    fun setMarketCategoryFilter(category: MarketCategory) {
        _uiState.update { it.copy(selectedMarketCategory = category) }
    }

    fun setSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun setSearchFilter(filter: SearchFilter) {
        _uiState.update { it.copy(selectedSearchFilter = filter) }
    }

    fun openSearchWithQuery(query: String, filter: SearchFilter = SearchFilter.ALL) {
        _uiState.update {
            it.copy(
                searchQuery = query,
                selectedSearchFilter = filter,
                activeScreen = ActiveScreen.Main(StudioTab.SEARCH)
            )
        }
    }

    // --- Project Management ---

    fun createNewProject(mode: GameMode, customTitle: String? = null) {
        val user = _uiState.value.currentUser ?: return
        viewModelScope.launch {
            val count = repository.countProjects(user.id)
            val title = customTitle?.trim()?.takeIf { it.isNotEmpty() }
                ?: if (mode == GameMode.TWO_D) "Mundo 2D #${count + 1}" else "Escena 3D #${count + 1}"
            val entities = if (mode == GameMode.TWO_D) {
                StarterContent.default2DEntities()
            } else {
                StarterContent.default3DEntities()
            }
            val project = GameProject(
                id = UUID.randomUUID().toString(),
                ownerId = user.id,
                ownerName = user.displayName,
                title = title,
                mode = mode,
                skyTheme = if (mode == GameMode.TWO_D) SkyTheme.CYBER_NIGHT else SkyTheme.SUNSET_NEON,
                entities = entities,
                logicRules = StarterContent.defaultRules(),
                uiConfig = UiConfig(),
                coinReward = if (mode == GameMode.TWO_D) 25 else 50
            )
            repository.saveProject(project)
            openEditor(project)
        }
    }

    fun openProjectById(projectId: String) {
        viewModelScope.launch {
            val project = repository.getProject(projectId) ?: return@launch
            openEditor(project)
        }
    }

    private fun openEditor(project: GameProject) {
        _uiState.update {
            it.copy(
                editor = EditorState(
                    project = project,
                    undoStack = emptyList(),
                    activeCategory = ToolCategory.BLOCKS,
                    selectedKind = EntityKind.GRASS,
                    eraseMode = false,
                    activeLayerY = if (project.mode == GameMode.THREE_D) 1 else 0,
                    isoRotationSteps = 0,
                    hasUnsavedChanges = false
                ),
                activeScreen = ActiveScreen.Editor(project.id)
            )
        }
    }

    fun deleteProject(projectId: String) {
        viewModelScope.launch {
            repository.deleteProject(projectId)
            _uiState.update { it.copy(statusMessage = "Proyecto eliminado") }
        }
    }

    fun startPlaytestFromStudio(projectId: String) {
        viewModelScope.launch {
            val project = repository.getProject(projectId) ?: return@launch
            repository.incrementVisits(project.id)
            val updated = project.copy(visits = project.visits + 1)
            _uiState.update {
                it.copy(
                    editor = it.editor.copy(project = updated),
                    activeScreen = ActiveScreen.Playtest(updated.id)
                )
            }
        }
    }

    fun claimVisitReward(project: GameProject) {
        val user = _uiState.value.currentUser ?: return
        val milestone = VisitMilestones.nextClaimable(project.visits, project.claimedVisitTier) ?: return
        viewModelScope.launch {
            repository.claimVisitMilestone(
                userId = user.id,
                projectId = project.id,
                tier = milestone.tier,
                rewardRuckias = milestone.rewardRuckias
            )
            _uiState.update { state ->
                val updatedEditor = if (state.editor.project?.id == project.id) {
                    state.editor.copy(
                        project = state.editor.project.copy(
                            claimedVisitTier = maxOf(state.editor.project.claimedVisitTier, milestone.tier)
                        )
                    )
                } else {
                    state.editor
                }
                state.copy(
                    editor = updatedEditor,
                    statusMessage = "¡+${milestone.rewardRuckias} ruckias por alcanzar ${milestone.requiredVisits} visitas!"
                )
            }
        }
    }

    // --- Editor Actions ---

    fun selectToolCategory(category: ToolCategory) {
        val kinds = EntityKind.forCategory(category)
        _uiState.update { state ->
            state.copy(
                editor = state.editor.copy(
                    activeCategory = category,
                    selectedKind = kinds.firstOrNull() ?: state.editor.selectedKind,
                    eraseMode = false
                )
            )
        }
    }

    fun selectEntityKind(kind: EntityKind) {
        _uiState.update { state ->
            state.copy(editor = state.editor.copy(selectedKind = kind, eraseMode = false))
        }
    }

    fun toggleEraseMode(enabled: Boolean) {
        _uiState.update { state ->
            state.copy(editor = state.editor.copy(eraseMode = enabled))
        }
    }

    fun updateEnemyTuning(speed: Int, damage: Int) {
        _uiState.update { state ->
            state.copy(
                editor = state.editor.copy(
                    enemySpeed = speed.coerceIn(1, 3),
                    enemyDamage = damage.coerceIn(1, 3)
                )
            )
        }
    }

    fun rotateIso3D(deltaSteps: Int) {
        _uiState.update { state ->
            val next = (state.editor.isoRotationSteps + deltaSteps + 4) % 4
            state.copy(editor = state.editor.copy(isoRotationSteps = next))
        }
    }

    fun changeLayerY(delta: Int) {
        _uiState.update { state ->
            val next = (state.editor.activeLayerY + delta).coerceIn(0, 5)
            state.copy(editor = state.editor.copy(activeLayerY = next))
        }
    }

    fun setEditorTitle(title: String) {
        _uiState.update { state ->
            val p = state.editor.project ?: return@update state
            state.copy(
                editor = state.editor.copy(
                    project = p.copy(title = title.take(32)),
                    hasUnsavedChanges = true
                )
            )
        }
    }

    fun cycleSkyTheme() {
        _uiState.update { state ->
            val p = state.editor.project ?: return@update state
            val themes = SkyTheme.entries
            val next = themes[(themes.indexOf(p.skyTheme) + 1) % themes.size]
            state.copy(
                editor = state.editor.copy(
                    project = p.copy(skyTheme = next),
                    hasUnsavedChanges = true
                )
            )
        }
    }

    fun updateCoinReward(reward: Int) {
        _uiState.update { state ->
            val p = state.editor.project ?: return@update state
            state.copy(
                editor = state.editor.copy(
                    project = p.copy(coinReward = reward.coerceIn(5, 250)),
                    hasUnsavedChanges = true
                )
            )
        }
    }

    fun interactWithCell(x: Int, y: Int, z: Int = 0) {
        _uiState.update { state ->
            val editor = state.editor
            val project = editor.project ?: return@update state
            val previous = project.entities
            val updated = previous.toMutableList()
            if (editor.eraseMode) {
                val idx = updated.indexOfLast { it.x == x && it.y == y && it.z == z }
                if (idx >= 0) {
                    updated.removeAt(idx)
                } else {
                    return@update state
                }
            } else {
                val kind = editor.selectedKind
                if (kind == EntityKind.PLAYER_SPAWN) {
                    updated.removeAll { it.kind == EntityKind.PLAYER_SPAWN }
                } else {
                    updated.removeAll { it.x == x && it.y == y && it.z == z }
                }
                updated.add(
                    SceneEntity(
                        kind = kind,
                        x = x,
                        y = y,
                        z = z,
                        speed = if (kind.isEnemy) editor.enemySpeed else 1,
                        damage = if (kind.isEnemy) editor.enemyDamage else 1,
                        value = kind.defaultValue
                    )
                )
            }
            val nextUndo = (editor.undoStack + listOf(previous)).takeLast(20)
            state.copy(
                editor = editor.copy(
                    project = project.copy(entities = updated),
                    undoStack = nextUndo,
                    hasUnsavedChanges = true
                )
            )
        }
    }

    fun undoEditorChange() {
        _uiState.update { state ->
            val editor = state.editor
            val project = editor.project ?: return@update state
            val last = editor.undoStack.lastOrNull() ?: return@update state
            state.copy(
                editor = editor.copy(
                    project = project.copy(entities = last),
                    undoStack = editor.undoStack.dropLast(1),
                    hasUnsavedChanges = true
                )
            )
        }
    }

    fun clearSceneEntities() {
        _uiState.update { state ->
            val editor = state.editor
            val project = editor.project ?: return@update state
            val nextUndo = (editor.undoStack + listOf(project.entities)).takeLast(20)
            val minimal = if (project.mode == GameMode.TWO_D) {
                listOf(SceneEntity(kind = EntityKind.GRASS, x = 0, y = 0), SceneEntity(kind = EntityKind.PLAYER_SPAWN, x = 0, y = 1))
            } else {
                listOf(SceneEntity(kind = EntityKind.GRASS, x = 3, y = 0, z = 3), SceneEntity(kind = EntityKind.PLAYER_SPAWN, x = 3, y = 1, z = 3))
            }
            state.copy(
                editor = editor.copy(
                    project = project.copy(entities = minimal),
                    undoStack = nextUndo,
                    hasUnsavedChanges = true
                )
            )
        }
    }

    fun addLogicRule(event: LogicEvent, action: LogicAction, param: Int) {
        _uiState.update { state ->
            val p = state.editor.project ?: return@update state
            val rule = LogicRule(event = event, action = action, param = param, enabled = true)
            state.copy(
                editor = state.editor.copy(
                    project = p.copy(logicRules = p.logicRules + rule),
                    hasUnsavedChanges = true
                )
            )
        }
    }

    fun toggleLogicRule(ruleId: String) {
        _uiState.update { state ->
            val p = state.editor.project ?: return@update state
            val updated = p.logicRules.map { if (it.id == ruleId) it.copy(enabled = !it.enabled) else it }
            state.copy(
                editor = state.editor.copy(
                    project = p.copy(logicRules = updated),
                    hasUnsavedChanges = true
                )
            )
        }
    }

    fun updateLogicRuleParam(ruleId: String, delta: Int) {
        _uiState.update { state ->
            val p = state.editor.project ?: return@update state
            val updated = p.logicRules.map {
                if (it.id == ruleId) it.copy(param = (it.param + delta).coerceIn(1, 500)) else it
            }
            state.copy(
                editor = state.editor.copy(
                    project = p.copy(logicRules = updated),
                    hasUnsavedChanges = true
                )
            )
        }
    }

    fun deleteLogicRule(ruleId: String) {
        _uiState.update { state ->
            val p = state.editor.project ?: return@update state
            state.copy(
                editor = state.editor.copy(
                    project = p.copy(logicRules = p.logicRules.filterNot { it.id == ruleId }),
                    hasUnsavedChanges = true
                )
            )
        }
    }

    fun updateUiConfig(transform: (UiConfig) -> UiConfig) {
        _uiState.update { state ->
            val p = state.editor.project ?: return@update state
            state.copy(
                editor = state.editor.copy(
                    project = p.copy(uiConfig = transform(p.uiConfig)),
                    hasUnsavedChanges = true
                )
            )
        }
    }

    fun importOwnedPackIntoEditor(item: MarketItem) {
        val state = _uiState.value
        val project = state.editor.project ?: return
        val (entities, rules) = GameJsonCodec.decodeMarketPayload(item.payloadJson)
        val mergedEntities = project.entities.toMutableList()
        val prev = project.entities
        entities.forEach { e ->
            val nx = if (project.mode == GameMode.TWO_D) e.x.coerceIn(0, 14) else e.x.coerceIn(0, 6)
            val nz = if (project.mode == GameMode.THREE_D) e.z.coerceIn(0, 6) else 0
            val ny = if (project.mode == GameMode.THREE_D) e.y.coerceIn(0, 5) else e.y.coerceIn(0, 8)
            mergedEntities.add(e.copy(id = UUID.randomUUID().toString(), x = nx, y = ny, z = nz))
        }
        val mergedRules = project.logicRules + rules.map { it.copy(id = UUID.randomUUID().toString()) }
        _uiState.update {
            it.copy(
                editor = it.editor.copy(
                    project = project.copy(entities = mergedEntities, logicRules = mergedRules),
                    undoStack = (it.editor.undoStack + listOf(prev)).takeLast(20),
                    hasUnsavedChanges = true
                ),
                statusMessage = "Insertado: ${item.title}"
            )
        }
    }

    fun saveEditorProject(notify: Boolean = true) {
        val project = _uiState.value.editor.project ?: return
        viewModelScope.launch {
            repository.saveProject(project)
            _uiState.update {
                it.copy(
                    editor = it.editor.copy(hasUnsavedChanges = false),
                    statusMessage = if (notify) "Proyecto guardado" else it.statusMessage
                )
            }
        }
    }

    fun startPlaytestFromEditor() {
        val project = _uiState.value.editor.project ?: return
        val incremented = project.copy(visits = project.visits + 1)
        _uiState.update {
            it.copy(
                editor = it.editor.copy(project = incremented, hasUnsavedChanges = false),
                activeScreen = ActiveScreen.Playtest(incremented.id)
            )
        }
        viewModelScope.launch {
            repository.saveProject(incremented)
        }
    }

    fun exitPlaytest() {
        val project = _uiState.value.editor.project
        if (project != null) {
            _uiState.update { it.copy(activeScreen = ActiveScreen.Editor(project.id)) }
        } else {
            _uiState.update { it.copy(activeScreen = ActiveScreen.Main(StudioTab.STUDIO)) }
        }
    }

    fun exitEditorToStudio() {
        val project = _uiState.value.editor.project
        viewModelScope.launch {
            if (project != null && _uiState.value.editor.hasUnsavedChanges) {
                repository.saveProject(project)
            }
            _uiState.update { it.copy(activeScreen = ActiveScreen.Main(StudioTab.STUDIO)) }
        }
    }

    fun claimPlaytestReward(coinsEarned: Int) {
        val user = _uiState.value.currentUser ?: return
        if (coinsEarned <= 0) return
        viewModelScope.launch {
            repository.addCoins(user.id, coinsEarned)
            _uiState.update { it.copy(statusMessage = "¡+$coinsEarned ruckias añadidos a tu perfil!") }
        }
    }

    // --- Community Posts ---

    fun createPost(title: String, body: String, category: PostCategory, attachProjectId: String?) {
        val user = _uiState.value.currentUser ?: return
        val cleanTitle = title.trim()
        val cleanBody = body.trim()
        if (cleanTitle.isEmpty() || cleanBody.isEmpty()) {
            _uiState.update { it.copy(statusMessage = "Escribe título y descripción") }
            return
        }
        val linkedProject = _uiState.value.projects.firstOrNull { it.id == attachProjectId }
        val post = CommunityPost(
            authorId = user.id,
            authorName = user.displayName,
            category = if (category == PostCategory.ALL) PostCategory.GAME_2D else category,
            title = cleanTitle,
            body = cleanBody,
            previewMode = linkedProject?.mode ?: GameMode.TWO_D,
            previewEntities = linkedProject?.entities?.take(48) ?: StarterContent.default2DEntities().take(20)
        )
        viewModelScope.launch {
            repository.createPost(post)
            _uiState.update { it.copy(statusMessage = "Post publicado en la comunidad") }
        }
    }

    fun togglePostLike(post: CommunityPost) {
        viewModelScope.launch {
            repository.togglePostLike(post)
        }
    }

    // --- Marketplace ---

    fun publishItemForSale(
        title: String,
        description: String,
        category: MarketCategory,
        priceCoins: Int,
        sourceProjectId: String?
    ) {
        val user = _uiState.value.currentUser ?: return
        val cleanTitle = title.trim()
        val cleanDesc = description.trim()
        if (cleanTitle.isEmpty() || cleanDesc.isEmpty()) {
            _uiState.update { it.copy(statusMessage = "Completa el título y descripción") }
            return
        }
        val project = _uiState.value.projects.firstOrNull { it.id == sourceProjectId }
        val payload = if (project != null) {
            when (category) {
                MarketCategory.LOGIC_PACK -> GameJsonCodec.encodeMarketPayload(emptyList(), project.logicRules)
                MarketCategory.ENEMY_PACK -> GameJsonCodec.encodeMarketPayload(project.entities.filter { it.kind.isEnemy }, emptyList())
                MarketCategory.DECORATION -> GameJsonCodec.encodeMarketPayload(project.entities.filter { it.kind.category == ToolCategory.DECORATIONS }, emptyList())
                MarketCategory.BLOCK_PACK -> GameJsonCodec.encodeMarketPayload(project.entities.filter { it.kind.category == ToolCategory.BLOCKS }, emptyList())
                else -> GameJsonCodec.encodeMarketPayload(project.entities, project.logicRules)
            }
        } else {
            GameJsonCodec.encodeMarketPayload(StarterContent.default2DEntities().take(6), emptyList())
        }
        val item = MarketItem(
            sellerId = user.id,
            sellerName = user.displayName,
            title = cleanTitle,
            description = cleanDesc,
            category = if (category == MarketCategory.ALL) MarketCategory.GAME else category,
            priceCoins = priceCoins.coerceIn(5, 999),
            payloadJson = payload,
            previewMode = project?.mode ?: GameMode.TWO_D,
            isOwned = true
        )
        viewModelScope.launch {
            repository.publishMarketItem(item)
            repository.addCoins(user.id, 15) // Small bonus for listing a creation!
            _uiState.update { it.copy(statusMessage = "¡Publicado en tienda! +15 ruckias de bono") }
        }
    }

    fun buyMarketItem(item: MarketItem) {
        val user = _uiState.value.currentUser ?: return
        if (item.isOwned) {
            _uiState.update { it.copy(statusMessage = "Ya tienes este recurso en tu inventario") }
            return
        }
        if (user.coins < item.priceCoins) {
            _uiState.update { it.copy(statusMessage = "Ruckias insuficientes (juega niveles para ganar más)") }
            return
        }
        viewModelScope.launch {
            val ok = repository.buyMarketItem(user.id, item.id)
            _uiState.update {
                it.copy(
                    statusMessage = if (ok) "Compraste: ${item.title}" else "No se pudo completar la compra"
                )
            }
        }
    }
}
