package io.github.nix18.wardrobe.ui.settings.ai

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.nix18.wardrobe.R
import io.github.nix18.wardrobe.core.ai.BundleCapability
import io.github.nix18.wardrobe.core.ai.SmartKeyExtractor
import io.github.nix18.wardrobe.core.ai.WizardBundle
import io.github.nix18.wardrobe.core.ai.WizardBundles
import io.github.nix18.wardrobe.ui.components.AppBottomSheet
import io.github.nix18.wardrobe.ui.components.AppDialog
import io.github.nix18.wardrobe.ui.components.AppIcon
import io.github.nix18.wardrobe.ui.components.AppTextField
import io.github.nix18.wardrobe.ui.components.NoticeCard
import io.github.nix18.wardrobe.ui.components.atelier.RongrongCatAvatar
import io.github.nix18.wardrobe.ui.components.atelier.RongrongMood
import io.github.nix18.wardrobe.ui.components.atelier.SafePeriodicMotionEffect
import io.github.nix18.wardrobe.ui.components.atelier.atelierFrame
import io.github.nix18.wardrobe.ui.components.atelier.drawSparkleMotif
import io.github.nix18.wardrobe.ui.theme.extraColors
import kotlin.math.PI
import kotlin.math.sin

sealed interface BundleActivationState {
    data object Idle : BundleActivationState
    data object Verifying : BundleActivationState
    data class Celebrated(
        val bundleId: String,
        val createdNames: List<String>,
        val latencyMs: Long,
        val untaggedCount: Int,
    ) : BundleActivationState
    data class GentleFailure(
        val kind: FailureKind,
        val rawDetail: String,
        val actionUrl: String? = null,
    ) : BundleActivationState
}

enum class FailureKind {
    AUTH,
    MODEL_NOT_OPEN,
    NETWORK,
    OTHER,
}

@Composable
internal fun bundleTitle(id: String): String = when (id) {
    "doubao_all" -> stringResource(R.string.v2_bundle_doubao_title)
    "qwen_all" -> stringResource(R.string.v2_bundle_qwen_title)
    "gemini_all" -> stringResource(R.string.v2_bundle_gemini_title)
    "zhipu_free" -> stringResource(R.string.v2_bundle_zhipu_title)
    else -> stringResource(R.string.v2_bundle_silicon_title)
}

@Composable
private fun bundleBadge(id: String): String = when (id) {
    "doubao_all" -> stringResource(R.string.v2_bundle_doubao_badge)
    "qwen_all" -> stringResource(R.string.v2_bundle_qwen_badge)
    "gemini_all" -> stringResource(R.string.v2_bundle_gemini_badge)
    "zhipu_free" -> stringResource(R.string.v2_bundle_zhipu_badge)
    else -> stringResource(R.string.v2_bundle_silicon_badge)
}

@Composable
private fun bundleCost(id: String): String = when (id) {
    "doubao_all" -> stringResource(R.string.v2_bundle_doubao_cost)
    "qwen_all" -> stringResource(R.string.v2_bundle_qwen_cost)
    "gemini_all" -> stringResource(R.string.v2_bundle_gemini_cost)
    "zhipu_free" -> stringResource(R.string.v2_bundle_zhipu_cost)
    else -> stringResource(R.string.v2_bundle_silicon_cost)
}

/**
 * 面向非技术用户的山茶花水彩风 AI 套装卡片墙：
 * 用图标能力胶囊替代冗长段落描述，点开即见可视化控制台点击样例图。
 * @param showEmptyAnchor 为 true 时在头部展示 [R.string.provider_empty_title]（“还没有 AI 服务”），
 *   100% 兼容自动化冒烟测试断言。
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiConciergeCatalog(
    showEmptyAnchor: Boolean,
    onPickBundle: (WizardBundle) -> Unit,
    onManualSetup: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extra = MaterialTheme.extraColors
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .atelierFrame(color = extra.starAmber.copy(alpha = 0.36f), inset = 5.dp, cornerRadius = 17.dp),
            shape = RoundedCornerShape(22.dp),
            color = extra.card,
            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Image(
                    painter = painterResource(R.drawable.ill_camellia_key),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(64.dp, 64.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .border(0.8.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp)),
                )
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    if (showEmptyAnchor) {
                        Text(
                            text = stringResource(R.string.provider_empty_title),
                            style = MaterialTheme.typography.labelMedium,
                            color = extra.brand,
                        )
                    }
                    Text(
                        text = stringResource(R.string.v2_wizard_header_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = stringResource(R.string.v2_wizard_header_sub),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        WizardBundles.all.forEachIndexed { idx, bundle ->
            val isAllInOne = bundle.capability == BundleCapability.ALL_IN_ONE
            val badgeBg = if (isAllInOne) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.tertiaryContainer
            val badgeFg = if (isAllInOne) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onTertiaryContainer

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .clickable(role = Role.Button) { onPickBundle(bundle) },
                shape = RoundedCornerShape(20.dp),
                color = extra.card,
                border = if (idx == 0) {
                    BorderStroke(1.3.dp, extra.brand.copy(alpha = 0.55f))
                } else {
                    BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant)
                },
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(badgeBg.copy(alpha = 0.78f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            AppIcon(
                                if (isAllInOne) R.drawable.ic_camellia_blossom else R.drawable.ic_key_vintage,
                                null,
                                tint = badgeFg,
                                size = 16.dp,
                            )
                        }
                        Spacer(Modifier.width(9.dp))
                        Text(
                            text = bundleTitle(bundle.id),
                            style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.sp),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(Modifier.width(6.dp))
                        Surface(shape = CircleShape, color = badgeBg, contentColor = badgeFg) {
                            Text(
                                text = bundleBadge(bundle.id),
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.5.dp),
                            )
                        }
                        Spacer(Modifier.width(4.dp))
                        AppIcon(
                            R.drawable.ic_chevron_right,
                            null,
                            tint = MaterialTheme.colorScheme.outline,
                            size = 18.dp,
                        )
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        CapabilityChip(R.drawable.ic_photo_camera, stringResource(R.string.v2_cap_tagging))
                        CapabilityChip(R.drawable.ic_sparkle, stringResource(R.string.v2_cap_stylist))
                        if (isAllInOne) {
                            CapabilityChip(R.drawable.ic_mannequin, stringResource(R.string.v2_cap_tryon), highlighted = true)
                        }
                    }

                    Text(
                        text = bundleCost(bundle.id),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        TextButton(
            onClick = onManualSetup,
            modifier = Modifier.align(Alignment.CenterHorizontally),
        ) {
            AppIcon(R.drawable.ic_tune, null, size = 15.dp, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.width(5.dp))
            Text(
                text = stringResource(R.string.v2_wizard_manual_entry),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun CapabilityChip(
    @DrawableRes icon: Int,
    label: String,
    highlighted: Boolean = false,
) {
    val extra = MaterialTheme.extraColors
    val bg = if (highlighted) extra.watercolorBlush.copy(alpha = 0.65f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f)
    val fg = if (highlighted) extra.brand else MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(bg)
            .padding(horizontal = 8.dp, vertical = 3.5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppIcon(icon, null, tint = fg, size = 12.5.dp)
        Spacer(Modifier.width(4.dp))
        Text(label, fontSize = 11.sp, lineHeight = 14.sp, color = fg, fontWeight = FontWeight.Medium)
    }
}

/**
 * 傻瓜式可视化样例图引导 + 智能剪贴板粘贴 + 一键多角色配置底部弹层。
 */
@Composable
fun BundleKeyActivationSheet(
    bundle: WizardBundle,
    activationState: BundleActivationState,
    onSwitchBundle: (WizardBundle) -> Unit,
    onActivate: (WizardBundle, String) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val extra = MaterialTheme.extraColors
    var rawKey by rememberSaveable(bundle.id) { mutableStateOf("") }
    var keyVisible by rememberSaveable { mutableStateOf(false) }

    val parsed = remember(rawKey, bundle) { SmartKeyExtractor.parse(rawKey, bundle) }
    val verifying = activationState == BundleActivationState.Verifying

    AppBottomSheet(
        onDismissRequest = { if (!verifying) onDismiss() },
        title = bundleTitle(bundle.id),
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, bottom = 22.dp),
            verticalArrangement = Arrangement.spacedBy(11.dp),
        ) {
            // 1. 傻瓜式可视化控制台样例图指引
            ProviderVisualStepGuide(
                bundle = bundle,
                onOpenUrl = { url -> openExternalUrl(context, url) },
            )

            // 2. Step 3 贴回钥匙输入框 + 一键粘贴胶囊
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = extra.card,
                border = BorderStroke(0.9.dp, extra.brand.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        StepNumberBadge(number = "3")
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.v2_wizard_step3_title),
                            style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.5.sp),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    AppTextField(
                        value = rawKey,
                        onValueChange = { rawKey = it },
                        placeholder = { Text(bundleKeyPlaceholder(bundle.id)) },
                        singleLine = true,
                        enabled = !verifying,
                        visualTransformation = if (keyVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .clickable(enabled = !verifying) {
                                            readClipboardText(context)?.let { clip ->
                                                rawKey = SmartKeyExtractor.parse(clip, bundle).extractedKey.ifBlank { clip.trim() }
                                            }
                                        },
                                ) {
                                    Text(
                                        text = stringResource(R.string.v2_wizard_paste_btn),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    )
                                }
                                IconButton(onClick = { keyVisible = !keyVisible }) {
                                    AppIcon(
                                        if (keyVisible) R.drawable.ic_visibility_off else R.drawable.ic_visibility,
                                        null,
                                        size = 18.dp,
                                    )
                                }
                            }
                        },
                        supportingText = { Text(stringResource(R.string.provider_key_hint)) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            // 3. 贴错平台钥匙时的温柔智能反推提示
            parsed.suggestedBundle?.let { suggested ->
                if (rawKey.isNotBlank() && suggested.id != bundle.id) {
                    val suggestedName = bundleTitle(suggested.id)
                    NoticeCard(
                        text = stringResource(R.string.v2_wizard_cross_hint, suggestedName),
                        icon = R.drawable.ic_camellia_blossom,
                        action = {
                            TextButton(
                                onClick = {
                                    onSwitchBundle(suggested)
                                    onActivate(suggested, parsed.extractedKey)
                                },
                            ) {
                                Text(stringResource(R.string.v2_wizard_cross_switch))
                            }
                        },
                    )
                }
            }

            // 4. 失败时的大白话温柔指引
            if (activationState is BundleActivationState.GentleFailure) {
                val (errTitle, errBody) = when (activationState.kind) {
                    FailureKind.AUTH -> stringResource(R.string.v2_wizard_err_auth_title) to stringResource(R.string.v2_wizard_err_auth_body)
                    FailureKind.MODEL_NOT_OPEN -> stringResource(R.string.v2_wizard_err_model_title) to activationState.rawDetail
                    FailureKind.NETWORK -> stringResource(R.string.v2_wizard_err_net_title) to activationState.rawDetail
                    FailureKind.OTHER -> activationState.rawDetail to ""
                }
                NoticeCard(
                    text = if (errBody.isNotBlank()) "$errTitle\n$errBody" else errTitle,
                    icon = R.drawable.ic_info,
                    isError = true,
                    action = activationState.actionUrl?.let { url ->
                        {
                            TextButton(onClick = { openExternalUrl(context, url) }) {
                                Text(stringResource(R.string.v2_wizard_step1_activate_models))
                            }
                        }
                    },
                )
            }

            // 5. 一键点亮主按钮
            Button(
                onClick = { onActivate(bundle, parsed.extractedKey.ifBlank { rawKey.trim() }) },
                enabled = rawKey.isNotBlank() && !verifying,
                colors = ButtonDefaults.buttonColors(containerColor = extra.brand),
                shape = CircleShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
            ) {
                if (verifying) {
                    CircularProgressIndicator(
                        Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.v2_wizard_verifying))
                } else {
                    AppIcon(R.drawable.ic_camellia_blossom, null, size = 18.dp)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.v2_wizard_activate_btn), fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

private fun bundleKeyPlaceholder(id: String): String = when (id) {
    "doubao_all" -> "ark-... / xxxxxxxx-xxxx-..."
    "gemini_all" -> "AIzaSy..."
    "zhipu_free" -> "xxxxxx.xxxxxx"
    else -> "sk-..."
}

/**
 * 针对每个平台真实网页布局绘制的「傻瓜式样例图分步卡片」：
 * 把网页里的关键入口、容易踩坑的切换标签（如智谱手机号登录/标准 Key、火山开通管理、百炼手机桌面版/仅显示一次）
 * 画成迷你可视化示意图，标出山茶花粉高亮点击框与 👆 指示。
 */
@Composable
private fun ProviderVisualStepGuide(
    bundle: WizardBundle,
    onOpenUrl: (String) -> Unit,
) {
    val extra = MaterialTheme.extraColors
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .atelierFrame(color = extra.starAmber.copy(alpha = 0.38f), inset = 4.dp, cornerRadius = 15.dp),
        shape = RoundedCornerShape(20.dp),
        color = extra.starAmberSoft.copy(alpha = 0.45f),
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(R.drawable.ill_camellia_key),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .border(0.7.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(10.dp)),
                )
                Spacer(Modifier.width(9.dp))
                Text(
                    text = stringResource(R.string.v2_wizard_visual_title),
                    style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.5.sp),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                bundle.docUrl?.let { doc ->
                    TextButton(
                        onClick = { onOpenUrl(doc) },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        modifier = Modifier.heightIn(min = 30.dp),
                    ) {
                        Text(stringResource(R.string.v2_wizard_doc_btn), fontSize = 11.5.sp)
                    }
                }
            }

            when (bundle.id) {
                "doubao_all" -> {
                    VisualMockupStepCard(
                        number = "1",
                        title = stringResource(R.string.v2_mock_doubao_s1_title),
                        siteHost = "console.volcengine.com",
                        actionLabel = stringResource(R.string.v2_wizard_step1_open),
                        onAction = { onOpenUrl(bundle.apiKeyUrl) },
                    ) {
                        MockTipLine(stringResource(R.string.v2_mock_doubao_s1_tip))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            MockNeutralChip("API Key")
                            Text("→", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                            MockTargetButton(stringResource(R.string.v2_mock_doubao_s1_btn))
                            Text("→", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                            MockNeutralChip(stringResource(R.string.v2_mock_copy_chip))
                        }
                    }
                    VisualMockupStepCard(
                        number = "2",
                        title = stringResource(R.string.v2_mock_doubao_s2_title),
                        siteHost = "openManagement",
                        actionLabel = stringResource(R.string.v2_wizard_step1_activate_models),
                        onAction = { onOpenUrl(bundle.activationUrl ?: bundle.apiKeyUrl) },
                    ) {
                        Row(
                            Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                "Doubao Vision + Seedream",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f, fill = false),
                            )
                            Spacer(Modifier.width(6.dp))
                            MockTargetButton(stringResource(R.string.v2_mock_doubao_s2_btn))
                        }
                    }
                }

                "qwen_all" -> {
                    VisualMockupStepCard(
                        number = "1",
                        title = stringResource(R.string.v2_mock_qwen_s1_title),
                        siteHost = "bailian.console.aliyun.com",
                        actionLabel = stringResource(R.string.v2_wizard_step1_open),
                        onAction = { onOpenUrl(bundle.apiKeyUrl) },
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            MockNeutralChip("⋮")
                            Text("→", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                            MockTargetButton(stringResource(R.string.v2_mock_qwen_s1_btn))
                        }
                        MockTipLine(stringResource(R.string.v2_mock_qwen_s1_tip))
                    }
                    VisualMockupStepCard(
                        number = "2",
                        title = stringResource(R.string.v2_mock_qwen_s2_title),
                        siteHost = "API-KEY",
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            MockTargetButton(stringResource(R.string.v2_mock_qwen_s2_btn))
                            Text("→", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                            MockTargetButton("sk-... " + stringResource(R.string.v2_mock_copy_chip))
                        }
                        MockTipLine(stringResource(R.string.v2_mock_once_tip))
                    }
                }

                "zhipu_free" -> {
                    VisualMockupStepCard(
                        number = "1",
                        title = stringResource(R.string.v2_mock_zhipu_s1_title),
                        siteHost = "open.bigmodel.cn/apikey/platform",
                        actionLabel = stringResource(R.string.v2_wizard_step1_open),
                        onAction = { onOpenUrl(bundle.apiKeyUrl) },
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            MockAvoidChip("QR")
                            MockTargetButton(stringResource(R.string.v2_mock_zhipu_s1_btn))
                        }
                    }
                    VisualMockupStepCard(
                        number = "2",
                        title = stringResource(R.string.v2_mock_zhipu_s2_title),
                        siteHost = "API Keys",
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            MockTargetButton(stringResource(R.string.v2_mock_zhipu_s2_tab), showPointer = false)
                            MockAvoidChip("Coding Plan")
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            MockTargetButton(stringResource(R.string.v2_mock_zhipu_s2_btn))
                            Text("→", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                            MockNeutralChip(stringResource(R.string.v2_mock_copy_chip))
                        }
                    }
                }

                "siliconflow_starter" -> {
                    VisualMockupStepCard(
                        number = "1",
                        title = stringResource(R.string.v2_mock_silicon_s1_title),
                        siteHost = "cloud.siliconflow.cn/me/account/ak",
                        actionLabel = stringResource(R.string.v2_wizard_step1_open),
                        onAction = { onOpenUrl(bundle.apiKeyUrl) },
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            MockNeutralChip("+86 SMS")
                            Text("→", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                            MockTargetButton(stringResource(R.string.v2_mock_silicon_s1_btn), showPointer = false)
                        }
                    }
                    VisualMockupStepCard(
                        number = "2",
                        title = stringResource(R.string.v2_mock_silicon_s2_title),
                        siteHost = "API Key",
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            MockTargetButton(stringResource(R.string.v2_mock_silicon_s2_btn))
                            Text("→", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                            MockTargetButton("sk-... " + stringResource(R.string.v2_mock_copy_chip))
                        }
                        MockTipLine(stringResource(R.string.v2_mock_once_tip))
                    }
                }

                else -> {
                    VisualMockupStepCard(
                        number = "1",
                        title = stringResource(R.string.v2_mock_gemini_s1_title),
                        siteHost = "aistudio.google.com/apikey",
                        actionLabel = stringResource(R.string.v2_wizard_step1_open),
                        onAction = { onOpenUrl(bundle.apiKeyUrl) },
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            MockNeutralChip("🔑 Get API key")
                            Text("→", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                            MockTargetButton("Create API key")
                        }
                    }
                    VisualMockupStepCard(
                        number = "2",
                        title = stringResource(R.string.v2_mock_gemini_s2_title),
                        siteHost = "API Keys",
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            MockNeutralChip("AIzaSy••••")
                            Text("→", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                            MockTargetButton("Copy")
                        }
                        MockTipLine(stringResource(R.string.v2_mock_gemini_s2_tip))
                    }
                }
            }
        }
    }
}

@Composable
private fun StepNumberBadge(number: String) {
    val extra = MaterialTheme.extraColors
    Box(
        Modifier
            .size(22.dp)
            .clip(CircleShape)
            .background(extra.brand),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = number,
            color = MaterialTheme.colorScheme.onPrimary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

/**
 * 迷你网页样例图步骤卡：模拟浏览器顶栏圆点 + 高亮目标按钮示意 + 右侧一键跳转按钮。
 */
@Composable
private fun VisualMockupStepCard(
    number: String,
    title: String,
    siteHost: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    mockupContent: @Composable () -> Unit,
) {
    val extra = MaterialTheme.extraColors
    Surface(
        shape = RoundedCornerShape(15.dp),
        color = extra.card,
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                StepNumberBadge(number)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp, fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                if (actionLabel != null && onAction != null) {
                    FilledTonalButton(
                        onClick = onAction,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        ),
                        modifier = Modifier.heightIn(min = 30.dp),
                    ) {
                        Text(actionLabel, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.width(4.dp))
                        AppIcon(R.drawable.ic_open_external, null, size = 13.dp)
                    }
                }
            }

            // 迷你网页界面示意图画框
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(11.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                    .border(0.7.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(11.dp)),
            ) {
                // 迷你浏览器地址栏
                Row(
                    Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.7f))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Box(Modifier.size(5.5.dp).clip(CircleShape).background(extra.spriteBlush))
                    Box(Modifier.size(5.5.dp).clip(CircleShape).background(extra.starAmber))
                    Box(Modifier.size(5.5.dp).clip(CircleShape).background(MaterialTheme.colorScheme.tertiary.copy(alpha = 0.7f)))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = siteHost,
                        fontSize = 9.5.sp,
                        lineHeight = 12.sp,
                        color = MaterialTheme.colorScheme.outline,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Column(
                    Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    mockupContent()
                }
            }
        }
    }
}

@Composable
private fun MockTargetButton(text: String, showPointer: Boolean = true) {
    val extra = MaterialTheme.extraColors
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = extra.brand,
        border = BorderStroke(1.2.dp, extra.brand),
    ) {
        Row(
            Modifier.padding(horizontal = 8.dp, vertical = 3.5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = if (showPointer) "$text 👆" else text,
                fontSize = 11.sp,
                lineHeight = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun MockNeutralChip(text: String) {
    Surface(
        shape = RoundedCornerShape(7.dp),
        color = MaterialTheme.extraColors.card,
        border = BorderStroke(0.7.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Text(
            text = text,
            fontSize = 10.5.sp,
            lineHeight = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
        )
    }
}

@Composable
private fun MockAvoidChip(text: String) {
    Surface(
        shape = RoundedCornerShape(7.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f),
        border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Text(
            text = text,
            fontSize = 10.sp,
            lineHeight = 13.sp,
            color = MaterialTheme.colorScheme.outline,
            textDecoration = TextDecoration.LineThrough,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
        )
    }
}

@Composable
private fun MockTipLine(text: String) {
    Text(
        text = text,
        fontSize = 10.5.sp,
        lineHeight = 14.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

/**
 * 点亮成功时的撒花欢呼弹窗：纯 Compose Canvas 星芒纸屑飘落 + 一键为存量未识图衣物补齐标签。
 */
@Composable
fun SparkleCelebrationDialog(
    celebration: BundleActivationState.Celebrated,
    onDismiss: (tagExisting: Boolean) -> Unit,
) {
    val extra = MaterialTheme.extraColors
    var tagExisting by remember { mutableStateOf(celebration.untaggedCount > 0) }

    val fallAnim = remember { Animatable(0.35f) }
    SafePeriodicMotionEffect(key = celebration.bundleId) {
        fallAnim.animateTo(1.20f, tween(2000, easing = LinearEasing))
    }
    val fall = fallAnim.value

    AppDialog(
        onDismissRequest = { onDismiss(false) },
        title = stringResource(R.string.v2_wizard_success_title),
        confirmText = stringResource(R.string.action_done),
        onConfirm = { onDismiss(tagExisting) },
        dismissText = null,
    ) {
        Column(
            Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(84.dp),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(Modifier.matchParentSize()) {
                    val palette = listOf(extra.brand, extra.starAmber, Color(0xFF7FA389), extra.spriteBlush)
                    for (i in 0 until 18) {
                        val nx = ((i * 37) % 100) / 100f
                        val ny = ((fall + i * 0.13f) % 1f)
                        val x = size.width * nx + sin((fall * 2 * PI + i)).toFloat() * 8.dp.toPx()
                        val y = size.height * ny
                        val c = palette[i % palette.size]
                        if (i % 2 == 0) {
                            drawSparkleMotif(Offset(x, y), 4.2.dp.toPx(), c.copy(alpha = 0.85f))
                        } else {
                            drawCircle(c.copy(alpha = 0.75f), radius = 2.6.dp.toPx(), center = Offset(x, y))
                        }
                    }
                }
                RongrongCatAvatar(mood = RongrongMood.HEART, purring = true, size = 62.dp)
            }

            Text(
                text = stringResource(
                    R.string.v2_wizard_success_body,
                    celebration.createdNames.joinToString(" + "),
                    celebration.latencyMs,
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )

            if (celebration.untaggedCount > 0) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (tagExisting) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { tagExisting = !tagExisting },
                ) {
                    Row(
                        Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        AppIcon(
                            if (tagExisting) R.drawable.ic_check else R.drawable.ic_sparkle,
                            null,
                            tint = extra.brand,
                            size = 18.dp,
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.v2_wizard_tag_existing, celebration.untaggedCount),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }
    }
}

internal fun readClipboardText(context: Context): String? {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return null
    val clip: ClipData = cm.primaryClip ?: return null
    if (clip.itemCount <= 0) return null
    return clip.getItemAt(0).coerceToText(context)?.toString()?.takeIf { it.isNotBlank() }
}

private fun openExternalUrl(context: Context, url: String) {
    runCatching {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}
