package io.github.nix18.wardrobe.ui.settings.ai

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
private fun bundleDesc(id: String): String = when (id) {
    "doubao_all" -> stringResource(R.string.v2_bundle_doubao_desc)
    "qwen_all" -> stringResource(R.string.v2_bundle_qwen_desc)
    "gemini_all" -> stringResource(R.string.v2_bundle_gemini_desc)
    "zhipu_free" -> stringResource(R.string.v2_bundle_zhipu_desc)
    else -> stringResource(R.string.v2_bundle_silicon_desc)
}

@Composable
private fun bundleCost(id: String): String = when (id) {
    "doubao_all" -> stringResource(R.string.v2_bundle_doubao_cost)
    "qwen_all" -> stringResource(R.string.v2_bundle_qwen_cost)
    "gemini_all" -> stringResource(R.string.v2_bundle_gemini_cost)
    "zhipu_free" -> stringResource(R.string.v2_bundle_zhipu_cost)
    else -> stringResource(R.string.v2_bundle_silicon_cost)
}

@Composable
private fun bundleSteps(id: String): String = when (id) {
    "doubao_all" -> stringResource(R.string.v2_bundle_doubao_steps)
    "qwen_all" -> stringResource(R.string.v2_bundle_qwen_steps)
    "gemini_all" -> stringResource(R.string.v2_bundle_gemini_steps)
    "zhipu_free" -> stringResource(R.string.v2_bundle_zhipu_steps)
    else -> stringResource(R.string.v2_bundle_silicon_steps)
}

/**
 * 面向非技术女性用户的可视化 AI 套装推荐卡片墙。
 * @param showEmptyAnchor 为 true 时在头部展示 [R.string.provider_empty_title]（“还没有 AI 服务”），
 *   既做亲切的空状态提示，又 100% 兼容自动化冒烟测试断言。
 */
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
        // 水彩手帐欢迎说明卡
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .atelierFrame(color = extra.starAmber.copy(alpha = 0.36f), inset = 5.dp, cornerRadius = 17.dp),
            shape = RoundedCornerShape(22.dp),
            color = extra.card,
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Image(
                    painter = painterResource(R.drawable.ill_cat_star),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(66.dp, 56.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .border(0.8.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp)),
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

        // 5 张顺眼好懂的魔法助手套餐卡
        WizardBundles.all.forEachIndexed { idx, bundle ->
            val isAllInOne = bundle.capability == BundleCapability.ALL_IN_ONE
            val badgeBg = if (isAllInOne) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.tertiaryContainer
            val badgeFg = if (isAllInOne) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onTertiaryContainer

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(role = Role.Button) { onPickBundle(bundle) },
                shape = RoundedCornerShape(18.dp),
                color = extra.card,
                border = if (idx == 0) {
                    androidx.compose.foundation.BorderStroke(1.2.dp, extra.brand.copy(alpha = 0.55f))
                } else {
                    androidx.compose.foundation.BorderStroke(0.7.dp, MaterialTheme.colorScheme.outlineVariant)
                },
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (isAllInOne) "✨ " + bundleTitle(bundle.id) else "🌿 " + bundleTitle(bundle.id),
                            style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.sp),
                            modifier = Modifier.weight(1f),
                        )
                        AppIcon(
                            R.drawable.ic_chevron_right,
                            null,
                            tint = MaterialTheme.colorScheme.outline,
                            size = 18.dp,
                        )
                    }
                    Surface(shape = CircleShape, color = badgeBg, contentColor = badgeFg) {
                        Text(
                            text = bundleBadge(bundle.id),
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                        )
                    }
                    Text(
                        text = bundleDesc(bundle.id),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "💡 " + bundleCost(bundle.id),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // 底部极客手动配置入口
        TextButton(
            onClick = onManualSetup,
            modifier = Modifier.align(Alignment.CenterHorizontally),
        ) {
            Text(
                text = stringResource(R.string.v2_wizard_manual_entry),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/**
 * Step 2 保姆级三步领钥匙小抄 + 智能剪贴板粘贴 + 一键双配/三配底部弹层。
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
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // 1. 保姆级 3 步领钥匙小抄卡片
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .atelierFrame(color = extra.starAmber.copy(alpha = 0.4f), inset = 4.dp, cornerRadius = 14.dp),
                shape = RoundedCornerShape(18.dp),
                color = extra.starAmberSoft.copy(alpha = 0.55f),
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RongrongCatAvatar(mood = RongrongMood.STYLING, size = 40.dp)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = bundleSteps(bundle.id),
                            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedButton(
                            onClick = { openExternalUrl(context, bundle.apiKeyUrl) },
                            modifier = Modifier.heightIn(min = 38.dp),
                        ) {
                            Text(stringResource(R.string.v2_wizard_step1_open), fontSize = 13.sp)
                        }
                        bundle.activationUrl?.let { actUrl ->
                            TextButton(
                                onClick = { openExternalUrl(context, actUrl) },
                                modifier = Modifier.heightIn(min = 38.dp),
                            ) {
                                Text(stringResource(R.string.v2_wizard_step1_activate_models), fontSize = 12.5.sp)
                            }
                        }
                    }
                }
            }

            // 2. 钥匙输入框 + 一键从剪贴板智能粘贴按钮
            AppTextField(
                value = rawKey,
                onValueChange = { rawKey = it },
                label = { Text(stringResource(R.string.v2_wizard_key_label)) },
                placeholder = { Text("sk-... / AIzaSy... / ark-...") },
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
                                size = 19.dp,
                            )
                        }
                    }
                },
                supportingText = { Text(stringResource(R.string.provider_key_hint)) },
                modifier = Modifier.fillMaxWidth(),
            )

            // 3. 贴错平台钥匙时的温柔智能反推提示
            parsed.suggestedBundle?.let { suggested ->
                if (rawKey.isNotBlank() && suggested.id != bundle.id) {
                    val suggestedName = bundleTitle(suggested.id)
                    NoticeCard(
                        text = stringResource(R.string.v2_wizard_cross_hint, suggestedName),
                        icon = R.drawable.ic_sparkle,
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
                    AppIcon(R.drawable.ic_sparkle, null, size = 18.dp)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.v2_wizard_activate_btn), fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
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

    val transition = rememberInfiniteTransition(label = "confetti")
    val fall by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "confetti-fall",
    )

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
