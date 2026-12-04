package com.domus.chores.adapters.web

import org.htmlunit.WebClient
import org.htmlunit.html.HtmlElement
import org.htmlunit.html.HtmlPage
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class AreaFilterScriptTest {

    @Test
    fun `only shows cards and sections matching the selected area`() {
        withDashboard { page ->
            clickFilter(page, "KITCHEN")

            assertFalse(isCardHidden(page, "KITCHEN"))
            assertTrue(isCardHidden(page, "BATHROOM"))
            assertTrue(isCardHidden(page, "NONE"))
            assertFalse(isSectionHidden(page, "kitchen-section"))
            assertTrue(isSectionHidden(page, "bathroom-section"))
            assertTrue(isSectionHidden(page, "none-section"))
            assertTrue(hasClass(filterButton(page, "KITCHEN"), "bg-blue-600"))
            assertFalse(hasClass(filterButton(page, "BATHROOM"), "bg-blue-600"))
        }
    }

    @Test
    fun `all shows every card and section`() {
        withDashboard { page ->
            clickFilter(page, "KITCHEN")
            clickFilter(page, "ALL")

            assertFalse(isCardHidden(page, "KITCHEN"))
            assertFalse(isCardHidden(page, "BATHROOM"))
            assertFalse(isCardHidden(page, "NONE"))
            assertFalse(isSectionHidden(page, "kitchen-section"))
            assertFalse(isSectionHidden(page, "bathroom-section"))
            assertFalse(isSectionHidden(page, "none-section"))
            assertTrue(hasClass(filterButton(page, "ALL"), "bg-blue-600"))
        }
    }

    @Test
    fun `no area filter shows only cards without an area`() {
        withDashboard { page ->
            clickFilter(page, "NONE")

            assertTrue(isCardHidden(page, "KITCHEN"))
            assertTrue(isCardHidden(page, "BATHROOM"))
            assertFalse(isCardHidden(page, "NONE"))
            assertTrue(isSectionHidden(page, "kitchen-section"))
            assertTrue(isSectionHidden(page, "bathroom-section"))
            assertFalse(isSectionHidden(page, "none-section"))
        }
    }

    private fun withDashboard(block: (HtmlPage) -> Unit) {
        val script = checkNotNull(javaClass.getResource("/static/js/area-filter.js")) {
            "area-filter.js not found on classpath"
        }.readText()

        val html = """
            <!DOCTYPE html>
            <html>
            <body>
            <div id="chore-list">
                <div id="area-filter">
                    <button type="button" data-filter-area="ALL"
                            onclick="filterByArea(this.getAttribute('data-filter-area'))">All</button>
                    <button type="button" data-filter-area="KITCHEN"
                            onclick="filterByArea(this.getAttribute('data-filter-area'))">Kitchen</button>
                    <button type="button" data-filter-area="BATHROOM"
                            onclick="filterByArea(this.getAttribute('data-filter-area'))">Bathroom</button>
                    <button type="button" data-filter-area="NONE"
                            onclick="filterByArea(this.getAttribute('data-filter-area'))">No Area</button>
                </div>
                <div data-section id="kitchen-section">
                    <div class="card" data-area="KITCHEN">Kitchen chore</div>
                </div>
                <div data-section id="bathroom-section">
                    <div class="card" data-area="BATHROOM">Bathroom chore</div>
                </div>
                <div data-section id="none-section">
                    <div class="card" data-area="NONE">No area chore</div>
                </div>
            </div>
            <script>
            ${script}
            </script>
            </body>
            </html>
        """.trimIndent()

        WebClient().use { client ->
            client.options.isJavaScriptEnabled = true
            client.options.isCssEnabled = false
            block(client.loadHtmlCodeIntoCurrentWindow(html))
        }
    }

    private fun clickFilter(page: HtmlPage, area: String) {
        filterButton(page, area).click<HtmlPage>()
    }

    private fun filterButton(page: HtmlPage, area: String): HtmlElement =
        page.getByXPath<HtmlElement>("//button[@data-filter-area='$area']").first()

    private fun isCardHidden(page: HtmlPage, area: String): Boolean =
        hasClass(page.getByXPath<HtmlElement>("//*[@data-area='$area']").first(), "hidden")

    private fun isSectionHidden(page: HtmlPage, id: String): Boolean =
        hasClass(page.getHtmlElementById(id), "hidden")

    private fun hasClass(element: HtmlElement, className: String): Boolean =
        element.getAttribute("class").split(Regex("\\s+")).contains(className)
}
