package cn.mindsoul.pico.wishdragon

import cn.mindsoul.pico.wishdragon.i18n.AppLang
import cn.mindsoul.pico.wishdragon.i18n.serverText
import cn.mindsoul.pico.wishdragon.i18n.tr
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.util.Locale

class TrTest {
    private lateinit var saved: Locale

    @Before fun save() { saved = Locale.getDefault() }

    @After fun restore() {
        Locale.setDefault(saved)
        AppLang.mode = "system"
    }

    @Test fun englishMode() {
        AppLang.mode = "en"
        assertEquals("Make a wish", tr("许愿", "Make a wish"))
    }

    @Test fun chineseMode() {
        AppLang.mode = "zh"
        assertEquals("许愿", tr("许愿", "Make a wish"))
    }

    @Test fun systemFollowsLocale() {
        AppLang.mode = "system"
        Locale.setDefault(Locale.SIMPLIFIED_CHINESE)
        assertEquals("许愿", tr("许愿", "Make a wish"))
        Locale.setDefault(Locale.US)
        assertEquals("Make a wish", tr("许愿", "Make a wish"))
        Locale.setDefault(Locale.JAPAN)
        assertEquals("Make a wish", tr("许愿", "Make a wish"))
    }

    @Test fun serverChineseMessageFallsBackInEnglish() {
        AppLang.mode = "en"
        assertEquals("Failed", serverText("服务器错误", "失败", "Failed"))
        assertEquals("Rate limited", serverText("Rate limited", "失败", "Failed"))
        AppLang.mode = "zh"
        assertEquals("服务器错误", serverText("服务器错误", "失败", "Failed"))
        assertEquals("失败", serverText(null, "失败", "Failed"))
    }
}
