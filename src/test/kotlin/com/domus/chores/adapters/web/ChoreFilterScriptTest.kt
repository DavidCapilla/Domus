package com.domus.chores.adapters.web

import org.htmlunit.WebClient
import org.htmlunit.html.HtmlElement
import org.htmlunit.html.HtmlPage
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ChoreFilterScriptTest {
    @Test
    fun `only shows cards and sections matching the selected area`() {
        withDashboard { page ->
            clickAreaFilter(page, "KITCHEN")

            assertFalse(isCardHidden(page, "KITCHEN"))
            assertTrue(isCardHidden(page, "BATHROOM"))
            assertTrue(isCardHidden(page, "NONE"))
            assertFalse(isSectionHidden(page, "kitchen-section"))
            assertTrue(isSectionHidden(page, "bathroom-section"))
            assertTrue(isSectionHidden(page, "none-section"))
            assertTrue(hasClass(areaFilterButton(page, "KITCHEN"), "bg-blue-600"))
            assertFalse(hasClass(areaFilterButton(page, "BATHROOM"), "bg-blue-600"))
        }
    }

    @Test
    fun `all shows every card and section`() {
        withDashboard { page ->
            clickAreaFilter(page, "KITCHEN")
            clickAreaFilter(page, "ALL")

            assertFalse(isCardHidden(page, "KITCHEN"))
            assertFalse(isCardHidden(page, "BATHROOM"))
            assertFalse(isCardHidden(page, "NONE"))
            assertFalse(isSectionHidden(page, "kitchen-section"))
            assertFalse(isSectionHidden(page, "bathroom-section"))
            assertFalse(isSectionHidden(page, "none-section"))
            assertTrue(hasClass(areaFilterButton(page, "ALL"), "bg-blue-600"))
        }
    }

    @Test
    fun `no area filter shows only cards without an area`() {
        withDashboard { page ->
            clickAreaFilter(page, "NONE")

            assertTrue(isCardHidden(page, "KITCHEN"))
            assertTrue(isCardHidden(page, "BATHROOM"))
            assertFalse(isCardHidden(page, "NONE"))
            assertTrue(isSectionHidden(page, "kitchen-section"))
            assertTrue(isSectionHidden(page, "bathroom-section"))
            assertFalse(isSectionHidden(page, "none-section"))
        }
    }

    @Test
    fun `assignee filter shows only that member cards`() {
        withDashboard { page ->
            clickAssigneeFilter(page, "david")

            assertFalse(isCardHidden(page, "KITCHEN"))
            assertTrue(isCardHidden(page, "BATHROOM"))
            assertTrue(isCardHidden(page, "NONE"))
            assertFalse(isSectionHidden(page, "kitchen-section"))
            assertTrue(isSectionHidden(page, "bathroom-section"))
            assertTrue(isSectionHidden(page, "none-section"))
            assertTrue(hasClass(assigneeFilterButton(page, "david"), "bg-blue-600"))
            assertFalse(hasClass(assigneeFilterButton(page, "partner"), "bg-blue-600"))
        }
    }

    @Test
    fun `unassigned assignee filter shows only unassigned cards`() {
        withDashboard { page ->
            clickAssigneeFilter(page, "NONE")

            assertTrue(isCardHidden(page, "KITCHEN"))
            assertTrue(isCardHidden(page, "BATHROOM"))
            assertFalse(isCardHidden(page, "NONE"))
            assertTrue(isSectionHidden(page, "kitchen-section"))
            assertTrue(isSectionHidden(page, "bathroom-section"))
            assertFalse(isSectionHidden(page, "none-section"))
        }
    }

    @Test
    fun `area and assignee filters compose`() {
        withDashboard { page ->
            clickAreaFilter(page, "KITCHEN")
            clickAssigneeFilter(page, "partner")

            assertTrue(isCardHidden(page, "KITCHEN"))
            assertTrue(isCardHidden(page, "BATHROOM"))
            assertTrue(isCardHidden(page, "NONE"))
            assertTrue(isSectionHidden(page, "kitchen-section"))
            assertTrue(isSectionHidden(page, "bathroom-section"))
            assertTrue(isSectionHidden(page, "none-section"))

            clickAreaFilter(page, "ALL")

            assertTrue(isCardHidden(page, "KITCHEN"))
            assertFalse(isCardHidden(page, "BATHROOM"))
            assertTrue(isCardHidden(page, "NONE"))
            assertTrue(isSectionHidden(page, "kitchen-section"))
            assertFalse(isSectionHidden(page, "bathroom-section"))
            assertTrue(isSectionHidden(page, "none-section"))
        }
    }

    @Test
    fun `everyone resets the assignee filter`() {
        withDashboard { page ->
            clickAssigneeFilter(page, "david")
            clickAssigneeFilter(page, "ALL")

            assertFalse(isCardHidden(page, "KITCHEN"))
            assertFalse(isCardHidden(page, "BATHROOM"))
            assertFalse(isCardHidden(page, "NONE"))
            assertTrue(hasClass(assigneeFilterButton(page, "ALL"), "bg-blue-600"))
        }
    }

    @Test
    fun `filter toggle shows and hides the filters`() {
        withDashboard { page ->
            val toggle: HtmlElement = page.getHtmlElementById("filter-toggle")

            toggle.click<HtmlPage>()
            assertFalse(hasClass(page.getHtmlElementById("chore-filters"), "hidden"))
            assertEquals("true", toggle.getAttribute("aria-expanded"))

            toggle.click<HtmlPage>()
            assertTrue(hasClass(page.getHtmlElementById("chore-filters"), "hidden"))
            assertEquals("false", toggle.getAttribute("aria-expanded"))
        }
    }

    private fun withDashboard(block: (HtmlPage) -> Unit) {
        val script =
            checkNotNull(javaClass.getResource("/static/js/chore-filter.js")) {
                "chore-filter.js not found on classpath"
            }.readText()

        val html =
            """
            <!DOCTYPE html>
            <html>
            <body>
            <button type="button" id="filter-toggle" aria-controls="chore-filters" aria-expanded="false"
                    onclick="toggleFilters()">Filters</button>
            <div id="chore-list">
                <div id="chore-filters">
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
                    <div id="assignee-filter">
                        <button type="button" data-filter-assignee="ALL"
                                onclick="filterByAssignee(this.getAttribute('data-filter-assignee'))">Everyone</button>
                        <button type="button" data-filter-assignee="david"
                                onclick="filterByAssignee(this.getAttribute('data-filter-assignee'))">David</button>
                        <button type="button" data-filter-assignee="partner"
                                onclick="filterByAssignee(this.getAttribute('data-filter-assignee'))">Partner</button>
                        <button type="button" data-filter-assignee="NONE"
                                onclick="filterByAssignee(this.getAttribute('data-filter-assignee'))">Unassigned</button>
                    </div>
                </div>
                <div data-section id="kitchen-section">
                    <div class="card" data-area="KITCHEN" data-assignee="david">Kitchen chore</div>
                </div>
                <div data-section id="bathroom-section">
                    <div class="card" data-area="BATHROOM" data-assignee="partner">Bathroom chore</div>
                </div>
                <div data-section id="none-section">
                    <div class="card" data-area="NONE" data-assignee="NONE">No area chore</div>
                </div>
            </div>
            <script>
            $script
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

    private fun clickAreaFilter(
        page: HtmlPage,
        area: String,
    ) {
        areaFilterButton(page, area).click<HtmlPage>()
    }

    private fun clickAssigneeFilter(
        page: HtmlPage,
        assignee: String,
    ) {
        assigneeFilterButton(page, assignee).click<HtmlPage>()
    }

    private fun areaFilterButton(
        page: HtmlPage,
        area: String,
    ): HtmlElement = page.getByXPath<HtmlElement>("//button[@data-filter-area='$area']").first()

    private fun assigneeFilterButton(
        page: HtmlPage,
        assignee: String,
    ): HtmlElement = page.getByXPath<HtmlElement>("//button[@data-filter-assignee='$assignee']").first()

    private fun isCardHidden(
        page: HtmlPage,
        area: String,
    ): Boolean = hasClass(page.getByXPath<HtmlElement>("//*[@data-area='$area']").first(), "hidden")

    private fun isSectionHidden(
        page: HtmlPage,
        id: String,
    ): Boolean = hasClass(page.getHtmlElementById(id), "hidden")

    private fun hasClass(
        element: HtmlElement,
        className: String,
    ): Boolean = element.getAttribute("class").split(Regex("\\s+")).contains(className)
}
