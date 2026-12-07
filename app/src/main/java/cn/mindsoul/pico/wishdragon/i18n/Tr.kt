package cn.mindsoul.pico.wishdragon.i18n

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.util.Locale

object AppLang {
    var mode by mutableStateOf("system")
}

val isZh: Boolean
    get() = when (AppLang.mode) {
        "zh" -> true
        "en" -> false
        else -> Locale.getDefault().language == "zh"
    }

fun tr(zh: String, en: String): String = if (isZh) zh else en

private const val PREFS = "app_lang"
private const val KEY_MODE = "mode"

private fun normalize(mode: String?): String = when (mode) {
    "zh", "en" -> mode
    else -> "system"
}

fun initAppLang(context: Context) {
    AppLang.mode = normalize(context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_MODE, "system"))
}

fun setAppLang(context: Context, mode: String) {
    val m = normalize(mode)
    context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY_MODE, m).apply()
    AppLang.mode = m
}

private val cjk = Regex("[\\u3400-\\u9fff]")

/** Server-provided text: shown as-is in Chinese mode; replaced by [fallbackEn] in English mode when it contains CJK. */
fun serverText(message: String?, fallbackZh: String, fallbackEn: String): String {
    val m = message?.takeIf { it.isNotBlank() } ?: return tr(fallbackZh, fallbackEn)
    return if (!isZh && cjk.containsMatchIn(m)) fallbackEn else m
}
