package io.github.nix18.wardrobe.ui.screenshots

import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import androidx.core.os.LocaleListCompat
import androidx.test.core.app.ApplicationProvider
import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.imageDecoderEnabled
import coil3.request.allowHardware
import io.github.nix18.wardrobe.R
import io.github.nix18.wardrobe.core.domain.PosePresets
import io.github.nix18.wardrobe.core.model.AnalysisStatus
import io.github.nix18.wardrobe.core.model.BodyProfile
import io.github.nix18.wardrobe.core.model.Expression
import io.github.nix18.wardrobe.core.model.LookOverride
import io.github.nix18.wardrobe.core.model.Makeup
import io.github.nix18.wardrobe.core.model.TryOnSpec
import io.github.nix18.wardrobe.core.model.TryOnPart
import io.github.nix18.wardrobe.core.model.GarmentType
import io.github.nix18.wardrobe.core.model.ModelLook
import io.github.nix18.wardrobe.ui.tryon.GeneratedImage
import io.github.nix18.wardrobe.ui.tryon.HeadReferenceRow
import io.github.nix18.wardrobe.ui.tryon.LookOverrideContent
import io.github.nix18.wardrobe.ui.tryon.ModelLookCard
import io.github.nix18.wardrobe.core.model.Garment
import io.github.nix18.wardrobe.core.model.GarmentImage
import io.github.nix18.wardrobe.core.model.GarmentSummary
import io.github.nix18.wardrobe.core.model.GarmentTags
import io.github.nix18.wardrobe.core.model.Outfit
import io.github.nix18.wardrobe.core.model.TagDimension
import io.github.nix18.wardrobe.core.model.TaxonomyItem
import io.github.nix18.wardrobe.core.model.TaxonomyKind
import io.github.nix18.wardrobe.core.model.TryOnSlot
import io.github.nix18.wardrobe.data.repo.TaxonomySnapshot
import io.github.nix18.wardrobe.data.search.SearchResult
import io.github.nix18.wardrobe.data.settings.ThemeMode
import io.github.nix18.wardrobe.ui.AddGarmentOptions
import io.github.nix18.wardrobe.ui.BottomBar
import io.github.nix18.wardrobe.ui.DrawerContent
import io.github.nix18.wardrobe.ui.TopLevelDestination
import io.github.nix18.wardrobe.ui.components.ActionSheetContent
import io.github.nix18.wardrobe.ui.components.AiLabelledImage
import io.github.nix18.wardrobe.ui.components.AppDialogContent
import io.github.nix18.wardrobe.ui.components.AppTextField
import io.github.nix18.wardrobe.ui.components.BottomActionBar
import io.github.nix18.wardrobe.ui.components.FormBlock
import io.github.nix18.wardrobe.ui.components.FormCard
import io.github.nix18.wardrobe.ui.components.FormSwitchRow
import io.github.nix18.wardrobe.ui.components.FormValueRow
import io.github.nix18.wardrobe.ui.components.SegmentedChoice
import io.github.nix18.wardrobe.ui.components.SelectField
import io.github.nix18.wardrobe.ui.components.SheetAction
import io.github.nix18.wardrobe.ui.components.SheetTitle
import io.github.nix18.wardrobe.ui.components.SubPageTopBar
import io.github.nix18.wardrobe.ui.components.TagPill
import io.github.nix18.wardrobe.ui.components.TextTabs
import io.github.nix18.wardrobe.ui.garment.DetailBottomBar
import io.github.nix18.wardrobe.ui.garment.GarmentDetailContent
import io.github.nix18.wardrobe.ui.search.SearchActions
import io.github.nix18.wardrobe.ui.search.SearchUiState
import io.github.nix18.wardrobe.ui.search.TagSearchBody
import io.github.nix18.wardrobe.ui.settings.MeActions
import io.github.nix18.wardrobe.ui.settings.MeContent
import io.github.nix18.wardrobe.ui.settings.RecentGarment
import io.github.nix18.wardrobe.ui.settings.SettingsOverview
import io.github.nix18.wardrobe.ui.theme.WardrobeTheme
import io.github.nix18.wardrobe.ui.tryon.TryOnActions
import io.github.nix18.wardrobe.ui.tryon.TryOnContent
import io.github.nix18.wardrobe.ui.tryon.TryOnUiState
import io.github.nix18.wardrobe.ui.tryon.WearableGarment
import io.github.nix18.wardrobe.ui.wardrobe.WardrobeActions
import io.github.nix18.wardrobe.ui.wardrobe.WardrobeContent
import io.github.nix18.wardrobe.ui.wardrobe.WardrobeFilters
import io.github.nix18.wardrobe.ui.wardrobe.WardrobeUiState
import java.io.File
import java.util.Locale
import java.util.Properties
import kotlinx.coroutines.Dispatchers
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * 主要界面的截图（用示例数据渲染真实的 Compose 界面），用于检查设计改动。
 * 只在 -Pscreenshots 时运行：./gradlew :app:testDebugUnitTest -Pscreenshots，输出到 app/build/screens。
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "zh-rCN-w390dp-h844dp-xhdpi", application = Application::class)
class ScreenshotTest {

    private val compose = createComposeRule()
    private val localeTag = System.getProperty("screenshotLocale") ?: "zh-Hans"
    private val fixture = Properties().apply {
        requireNotNull(ScreenshotTest::class.java.getResourceAsStream("/screens/example-$localeTag.properties")) {
            "No screenshot example data for $localeTag"
        }.bufferedReader(Charsets.UTF_8).use(::load)
    }

    @get:Rule
    val rules: RuleChain = RuleChain.outerRule(object : ExternalResource() {
        override fun before() {
            RuntimeEnvironment.setQualifiers("+b+${localeTag.replace('-', '+')}")
        }
    }).around(compose)

    private fun example(key: String): String = requireNotNull(fixture.getProperty(key)) { "$localeTag: $key" }

    private val context: Context get() = ApplicationProvider.getApplicationContext()
    private val outDir = File(System.getProperty("screenshotDir") ?: "build/screens").apply { mkdirs() }

    /**
     * 示例图片：test/resources/screens 下的 jpg 复制到应用私有目录的 thumbs 文件夹，界面按相对路径读取。
     * 图片由图像模型生成，与产品网站共用（nix18/wardrobe-website 的 art/photo-prompts.mjs）。
     */
    private val sizes = mutableMapOf<String, Pair<Int, Int>>()

    @Before
    fun copyImages() {
        // 示例图在截图里的解码方式：不用 ImageDecoder（Robolectric 在 Windows 上不支持，图片会是空白），不用硬件位图（软件截图画不出），
        // 同步解码，截图时图片已经加载好
        SingletonImageLoader.setUnsafe {
            ImageLoader.Builder(it).imageDecoderEnabled(false).allowHardware(false).coroutineContext(Dispatchers.Unconfined).build()
        }
        val dir = File(context.filesDir, "thumbs").apply { mkdirs() }
        listOf("tee", "dress", "sneaker", "jeans", "coat", "hat", "shirt", "bag", "look1", "look2", "look3").forEach { name ->
            val bytes = javaClass.getResourceAsStream("/screens/$name.jpg")!!.use { it.readBytes() }
            File(dir, "$name.jpg").writeBytes(bytes)
            val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)
            sizes[name] = options.outWidth to options.outHeight
        }
        // AI 生成的试穿图（2:3，与详情页 3:4 的预览框比例不同）：浅色背景与深色背景各一张
        val images = File(context.filesDir, "images").apply { mkdirs() }
        listOf("ai_light", "ai_dark").forEach { name ->
            javaClass.getResourceAsStream("/screens/$name.jpg")!!.use { input -> File(images, "$name.jpg").outputStream().use { input.copyTo(it) } }
        }
    }

    @After
    fun resetImageLoader() = SingletonImageLoader.reset()

    private fun layeredGarment(): Garment = io.github.nix18.wardrobe.core.domain.GarmentClassification.normalize(sampleGarment().copy(
        name = "蓝衬衫与白T叠穿",
        images = listOf(GarmentImage("look", "g", "thumbs/look1.jpg", "thumbs/look1.jpg", 750, 1000, createdAt = 0, updatedAt = 0)),
        tryOn = TryOnSpec(detected = listOf(
            TryOnPart(GarmentType.TOP, io.github.nix18.wardrobe.core.model.NormalizedRect(0.3f, 0.1f, 0.7f, 0.5f), "白色圆领短袖T恤", id = "inner", description = "白色圆领，衬衫敞开露出内搭"),
            TryOnPart(GarmentType.TOP, io.github.nix18.wardrobe.core.model.NormalizedRect(0.18f, 0.08f, 0.8f, 0.58f), "浅蓝色敞开长袖衬衫", id = "outer", description = "敞开穿着，长袖卷至手肘下方"),
            TryOnPart(GarmentType.PANTS, io.github.nix18.wardrobe.core.model.NormalizedRect(0.2f, 0.4f, 0.8f, 0.66f), "深蓝色直筒牛仔裤", id = "skirt"),
            TryOnPart(GarmentType.SHOES, io.github.nix18.wardrobe.core.model.NormalizedRect(0.25f, 0.82f, 0.75f, 0.99f), "黑白帆布鞋", id = "shoes"),
        )),
    ), io.github.nix18.wardrobe.core.model.CategoryCatalog(io.github.nix18.wardrobe.core.model.DefaultTaxonomy.all(0)))

    @Test fun selectedPiecesHistory() = shoot("selected-pieces-history", ThemeMode.LIGHT) {
        val g = layeredGarment()
        val chosen = g.tryOn.identifiedParts.take(2)
        io.github.nix18.wardrobe.ui.tryon.OutfitInfo(io.github.nix18.wardrobe.ui.tryon.OutfitDetailUiState(
            loading=false, outfit=Outfit("history","两件上装叠穿",createdAt=now,updatedAt=now), modelName="标准模特",
            garments=chosen.map { io.github.nix18.wardrobe.ui.tryon.OutfitGarment("${g.id}#${it.id}",it.name,"thumbs/look1.jpg",g.id,it.bbox) }
        ), { _, _ -> })
    }

    @Test fun layeredPartsLight() = shoot("layered-parts-light", ThemeMode.LIGHT) { LayeredEditor() }
    @Test fun layeredPartsDark() = shoot("layered-parts-dark", ThemeMode.DARK) { LayeredEditor() }
    @Composable private fun LayeredEditor() {
        Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).verticalScroll(rememberScrollState())) {
            SubPageTopBar("编辑穿搭", onBack = {}, actions = { TextButton(onClick = {}) { Text("保存") } })
            io.github.nix18.wardrobe.ui.garment.GarmentPartsEditor(layeredGarment().tryOn.identifiedParts,
                listOf(io.github.nix18.wardrobe.ui.garment.PartImageSource("look", "thumbs/look1.jpg", 0.75f, "照片 1")), {}, {}, { _, _ -> })
        }
    }
    @Test fun layeredPartsDetail() = shoot("layered-parts-detail", ThemeMode.LIGHT) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("蓝衬衫与白T叠穿", style = MaterialTheme.typography.titleLarge)
            io.github.nix18.wardrobe.ui.garment.GarmentPartsOverview(layeredGarment(), {})
        }
    }
    @Test fun layeredPartsCard() = shoot("layered-parts-card", ThemeMode.LIGHT) {
        Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(16.dp)) {
            io.github.nix18.wardrobe.ui.components.GarmentCard(sampleSummaries().first().copy(name = "蓝衬衫与白T叠穿", thumbName = "thumbs/look1.jpg", parts = layeredGarment().tryOn.identifiedParts), "衣柜A", {}, Modifier.width(180.dp))
        }
    }
    @Test fun layeredCropEditor() = shoot("layered-crop-editor", ThemeMode.LIGHT) {
        Column(Modifier.fillMaxSize().padding(20.dp)) {
            Text("取图范围", style = MaterialTheme.typography.titleLarge)
            Text("拖动边角调整，叠穿范围可重叠。", modifier = Modifier.padding(vertical = 12.dp))
            io.github.nix18.wardrobe.ui.garment.PartCropEditor(
                io.github.nix18.wardrobe.ui.garment.PartImageSource("p", "thumbs/look1.jpg", 0.75f, "照片 1"),
                io.github.nix18.wardrobe.core.model.NormalizedRect(0.16f, 0.12f, 0.78f, 0.62f), {})
        }
    }
    @Test
    fun backgroundsLight() = shoot("backgrounds-light", ThemeMode.LIGHT) { BackgroundPicker() }
    @Test
    fun backgroundsDark() = shoot("backgrounds-dark", ThemeMode.DARK) { BackgroundPicker() }
    @Composable
    private fun BackgroundPicker() {
        io.github.nix18.wardrobe.ui.tryon.BackgroundPickerSheet(
            templates = io.github.nix18.wardrobe.core.domain.BackgroundPresets.all, selectedId = "background-window", jobs = emptyList(),
            onSelect = {}, onImport = {}, onRename = { _, _ -> }, onDelete = {}, onCancelJob = {}, onRetryJob = {}, onDismiss = {},
        )
    }
    @Test
    fun backgroundImport() = shoot("background-import", ThemeMode.LIGHT) {
        io.github.nix18.wardrobe.ui.tryon.BackgroundImportDialog(android.net.Uri.fromFile(File(context.filesDir, "thumbs/look1.jpg")),
            onCreate = { _, _ -> }, onDismiss = {})
    }

    @Test
    fun photoPosePreview() = shoot("photo-pose-preview", ThemeMode.LIGHT) {
        io.github.nix18.wardrobe.ui.tryon.PosePreviewDialog(
            pose = PosePresets.all.first().copy(id = "photo", name = "照片动作", description = "", isPreset = false,
                sourceImage = "thumbs/look1.jpg"), selected = true,
            onUse = {}, onSave = { _, _ -> }, onMirror = {}, onDelete = {}, onDismiss = {},
        )
    }

    @Test
    fun photoPoseCreate() = shoot("photo-pose-create", ThemeMode.LIGHT) {
        val photo = BitmapFactory.decodeFile(File(context.filesDir, "thumbs/look1.jpg").path)
        io.github.nix18.wardrobe.ui.tryon.PoseCreateDialog(
            creation = io.github.nix18.wardrobe.ui.tryon.PoseCreation.Ready(photo, PosePresets.all.first().skeleton,
                PosePresets.all.first().skeleton, name = "照片动作"),
            onEdit = { _, _ -> }, onMirror = {}, onSave = {}, onDismiss = {},
        )
    }

    @Test
    fun wardrobeLight() = shoot("wardrobe-light", ThemeMode.LIGHT) { WardrobeHome() }

    /** “AI生成”标识：详情页的 3:4 预览里图片左右留边，标识应贴在图片右下角；下方为铺满裁切的缩略图（浅色、深色背景） */
    @Test
    fun aiMark() = shoot("ai-mark", ThemeMode.LIGHT, hardware = true) {
        Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface)) {
            Box(Modifier.fillMaxWidth().aspectRatio(3f / 4f).background(MaterialTheme.colorScheme.surfaceVariant)) {
                AiLabelledImage("images/ai_light.jpg", Modifier.fillMaxSize())
            }
            Row(Modifier.padding(8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("ai_light", "ai_dark").forEach { name ->
                    AiLabelledImage(
                        "images/$name.jpg",
                        Modifier.weight(1f).aspectRatio(3f / 4f).clip(MaterialTheme.shapes.medium),
                        contentScale = ContentScale.Crop,
                    )
                }
            }
        }
    }

    /** 全屏查看：标识与详情页预览中相对图片的位置、大小相同 */
    @Test
    fun aiMarkFullscreen() = shoot("ai-mark-fullscreen", ThemeMode.LIGHT, hardware = true) {
        Box(Modifier.fillMaxSize().background(Color.Black)) { AiLabelledImage("images/ai_light.jpg", Modifier.fillMaxSize()) }
    }

    @Test
    fun aiMarkFullscreenDark() = shoot("ai-mark-fullscreen-dark", ThemeMode.LIGHT, hardware = true) {
        Box(Modifier.fillMaxSize().background(Color.Black)) { AiLabelledImage("images/ai_dark.jpg", Modifier.fillMaxSize()) }
    }

    @Test
    fun wardrobeDark() = shoot("wardrobe-dark", ThemeMode.DARK) { WardrobeHome() }

    @Test
    fun garmentDetail() = shoot("garment-detail", ThemeMode.LIGHT) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.surface,
            topBar = { SubPageTopBar("", onBack = {}) },
            bottomBar = { DetailBottomBar(favorite = true, onEdit = {}, onToggleFavorite = {}, onTryOn = {}) },
        ) { padding ->
            GarmentDetailContent(garment = sampleGarment(), taxonomy = taxonomy, modifier = Modifier.padding(padding))
        }
    }

    /** 动态取色：整套界面（含品牌色、卡片、底栏）跟随壁纸配色 */
    @Test
    fun wardrobeDynamic() = shoot("wardrobe-dynamic", ThemeMode.LIGHT, dynamic = true) { WardrobeHome() }

    @Test
    fun formDynamic() = shoot("form-dynamic", ThemeMode.LIGHT, dynamic = true) { SampleForm() }

    @Test
    fun me() = shoot("me", ThemeMode.LIGHT) { MeHome() }

    @Test
    fun meDark() = shoot("me-dark", ThemeMode.DARK) { MeHome() }

    @Test
    fun drawer() = shoot("drawer", ThemeMode.LIGHT) { DrawerOverHome() }

    @Test
    fun drawerDark() = shoot("drawer-dark", ThemeMode.DARK) { DrawerOverHome() }

    @Test
    fun addSheet() = shoot("add-sheet", ThemeMode.LIGHT) {
        Box(Modifier.fillMaxSize()) {
            WardrobeHome()
            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.32f)))
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth(),
            ) {
                Column {
                    SheetTitle(stringResource(R.string.wardrobe_add_title), onClose = {})
                    AddGarmentOptions(onCamera = {}, onGallery = {}, onBatch = {})
                }
            }
        }
    }

    /** 二级页面的表单样式（与模特编辑页相同的组件） */
    @Test
    fun form() = shoot("form", ThemeMode.LIGHT) { SampleForm() }

    @Test
    fun formDark() = shoot("form-dark", ThemeMode.DARK) { SampleForm() }

    @Test
    fun dialog() = shoot("dialog", ThemeMode.LIGHT) {
        Box(Modifier.fillMaxSize()) {
            SampleForm()
            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.4f)), contentAlignment = Alignment.Center) {
                Box(Modifier.padding(horizontal = 40.dp)) {
                    AppDialogContent(
                        title = "删除这件衣物？",
                        message = "照片和标签会一起删除，此操作无法撤销。",
                        confirmText = "删除",
                        onConfirm = {},
                        confirmEnabled = true,
                        dismissText = "取消",
                        onDismiss = {},
                        content = null,
                    )
                }
            }
        }
    }

    @Test
    fun actionSheet() = shoot("action-sheet", ThemeMode.LIGHT) {
        Box(Modifier.fillMaxSize()) {
            SampleForm()
            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.4f)))
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth(),
            ) {
                ActionSheetContent(
                    title = "主题",
                    actions = listOf(
                        SheetAction("跟随系统", {}, selected = true),
                        SheetAction("浅色", {}),
                        SheetAction("深色", {}),
                    ),
                    onDismissRequest = {},
                )
            }
        }
    }

    @Composable
    private fun SampleForm() {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = { SubPageTopBar("编辑模特", onBack = {}) { TextButton(onClick = {}) { Text("保存") } } },
            bottomBar = { BottomActionBar("添加模特", onClick = {}) },
        ) { padding ->
            Column(
                Modifier.padding(padding).verticalScroll(rememberScrollState()).padding(top = 4.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                FormCard(title = "基本信息") {
                    AppTextField(value = "我", onValueChange = {}, label = { Text("名称") }, singleLine = true)
                    FormBlock(label = "性别") {
                        SegmentedChoice(listOf("女", "男"), "女", { it }, {})
                    }
                    AppTextField(
                        value = "",
                        onValueChange = {},
                        label = { Text("外貌描述") },
                        placeholder = { Text("25 岁左右的亚洲女性，黑色长发，自然妆容") },
                        minLines = 2,
                    )
                    AppTextField(value = "165", onValueChange = {}, label = { Text("身高") }, suffix = { Text("cm") }, singleLine = true)
                    AppTextField(
                        value = "300",
                        onValueChange = {},
                        label = { Text("体重") },
                        suffix = { Text("kg") },
                        isError = true,
                        supportingText = { Text("请输入 25～250 之间的数字") },
                        singleLine = true,
                    )
                    SelectField("尺码", "M", listOf("S", "M", "L"), { it }, {})
                }
                FormCard(title = "云同步", footer = "开启后，衣物、标签与试穿结果会自动备份到云端。") {
                    FormValueRow("同步方式", "谷歌云盘", onClick = {})
                    FormValueRow("学校", null, placeholder = "选择学校", onClick = {})
                    FormSwitchRow("自动同步", checked = true, onCheckedChange = {}, description = "数据变化后在后台同步")
                    FormSwitchRow("仅 Wi-Fi", checked = false, onCheckedChange = {})
                }
                FormCard(title = "风格") {
                    FormBlock {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("简约", "通勤", "复古", "街头").forEachIndexed { i, t -> TagPill(t, selected = i < 2, onClick = {}) }
                        }
                    }
                }
            }
        }
    }

    @Composable
    private fun MeHome() {
        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                BottomBar(TopLevelDestination.SETTINGS, onSelect = {}, onAdd = {}, badges = mapOf(TopLevelDestination.SETTINGS to 2))
            },
        ) { padding ->
            Box(Modifier.padding(padding)) {
                MeContent(
                    state = SettingsOverview(
                        providerCount = 2,
                        defaultProviderName = "Qwen",
                        categoryCount = 12,
                        styleCount = 18,
                        locationCount = 4,
                        bodyCount = 3,
                        analysisTasks = 2,
                        garmentCount = 128,
                        favoriteCount = 36,
                        outfitCount = 12,
                        recent = listOf(
                            RecentGarment("5", example("coat"), "thumbs/coat.jpg"),
                            RecentGarment("2", example("dress"), "thumbs/dress.jpg"),
                            RecentGarment("7", example("shirt"), "thumbs/shirt.jpg"),
                            RecentGarment("3", example("sneaker"), "thumbs/sneaker.jpg"),
                        ),
                    ),
                    actions = MeActions(),
                )
            }
        }
    }

    @Composable
    private fun DrawerOverHome() {
        Box(Modifier.fillMaxSize()) {
            WardrobeHome()
            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.32f)))
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(topEnd = 20.dp, bottomEnd = 20.dp),
                modifier = Modifier.width(300.dp).fillMaxHeight(),
            ) {
                DrawerContent(taskCount = 2, onEntry = {})
            }
        }
    }

    @Test
    fun search() = shoot("search", ThemeMode.LIGHT) {
        Scaffold(
            topBar = {
                Surface(color = MaterialTheme.colorScheme.surface) {
                    TextTabs(
                        titles = listOf(stringResource(R.string.search_tab_tags), stringResource(R.string.search_tab_image)),
                        selected = 0,
                        onSelect = {},
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                    )
                }
            },
            bottomBar = { BottomBar(TopLevelDestination.SEARCH, onSelect = {}, onAdd = {}) },
        ) { padding ->
            Box(Modifier.padding(padding)) {
                TagSearchBody(
                    state = SearchUiState(
                        text = example("query"),
                        tags = GarmentTags(values = mapOf(TagDimension.SEASON.key to listOf(example("season")), TagDimension.OCCASION.key to listOf(example("work")))),
                        categoryIds = setOf("c4"),
                        aiConfigured = true,
                        searched = true,
                        results = sampleSummaries().filter { "c4" in it.categoryIds }
                            .map { SearchResult(it, score = 1f, matchedTerms = emptyList()) },
                        taxonomy = taxonomy,
                    ),
                    snackbar = remember { SnackbarHostState() },
                    actions = SearchActions(),
                )
            }
        }
    }

    @Test
    fun tryOn() = shoot("try-on", ThemeMode.LIGHT) {
        Scaffold(bottomBar = { BottomBar(TopLevelDestination.TRY_ON, onSelect = {}, onAdd = {}) }) { padding ->
            Box(Modifier.padding(padding)) {
                TryOnContent(
                    state = TryOnUiState(
                        loading = false,
                        models = listOf(
                            model("m1", example("model_me"), "thumbs/look1.jpg", default = true),
                            model("m2", example("model_mother"), "thumbs/look3.jpg"),
                            model("m3", example("model_new"), null),
                        ),
                        garments = listOf(
                            WearableGarment("1", example("tee"), "thumbs/tee.jpg", TryOnSlot.TOP),
                            WearableGarment("7", example("shirt"), "thumbs/shirt.jpg", TryOnSlot.TOP),
                            WearableGarment("5", example("coat"), "thumbs/coat.jpg", TryOnSlot.OUTER),
                            WearableGarment("4", example("jeans"), "thumbs/jeans.jpg", TryOnSlot.BOTTOM),
                        ),
                        // 上装叠穿两件：T 恤在里、衬衫在外
                        selection = mapOf(TryOnSlot.TOP to listOf("1", "7"), TryOnSlot.BOTTOM to listOf("4")),
                        history = listOf(
                            outfit("o1", "thumbs/look2.jpg"),
                            outfit("o2", "thumbs/look1.jpg"),
                            outfit("o3", "thumbs/look3.jpg"),
                        ),
                        poses = PosePresets.all,
                    ),
                    snackbar = remember { SnackbarHostState() },
                    actions = TryOnActions(),
                )
            }
        }
    }

    /** 试穿页下半部分：动作、视角、“妆容与表情”与生成按钮（加高屏幕才拍得到） */
    @Test
    @Config(qualifiers = "+h1700dp")
    fun tryOnOptions() = shoot("try-on-options", ThemeMode.LIGHT) {
        TryOnContent(
            state = TryOnUiState(
                loading = false,
                models = listOf(model("m1", "我", "thumbs/look1.jpg", default = true)),
                garments = listOf(
                    WearableGarment("7", "浅蓝牛津纺长袖衬衫", "thumbs/shirt.jpg", TryOnSlot.TOP),
                    WearableGarment("8", "驼色双排扣大衣", "thumbs/coat.jpg", TryOnSlot.OUTER),
                ),
                selection = mapOf(TryOnSlot.TOP to listOf("7"), TryOnSlot.OUTER to listOf("8")),
                poses = PosePresets.all,
                look = LookOverride(makeup = Makeup.GLOW, expression = Expression.SWEET),
            ),
            snackbar = remember { SnackbarHostState() },
            actions = TryOnActions(),
        )
    }

    @Test
    fun lookSheet() = shoot("look-sheet", ThemeMode.LIGHT) {
        Box(Modifier.fillMaxSize()) {
            SampleForm()
            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.4f)))
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth(),
            ) {
                Column {
                    SheetTitle("妆容与表情", onClose = {})
                    LookOverrideContent(
                        base = ModelLook(),
                        override = LookOverride(makeup = Makeup.GLOW, expression = Expression.SWEET),
                        onChange = {},
                        onDone = {},
                    )
                }
            }
        }
    }

    /** 编辑模特页：头肩特写与“外观风格”卡片 */
    @Test
    fun modelLook() = shoot("model-look", ThemeMode.LIGHT) {
        Column(
            Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(top = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            FormCard(title = "模特形象") {
                FormBlock {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        listOf("look1", "look2", "look3").forEach { name ->
                            Box(Modifier.weight(1f).aspectRatio(3f / 4f).clip(MaterialTheme.shapes.medium)) {
                                GeneratedImage("thumbs/$name.jpg", Modifier.fillMaxSize(), aiGenerated = false)
                            }
                        }
                    }
                    HeadReferenceRow("thumbs/look1.jpg", Modifier.padding(top = 12.dp))
                }
            }
            ModelLookCard(look = ModelLook(expression = Expression.SMILE), onChange = {})
        }
    }

    @Composable
    private fun WardrobeHome() {
        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = { BottomBar(TopLevelDestination.WARDROBE, onSelect = {}, onAdd = {}, badges = mapOf(TopLevelDestination.SETTINGS to 2)) },
        ) { padding ->
            Box(Modifier.padding(padding)) {
                WardrobeContent(
                    state = WardrobeUiState(
                        loading = false,
                        garments = sampleSummaries(),
                        totalCount = 128,
                        taxonomy = taxonomy,
                        filters = WardrobeFilters(),
                        pendingAnalysis = 3,
                        aiConfigured = true,
                    ),
                    importProgress = null,
                    failedAnalysis = 0,
                    snackbar = remember { SnackbarHostState() },
                    actions = WardrobeActions(),
                )
            }
        }
    }

    /** @param hardware 用硬件渲染截图：模糊等 RenderEffect 只在硬件渲染时生效（玻璃效果的标识需要） */
    private fun shoot(name: String, theme: ThemeMode, dynamic: Boolean = false, hardware: Boolean = false, content: @Composable () -> Unit) {
        if (hardware) System.setProperty("robolectric.pixelCopyRenderMode", "hardware")
        try {
            compose.setContent {
                val locale = LocalConfiguration.current.locales[0]
                check(LocaleListCompat.matchesLanguageAndScript(Locale.forLanguageTag(localeTag), locale)) {
                    "Expected screenshot in $localeTag, got $locale"
                }
                WardrobeTheme(themeMode = theme, dynamicColor = dynamic) { content() }
            }
            // 等图片在后台解码完成
            repeat(30) {
                Thread.sleep(50)
                compose.waitForIdle()
            }
            val bitmap = compose.onRoot().captureToImage().asAndroidBitmap()
            File(outDir, "$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        } finally {
            if (hardware) System.clearProperty("robolectric.pixelCopyRenderMode")
        }
    }

    // ------------------------------------------------------------------ 示例数据

    private val now = 1_759_000_000_000L

    private fun item(id: String, kind: TaxonomyKind, name: String, order: Int) =
        TaxonomyItem(id = id, kind = kind, name = name, sortOrder = order, createdAt = now, updatedAt = now)

    private val taxonomy = TaxonomySnapshot(
        listOf("tops", "shirts", "trousers", "dresses", "coats", "shoes", "bags", "accessories")
            .mapIndexed { i, key -> item("c$i", TaxonomyKind.CATEGORY, example(key), i) } +
            listOf("minimal", "work", "vintage").mapIndexed { i, key -> item("s$i", TaxonomyKind.STYLE, example(key), i) } +
            listOf("closet_a", "closet_b", "shoe_rack").mapIndexed { i, key -> item("l$i", TaxonomyKind.LOCATION, example(key), i) },
    )

    private fun summary(
        id: String,
        name: String,
        image: String,
        category: String,
        location: String? = null,
        favorite: Boolean = false,
        status: AnalysisStatus = AnalysisStatus.DONE,
    ): GarmentSummary {
        val (w, h) = sizes.getValue(image)
        return GarmentSummary(
            id = id,
            name = name,
            categoryIds = listOf(category),
            locationId = location,
            thumbName = "thumbs/$image.jpg",
            favorite = favorite,
            primaryColor = null,
            aiStatus = status,
            createdAt = now,
            updatedAt = now,
            coverAspect = w.toFloat() / h,
        )
    }

    private fun sampleSummaries() = listOf(
        summary("1", example("tee"), "tee", "c0", "l0", status = AnalysisStatus.RUNNING),
        summary("2", example("dress"), "dress", "c3", "l0", favorite = true),
        summary("3", example("sneaker"), "sneaker", "c5", "l2", favorite = true),
        summary("4", example("jeans"), "jeans", "c2", "l1"),
        summary("5", example("coat"), "coat", "c4", "l1"),
        summary("6", example("hat"), "hat", "c7"),
        summary("7", example("shirt"), "shirt", "c1", "l0"),
        summary("8", example("bag"), "bag", "c6"),
    )

    private fun model(id: String, name: String, image: String?, default: Boolean = false) = BodyProfile(
        id = id,
        name = name,
        heightCm = 165f,
        weightKg = 52f,
        bustCm = 84f,
        waistCm = 66f,
        hipCm = 90f,
        shoulderCm = 39f,
        inseamCm = 76f,
        isDefault = default,
        frontImage = image,
        createdAt = now,
        updatedAt = now,
    )

    private fun outfit(id: String, image: String) =
        Outfit(id = id, name = "", frontImage = image, createdAt = now, updatedAt = now)

    private fun sampleGarment(): Garment {
        fun image(id: String, name: String, order: Int): GarmentImage {
            val (w, h) = sizes.getValue(name)
            return GarmentImage(
                id = id,
                garmentId = "g",
                fileName = "thumbs/$name.jpg",
                thumbName = "thumbs/$name.jpg",
                width = w,
                height = h,
                sortOrder = order,
                createdAt = now,
                updatedAt = now,
            )
        }
        return Garment(
            id = "g",
            name = example("coat"),
            categoryIds = listOf("c4"),
            styleIds = listOf("s0", "s1"),
            locationId = "l1",
            notes = example("coat_notes"),
            tags = GarmentTags(
                values = mapOf(
                    TagDimension.COLOR.key to listOf(example("camel")),
                    TagDimension.SEASON.key to listOf(example("season")),
                    TagDimension.MATERIAL.key to listOf(example("wool")),
                ),
                description = example("coat_description"),
            ),
            brand = "COS",
            size = "M",
            price = 1290.0,
            favorite = true,
            images = listOf(image("i1", "coat", 0), image("i2", "shirt", 1), image("i3", "jeans", 2)),
            aiStatus = AnalysisStatus.DONE,
            analyzedBy = "qwen-vl-max",
            analyzedAt = now,
            createdAt = now,
            updatedAt = now,
        )
    }
}
