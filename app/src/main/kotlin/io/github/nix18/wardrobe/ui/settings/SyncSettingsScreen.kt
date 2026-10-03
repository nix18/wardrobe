package io.github.nix18.wardrobe.ui.settings

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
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
import io.github.nix18.wardrobe.data.sync.SyncService
import io.github.nix18.wardrobe.data.sync.SyncState
import io.github.nix18.wardrobe.ui.components.AppIcon
import io.github.nix18.wardrobe.ui.components.LoadingBox
import io.github.nix18.wardrobe.ui.components.NoticeCard
import io.github.nix18.wardrobe.ui.components.SectionHeader
import io.github.nix18.wardrobe.ui.components.SegmentedChoice
import io.github.nix18.wardrobe.ui.components.SubPageTopBar
import io.github.nix18.wardrobe.work.WorkScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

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
    val dirty: Boolean = false,
    val message: String? = null,
)

@HiltViewModel
class SyncSettingsViewModel @Inject constructor(
    private val settings: SettingsRepository,
    private val sync: SyncService,
    private val backup: BackupManager,
    private val scheduler: WorkScheduler,
) : ViewModel() {

    private val _state = MutableStateFlow(SyncUiState())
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
            scheduler.schedulePeriodicSync(s.autoSync && s.config.type != SyncBackendType.NONE)
            _state.update { it.copy(dirty = false, message = if (thenSync) null else "已保存") }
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
                    testResult = result.fold({ true to "连接成功" }, { e -> false to (e.message ?: e.javaClass.simpleName) }),
                )
            }
        }
    }

    private suspend fun syncNow() {
        sync.syncNow().onFailure { e -> _state.update { it.copy(message = "同步失败：${e.message}") } }
    }

    fun sync() {
        if (_state.value.dirty) save(thenSync = true) else viewModelScope.launch { syncNow() }
    }

    fun exportBackup(uri: Uri) = runBackup { val r = backup.export(uri); "已导出 ${r.records} 条记录、${r.images} 张图片" }

    fun importBackup(uri: Uri) = runBackup { val r = backup.import(uri); "已恢复 ${r.records} 条记录、${r.images} 张图片" }

    private fun runBackup(block: suspend () -> String) {
        viewModelScope.launch {
            _state.update { it.copy(backupBusy = true) }
            val message = runCatching { block() }.getOrElse { "操作失败：${it.message}" }
            _state.update { it.copy(backupBusy = false, message = message) }
        }
    }

    fun consumeMessage() = _state.update { it.copy(message = null) }
}

@Composable
fun SyncSettingsScreen(onBack: () -> Unit, viewModel: SyncSettingsViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val syncState by viewModel.syncState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(state.message) { state.message?.let { snackbar.showSnackbar(it); viewModel.consumeMessage() } }

    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/zip")) { uri ->
        uri?.let(viewModel::exportBackup)
    }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let(viewModel::importBackup)
    }

    Scaffold(
        topBar = { SubPageTopBar(stringResource(R.string.settings_sync), onBack) },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        if (state.loading) {
            LoadingBox(Modifier.padding(padding))
            return@Scaffold
        }
        val config = state.config
        Column(
            Modifier.padding(padding).fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(bottom = 32.dp),
        ) {
            SectionHeader(stringResource(R.string.sync_section_cloud))
            Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    stringResource(R.string.sync_intro),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                SegmentedChoice(
                    options = SyncBackendType.entries,
                    selected = config.type,
                    label = { it.label },
                    onSelect = { t -> viewModel.update { it.copy(type = t) } },
                )
                if (config.type != SyncBackendType.NONE) {
                    val isWebDav = config.type == SyncBackendType.WEBDAV
                    OutlinedTextField(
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
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedTextField(
                                value = state.portText,
                                onValueChange = viewModel::setPort,
                                label = { Text(stringResource(R.string.sync_port)) },
                                placeholder = { Text("21") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f),
                            )
                            Text("FTPS", style = MaterialTheme.typography.bodyMedium)
                            Switch(checked = config.useTls, onCheckedChange = { v -> viewModel.update { it.copy(useTls = v) } })
                        }
                    }
                    OutlinedTextField(
                        value = config.username,
                        onValueChange = { v -> viewModel.update { it.copy(username = v) } },
                        label = { Text(stringResource(R.string.sync_username)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    var visible by rememberSaveable { mutableStateOf(false) }
                    OutlinedTextField(
                        value = config.password,
                        onValueChange = { v -> viewModel.update { it.copy(password = v) } },
                        label = { Text(stringResource(R.string.sync_password)) },
                        singleLine = true,
                        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { visible = !visible }) {
                                AppIcon(if (visible) R.drawable.ic_visibility_off else R.drawable.ic_visibility, null)
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = config.remoteDir,
                        onValueChange = { v -> viewModel.update { it.copy(remoteDir = v) } },
                        label = { Text(stringResource(R.string.sync_remote_dir)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Row(
                        Modifier.fillMaxWidth().clickable { viewModel.setAutoSync(!state.autoSync) },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(stringResource(R.string.sync_auto), style = MaterialTheme.typography.bodyLarge)
                            Text(stringResource(R.string.sync_auto_desc), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = state.autoSync, onCheckedChange = viewModel::setAutoSync)
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (config.type != SyncBackendType.NONE) {
                        OutlinedButton(onClick = viewModel::test, enabled = !state.testing) {
                            if (state.testing) {
                                CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
                                Spacer(Modifier.width(8.dp))
                            }
                            Text(stringResource(R.string.sync_test))
                        }
                    }
                    FilledTonalButton(onClick = { viewModel.save() }, enabled = state.dirty) { Text(stringResource(R.string.action_save)) }
                    if (config.type != SyncBackendType.NONE) {
                        Button(onClick = viewModel::sync, enabled = syncState !is SyncState.Running) {
                            Text(stringResource(R.string.sync_now))
                        }
                    }
                }
                state.testResult?.let { (ok, message) ->
                    NoticeCard(text = message, isError = !ok, icon = if (ok) R.drawable.ic_done_all else R.drawable.ic_error)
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

            SectionHeader(stringResource(R.string.sync_section_backup))
            Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    stringResource(R.string.sync_backup_intro),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(
                        onClick = {
                            val date = SimpleDateFormat("yyyyMMdd-HHmm", Locale.getDefault()).format(Date())
                            exportLauncher.launch("wardrobe-backup-$date.zip")
                        },
                        enabled = !state.backupBusy,
                    ) {
                        AppIcon(R.drawable.ic_upload, null, size = 18.dp)
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.sync_export))
                    }
                    OutlinedButton(
                        onClick = { importLauncher.launch(arrayOf("application/zip", "application/octet-stream", "*/*")) },
                        enabled = !state.backupBusy,
                    ) {
                        AppIcon(R.drawable.ic_download, null, size = 18.dp)
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.sync_import))
                    }
                    if (state.backupBusy) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                }
            }
        }
    }
}
