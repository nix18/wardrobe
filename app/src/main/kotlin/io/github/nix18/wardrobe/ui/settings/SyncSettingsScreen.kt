package io.github.nix18.wardrobe.ui.settings

import dagger.hilt.android.qualifiers.ApplicationContext
import android.content.Context
import io.github.nix18.wardrobe.ui.components.localizedLabel
import android.app.Activity
import android.app.PendingIntent
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import io.github.nix18.wardrobe.ui.components.TagPill
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.nix18.wardrobe.R
import io.github.nix18.wardrobe.core.model.SyncBackendType
import io.github.nix18.wardrobe.core.model.SyncConfig
import io.github.nix18.wardrobe.data.settings.SettingsRepository
import io.github.nix18.wardrobe.data.sync.BackupManager
import io.github.nix18.wardrobe.data.sync.GoogleAuthOutcome
import io.github.nix18.wardrobe.data.sync.GoogleDriveAuth
import io.github.nix18.wardrobe.data.sync.SyncService
import io.github.nix18.wardrobe.data.sync.SyncState
import io.github.nix18.wardrobe.ui.components.AppIcon
import io.github.nix18.wardrobe.ui.components.AppTextField
import io.github.nix18.wardrobe.ui.components.FormBlock
import io.github.nix18.wardrobe.ui.components.FormCard
import io.github.nix18.wardrobe.ui.components.FormSwitchRow
import io.github.nix18.wardrobe.ui.components.FormValueRow
import io.github.nix18.wardrobe.ui.components.LoadingBox
import io.github.nix18.wardrobe.ui.components.NoticeCard
import io.github.nix18.wardrobe.ui.components.SegmentedChoice
import io.github.nix18.wardrobe.ui.components.SubPageTopBar
import io.github.nix18.wardrobe.work.WorkScheduler
import java.text.DateFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** 结构化备份导出/导入结果，在界面层用 `stringResource` 格式化，确保 Android 8–12 应用内切换语言时一致生效 */
data class BackupNotice(
    val isImport: Boolean,
    val records: Int,
    val images: Int,
    val missingImages: Int,
)

data class SyncUiState(
    val loading: Boolean = true,
    val config: SyncConfig = SyncConfig(),
    val portText: String = "",
    val autoSync: Boolean = false,
    val lastSyncAt: Long? = null,
    val lastSyncMessage: String? = null,
    val testing: Boolean = false,
    val testResult: Pair<Boolean, String>? = null,
    val backupBusy: Boolean = false,
    val backupWarning: BackupNotice? = null,
    val backupSnackbar: BackupNotice? = null,
    val dirty: Boolean = false,
    val message: String? = null,
    /** 设备是否有 Google Play 服务（谷歌云盘登录需要） */
    val playServices: Boolean = true,
    val googleBusy: Boolean = false,
    val googleError: String? = null,
    /** 待启动的 Google 授权界面 */
    val pendingConsent: PendingIntent? = null,
)

@HiltViewModel
class SyncSettingsViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val settings: SettingsRepository,
    private val sync: SyncService,
    private val backup: BackupManager,
    private val scheduler: WorkScheduler,
    private val googleAuth: GoogleDriveAuth,
) : ViewModel() {

    private val _state = MutableStateFlow(SyncUiState(playServices = googleAuth.isPlayServicesAvailable()))
    val state: StateFlow<SyncUiState> = _state.asStateFlow()
    val syncState: StateFlow<SyncState> = sync.state

    init {
        viewModelScope.launch {
            settings.settings.collect { s ->
                _state.update {
                    if (it.loading || !it.dirty) {
                        it.copy(
                            loading = false,
                            config = s.sync,
                            portText = s.sync.port?.toString().orEmpty(),
                            autoSync = s.autoSync,
                            lastSyncAt = s.lastSyncAt,
                            lastSyncMessage = s.lastSyncMessage,
                        )
                    } else {
                        it.copy(lastSyncAt = s.lastSyncAt, lastSyncMessage = s.lastSyncMessage)
                    }
                }
            }
        }
    }

    fun update(transform: (SyncConfig) -> SyncConfig) =
        _state.update { it.copy(config = transform(it.config), dirty = true, testResult = null) }

    fun setPort(text: String) = _state.update {
        it.copy(portText = text, config = it.config.copy(port = text.toIntOrNull()), dirty = true)
    }

    fun setAutoSync(enabled: Boolean) = _state.update { it.copy(autoSync = enabled, dirty = true) }

    fun save(thenSync: Boolean = false) {
        val s = _state.value
        viewModelScope.launch {
            settings.setSync(s.config, s.autoSync)
            scheduler.schedulePeriodicSync(s.autoSync && s.config.isReady)
            _state.update { it.copy(dirty = false, message = if (thenSync) null else context.getString(R.string.saved)) }
            if (thenSync) syncNow()
        }
    }

    fun test() {
        val config = _state.value.config
        viewModelScope.launch {
            _state.update { it.copy(testing = true, testResult = null) }
            val result = sync.testConnection(config)
            _state.update {
                it.copy(
                    testing = false,
                    testResult = result.fold({ true to it }, { e -> false to (e.message ?: e.javaClass.simpleName) }),
                )
            }
        }
    }

    /** 登录 Google 账号：首次需要用户在系统界面中选择账号并同意授权 */
    fun signInGoogle() {
        viewModelScope.launch {
            _state.update { it.copy(googleBusy = true, googleError = null) }
            googleStep {
                when (val outcome = googleAuth.authorize(email = null)) {
                    is GoogleAuthOutcome.Authorized -> completeGoogleSignIn(outcome.token)
                    is GoogleAuthOutcome.NeedsConsent -> _state.update { it.copy(pendingConsent = outcome.intent) }
                }
            }
        }
    }

    fun consentLaunched() = _state.update { it.copy(pendingConsent = null) }

    fun onConsentResult(resultCode: Int, data: Intent?) {
        if (resultCode != Activity.RESULT_OK) {
            _state.update { it.copy(googleBusy = false, pendingConsent = null, message = context.getString(R.string.sync_sign_in_canceled)) }
            return
        }
        viewModelScope.launch { googleStep { completeGoogleSignIn(googleAuth.tokenFromConsent(data)) } }
    }

    private suspend fun completeGoogleSignIn(token: String) {
        val account = sync.googleAccount(token)
        if (account.email.isBlank()) throw IllegalStateException(context.getString(R.string.sync_account_unavailable))
        googleAuth.remember(account.email, token)
        // 登录后默认开启自动同步，数据变化后在后台自动备份
        val config = _state.value.config.copy(type = SyncBackendType.GOOGLE_DRIVE, googleAccount = account.email)
        settings.setSync(config, autoSync = true)
        scheduler.schedulePeriodicSync(true)
        _state.update { it.copy(config = config, autoSync = true, dirty = false, googleBusy = false, testResult = null) }
        syncNow()
    }

    fun signOutGoogle() {
        val email = _state.value.config.googleAccount
        viewModelScope.launch {
            _state.update { it.copy(googleBusy = true, googleError = null) }
            googleAuth.signOut(email)
            val s = _state.value
            val config = s.config.copy(googleAccount = "")
            settings.setSync(config, s.autoSync)
            scheduler.schedulePeriodicSync(false)
            _state.update { it.copy(config = config, dirty = false, googleBusy = false, testResult = null, message = context.getString(R.string.sync_signed_out)) }
        }
    }

    private suspend fun googleStep(block: suspend () -> Unit) {
        try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            _state.update { it.copy(googleBusy = false, pendingConsent = null, googleError = e.message ?: e.javaClass.simpleName) }
        }
    }

    private suspend fun syncNow() {
        sync.syncNow().onFailure { e -> _state.update { it.copy(message = context.getString(R.string.sync_operation_failed, e.message ?: e.javaClass.simpleName)) } }
    }

    fun sync() {
        if (_state.value.dirty) save(thenSync = true) else viewModelScope.launch { syncNow() }
    }

    fun exportBackup(uri: Uri) = runBackup(isImport = false) { backup.export(uri) }

    fun importBackup(uri: Uri) = runBackup(isImport = true) { backup.import(uri) }

    private fun runBackup(isImport: Boolean, block: suspend () -> io.github.nix18.wardrobe.data.sync.BackupSummary) {
        viewModelScope.launch {
            _state.update { it.copy(backupBusy = true, backupWarning = null, backupSnackbar = null) }
            runCatching { block() }.fold(
                onSuccess = { r ->
                    val notice = BackupNotice(
                        isImport = isImport,
                        records = r.records,
                        images = r.images,
                        missingImages = r.missingImages,
                    )
                    _state.update {
                        it.copy(
                            backupBusy = false,
                            backupSnackbar = notice,
                            backupWarning = notice.takeIf { n -> n.missingImages > 0 },
                        )
                    }
                },
                onFailure = { e ->
                    _state.update {
                        it.copy(
                            backupBusy = false,
                            message = context.getString(R.string.sync_backup_failed, e.message ?: e.javaClass.simpleName),
                        )
                    }
                },
            )
        }
    }

    fun consumeMessage() = _state.update { it.copy(message = null) }

    fun consumeBackupSnackbar() = _state.update { it.copy(backupSnackbar = null) }
}

@Composable
private fun BackupNotice.localizedText(): String = when {
    isImport && missingImages > 0 -> stringResource(R.string.v2_sync_backup_restored_missing, records, images, missingImages)
    isImport -> stringResource(R.string.sync_backup_restored, records, images)
    missingImages > 0 -> stringResource(R.string.v2_sync_backup_exported_missing, records, images, missingImages)
    else -> stringResource(R.string.sync_backup_exported, records, images)
}

@Composable
fun SyncSettingsScreen(onBack: () -> Unit, viewModel: SyncSettingsViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val syncState by viewModel.syncState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(state.message) { state.message?.let { snackbar.showSnackbar(it); viewModel.consumeMessage() } }
    val backupSnackbarText = state.backupSnackbar?.localizedText()
    LaunchedEffect(state.backupSnackbar, backupSnackbarText) {
        if (state.backupSnackbar != null && backupSnackbarText != null) {
            snackbar.showSnackbar(backupSnackbarText)
            viewModel.consumeBackupSnackbar()
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/zip")) { uri ->
        uri?.let(viewModel::exportBackup)
    }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let(viewModel::importBackup)
    }
    val consentLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { result ->
        viewModel.onConsentResult(result.resultCode, result.data)
    }
    LaunchedEffect(state.pendingConsent) {
        state.pendingConsent?.let {
            viewModel.consentLaunched()
            consentLauncher.launch(IntentSenderRequest.Builder(it.intentSender).build())
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { SubPageTopBar(stringResource(R.string.settings_sync), onBack) },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        if (state.loading) {
            LoadingBox(Modifier.padding(padding))
            return@Scaffold
        }
        val config = state.config
        var showNutstoreGuide by rememberSaveable { mutableStateOf(false) }
        Column(
            Modifier.padding(padding).fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(top = 4.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // 第一主角：零门槛手机打包压缩包备份（换手机最省心）
            FormCard(
                title = stringResource(R.string.v2_sync_zip_card_title),
                footer = stringResource(R.string.v2_sync_zip_card_desc),
            ) {
                FormBlock {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Button(
                            onClick = {
                                val date = SimpleDateFormat("yyyyMMdd-HHmm", Locale.getDefault()).format(Date())
                                exportLauncher.launch("wardrobe-backup-$date.zip")
                            },
                            enabled = !state.backupBusy,
                            shape = CircleShape,
                            modifier = Modifier.weight(1f).heightIn(min = 44.dp),
                        ) {
                            Text(stringResource(R.string.sync_export))
                        }
                        OutlinedButton(
                            onClick = { importLauncher.launch(arrayOf("application/zip", "application/octet-stream", "*/*")) },
                            enabled = !state.backupBusy,
                            shape = CircleShape,
                            modifier = Modifier.weight(1f).heightIn(min = 44.dp),
                        ) {
                            if (state.backupBusy) {
                                CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
                                Spacer(Modifier.width(6.dp))
                            }
                            Text(stringResource(R.string.sync_import))
                        }
                    }
                    state.backupWarning?.let { warning ->
                        Spacer(Modifier.height(10.dp))
                        NoticeCard(text = warning.localizedText(), isError = true, icon = R.drawable.ic_warning)
                    }
                }
            }

            FormCard(title = stringResource(R.string.sync_section_cloud), footer = stringResource(R.string.sync_intro)) {
                SegmentedChoice(
                    options = BACKEND_OPTIONS,
                    selected = config.type,
                    label = { if (it == SyncBackendType.FTP) "FTP" else it.localizedLabel() },
                    onSelect = { t -> viewModel.update { it.copy(type = t) } },
                )
                if (config.type == SyncBackendType.GOOGLE_DRIVE) {
                    GoogleDriveAccount(
                        state = state,
                        onSignIn = viewModel::signInGoogle,
                        onSignOut = viewModel::signOutGoogle,
                    )
                }
                if (config.type == SyncBackendType.WEBDAV || config.type == SyncBackendType.FTP) {
                    val isWebDav = config.type == SyncBackendType.WEBDAV
                    if (isWebDav) {
                        FormBlock {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                TagPill(
                                    text = stringResource(R.string.v2_sync_nutstore_fill),
                                    selected = config.url.contains("jianguoyun"),
                                    onClick = {
                                        viewModel.update {
                                            it.copy(
                                                url = "https://dav.jianguoyun.com/dav/",
                                                remoteDir = it.remoteDir.ifBlank { "wardrobe" },
                                            )
                                        }
                                        showNutstoreGuide = true
                                    },
                                )
                                Row(
                                    Modifier
                                        .fillMaxWidth()
                                        .clip(MaterialTheme.shapes.small)
                                        .clickable { showNutstoreGuide = !showNutstoreGuide }
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        stringResource(R.string.v2_sync_nutstore_guide_title),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.weight(1f),
                                    )
                                    AppIcon(
                                        if (showNutstoreGuide) R.drawable.ic_expand_less else R.drawable.ic_expand_more,
                                        null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        size = 18.dp,
                                    )
                                }
                                AnimatedVisibility(showNutstoreGuide) {
                                    NoticeCard(
                                        text = stringResource(R.string.v2_sync_nutstore_guide_body),
                                        icon = R.drawable.ic_info,
                                    )
                                }
                            }
                        }
                    }
                    AppTextField(
                        value = config.url,
                        onValueChange = { v -> viewModel.update { it.copy(url = v) } },
                        label = { Text(stringResource(if (isWebDav) R.string.sync_webdav_url else R.string.sync_ftp_host)) },
                        placeholder = { Text(if (isWebDav) "https://dav.jianguoyun.com/dav/" else "192.168.1.10") },
                        supportingText = { Text(stringResource(if (isWebDav) R.string.sync_webdav_hint else R.string.sync_ftp_hint)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (!isWebDav) {
                        AppTextField(
                            value = state.portText,
                            onValueChange = viewModel::setPort,
                            label = { Text(stringResource(R.string.sync_port)) },
                            placeholder = { Text("21") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        FormSwitchRow(
                            label = "FTPS",
                            checked = config.useTls,
                            onCheckedChange = { v -> viewModel.update { it.copy(useTls = v) } },
                        )
                    }
                    AppTextField(
                        value = config.username,
                        onValueChange = { v -> viewModel.update { it.copy(username = v) } },
                        label = { Text(stringResource(R.string.sync_username)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    var visible by rememberSaveable { mutableStateOf(false) }
                    AppTextField(
                        value = config.password,
                        onValueChange = { v -> viewModel.update { it.copy(password = v) } },
                        label = { Text(stringResource(R.string.sync_password)) },
                        singleLine = true,
                        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { visible = !visible }) {
                                AppIcon(if (visible) R.drawable.ic_visibility_off else R.drawable.ic_visibility, null, size = 20.dp)
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    AppTextField(
                        value = config.remoteDir,
                        onValueChange = { v -> viewModel.update { it.copy(remoteDir = v) } },
                        label = { Text(stringResource(R.string.sync_remote_dir)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                if (config.isReady) {
                    FormSwitchRow(
                        label = stringResource(R.string.sync_auto),
                        description = stringResource(R.string.sync_auto_desc),
                        checked = state.autoSync,
                        onCheckedChange = viewModel::setAutoSync,
                    )
                }
            }

            Row(Modifier.padding(horizontal = 12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (config.isReady) {
                    OutlinedButton(onClick = viewModel::test, enabled = !state.testing, shape = CircleShape, modifier = Modifier.weight(1f).heightIn(min = 46.dp)) {
                        if (state.testing) {
                            CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(8.dp))
                        }
                        Text(stringResource(R.string.sync_test))
                    }
                }
                OutlinedButton(onClick = { viewModel.save() }, enabled = state.dirty, shape = CircleShape, modifier = Modifier.weight(1f).heightIn(min = 46.dp)) {
                    Text(stringResource(R.string.action_save))
                }
                if (config.isReady) {
                    Button(onClick = viewModel::sync, enabled = syncState !is SyncState.Running, shape = CircleShape, modifier = Modifier.weight(1f).heightIn(min = 46.dp)) {
                        Text(stringResource(R.string.sync_now))
                    }
                }
            }
            Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                state.testResult?.let { (ok, message) ->
                    NoticeCard(text = message, isError = !ok, onCanvas = true, icon = if (ok) R.drawable.ic_done_all else R.drawable.ic_error)
                }
                when (val s = syncState) {
                    is SyncState.Running -> Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(10.dp))
                        Text(s.message, style = MaterialTheme.typography.bodyMedium)
                    }
                    else -> state.lastSyncAt?.let { at ->
                        Text(
                            stringResource(
                                R.string.sync_last,
                                DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(at)),
                                state.lastSyncMessage.orEmpty(),
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

private val BACKEND_OPTIONS = listOf(SyncBackendType.NONE, SyncBackendType.GOOGLE_DRIVE, SyncBackendType.WEBDAV, SyncBackendType.FTP)

/** 谷歌云盘：登录状态与登录/退出按钮（放在同步卡片里） */
@Composable
private fun GoogleDriveAccount(state: SyncUiState, onSignIn: () -> Unit, onSignOut: () -> Unit) {
    val email = state.config.googleAccount
    FormBlock {
        Text(
            stringResource(R.string.sync_google_intro),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (!state.playServices) {
            Spacer(Modifier.height(10.dp))
            NoticeCard(text = stringResource(R.string.sync_google_no_play_services), isError = true, icon = R.drawable.ic_warning)
        }
        Spacer(Modifier.height(12.dp))
        if (email.isBlank()) {
            Button(onClick = onSignIn, enabled = state.playServices && !state.googleBusy, modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp)) {
                if (state.googleBusy) {
                    CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                    Spacer(Modifier.width(8.dp))
                } else {
                    AppIcon(R.drawable.ic_person, null, size = 18.dp)
                    Spacer(Modifier.width(8.dp))
                }
                Text(stringResource(R.string.sync_google_sign_in))
            }
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(36.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center,
                ) {
                    AppIcon(R.drawable.ic_person, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, size = 20.dp)
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.sync_google_signed_in), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(email, style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp))
                }
                OutlinedButton(onClick = onSignOut, enabled = !state.googleBusy) { Text(stringResource(R.string.sync_google_sign_out)) }
            }
        }
        state.googleError?.let { error ->
            Spacer(Modifier.height(10.dp))
            // 配置错误时提示里有包名和 SHA-1，允许长按复制
            SelectionContainer { NoticeCard(text = error, isError = true, icon = R.drawable.ic_error) }
        }
    }
}
