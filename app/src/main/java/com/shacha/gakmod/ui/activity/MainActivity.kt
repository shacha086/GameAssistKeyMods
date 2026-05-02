@file:Suppress("SetTextI18n")

package com.shacha.gakmod.ui.activity

import android.content.ComponentName
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.View
import androidx.activity.compose.setContent
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.highcapable.betterandroid.system.extension.component.disableComponent
import com.highcapable.betterandroid.system.extension.component.enableComponent
import com.highcapable.betterandroid.system.extension.component.isComponentEnabled
import com.highcapable.betterandroid.ui.component.activity.AppViewsActivity
import com.highcapable.yukihookapi.YukiHookAPI
import com.shacha.gakmod.BuildConfig
import com.shacha.gakmod.R
import com.shacha.gakmod.ui.activity.ui.theme.GameAssistKeyModsTheme
import com.shacha.gakmod.ui.activity.ui.theme.White
import android.R as Android_R
import androidx.compose.material3.IconButton
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.text.input.KeyboardType
import androidx.core.text.isDigitsOnly
import com.highcapable.yukihookapi.hook.factory.prefs
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.mapNotNull

class MainActivity : AppViewsActivity() {

    private val homeComponent by lazy {
        ComponentName(
            packageName,
            "${BuildConfig.APPLICATION_ID}.Home"
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Keep existing base activity background (safe even with Compose)
        findViewById<View>(Android_R.id.content).setBackgroundResource(R.color.colorThemeBackground)

        setContent {
            GameAssistKeyModsTheme {
                SurfaceBackground(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainScreen(
                        isModuleActive = YukiHookAPI.Status.isXposedModuleActive,
                        moduleVersionName = BuildConfig.VERSION_NAME,
                        executorName = YukiHookAPI.Status.Executor.name,
                        executorApiLevel = YukiHookAPI.Status.Executor.apiLevel,
                        isLauncherIconShowingProvider = { isLauncherIconShowing },
                        onSetLauncherIconShowing = { isShow -> hideOrShowLauncherIcon(isShow) }
                    )
                }
            }
        }
    }

    @Composable
    private fun SurfaceBackground(
        modifier: Modifier = Modifier,
        color: Color,
        content: @Composable () -> Unit
    ) {
        Box(modifier = modifier.background(color)) { content() }
    }

    /** Small reusable vertical spacer to reduce noise. */
    @Composable
    private fun VSpacer(height: Int) {
        Spacer(Modifier.height(height.dp))
    }

    /**
     * Common card container used across the screen.
     * Keeps background/shape/padding consistent and makes content reuse easier.
     */
    @Composable
    private fun AppCard(
        modifier: Modifier = Modifier,
        backgroundColor: Color,
        contentPadding: PaddingValues,
        shape: RoundedCornerShape = RoundedCornerShape(15.dp),
        content: @Composable ColumnScope.() -> Unit
    ) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .background(color = backgroundColor, shape = shape)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(contentPadding),
                content = content
            )
        }
    }

    /** Row: left icon + spacing + slot (caller provides content). */
    @Composable
    private fun IconTextRow(
        @DrawableRes iconRes: Int,
        iconSize: Int,
        spacing: Int,
        modifier: Modifier = Modifier,
        iconTint: Color? = null,
        content: @Composable RowScope.() -> Unit
    ) {
        Row(
            modifier = modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (iconTint != null) {
                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = null,
                    modifier = Modifier.size(iconSize.dp),
                    tint = iconTint
                )
            } else {
                Image(
                    painter = painterResource(iconRes),
                    contentDescription = null,
                    modifier = Modifier.size(iconSize.dp)
                )
            }
            Spacer(Modifier.width(spacing.dp))
            content()
        }
    }

    /** Settings section header: small icon + small title text. */
    @Composable
    private fun SectionHeaderRow(
        @DrawableRes iconRes: Int,
        title: String,
        titleColor: Color,
        modifier: Modifier = Modifier
    ) {
        IconTextRow(
            iconRes = iconRes,
            iconSize = 15,
            spacing = 10,
            modifier = modifier
        ) {
            Text(
                text = title,
                modifier = Modifier.alpha(0.85f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = titleColor,
                fontSize = 12.sp,
                lineHeight = 12.sp
            )
        }
    }

    @Composable
    private fun Header(
        onGithubClick: () -> Unit
    ) {
        // Keep existing layout: top area with app name and GitHub button.
        // (Reconstructed based on current resources/imports used in this file.)
        val insets = WindowInsets.statusBars.asPaddingValues()

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = 20.dp,
                    end = 20.dp,
                    top = 20.dp + insets.calculateTopPadding(),
                    bottom = 0.dp
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.app_name),
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 22.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = BuildConfig.APPLICATION_ID,
                    modifier = Modifier.alpha(0.6f),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            IconButton(onClick = onGithubClick) {
                Icon(
                    painter = painterResource(R.mipmap.ic_github),
                    contentDescription = "GitHub",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }

    @Composable
    private fun MainScreen(
        isModuleActive: Boolean,
        moduleVersionName: String,
        executorName: String,
        executorApiLevel: Int,
        isLauncherIconShowingProvider: () -> Boolean,
        onSetLauncherIconShowing: (Boolean) -> Unit
    ) {
        // The original switch semantics: checked = hide icon, so we store "hide" as state
        var hideLauncherIcon by remember { mutableStateOf(false) }
        var skillMaxCount by remember { mutableIntStateOf(100) }
        var clickMaxCount by remember { mutableIntStateOf(100) }
        LaunchedEffect(Unit) { hideLauncherIcon = !isLauncherIconShowingProvider() }
        LaunchedEffect(Unit) {
            skillMaxCount = prefs("options").getInt("skill_max_count", 100)
            clickMaxCount = prefs("options").getInt("click_max_count", 100)
        }
        Scaffold { insetsPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(insetsPadding)
            ) {
                Header(
                    onGithubClick = {
                        // TODO: open GitHub
                    }
                )

                VSpacer(14)

                StatusCard(
                    isModuleActive = isModuleActive,
                    moduleVersionName = moduleVersionName,
                    executorName = executorName,
                    executorApiLevel = executorApiLevel
                )

                VSpacer(10)

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 10.dp)
                ) {
                    OptionSettingsCard(
                        skillMaxCount = skillMaxCount,
                        onSkillMaxCount = {
                            skillMaxCount = it
                            prefs("options").edit { putInt("skill_max_count", it) }
                        },
                        clickMaxCount = clickMaxCount,
                        onClickMaxCount = {
                            clickMaxCount = it
                            prefs("options").edit { putInt("click_max_count", it) }
                        }
                    )

                    VSpacer(10)

                    DisplaySettingsCard(
                        hideLauncherIcon = hideLauncherIcon,
                        onHideLauncherIconChange = { checkedHide ->
                            hideLauncherIcon = checkedHide
                            // checkedHide=true => hide icon => isShow=false
                            onSetLauncherIconShowing(!checkedHide)
                        }
                    )

                    VSpacer(10)

                    PromotionItem(
                        stringRes = R.string.about_module,
                        imageRes = R.mipmap.ic_yukihookapi
                    )

                    VSpacer(10)

                    PromotionItem(
                        stringRes = R.string.about_module_extension,
                        imageRes = R.mipmap.ic_kavaref
                    )
                }
            }
        }
    }

    @Composable
    private fun StatusCard(
        isModuleActive: Boolean,
        moduleVersionName: String,
        executorName: String,
        executorApiLevel: Int
    ) {
        // Compose's painterResource does not support XML <shape> drawables.
        // We replace the background Image with Modifier.background using the equivalent color and shape.
        val bgColor = if (isModuleActive) Color(0xFF26A69A) else Color(0x661B1B1B)
        val iconRes = if (isModuleActive) R.mipmap.ic_success else R.mipmap.ic_warn

        // Status card uses the same shape but custom internal paddings.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 15.dp)
                .background(color = bgColor, shape = RoundedCornerShape(15.dp))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 25.dp, end = 15.dp, top = 12.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = null,
                    modifier = Modifier.size(25.dp),
                    tint = White
                )
                Spacer(Modifier.size(18.dp))
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = stringResource(
                            if (isModuleActive) R.string.module_is_activated else R.string.module_not_activated
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = Color.White,
                        fontSize = 18.sp,
                        lineHeight = 20.sp
                    )

                    Text(
                        text = stringResource(R.string.module_version, moduleVersionName),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 13.sp,
                        lineHeight = 26.sp
                    )

                    Text(
                        text = "- Your custom text here -",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 13.sp,
                        lineHeight = 20.sp
                    )

                    if (isModuleActive) {
                        val executorText = if (executorApiLevel > 0)
                            "Activated by $executorName API $executorApiLevel"
                        else "Activated by $executorName"
                        Text(
                            text = executorText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = Color.White.copy(alpha = 0.6f),
                            fontSize = 11.sp,
                            lineHeight = 20.sp
                        )
                    }
                }
            }
        }
    }

    @Composable
    private fun OptionSettingsCard(
        skillMaxCount: Int,
        onSkillMaxCount: (Int) -> Unit,
        clickMaxCount: Int,
        onClickMaxCount: (Int) -> Unit
    ) {
        val textGray = MaterialTheme.colorScheme.onSurface

        AppCard(
            modifier = Modifier.padding(horizontal = 15.dp),
            backgroundColor = Color(0x66E4E4E4),
            contentPadding = PaddingValues(horizontal = 15.dp, vertical = 15.dp)
        ) {

            SectionHeaderRow(
                iconRes = R.mipmap.ic_home,
                title = stringResource(R.string.option_settings),
                titleColor = textGray
            )

            VSpacer(10)

            NumberFieldSetting(stringResource(R.string.skill_max_count),
                skillMaxCount, onSkillMaxCount)

            VSpacer(10)

            NumberFieldSetting(stringResource(R.string.click_max_count),
                clickMaxCount, onClickMaxCount)
        }
    }

    @OptIn(FlowPreview::class)
    @Composable
    private fun NumberFieldSetting(
        settingName: String,
        value: Int,
        onValueChange: (Int) -> Unit
    ) {
        val textFieldState = rememberTextFieldState(value.toString())
        LaunchedEffect(textFieldState) {
            snapshotFlow { textFieldState.text.toString() }
                .debounce(500)
                .mapNotNull { it.toIntOrNull() }
                .collect {
                    onValueChange(it)
                }
        }
        LaunchedEffect(value) {
            val current = textFieldState.text.toString().toIntOrNull()
            if (current != value) {
                textFieldState.setTextAndPlaceCursorAtEnd(value.toString())
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = settingName,
                modifier = Modifier.weight(1f),
                fontSize = 15.sp
            )
            OutlinedTextField(
                textFieldState,
                modifier = Modifier
                    .widthIn(min = 64.dp, max = 128.dp)
                    .width(64.dp)
                    .height(32.dp),
                inputTransformation = {
                    if (!asCharSequence().isDigitsOnly()) {
                        revertAllChanges()
                    }
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                ),
                lineLimits = TextFieldLineLimits.SingleLine,
                shape = RoundedCornerShape(24.0.dp),
                contentPadding = PaddingValues(
                    vertical = 4.dp,
                    horizontal = 12.dp
                ),
            )
        }
    }

    @Composable
    private fun DisplaySettingsCard(
        hideLauncherIcon: Boolean,
        onHideLauncherIconChange: (Boolean) -> Unit
    ) {
        val textGray = MaterialTheme.colorScheme.onSurface
        val textDark = MaterialTheme.colorScheme.onSurfaceVariant

        AppCard(
            modifier = Modifier.padding(horizontal = 15.dp),
            backgroundColor = Color(0x66E4E4E4),
            contentPadding = PaddingValues(horizontal = 15.dp, vertical = 15.dp)
        ) {
            SectionHeaderRow(
                iconRes = R.mipmap.ic_home,
                title = stringResource(R.string.display_settings),
                titleColor = textGray
            )

            VSpacer(10)

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.hide_app_icon_on_launcher),
                    modifier = Modifier.weight(1f),
                    color = textGray,
                    fontSize = 15.sp
                )
                Switch(
                    modifier = Modifier.height(8.dp),
                    checked = hideLauncherIcon,
                    onCheckedChange = onHideLauncherIconChange
                )
            }

            VSpacer(10)

            Text(
                text = stringResource(R.string.hide_app_icon_on_launcher_tip),
                modifier = Modifier.alpha(0.6f),
                color = textDark,
                fontSize = 12.sp,
                lineHeight = 18.sp
            )

            VSpacer(4)

            Text(
                text = stringResource(R.string.hide_app_icon_on_launcher_notice),
                modifier = Modifier.alpha(0.6f),
                color = Color(0xFFFF5722),
                fontSize = 12.sp,
                lineHeight = 18.sp
            )
        }
    }

    @Composable
    private fun PromotionItem(
        @StringRes stringRes: Int,
        @DrawableRes imageRes: Int
    ) {
        val textColor = MaterialTheme.colorScheme.onSurface

        AppCard(
            modifier = Modifier.padding(horizontal = 15.dp),
            backgroundColor = Color(0x66E4E4E4),
            contentPadding = PaddingValues(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(imageRes),
                    contentDescription = null,
                    modifier = Modifier.size(35.dp)
                )
                Spacer(Modifier.size(10.dp))

                val rawText = stringResource(stringRes)
                val annotated = remember(rawText, textColor) {
                    buildUrlAnnotatedString(
                        text = rawText,
                        linkStyle = SpanStyle(
                            color = textColor,
                            textDecoration = TextDecoration.Underline
                        )
                    )
                }

                Text(
                    text = annotated,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    style = TextStyle(
                        color = textColor,
                        fontSize = 11.sp,
                        lineHeight = 17.sp
                    )
                )
            }
        }
    }

    private fun buildUrlAnnotatedString(text: String, linkStyle: SpanStyle): AnnotatedString {
        // Rough equivalent of Linkify.WEB_URLS for typical http(s) + www.* links.
        val urlRegex = Regex(
            pattern = "((?:https?://|www\\.)[\\w\\-]+(?:\\.[\\w\\-]+)+(?:/[\\w\\-._~:/?#\\[\\]@!$&'()*+,;=%]*)?)",
            option = RegexOption.IGNORE_CASE
        )

        return AnnotatedString.Builder().apply {
            var lastIndex = 0
            for (m in urlRegex.findAll(text)) {
                val start = m.range.first
                val endExclusive = m.range.last + 1

                if (start > lastIndex) append(text.substring(lastIndex, start))

                val rawUrl = m.value
                val normalizedUrl =
                    if (rawUrl.startsWith("http", ignoreCase = true)) rawUrl else "https://$rawUrl"

                // Attach a clickable URL annotation (handled by Text automatically)
                pushLink(LinkAnnotation.Url(url = normalizedUrl))
                pushStyle(linkStyle)
                append(rawUrl)
                pop() // style
                pop() // link

                lastIndex = endExclusive
            }
            if (lastIndex < text.length) append(text.substring(lastIndex))
        }.toAnnotatedString()
    }

    /**
     * Hide or show launcher icons
     *
     * - You may need the latest version of LSPosed to enable the function of hiding launcher
     *   icons in higher version systems
     *
     * 隐藏或显示启动器图标
     *
     * - 你可能需要 LSPosed 的最新版本以开启高版本系统中隐藏 APP 桌面图标功能
     * @param isShow whether to display / 是否显示
     */
    private fun hideOrShowLauncherIcon(isShow: Boolean) {
        if (isShow)
            packageManager?.enableComponent(homeComponent, PackageManager.DONT_KILL_APP)
        else packageManager?.disableComponent(homeComponent, PackageManager.DONT_KILL_APP)
    }

    /**
     * Get launcher icon state
     *
     * 获取启动器图标状态
     * @return [Boolean] whether to display / 是否显示
     */
    private val isLauncherIconShowing
        get() = packageManager?.isComponentEnabled(homeComponent) == true

    @Preview(name = "Main - Light", showBackground = true, backgroundColor = 0xFFFFFFFF)
    @Composable
    private fun PreviewMainLight() {
        GameAssistKeyModsTheme(darkTheme = false, dynamicColor = false) {
            SurfaceBackground(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                PreviewMainContent()
            }
        }
    }

    @Preview(name = "Main - Dark", showBackground = true, backgroundColor = 0xFF2D2D2D)
    @Composable
    private fun PreviewMainDark() {
        GameAssistKeyModsTheme(darkTheme = true, dynamicColor = false) {
            SurfaceBackground(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                PreviewMainContent()
            }
        }
    }

    @Composable
    private fun PreviewMainContent() {
        // Preview-only content: no references to Activity/packageManager/YukiHookAPI.
        MainScreen(
            isModuleActive = true,
            moduleVersionName = "1.0.0",
            executorName = "LSPosed",
            executorApiLevel = 0,
            isLauncherIconShowingProvider = { true },
            onSetLauncherIconShowing = {}
        )
    }
}