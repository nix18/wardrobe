package io.github.nix18.wardrobe.ui.settings

import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.nix18.wardrobe.BuildConfig
import io.github.nix18.wardrobe.R
import io.github.nix18.wardrobe.data.ai.AiLogBuffer
import io.github.nix18.wardrobe.data.settings.AppSettings
import io.github.nix18.wardrobe.data.settings.SettingsRepository
import io.github.nix18.wardrobe.data.settings.UpdateCheckInterval
import io.github.nix18.wardrobe.data.update.AppUpdateManager
import io.github.nix18.wardrobe.data.update.ReleaseUpdateInfo
import io.github.nix18.wardrobe.data.update.UpdateState
import io.github.nix18.wardrobe.ui.components.AppIcon
import io.github.nix18.wardrobe.ui.components.EmptyState
import io.github.nix18.wardrobe.ui.components.FormBlock
import io.github.nix18.wardrobe.ui.components.FormCard
import io.github.nix18.wardrobe.ui.components.FormDivider
import io.github.nix18.wardrobe.ui.components.SettingsItem
import io.github.nix18.wardrobe.ui.components.SubPageTopBar
import io.github.nix18.wardrobe.ui.components.TopBarPillButton
import io.github.nix18.wardrobe.ui.components.cardGroupItem
import io.github.nix18.wardrobe.ui.theme.extraColors
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class AiLogViewModel @Inject constructor(private val buffer: AiLogBuffer) : ViewModel() {
    val lines = buffer.lines

    fun clear() = buffer.clear()
}

@Composable
fun AiLogScreen(onBack: () -> Unit, viewModel: AiLogViewModel = hiltViewModel()) {
    val lines by viewModel.lines.collectAsStateWithLifecycle()
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            SubPageTopBar(stringResource(R.string.settings_ai_log), onBack) {
                if (lines.isNotEmpty()) {
                    TopBarPillButton(text = stringResource(R.string.action_clear), onClick = viewModel::clear)
                }
            }
        },
    ) { padding ->
        if (lines.isEmpty()) {
            EmptyState(
                icon = R.drawable.ic_description,
                title = stringResource(R.string.log_empty_title),
                message = stringResource(R.string.log_empty_message),
                modifier = Modifier.padding(padding),
            )
            return@Scaffold
        }
        // 日志放在一张白色卡片里，每条之间细线分隔
        val shown = lines.reversed()
        SelectionContainer(Modifier.padding(padding)) {
            LazyColumn(contentPadding = PaddingValues(top = 4.dp, bottom = 24.dp)) {
                itemsIndexed(shown) { index, line ->
                    Column(Modifier.cardGroupItem(index, shown.size)) {
                        Text(
                            line,
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                            color = if (line.contains("失败") || line.contains("错误")) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        )
                        if (index < shown.lastIndex) {
                            HorizontalDivider(Modifier.padding(start = 14.dp), thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
                        }
                    }
                }
            }
        }
    }
}

@HiltViewModel
class AboutUpdateViewModel @Inject constructor(
    settingsRepository: SettingsRepository,
    private val updateManager: AppUpdateManager,
) : ViewModel() {
    val settings: StateFlow<AppSettings> = settingsRepository.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppSettings())
    val updateState: StateFlow<UpdateState> = updateManager.state
    val availableUpdate: StateFlow<ReleaseUpdateInfo?> = updateManager.availableUpdate

    fun setInterval(interval: UpdateCheckInterval) = updateManager.setInterval(interval)

    fun checkNow(languageTag: String) = updateManager.checkNow(languageTag)

    fun openPrompt() = updateManager.openPrompt()
}

@Composable
fun AboutScreen(
    onBack: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    onOpenLicenses: () -> Unit,
    privacyViewModel: PrivacyViewModel = hiltViewModel(),
    updateViewModel: AboutUpdateViewModel = hiltViewModel(),
) {
    val activity = LocalActivity.current
    val context = LocalContext.current
    val settings by updateViewModel.settings.collectAsStateWithLifecycle()
    val updateState by updateViewModel.updateState.collectAsStateWithLifecycle()
    val availableUpdate by updateViewModel.availableUpdate.collectAsStateWithLifecycle()
    var revoking by remember { mutableStateOf(false) }
    Scaffold(containerColor = MaterialTheme.colorScheme.background, topBar = { SubPageTopBar(stringResource(R.string.settings_about), onBack) }) { padding ->
        Column(
            Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Image(painterResource(R.drawable.ic_logo), contentDescription = null, modifier = Modifier.size(76.dp).clip(MaterialTheme.shapes.large))
                Spacer(Modifier.height(12.dp))
                Text(stringResource(R.string.app_name), style = MaterialTheme.typography.titleLarge)
                Text(
                    stringResource(R.string.about_version, BuildConfig.VERSION_NAME, BuildConfig.VERSION_CODE),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp),
                )
                Spacer(Modifier.height(6.dp))
                AppIcon(
                    R.drawable.ic_ribbon_bow,
                    null,
                    tint = MaterialTheme.extraColors.brand.copy(alpha = 0.72f),
                    size = 18.dp,
                )
            }
            AutoUpdateCard(
                interval = settings.updateCheckInterval,
                lastCheckAt = settings.lastUpdateCheckAt,
                updateState = updateState,
                availableUpdate = availableUpdate,
                onSelectInterval = updateViewModel::setInterval,
                onCheckNow = {
                    val tag = context.resources.configuration.locales[0]?.toLanguageTag() ?: Locale.getDefault().toLanguageTag()
                    updateViewModel.checkNow(tag)
                },
                onOpenUpdateSheet = updateViewModel::openPrompt,
            )
            FormCard {
                FormBlock { Text(stringResource(R.string.about_description), style = MaterialTheme.typography.bodyMedium) }
            }
            FormCard(title = stringResource(R.string.about_privacy)) {
                FormBlock { Text(stringResource(R.string.about_privacy_text), style = MaterialTheme.typography.bodyMedium) }
                SettingsItem(title = stringResource(R.string.privacy_policy_title), onClick = onOpenPrivacyPolicy)
                FormDivider()
                SettingsItem(title = stringResource(R.string.privacy_revoke), onClick = { revoking = true })
            }
            FormCard(title = stringResource(R.string.about_licenses)) {
                FormBlock {
                    Text(
                        stringResource(R.string.about_licenses_text),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                SettingsItem(title = stringResource(R.string.licenses_title), onClick = onOpenLicenses)
            }
        }
    }
    if (revoking) {
        RevokePrivacyDialog(
            onConfirm = { privacyViewModel.revokePrivacy { activity?.finishAffinity() } },
            onDismiss = { revoking = false },
        )
    }
}
