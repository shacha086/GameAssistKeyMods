package com.shacha.gakmod.util

import android.annotation.SuppressLint
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import com.highcapable.kavaref.KavaRef.Companion.resolve
import com.highcapable.kavaref.extension.toClass

internal fun buildUrlAnnotatedString(text: String, linkStyle: SpanStyle): AnnotatedString {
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

@SuppressLint("PrivateApi")
internal fun getProp(mKey: String) =
    "android.os.SystemProperties".toClass().resolve().method {
        name = "get"
        parameters(String::class.java)
    }.single().invoke(mKey)?.toString()
