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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import io.github.nix18.wardrobe.R
import io.github.nix18.wardrobe.core.ai.ProviderPresets
import io.github.nix18.wardrobe.core.model.AiProviderConfig
import io.github.nix18.wardrobe.core.model.ApiFormat
import io.github.nix18.wardrobe.core.model.AuthStyle
import io.github.nix18.wardrobe.core.model.ModelFamily
import io.github.nix18.wardrobe.ui.components.AppIcon
import io.github.nix18.wardrobe.ui.components.LoadingBox
import io.github.nix18.wardrobe.ui.components.NoticeCard
import io.github.nix18.wardrobe.ui.components.SegmentedChoice
import io.github.nix18.wardrobe.ui.components.SelectField
import io.github.nix18.wardrobe.ui.components.SubPageTopBar

@Composable
fun AiProviderEditScreen(onBack: () -> Unit, viewModel: AiProviderEditViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    var showModels by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { viewModel.events.collect { if (it == ProviderEditEvent.Saved) onBack() } }
    LaunchedEffect(state.message, state.modelsError) {
        (state.message ?: state.modelsError)?.let {
            snackbar.showSnackbar(it)
            viewModel.consumeMessage()
        }
    }

    Scaffold(

        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            SubPageTopBar(
                title = stringResource(if (state.isNew) R.string.provider_add else R.string.provider_edit),
                onBack = onBack,
                actions = {
                    TextButton(onClick = viewModel::save, enabled = state.canSave && !state.saving) {
                        Text(stringResource(R.string.action_save))
                    }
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
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            val imageKind = form.format.generatesImages
            val chatLabel = stringResource(R.string.provider_section_chat)
            val imageLabel = stringResource(R.string.provider_section_image)
            SegmentedChoice(
                options = listOf(false, true),
                selected = imageKind,
                label = { if (it) imageLabel else chatLabel },
                onSelect = viewModel::setImageKind,
            )
            PresetPicker(image = imageKind, onPick = viewModel::applyPreset)
            state.presetNote?.let { NoticeCard(text = it) }
            if (imageKind) {
                Text(stringResource(R.string.provider_image_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            OutlinedTextField(
                value = form.name,
                onValueChange = { v -> viewModel.update { it.copy(name = v) } },
                label = { Text(stringResource(R.string.provider_name)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            SelectField(
                label = stringResource(R.string.provider_format),
                value = form.format,
                options = if (imageKind) ApiFormat.imageFormats else ApiFormat.chatFormats,
                optionLabel = { it.label },
                onSelect = { f -> viewModel.update { it.copy(format = f) } },
                supportingText = form.format.description,
            )

            OutlinedTextField(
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
            if (state.insecureUrl) {
                NoticeCard(text = stringResource(R.string.provider_insecure_url), icon = R.drawable.ic_warning, isError = true)
            }

            var keyVisible by rememberSaveable { mutableStateOf(false) }
            OutlinedTextField(
                value = form.apiKey,
                onValueChange = { v -> viewModel.update { it.copy(apiKey = v) } },
                label = { Text("API Key") },
                singleLine = true,
                visualTransformation = if (keyVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { keyVisible = !keyVisible }) {
                        AppIcon(if (keyVisible) R.drawable.ic_visibility_off else R.drawable.ic_visibility, null)
                    }
                },
                supportingText = { Text(stringResource(R.string.provider_key_hint)) },
                modifier = Modifier.fillMaxWidth(),
            )

            OutlinedTextField(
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
                        }) { AppIcon(R.drawable.ic_list, stringResource(R.string.provider_fetch_models)) }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            )

            val autoFamilyLabel = stringResource(R.string.provider_family_auto, state.detectedFamily.label)
            SelectField(
                label = stringResource(R.string.provider_family),
                value = form.family,
                options = listOf<ModelFamily?>(null) + ModelFamily.entries,
                optionLabel = { it?.label ?: autoFamilyLabel },
                onSelect = { f -> viewModel.update { it.copy(family = f) } },
                supportingText = stringResource(R.string.provider_family_hint),
            )

            if (!imageKind) ChatOptions(form = form, onUpdate = viewModel::update)

            ConcurrencyAndRetry(form = form, onUpdate = viewModel::update)

            AdvancedSection(state = state, onUpdate = viewModel::update)

            HorizontalDivider()
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = viewModel::test, enabled = !state.testing && state.canSave) {
                    if (state.testing) {
                        CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                    }
                    Text(stringResource(if (imageKind) R.string.provider_test_image else R.string.provider_test))
                }
                Button(onClick = viewModel::save, enabled = state.canSave && !state.saving) {
                    Text(stringResource(R.string.action_save))
                }
            }
            if (imageKind && state.testResult == null) {
                Text(stringResource(R.string.provider_test_image_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            when (val result = state.testResult) {
                is TestResult.Success -> NoticeCard(
                    text = stringResource(R.string.provider_test_ok, result.latencyMs, result.reply.ifBlank { "(空)" }),
                    icon = R.drawable.ic_done_all,
                )
                is TestResult.ImageSuccess -> {
                    NoticeCard(text = stringResource(R.string.provider_test_image_ok, result.latencyMs), icon = R.drawable.ic_done_all)
                    AsyncImage(
                        model = result.image,
                        contentDescription = null,
                        modifier = Modifier.size(160.dp).clip(MaterialTheme.shapes.medium),
                    )
                }
                is TestResult.Failure -> NoticeCard(text = result.message, icon = R.drawable.ic_error, isError = true)
                null -> Unit
            }
            Spacer(Modifier.size(24.dp))
        }
    }

    if (showModels) {
        ModelPickerDialog(
            models = state.models.orEmpty(),
            loading = state.fetchingModels,
            onRefresh = viewModel::fetchModels,
            onPick = { m -> viewModel.update { it.copy(model = m) }; showModels = false },
            onDismiss = { showModels = false },
        )
    }
}

/** 并发上限与失败重试（对话与图像服务都适用） */
@Composable
private fun ConcurrencyAndRetry(form: ProviderForm, onUpdate: ((ProviderForm) -> ProviderForm) -> Unit) {
    val imageKind = form.format.generatesImages
    val defaultRetries = AiProviderConfig.defaultMaxRetries(form.format)
    val defaultLabel = stringResource(R.string.provider_retries_default, defaultRetries)
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(stringResource(R.string.provider_section_concurrency), style = MaterialTheme.typography.titleSmall)
        Text(
            stringResource(R.string.provider_concurrency_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(stringResource(R.string.provider_concurrency), style = MaterialTheme.typography.labelLarge)
        SegmentedChoice(
            options = listOf(1, 2, 3, 4, 6, 8),
            selected = form.maxConcurrency.coerceIn(1, AiProviderConfig.MAX_CONCURRENCY),
            label = { "$it" },
            onSelect = { n -> onUpdate { it.copy(maxConcurrency = n) } },
        )
        Text(stringResource(R.string.provider_retries), style = MaterialTheme.typography.labelLarge)
        SegmentedChoice(
            options = listOf<Int?>(null, 0, 1, 2, 3, 5),
            selected = form.maxRetries,
            label = { it?.toString() ?: defaultLabel },
            onSelect = { n -> onUpdate { it.copy(maxRetries = n) } },
        )
        SwitchRow(
            stringResource(R.string.provider_retry_timeout),
            stringResource(if (imageKind) R.string.provider_retry_timeout_image_hint else R.string.provider_retry_timeout_hint),
            form.retryOnTimeout ?: !imageKind,
        ) { v -> onUpdate { it.copy(retryOnTimeout = v) } }
    }
}

/** 只对对话服务有意义的选项 */
@Composable
private fun ChatOptions(form: ProviderForm, onUpdate: ((ProviderForm) -> ProviderForm) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SwitchRow(stringResource(R.string.provider_vision_switch), stringResource(R.string.provider_vision_hint), form.supportsVision) { v ->
            onUpdate { it.copy(supportsVision = v) }
        }
        SwitchRow(stringResource(R.string.provider_json_switch), stringResource(R.string.provider_json_hint), form.jsonMode) { v ->
            onUpdate { it.copy(jsonMode = v) }
        }

        Text(stringResource(R.string.provider_image_size), style = MaterialTheme.typography.labelLarge)
        SegmentedChoice(
            options = listOf(768, 1024, 1536),
            selected = form.imageMaxSide,
            label = { "${it}px" },
            onSelect = { s -> onUpdate { it.copy(imageMaxSide = s) } },
        )

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(
                value = form.temperature,
                onValueChange = { v -> onUpdate { it.copy(temperature = v) } },
                label = { Text(stringResource(R.string.provider_temperature)) },
                placeholder = { Text(stringResource(R.string.provider_default_value)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
                value = form.maxTokens,
                onValueChange = { v -> onUpdate { it.copy(maxTokens = v) } },
                label = { Text(stringResource(R.string.provider_max_tokens)) },
                placeholder = { Text(stringResource(R.string.provider_default_value)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun PresetPicker(image: Boolean, onPick: (io.github.nix18.wardrobe.core.ai.ProviderPreset) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) {
            AppIcon(R.drawable.ic_auto_awesome, null, size = 18.dp)
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.provider_preset))
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            ProviderPresets.all.filter { it.generatesImages == image || it.id == "custom" }.forEach { preset ->
                DropdownMenuItem(
                    text = {
                        Column {
                            Text(preset.name)
                            if (preset.baseUrl.isNotBlank()) {
                                Text(preset.baseUrl, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    },
                    onClick = { onPick(preset); expanded = false },
                )
            }
        }
    }
}

@Composable
private fun SwitchRow(title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().clickable { onChange(!checked) }.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
private fun AdvancedSection(state: AiProviderEditUiState, onUpdate: ((ProviderForm) -> ProviderForm) -> Unit) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val form = state.form
    Row(Modifier.fillMaxWidth().clickable { expanded = !expanded }.padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(stringResource(R.string.provider_advanced), style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
        AppIcon(if (expanded) R.drawable.ic_expand_less else R.drawable.ic_expand_more, null)
    }
    AnimatedVisibility(expanded) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SelectField(
                label = stringResource(R.string.provider_auth_style),
                value = form.authStyle,
                options = AuthStyle.entries,
                optionLabel = { it.label },
                onSelect = { a -> onUpdate { it.copy(authStyle = a) } },
            )
            OutlinedTextField(
                value = form.timeoutSeconds,
                onValueChange = { v -> onUpdate { it.copy(timeoutSeconds = v) } },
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
            OutlinedTextField(
                value = form.extraHeaders,
                onValueChange = { v -> onUpdate { it.copy(extraHeaders = v) } },
                label = { Text(stringResource(R.string.provider_extra_headers)) },
                placeholder = { Text("X-Title: Wardrobe") },
                minLines = 2,
                textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = form.extraBody,
                onValueChange = { v -> onUpdate { it.copy(extraBody = v) } },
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

@Composable
private fun ModelPickerDialog(
    models: List<String>,
    loading: Boolean,
    onRefresh: () -> Unit,
    onPick: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var filter by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.provider_pick_model)) },
        text = {
            Column {
                OutlinedTextField(
                    value = filter,
                    onValueChange = { filter = it },
                    singleLine = true,
                    placeholder = { Text(stringResource(R.string.provider_filter_models)) },
                    modifier = Modifier.fillMaxWidth(),
                )
                if (loading) {
                    Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                } else {
                    val shown = models.filter { it.contains(filter.trim(), ignoreCase = true) }
                    LazyColumn(Modifier.heightIn(max = 360.dp)) {
                        items(shown) { model ->
                            Text(
                                model,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.fillMaxWidth().clickable { onPick(model) }.padding(vertical = 10.dp),
                            )
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onRefresh) { Text(stringResource(R.string.provider_fetch_models)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_close)) } },
    )
}
