package com.domus.shopping.adapters.web

import org.htmlunit.MockWebConnection
import org.htmlunit.WebClient
import org.htmlunit.html.HtmlElement
import org.htmlunit.html.HtmlPage
import org.junit.jupiter.api.Assertions.assertEquals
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

    @Test
    fun `manual mode initialises sortable on the pending list`() {
        withManualOrdering { page ->
            assertEquals("pending-items", text(page, "sortable-created"))
        }
    }

    @Test
    fun `moving an item down sends the new order`() {
        withManualOrdering { page ->
            val buttons =
                page.getByXPath<HtmlElement>("//li[@data-item-id='item-1']//*[@data-action='move-shopping-item-down']")
            buttons.first().click<HtmlPage>()

            assertTrue(calls(page).contains("PUT /shopping/items/order?sort=manual"))
            assertTrue(text(page, "last-values").contains("\"order\":\"item-2,item-1\""))
        }
    }

    private fun calls(page: HtmlPage): List<String> {
        val element = page.getHtmlElementById<HtmlElement>("calls")
        val value = element.textContent.trim()
        return value.lines().filter { it.isNotBlank() }
    }

    private fun text(
        page: HtmlPage,
        id: String,
    ): String = page.getHtmlElementById<HtmlElement>(id).textContent.trim()

    private fun withShopping(
        initialSort: String,
        block: (HtmlPage) -> Unit,
    ) {
        val script = shoppingScript()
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
        load(html, block)
    }

    private fun withManualOrdering(block: (HtmlPage) -> Unit) {
        val script = shoppingScript()
        val html =
            """
            <!DOCTYPE html>
            <html>
            <body>
            <div id="shopping-list" data-sort="MANUAL">
                <ul id="pending-items" data-pending-list>
                    <li data-item-id="item-1">
                        <button type="button" data-action="move-shopping-item-up" data-item-id="item-1">Up</button>
                        <button type="button" data-action="move-shopping-item-down" data-item-id="item-1">Down</button>
                    </li>
                    <li data-item-id="item-2">
                        <button type="button" data-action="move-shopping-item-up" data-item-id="item-2">Up</button>
                        <button type="button" data-action="move-shopping-item-down" data-item-id="item-2">Down</button>
                    </li>
                </ul>
            </div>
            <div id="calls"></div>
            <div id="last-values"></div>
            <div id="sortable-created"></div>
            <script>
            window.htmx = {
                ajax: function (method, url, options) {
                    var calls = document.getElementById('calls');
                    calls.textContent += method + ' ' + url + '\n';
                    document.getElementById('last-values').textContent =
                        JSON.stringify((options && options.values) || {});
                }
            };
            window.domus = {
                confirmAction: function (options) { if (options.onConfirm) options.onConfirm(); },
                promptAction: function (options) { if (options.onConfirm) options.onConfirm('New name'); }
            };
            window.Sortable = {
                get: function () { return null; },
                create: function (element) { document.getElementById('sortable-created').textContent = element.id; }
            };
            </script>
            <script>
            $script
            </script>
            </body>
            </html>
            """.trimIndent()
        load(html, block)
    }

    private fun shoppingScript(): String =
        checkNotNull(javaClass.getResource("/static/js/shopping.js")) {
            "shopping.js not found on classpath"
        }.readText()

    private fun load(
        html: String,
        block: (HtmlPage) -> Unit,
    ) {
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
