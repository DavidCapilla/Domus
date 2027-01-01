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
            assertTrue(calls(page).contains("GET /shopping/lists/list-1/items?sort=name"))
        }
    }

    @Test
    fun `delete confirms and uses the current sort`() {
        withShopping(initialSort = "recent") { page ->
            page.getByXPath<HtmlElement>("//*[@data-sort='name']").first().click<HtmlPage>()
            page.getByXPath<HtmlElement>("//*[@data-action='delete-shopping-item']").first().click<HtmlPage>()

            assertTrue(calls(page).contains("DELETE /shopping/lists/list-1/items/item-1?sort=name"))
        }
    }

    @Test
    fun `clear purchased confirms and uses the current sort`() {
        withShopping(initialSort = "recent") { page ->
            page.getByXPath<HtmlElement>("//*[@data-action='clear-purchased']").first().click<HtmlPage>()

            assertTrue(calls(page).contains("DELETE /shopping/lists/list-1/purchased?sort=recent"))
        }
    }

    @Test
    fun `clicking empty space does not change the stored sort`() {
        withShopping(initialSort = "name") { page ->
            page.getHtmlElementById<HtmlElement>("empty-space").click<HtmlPage>()
            page.getByXPath<HtmlElement>("//*[@data-action='delete-shopping-item']").first().click<HtmlPage>()

            assertTrue(calls(page).contains("DELETE /shopping/lists/list-1/items/item-1?sort=name"))
        }
    }

    @Test
    fun `rename prompts and calls the endpoint`() {
        withShopping(initialSort = "recent") { page ->
            page.getByXPath<HtmlElement>("//*[@data-action='rename-shopping-item']").first().click<HtmlPage>()

            assertTrue(calls(page).contains("PUT /shopping/lists/list-1/items/item-1?sort=recent&name=New%20name"))
        }
    }

    @Test
    fun `manual mode initialises sortable on the pending list`() {
        withManualOrdering { page ->
            assertEquals("pending-items", text(page, "sortable-created"))
        }
    }

    @Test
    fun `ending a drag sends the current order`() {
        withManualOrdering { page ->
            page.getHtmlElementById<HtmlElement>("end-drag").click<HtmlPage>()

            assertTrue(calls(page).contains("PUT /shopping/lists/list-1/items/order?sort=manual"))
            assertTrue(text(page, "last-values").contains("\"order\":\"item-2,item-1\""))
        }
    }

    @Test
    fun `create list prompts and posts the name`() {
        withShopping(initialSort = "recent") { page ->
            page.getByXPath<HtmlElement>("//*[@data-action='create-list']").first().click<HtmlPage>()

            assertTrue(calls(page).contains("POST /shopping/lists"))
            assertTrue(text(page, "last-values").contains("\"name\":\"New name\""))
            assertEquals("none", text(page, "last-swap"))
        }
    }

    @Test
    fun `rename list prompts and updates the list without swapping`() {
        withShopping(initialSort = "recent") { page ->
            page.getByXPath<HtmlElement>("//*[@data-action='rename-list']").first().click<HtmlPage>()

            assertTrue(calls(page).contains("PUT /shopping/lists/list-1"))
            assertTrue(text(page, "last-values").contains("\"name\":\"New name\""))
            assertEquals("none", text(page, "last-swap"))
        }
    }

    @Test
    fun `delete list confirms and deletes the current list without swapping`() {
        withShopping(initialSort = "recent") { page ->
            page.getByXPath<HtmlElement>("//*[@data-action='delete-list']").first().click<HtmlPage>()

            assertTrue(calls(page).contains("DELETE /shopping/lists/list-1"))
            assertEquals("none", text(page, "last-swap"))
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
            <div id="shopping-list" data-sort="RECENT" data-list-id="list-1">
                <button type="button" data-sort="recent">Recent</button>
                <button type="button" data-sort="name">A-Z</button>
                <button type="button" data-action="clear-purchased">Clear purchased</button>
                <div id="empty-space"></div>
                <div data-item-id="item-1">
                    <button type="button" data-action="rename-shopping-item"
                            data-item-id="item-1" data-item-name="Milk">Edit</button>
                    <button type="button" data-action="delete-shopping-item"
                            data-item-id="item-1" data-item-name="Milk">Delete</button>
                </div>
            </div>
            <button type="button" data-action="create-list">New list</button>
            <button type="button" data-action="rename-list" data-list-name="Groceries">Rename list</button>
            <button type="button" data-action="delete-list" data-list-name="Groceries">Delete list</button>
            <div id="calls"></div>
            <div id="last-values"></div>
            <div id="last-swap"></div>
            <script>
            window.htmx = {
                ajax: function (method, url, options) {
                    var calls = document.getElementById('calls');
                    calls.textContent += method + ' ' + url + '\n';
                    document.getElementById('last-values').textContent =
                        JSON.stringify((options && options.values) || {});
                    document.getElementById('last-swap').textContent = (options && options.swap) || '';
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
            <div id="shopping-list" data-sort="MANUAL" data-list-id="list-1">
                <ul id="pending-items" data-pending-list>
                    <li data-item-id="item-1">One</li>
                    <li data-item-id="item-2">Two</li>
                </ul>
            </div>
            <button type="button" id="end-drag">end</button>
            <div id="calls"></div>
            <div id="last-values"></div>
            <div id="last-swap"></div>
            <div id="sortable-created"></div>
            <script>
            window.htmx = {
                ajax: function (method, url, options) {
                    var calls = document.getElementById('calls');
                    calls.textContent += method + ' ' + url + '\n';
                    document.getElementById('last-values').textContent =
                        JSON.stringify((options && options.values) || {});
                    document.getElementById('last-swap').textContent = (options && options.swap) || '';
                }
            };
            window.domus = {
                confirmAction: function (options) { if (options.onConfirm) options.onConfirm(); },
                promptAction: function (options) { if (options.onConfirm) options.onConfirm('New name'); }
            };
            window.Sortable = {
                get: function () { return null; },
                create: function (element, options) {
                    document.getElementById('sortable-created').textContent = element.id;
                    window.sortableOptions = options;
                }
            };
            document.getElementById('end-drag').addEventListener('click', function () {
                var list = document.getElementById('pending-items');
                list.insertBefore(list.children[1], list.children[0]);
                if (window.sortableOptions && window.sortableOptions.onEnd) window.sortableOptions.onEnd();
            });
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
