package io.github.nix18.wardrobe.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import io.github.nix18.wardrobe.R
import io.github.nix18.wardrobe.ui.components.FormBlock
import io.github.nix18.wardrobe.ui.components.FormCard
import io.github.nix18.wardrobe.ui.components.SubPageTopBar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** 第三方组件：名称、版权方与许可 */
private class Component(val name: String, val owner: String, val license: String, val notice: String? = null)

private const val APACHE_2 = "Apache License 2.0"

private val Components = listOf(
    Component(
        "Jetpack Compose、Material 3、Activity、Lifecycle、Navigation、Room、DataStore、WorkManager、ExifInterface、Hilt",
        "The Android Open Source Project",
        APACHE_2,
    ),
    Component("Dagger / Hilt", "The Dagger Authors", APACHE_2),
    Component("Kotlin、kotlinx.coroutines、kotlinx.serialization", "JetBrains s.r.o. and Kotlin Programming Language contributors", APACHE_2),
    Component("OkHttp", "Square, Inc.", APACHE_2),
    Component("Coil", "Coil Contributors", APACHE_2),
    Component("Backdrop（AndroidLiquidGlass）、Shapes", "Kyant", APACHE_2),
    Component(
        "Apache Commons Net",
        "The Apache Software Foundation",
        APACHE_2,
        notice = "Apache Commons Net\nCopyright 2001-2026 The Apache Software Foundation\n\n" +
            "This product includes software developed at\nThe Apache Software Foundation (https://www.apache.org/).",
    ),
)

/** 开源许可：各组件的版权方与许可，以及 Apache License 2.0 全文 */
@Composable
fun LicensesScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val apache by produceState("") {
        value = withContext(Dispatchers.IO) {
            context.resources.openRawResource(R.raw.license_apache_2_0).bufferedReader().use { it.readText() }
        }
    }
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { SubPageTopBar(stringResource(R.string.licenses_title), onBack) },
    ) { padding ->
        Column(
            Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(top = 4.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            FormCard(footer = stringResource(R.string.licenses_google_terms)) {
                Components.forEach { component ->
                    FormBlock {
                        Text(component.name, style = MaterialTheme.typography.titleSmall)
                        Text(
                            "© ${component.owner} · ${component.license}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 2.dp),
                        )
                        component.notice?.let {
                            Text(
                                it,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 6.dp),
                            )
                        }
                    }
                }
            }
            FormCard(title = APACHE_2) {
                FormBlock {
                    SelectionContainer {
                        Text(
                            apache,
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}
