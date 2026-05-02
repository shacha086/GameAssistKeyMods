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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.font.FontWeight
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

class MainActivity : AppViewsActivity() {

    private val homeComponent by lazy { ComponentName(packageName, "${BuildConfig.APPLICATION_ID}.Home") }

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
        var hideLauncherIcon by remember { mutableStateOf(!isLauncherIconShowingProvider()) }
        LaunchedEffect(Unit) { hideLauncherIcon = !isLauncherIconShowingProvider() }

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

                Spacer(Modifier.height(14.dp))

                StatusCard(
                    isModuleActive = isModuleActive,
                    moduleVersionName = moduleVersionName,
                    executorName = executorName,
                    executorApiLevel = executorApiLevel
                )

                Spacer(Modifier.height(10.dp))

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 10.dp)
                ) {
                    SettingsCard(
                        hideLauncherIcon = hideLauncherIcon,
                        onHideLauncherIconChange = { checkedHide ->
                            hideLauncherIcon = checkedHide
                            // checkedHide=true => hide icon => isShow=false
                            onSetLauncherIconShowing(!checkedHide)
                        }
                    )

                    Spacer(Modifier.height(10.dp))

                    PromotionItem(stringRes = R.string.about_module, imageRes = R.mipmap.ic_yukihookapi)

                    Spacer(Modifier.height(10.dp))

                    PromotionItem(stringRes = R.string.about_module_extension, imageRes = R.mipmap.ic_kavaref)
                }
            }
        }
    }

    @Composable
    private fun Header(onGithubClick: () -> Unit) {
        val textGray = MaterialTheme.colorScheme.onSurface
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 15.dp)
                .padding(top = 13.dp, bottom = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.app_name),
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = textGray,
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold
            )
            IconButton(onClick = onGithubClick, modifier = Modifier.size(27.dp)) {
                Image(
                    painter = painterResource(R.mipmap.ic_github),
                    contentDescription = "GitHub",
                    modifier = Modifier.fillMaxSize().alpha(0.85f)
                )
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

//                    Spacer(Modifier.height(5.dp))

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
    private fun SettingsCard(
        hideLauncherIcon: Boolean,
        onHideLauncherIconChange: (Boolean) -> Unit
    ) {
        val textGray = MaterialTheme.colorScheme.onSurface
        val textDark = MaterialTheme.colorScheme.onSurfaceVariant
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
                .background(color = Color(0x66E4E4E4), shape = RoundedCornerShape(15.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 15.dp, vertical = 15.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Image(
                        painter = painterResource(R.mipmap.ic_home),
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(Modifier.size(10.dp))
                    Text(
                        text = stringResource(R.string.display_settings),
                        modifier = Modifier.alpha(0.85f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = textGray,
                        fontSize = 12.sp,
                        lineHeight = 12.sp
                    )
                }

                Spacer(Modifier.height(10.dp))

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

                Spacer(Modifier.height(10.dp))

                Text(
                    text = stringResource(R.string.hide_app_icon_on_launcher_tip),
                    modifier = Modifier.alpha(0.6f),
                    color = textDark,
                    fontSize = 12.sp,
                    lineHeight = 18.sp
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    text = stringResource(R.string.hide_app_icon_on_launcher_notice),
                    modifier = Modifier.alpha(0.6f),
                    color = Color(0xFFFF5722),
                    fontSize = 12.sp,
                    lineHeight = 18.sp
                )
            }
        }
    }

    @Composable
    private fun PromotionItem(
        @StringRes stringRes: Int,
        @DrawableRes imageRes: Int
    ) {
        val textColor = MaterialTheme.colorScheme.onSurface

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 15.dp)
                .background(color = Color(0x66E4E4E4), shape = RoundedCornerShape(15.dp))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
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
                val normalizedUrl = if (rawUrl.startsWith("http", ignoreCase = true)) rawUrl else "https://$rawUrl"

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
            SurfaceBackground(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                PreviewMainContent()
            }
        }
    }

    @Preview(name = "Main - Dark", showBackground = true, backgroundColor = 0xFF2D2D2D)
    @Composable
    private fun PreviewMainDark() {
        GameAssistKeyModsTheme(darkTheme = true, dynamicColor = false) {
            SurfaceBackground(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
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