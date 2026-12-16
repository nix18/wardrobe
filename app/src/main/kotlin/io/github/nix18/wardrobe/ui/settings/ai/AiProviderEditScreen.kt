package io.github.nix18.wardrobe.ui.settings.ai

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import io.github.nix18.wardrobe.R
import io.github.nix18.wardrobe.core.ai.ProviderPresets
import io.github.nix18.wardrobe.core.model.AiProviderConfig
import io.github.nix18.wardrobe.core.model.ApiFormat
import io.github.nix18.wardrobe.core.model.AuthStyle
import io.github.nix18.wardrobe.core.model.ModelFamily
import io.github.nix18.wardrobe.ui.components.AppBottomSheet
import io.github.nix18.wardrobe.ui.components.AppIcon
import io.github.nix18.wardrobe.ui.components.AppTextField
import io.github.nix18.wardrobe.ui.components.FormBlock
import io.github.nix18.wardrobe.ui.components.FormCard
import io.github.nix18.wardrobe.ui.components.FormSwitchRow
import io.github.nix18.wardrobe.ui.components.FormValueRow
import io.github.nix18.wardrobe.ui.components.LoadingBox
import io.github.nix18.wardrobe.ui.components.NoticeCard
import io.github.nix18.wardrobe.ui.components.PillSearchField
import io.github.nix18.wardrobe.ui.components.SegmentedChoice
import io.github.nix18.wardrobe.ui.components.SelectField
import io.github.nix18.wardrobe.ui.components.SubPageTopBar
import io.github.nix18.wardrobe.ui.components.TopBarPillButton
import io.github.nix18.wardrobe.ui.components.localizedLabel

/**
 * 服务商详细编辑页（去工科化双层渐进披露）：
 * - 第一层主卡片仅展示 4 项人话核心项（用途切换、预设、名称与一键粘贴钥匙、模型）；
 * - 第二层「高级自定义参数」默认优雅折叠（当 Base URL 为空或存在校验错误时智能自动展开），
 *   100% 保留原有极客参数与所有底层契约。
 */
@Composable
fun AiProviderEditScreen(onBack: () -> Unit, viewModel: AiProviderEditViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val context = LocalContext.current
    var showModels by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { viewModel.events.collect { if (it == ProviderEditEvent.Saved) onBack() } }
    LaunchedEffect(state.message, state.modelsError) {
        (state.message ?: state.modelsError)?.let {
            snackbar.showSnackbar(it)
            viewModel.consumeMessage()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            SubPageTopBar(
                title = stringResource(if (state.isNew) R.string.provider_add else R.string.provider_edit),
                onBack = onBack,
                actions = {
                    TopBarPillButton(
                        text = stringResource(R.string.action_save),
                        onClick = viewModel::save,
                        enabled = state.canSave && !state.saving,
                    )
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        if (state.loading) {
            LoadingBox(Modifier.padding(padding))
            return@Scaffold
        }
        val form = state.form
        var showPresets by remember { mutableStateOf(false) }
        val needsCustomUrl = form.baseUrl.isBlank() || state.urlError != null || state.insecureUrl || state.extraBodyError != null
        var geekExpanded by rememberSaveable { mutableStateOf(false) }
        val showGeek = geekExpanded || needsCustomUrl

        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(top = 4.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            val imageKind = form.format.generatesImages
            val chatLabel = stringResource(R.string.provider_section_chat)
            val imageLabel = stringResource(R.string.provider_section_image)
            val matchedPreset = ProviderPresets.all.firstOrNull {
                it.id != "custom" && it.baseUrl == form.baseUrl && it.format == form.format
            }

            FormCard(footer = if (imageKind) stringResource(R.string.provider_image_hint) else null) {
                SegmentedChoice(
                    options = listOf(false, true),
                    selected = imageKind,
                    label = { if (it) imageLabel else chatLabel },
                    onSelect = viewModel::setImageKind,
                )
                FormValueRow(
                    label = stringResource(R.string.provider_preset_label),
                    value = matchedPreset?.name,
                    placeholder = stringResource(R.string.provider_preset),
                    onClick = { showPresets = true },
                )
                AppTextField(
                    value = form.name,
                    onValueChange = { v -> viewModel.update { it.copy(name = v) } },
                    label = { Text(stringResource(R.string.provider_name)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                var keyVisible by rememberSaveable { mutableStateOf(false) }
                AppTextField(
                    value = form.apiKey,
                    onValueChange = { v -> viewModel.update { it.copy(apiKey = v) } },
                    label = { Text("API Key") },
                    singleLine = true,
                    visualTransformation = if (keyVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable {
                                        readClipboardText(context)?.let { clip ->
                                            viewModel.update { it.copy(apiKey = clip.trim()) }
                                        }
                                    },
                            ) {
                                Text(
                                    stringResource(R.string.v2_wizard_paste_btn),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                )
                            }
                            IconButton(onClick = { keyVisible = !keyVisible }) {
                                AppIcon(if (keyVisible) R.drawable.ic_visibility_off else R.drawable.ic_visibility, null, size = 20.dp)
                            }
                        }
                    },
                    supportingText = { Text(stringResource(R.string.provider_key_hint)) },
                    modifier = Modifier.fillMaxWidth(),
                )
                AppTextField(
                    value = form.model,
                    onValueChange = { v -> viewModel.update { it.copy(model = v) } },
                    label = { Text(stringResource(R.string.provider_model)) },
                    singleLine = true,
                    trailingIcon = {
                        if (state.fetchingModels) {
                            CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                        } else {
                            IconButton(onClick = {
                                showModels = true
                                if (state.models == null) viewModel.fetchModels()
                            }) { AppIcon(R.drawable.ic_list, stringResource(R.string.provider_fetch_models), size = 20.dp) }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            state.presetNote?.let { NoticeCard(text = it, onCanvas = true, modifier = Modifier.padding(horizontal = 12.dp)) }

            // 默认折叠的极客舱：收拢协议格式、Base URL、JSON 模式、温度、并发等 12 项底层参数
            FormCard {
                FormValueRow(
                    label = stringResource(R.string.provider_advanced),
                    value = null,
                    placeholder = stringResource(R.string.v2_wizard_geek_accordion),
                    onClick = { geekExpanded = !showGeek },
                    trailing = {
                        AppIcon(
                            if (showGeek) R.drawable.ic_expand_less else R.drawable.ic_expand_more,
                            null,
                            tint = MaterialTheme.colorScheme.outline,
                            size = 18.dp,
                        )
                    },
                )
                AnimatedVisibility(showGeek) {
                    Column {
                        SelectField(
                            label = stringResource(R.string.provider_format),
                            value = form.format,
                            options = if (imageKind) ApiFormat.imageFormats else ApiFormat.chatFormats,
                            optionLabel = { it.label },
                            onSelect = { f -> viewModel.update { it.copy(format = f) } },
                            supportingText = form.format.description,
                        )
                        AppTextField(
                            value = form.baseUrl,
                            onValueChange = { v -> viewModel.update { it.copy(baseUrl = v) } },
                            label = { Text("Base URL") },
                            placeholder = { Text("https://api.example.com/v1") },
                            singleLine = true,
                            isError = state.urlError != null,
                            supportingText = {
                                Text(
                                    state.urlError ?: state.endpointPreview?.let { stringResource(R.string.provider_endpoint_preview, it) }
                                        ?: stringResource(R.string.provider_url_hint),
                                )
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        val autoFamilyLabel = stringResource(R.string.provider_family_auto, state.detectedFamily.localizedLabel())
                        SelectField(
                            label = stringResource(R.string.provider_family),
                            value = form.family,
                            options = listOf<ModelFamily?>(null) + ModelFamily.entries,
                            optionLabel = { it?.localizedLabel() ?: autoFamilyLabel },
                            onSelect = { f -> viewModel.update { it.copy(family = f) } },
                            supportingText = stringResource(R.string.provider_family_hint),
                        )
                        if (!imageKind) {
                            FormSwitchRow(
                                label = stringResource(R.string.provider_vision_switch),
                                description = stringResource(R.string.provider_vision_hint),
                                checked = form.supportsVision,
                                onCheckedChange = { v -> viewModel.update { it.copy(supportsVision = v) } },
                            )
                            FormSwitchRow(
                                label = stringResource(R.string.provider_json_switch),
                                description = stringResource(R.string.provider_json_hint),
                                checked = form.jsonMode,
                                onCheckedChange = { v -> viewModel.update { it.copy(jsonMode = v) } },
                            )
                            FormBlock(label = stringResource(R.string.provider_image_size)) {
                                SegmentedChoice(
                                    options = listOf(768, 1024, 1536),
                                    selected = form.imageMaxSide,
                                    label = { "${it}px" },
                                    onSelect = { s -> viewModel.update { it.copy(imageMaxSide = s) } },
                                )
                            }
                            AppTextField(
                                value = form.temperature,
                                onValueChange = { v -> viewModel.update { it.copy(temperature = v) } },
                                label = { Text(stringResource(R.string.provider_temperature)) },
                                placeholder = { Text(stringResource(R.string.provider_default_value)) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.fillMaxWidth(),
                            )
                            AppTextField(
                                value = form.maxTokens,
                                onValueChange = { v -> viewModel.update { it.copy(maxTokens = v) } },
                                label = { Text(stringResource(R.string.provider_max_tokens)) },
                                placeholder = { Text(stringResource(R.string.provider_default_value)) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                        val defaultRetries = AiProviderConfig.defaultMaxRetries(form.format)
                        val defaultLabel = stringResource(R.string.provider_retries_default, defaultRetries)
                        FormBlock(label = stringResource(R.string.provider_concurrency)) {
                            SegmentedChoice(
                                options = listOf(1, 2, 3, 4, 6, 8),
                                selected = form.maxConcurrency.coerceIn(1, AiProviderConfig.MAX_CONCURRENCY),
                                label = { "$it" },
                                onSelect = { n -> viewModel.update { it.copy(maxConcurrency = n) } },
                            )
                        }
                        FormBlock(label = stringResource(R.string.provider_retries)) {
                            SegmentedChoice(
                                options = listOf<Int?>(null, 0, 1, 2, 3, 5),
                                selected = form.maxRetries,
                                label = { it?.toString() ?: defaultLabel },
                                onSelect = { n -> viewModel.update { it.copy(maxRetries = n) } },
                            )
                        }
                        FormSwitchRow(
                            label = stringResource(R.string.provider_retry_timeout),
                            description = stringResource(if (imageKind) R.string.provider_retry_timeout_image_hint else R.string.provider_retry_timeout_hint),
                            checked = form.retryOnTimeout ?: !imageKind,
                            onCheckedChange = { v -> viewModel.update { it.copy(retryOnTimeout = v) } },
                        )
                        SelectField(
                            label = stringResource(R.string.provider_auth_style),
                            value = form.authStyle,
                            options = AuthStyle.entries,
                            optionLabel = { it.label },
                            onSelect = { a -> viewModel.update { it.copy(authStyle = a) } },
                        )
                        AppTextField(
                            value = form.timeoutSeconds,
                            onValueChange = { v -> viewModel.update { it.copy(timeoutSeconds = v) } },
                            label = { Text(stringResource(R.string.provider_timeout)) },
                            supportingText = {
                                Text(
                                    stringResource(
                                        if (form.format.generatesImages) R.string.provider_timeout_image_hint else R.string.provider_timeout_hint,
                                    ),
                                )
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        AppTextField(
                            value = form.extraHeaders,
                            onValueChange = { v -> viewModel.update { it.copy(extraHeaders = v) } },
                            label = { Text(stringResource(R.string.provider_extra_headers)) },
                            placeholder = { Text("X-Title: Wardrobe") },
                            minLines = 2,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        AppTextField(
                            value = form.extraBody,
                            onValueChange = { v -> viewModel.update { it.copy(extraBody = v) } },
                            label = { Text(stringResource(R.string.provider_extra_body)) },
                            placeholder = { Text("{\"enable_thinking\": false}") },
                            isError = state.extraBodyError != null,
                            supportingText = { Text(state.extraBodyError ?: stringResource(R.string.provider_extra_body_hint)) },
                            minLines = 3,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }

            if (state.insecureUrl) {
                NoticeCard(
                    text = stringResource(R.string.provider_insecure_url),
                    icon = R.drawable.ic_warning,
                    isError = true,
                    modifier = Modifier.padding(horizontal = 12.dp),
                )
            }

            Row(
                Modifier.padding(horizontal = 12.dp).padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = viewModel::test,
                    enabled = !state.testing && state.canSave,
                    shape = CircleShape,
                    modifier = Modifier.weight(1f).heightIn(min = 46.dp),
                ) {
                    if (state.testing) {
                        CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                    }
                    Text(stringResource(if (imageKind) R.string.provider_test_image else R.string.provider_test))
                }
                Button(
                    onClick = viewModel::save,
                    enabled = state.canSave && !state.saving,
                    shape = CircleShape,
                    modifier = Modifier.weight(1f).heightIn(min = 46.dp),
                ) {
                    Text(stringResource(R.string.action_save), fontWeight = FontWeight.SemiBold)
                }
            }
            Column(Modifier.padding(horizontal = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (imageKind && state.testResult == null) {
                    Text(
                        stringResource(R.string.provider_test_image_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                when (val result = state.testResult) {
                    is TestResult.Success -> NoticeCard(
                        text = stringResource(
                            R.string.provider_test_ok,
                            result.latencyMs,
                            result.reply.ifBlank { stringResource(R.string.provider_empty_reply) },
                        ),
                        icon = R.drawable.ic_done_all,
                        onCanvas = true,
                    )
                    is TestResult.ImageSuccess -> {
                        NoticeCard(text = stringResource(R.string.provider_test_image_ok, result.latencyMs), icon = R.drawable.ic_done_all, onCanvas = true)
                        AsyncImage(
                            model = result.image,
                            contentDescription = null,
                            modifier = Modifier.size(160.dp).clip(MaterialTheme.shapes.medium),
                        )
                    }
                    is TestResult.Failure -> NoticeCard(text = result.message, icon = R.drawable.ic_error, isError = true)
                    null -> Unit
                }
            }
        }
        if (showPresets) {
            PresetSheet(image = form.format.generatesImages, onPick = viewModel::applyPreset, onDismiss = { showPresets = false })
        }
    }

    if (showModels) {
        ModelPickerSheet(
            models = state.models.orEmpty(),
            loading = state.fetchingModels,
            onRefresh = viewModel::fetchModels,
            onPick = { m -> viewModel.update { it.copy(model = m) }; showModels = false },
            onDismiss = { showModels = false },
        )
    }
}

@Composable
private fun PresetSheet(image: Boolean, onPick: (io.github.nix18.wardrobe.core.ai.ProviderPreset) -> Unit, onDismiss: () -> Unit) {
    AppBottomSheet(onDismissRequest = onDismiss, title = stringResource(R.string.provider_preset)) {
        LazyColumn(Modifier.heightIn(max = 520.dp)) {
            items(ProviderPresets.all.filter { it.generatesImages == image || it.id == "custom" }, key = { it.id }) { preset ->
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clickable { onPick(preset); onDismiss() }
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                ) {
                    Text(preset.name, style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp))
                    if (preset.baseUrl.isNotBlank()) {
                        Text(preset.baseUrl, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                HorizontalDivider(Modifier.padding(start = 20.dp), thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun ModelPickerSheet(
    models: List<String>,
    loading: Boolean,
    onRefresh: () -> Unit,
    onPick: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var filter by remember { mutableStateOf("") }
    AppBottomSheet(onDismissRequest = onDismiss, title = stringResource(R.string.provider_pick_model)) {
        Row(Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            PillSearchField(
                value = filter,
                onValueChange = { filter = it },
                placeholder = stringResource(R.string.provider_filter_models),
                leading = { AppIcon(R.drawable.ic_search, null, tint = MaterialTheme.colorScheme.outline, size = 18.dp) },
                modifier = Modifier.weight(1f),
            )
            TextButton(onClick = onRefresh, enabled = !loading) { Text(stringResource(R.string.provider_fetch_models)) }
        }
        if (loading) {
            Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        } else {
            val shown = models.filter { it.contains(filter.trim(), ignoreCase = true) }
            LazyColumn(Modifier.heightIn(max = 460.dp).padding(top = 6.dp)) {
                items(shown) { model ->
                    Text(
                        model,
                        style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp),
                        modifier = Modifier.fillMaxWidth().clickable { onPick(model) }.padding(horizontal = 20.dp, vertical = 13.dp),
                    )
                    HorizontalDivider(Modifier.padding(start = 20.dp), thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}
