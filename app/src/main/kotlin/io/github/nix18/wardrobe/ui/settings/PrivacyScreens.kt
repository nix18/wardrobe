package io.github.nix18.wardrobe.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.ui.Alignment
import io.github.nix18.wardrobe.ui.components.atelier.RongrongCatAvatar
import io.github.nix18.wardrobe.ui.components.atelier.RongrongMood
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.LinkInteractionListener
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.nix18.wardrobe.R
import io.github.nix18.wardrobe.data.settings.SettingsRepository
import io.github.nix18.wardrobe.ui.components.AppDialog
import io.github.nix18.wardrobe.ui.components.SubPageTopBar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

/** 隐私政策的版本：政策内容有实质变化时加一，用户下次打开应用时需要重新同意 */
object PrivacyPolicy {
    const val VERSION = 2
}

/** 隐私政策页（关于页进入） */
@Composable
fun PrivacyPolicyScreen(onBack: () -> Unit) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = { SubPageTopBar(stringResource(R.string.privacy_policy_title), onBack, containerColor = MaterialTheme.colorScheme.surface) },
    ) { padding ->
        PrivacyPolicyContent(Modifier.padding(padding))
    }
}

/**
 * 政策正文：读取 res/raw/privacy_policy.txt。“# ”开头为标题，“## ”为小节标题，“- ”为列表项，其余为段落。
 */
@Composable
fun PrivacyPolicyContent(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val lines by produceState(emptyList<String>()) {
        value = withContext(Dispatchers.IO) {
            context.resources.openRawResource(R.raw.privacy_policy).bufferedReader().use { it.readLines() }
        }
    }
    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 32.dp),
    ) {
        lines.forEach { line ->
            when {
                line.isBlank() -> Spacer(Modifier.height(6.dp))
                line.startsWith("# ") -> Text(
                    line.removePrefix("# "),
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.padding(bottom = 8.dp).semantics { heading() },
                )
                line.startsWith("## ") -> Text(
                    line.removePrefix("## "),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 14.dp, bottom = 6.dp).semantics { heading() },
                )
                line.startsWith("- ") -> Row(Modifier.padding(vertical = 3.dp)) {
                    Text("•", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.width(8.dp))
                    Text(line.removePrefix("- "), style = MaterialTheme.typography.bodyMedium)
                }
                else -> Text(line, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(vertical = 2.dp))
            }
        }
    }
}

/**
 * 首次打开（或政策更新后）的隐私政策同意弹窗：不同意则退出应用。
 * 正文里的《隐私政策》可点开全文。
 */
@Composable
fun PrivacyConsentDialog(onAgree: () -> Unit, onDisagree: () -> Unit) {
    var showPolicy by remember { mutableStateOf(false) }
    AppDialog(
        onDismissRequest = {},
        title = stringResource(R.string.privacy_consent_title),
        confirmText = stringResource(R.string.privacy_consent_agree),
        onConfirm = onAgree,
        dismissText = stringResource(R.string.privacy_consent_disagree),
        onDismiss = onDisagree,
    ) {
        val intro = stringResource(R.string.privacy_consent_intro)
        val before = stringResource(R.string.privacy_consent_read_before)
        val after = stringResource(R.string.privacy_consent_read_after)
        val linkText = stringResource(R.string.privacy_policy_link)
        val linkColor = MaterialTheme.colorScheme.primary
        val text = buildAnnotatedString {
            append(intro)
            append("\n\n")
            append(before)
            withLink(
                LinkAnnotation.Clickable(
                    tag = "policy",
                    styles = TextLinkStyles(SpanStyle(color = linkColor, fontWeight = FontWeight.SemiBold)),
                    linkInteractionListener = LinkInteractionListener { showPolicy = true },
                ),
            ) { append(linkText) }
            append(after)
        }
        Column(
            Modifier.fillMaxWidth().heightIn(max = 380.dp).verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            RongrongCatAvatar(mood = RongrongMood.COZY, purring = true, size = 54.dp)
            Spacer(Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                listOf(
                    stringResource(R.string.v2_privacy_badge_local),
                    stringResource(R.string.v2_privacy_badge_clean),
                    stringResource(R.string.v2_privacy_badge_encrypted),
                ).forEach { badge ->
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.72f),
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                    ) {
                        Text(
                            badge,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
    if (showPolicy) {
        Dialog(onDismissRequest = { showPolicy = false }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.surface,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                topBar = {
                    SubPageTopBar(
                        stringResource(R.string.privacy_policy_title),
                        onBack = { showPolicy = false },
                        containerColor = MaterialTheme.colorScheme.surface,
                    )
                },
            ) { padding ->
                PrivacyPolicyContent(Modifier.padding(padding).fillMaxWidth())
            }
        }
    }
}

/** 撤回同意前的确认 */
@Composable
fun RevokePrivacyDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AppDialog(
        onDismissRequest = onDismiss,
        title = stringResource(R.string.privacy_revoke_title),
        message = stringResource(R.string.privacy_revoke_message),
        confirmText = stringResource(R.string.privacy_revoke_confirm),
        onConfirm = { onConfirm(); onDismiss() },
        destructive = true,
    )
}

@HiltViewModel
class PrivacyViewModel @Inject constructor(private val settings: SettingsRepository) : ViewModel() {

    /** 是否已同意使用人物照片；读出来之前为 null */
    val portraitConsent: StateFlow<Boolean?> = settings.settings.map { it.portraitConsent }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    fun grantPortraitConsent() {
        viewModelScope.launch { settings.setPortraitConsent(true) }
    }

    /** 撤回对隐私政策（以及人物照片）的同意，完成后回调（通常是退出应用） */
    fun revokePrivacy(onDone: () -> Unit) {
        viewModelScope.launch {
            settings.setPrivacyAccepted(0)
            onDone()
        }
    }
}

/**
 * 人物照片的单独同意：第一次把人物照片交给 AI（用照片生成模特、换上自己的照片、生成试穿图）之前弹出说明，
 * 同意后不再询问。返回的函数包装一个操作：已同意时直接执行，否则先弹窗，同意后再执行。
 */
@Composable
fun rememberPortraitConsent(): (() -> Unit) -> Unit {
    val viewModel: PrivacyViewModel = hiltViewModel()
    val granted by viewModel.portraitConsent.collectAsStateWithLifecycle()
    var pending by remember { mutableStateOf<(() -> Unit)?>(null) }
    pending?.let { action ->
        AppDialog(
            onDismissRequest = { pending = null },
            title = stringResource(R.string.portrait_consent_title),
            confirmText = stringResource(R.string.portrait_consent_agree),
            onConfirm = {
                viewModel.grantPortraitConsent()
                pending = null
                action()
            },
        ) {
            Text(
                stringResource(R.string.portrait_consent_message),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.heightIn(max = 360.dp).verticalScroll(rememberScrollState()),
            )
        }
    }
    return { action -> if (granted == true) action() else pending = action }
}
