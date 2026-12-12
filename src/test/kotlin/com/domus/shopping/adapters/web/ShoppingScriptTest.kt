package com.domus.shopping.adapters.web

import org.htmlunit.MockWebConnection
import org.htmlunit.WebClient
import org.htmlunit.html.HtmlElement
import org.htmlunit.html.HtmlPage
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ShoppingScriptTest {
    @Test
    fun `recent does not fetch on load`() {
        withShopping(initialSort = "recent") { page ->
            assertTrue(calls(page).isEmpty())
        }
    }

    @Test
    fun `stored name sort fetches on load`() {
        withShopping(initialSort = "name") { page ->
            assertTrue(calls(page).contains("GET /shopping/items?sort=name"))
        }
    }

    @Test
    fun `delete confirms and uses the current sort`() {
        withShopping(initialSort = "recent") { page ->
            page.getByXPath<HtmlElement>("//*[@data-sort='name']").first().click<HtmlPage>()
            page.getByXPath<HtmlElement>("//*[@data-action='delete-shopping-item']").first().click<HtmlPage>()

            assertTrue(calls(page).contains("DELETE /shopping/items/item-1?sort=name"))
        }
    }

    @Test
    fun `clear purchased confirms and uses the current sort`() {
        withShopping(initialSort = "recent") { page ->
            page.getByXPath<HtmlElement>("//*[@data-action='clear-purchased']").first().click<HtmlPage>()

            assertTrue(calls(page).contains("DELETE /shopping/purchased?sort=recent"))
        }
    }

    @Test
    fun `rename prompts and calls the endpoint`() {
        withShopping(initialSort = "recent") { page ->
            page.getByXPath<HtmlElement>("//*[@data-action='rename-shopping-item']").first().click<HtmlPage>()

            assertTrue(calls(page).contains("PUT /shopping/items/item-1?sort=recent&name=New%20name"))
        }
    }

    private fun calls(page: HtmlPage): List<String> {
        val element = page.getHtmlElementById<HtmlElement>("calls")
        val text = element.textContent.trim()
        return text.lines().filter { it.isNotBlank() }
    }

    private fun withShopping(
        initialSort: String,
        block: (HtmlPage) -> Unit,
    ) {
        val script =
            checkNotNull(javaClass.getResource("/static/js/shopping.js")) {
                "shopping.js not found on classpath"
            }.readText()

        val html =
            """
            <!DOCTYPE html>
            <html>
            <body>
            <div id="shopping-list">
                <button type="button" data-sort="recent">Recent</button>
                <button type="button" data-sort="name">A-Z</button>
                <button type="button" data-action="clear-purchased">Clear purchased</button>
                <div data-item-id="item-1">
                    <button type="button" data-action="rename-shopping-item"
                            data-item-id="item-1" data-item-name="Milk">Edit</button>
                    <button type="button" data-action="delete-shopping-item"
                            data-item-id="item-1" data-item-name="Milk">Delete</button>
                </div>
            </div>
            <div id="calls"></div>
            <script>
            window.htmx = {
                ajax: function (method, url) {
                    var calls = document.getElementById('calls');
                    calls.textContent += method + ' ' + url + '\n';
                }
            };
            window.domus = {
                confirmAction: function (options) { if (options.onConfirm) options.onConfirm(); },
                promptAction: function (options) { if (options.onConfirm) options.onConfirm('New name'); }
            };
            localStorage.setItem('domus.shopping.sort', '$initialSort');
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
            val connection = MockWebConnection()
            connection.setDefaultResponse(html, "text/html")
            client.webConnection = connection
            block(client.getPage<HtmlPage>("http://localhost/"))
        }
    }
}
