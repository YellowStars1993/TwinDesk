// TwinDesk — Copyright (C) 2026 inukaasith. GPL-3.0, see LICENSE.
package com.twindesk.tv

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Locale

class TvLocaleTest {
    @Test fun explicitChoiceOverridesSystem() {
        assertEquals("en", TvLocale.resolveLanguage("en", Locale.SIMPLIFIED_CHINESE))
        assertEquals("zh-CN", TvLocale.resolveLanguage("zh-CN", Locale.ENGLISH))
    }
    @Test fun fallbackRecognizesSimplifiedNotTraditional() {
        assertEquals("zh-CN", TvLocale.resolveLanguage("", Locale.forLanguageTag("zh-Hans-SG")))
        assertEquals("en", TvLocale.resolveLanguage("", Locale.forLanguageTag("zh-Hant-TW")))
        assertEquals("en", TvLocale.resolveLanguage("bad", Locale.ENGLISH))
    }
    @Test fun interpolationDoesNotReparseNames() {
        assertEquals("已连接 PC {count} $7：3", TvLocale.format("已连接 {name}：{count}", mapOf("name" to "PC {count} $7", "count" to 3)))
    }
}
