package com.domus.chores.adapters.web

import org.htmlunit.WebClient
import org.htmlunit.html.HtmlButton
import org.htmlunit.html.HtmlElement
import org.htmlunit.html.HtmlPage
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class CompleteChoreScriptTest {
    @Test
    fun `opens the completion modal and loads the form for the chore`() {
        withDashboard { page ->
            completeButton(page).click<HtmlPage>()

            assertFalse(hasClass(page.getHtmlElementById("complete-chore-modal"), "hidden"))
            assertEquals("GET", page.executeJavaScript("window.__ajaxMethod").javaScriptResult as String)
            assertEquals("/chores/chore-1/complete", page.executeJavaScript("window.__ajaxUrl").javaScriptResult as String)
            assertEquals(
                "#complete-modal-content",
                page.executeJavaScript("window.__ajaxTarget").javaScriptResult as String,
            )
        }
    }

    @Test
    fun `closes the completion modal`() {
        withDashboard { page ->
            completeButton(page).click<HtmlPage>()
            assertFalse(hasClass(page.getHtmlElementById("complete-chore-modal"), "hidden"))

            val close: HtmlElement = page.getHtmlElementById("close-complete-modal")
            close.click<HtmlPage>()

            assertTrue(hasClass(page.getHtmlElementById("complete-chore-modal"), "hidden"))
        }
    }

    private fun withDashboard(block: (HtmlPage) -> Unit) {
        val script =
            checkNotNull(javaClass.getResource("/static/js/dashboard.js")) {
                "dashboard.js not found on classpath"
            }.readText()
        val html =
            """
            <!DOCTYPE html>
            <html>
            <body>
            <div id="complete-chore-modal" class="fixed hidden">
                <div id="complete-modal-content"></div>
                <button type="button" id="close-complete-modal" onclick="closeCompleteModal()">Close</button>
            </div>
            <button type="button" data-chore-id="chore-1" data-chore-name="Dishes"
                    onclick="confirmComplete(this)">Complete</button>
            <script>
            window.htmx = {
                ajax: function (method, url, opts) {
                    window.__ajaxMethod = method;
                    window.__ajaxUrl = url;
                    window.__ajaxTarget = opts.target;
                }
            };
            </script>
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

    private fun completeButton(page: HtmlPage): HtmlButton = page.getByXPath<HtmlButton>("//button[@data-chore-id='chore-1']").first()

    private fun hasClass(
        element: HtmlElement,
        className: String,
    ): Boolean = element.getAttribute("class").split(Regex("\\s+")).contains(className)
}
