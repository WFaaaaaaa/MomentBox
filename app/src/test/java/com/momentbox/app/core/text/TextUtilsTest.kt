package com.momentbox.app.core.text

import org.junit.Assert.assertEquals
import org.junit.Test

class TextUtilsTest {

    @Test
    fun `标题为空时回退到内容首行`() {
        val title = TextUtils.displayTitle("", "\n\n  停车位 B2-108  \n靠近电梯口")
        assertEquals("停车位 B2-108", title)
    }

    @Test
    fun `标题优先`() {
        assertEquals("取件码", TextUtils.displayTitle(" 取件码 ", "8823"))
    }

    @Test
    fun `摘要折叠空白并截断`() {
        val summary = TextUtils.summaryOf("hello   \n\n  world", limit = 20)
        assertEquals("hello world", summary)
    }

    @Test
    fun `摘要超长会加省略号`() {
        val summary = TextUtils.summaryOf("a".repeat(50), limit = 10)
        assertEquals(10, summary.length)
        assertEquals(true, summary.endsWith("…"))
    }

    @Test
    fun `搜索文本转小写并拼接`() {
        val text = TextUtils.buildSearchText("停车位", null, "B2 ", "出行")
        assertEquals("停车位 b2 出行", text)
    }
}
