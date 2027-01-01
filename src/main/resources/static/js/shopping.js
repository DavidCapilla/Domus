(function () {
    var SORT_KEY = 'domus.shopping.sort';

    function readSort() {
        try {
            return localStorage.getItem(SORT_KEY) || 'recent';
        } catch (e) {
            return 'recent';
        }
    }

    function storeSort(sort) {
        try {
            localStorage.setItem(SORT_KEY, sort);
        } catch (e) {
            // ignore storage failures
        }
    }

    function listId() {
        var root = document.getElementById('shopping-list');
        return root ? root.getAttribute('data-list-id') : null;
    }

    function sendOrder(list) {
        var ids = [];
        var rows = list.children;
        for (var i = 0; i < rows.length; i++) {
            var id = rows[i].getAttribute('data-item-id');
            if (id) ids.push(id);
        }
        htmx.ajax('PUT', '/shopping/lists/' + listId() + '/items/order?sort=manual', {
            values: { order: ids.join(',') },
            target: '#shopping-list',
            swap: 'outerHTML'
        });
    }

    function initManualOrdering() {
        var root = document.getElementById('shopping-list');
        if (!root || root.getAttribute('data-sort') !== 'MANUAL') return;
        var list = root.querySelector('[data-pending-list]');
        if (!list || typeof Sortable === 'undefined' || Sortable.get(list)) return;
        Sortable.create(list, {
            handle: '[data-drag-handle]',
            animation: 150,
            delay: 150,
            delayOnTouchOnly: true,
            onEnd: function () { sendOrder(list); }
        });
    }

    document.addEventListener('click', function (event) {
        var deleteButton = event.target.closest('[data-action="delete-shopping-item"]');
        if (deleteButton) {
            var id = deleteButton.dataset.itemId;
            var name = deleteButton.dataset.itemName;
            domus.confirmAction({
                title: 'Delete item?',
                text: 'Delete "' + name + '"?',
                icon: 'warning',
                confirmButtonColor: '#d33',
                cancelButtonColor: '#3085d6',
                confirmButtonText: 'Yes, delete it',
                onConfirm: function () {
                    htmx.ajax('DELETE', '/shopping/lists/' + listId() + '/items/' + id + '?sort=' + readSort(), {
                        target: '#shopping-list',
                        swap: 'outerHTML'
                    });
                }
            });
            return;
        }

        var renameButton = event.target.closest('[data-action="rename-shopping-item"]');
        if (renameButton) {
            var renameId = renameButton.dataset.itemId;
            var renameName = renameButton.dataset.itemName;
            domus.promptAction({
                title: 'Rename item',
                inputValue: renameName,
                confirmButtonText: 'Save',
                onConfirm: function (value) {
                    var url =
                        '/shopping/lists/' +
                        listId() +
                        '/items/' +
                        renameId +
                        '?sort=' +
                        encodeURIComponent(readSort()) +
                        '&name=' +
                        encodeURIComponent(value);
                    htmx.ajax('PUT', url, {
                        target: '#shopping-list',
                        swap: 'outerHTML'
                    });
                }
            });
            return;
        }

        var sortButton = event.target.closest('button[data-sort]');
        if (sortButton) {
            storeSort(sortButton.getAttribute('data-sort'));
            return;
        }

        var clearButton = event.target.closest('[data-action="clear-purchased"]');
        if (clearButton) {
            domus.confirmAction({
                title: 'Clear purchased items?',
                text: 'Remove all purchased items?',
                icon: 'warning',
                confirmButtonColor: '#d33',
                cancelButtonColor: '#3085d6',
                confirmButtonText: 'Yes, clear them',
                onConfirm: function () {
                    htmx.ajax('DELETE', '/shopping/lists/' + listId() + '/purchased?sort=' + readSort(), {
                        target: '#shopping-list',
                        swap: 'outerHTML'
                    });
                }
            });
            return;
        }

        var createButton = event.target.closest('[data-action="create-list"]');
        if (createButton) {
            domus.promptAction({
                title: 'New list',
                inputValue: '',
                confirmButtonText: 'Create',
                onConfirm: function (value) {
                    htmx.ajax('POST', '/shopping/lists', { values: { name: value }, swap: 'none' });
                }
            });
            return;
        }

        var renameListButton = event.target.closest('[data-action="rename-list"]');
        if (renameListButton) {
            domus.promptAction({
                title: 'Rename list',
                inputValue: renameListButton.dataset.listName,
                confirmButtonText: 'Save',
                onConfirm: function (value) {
                    htmx.ajax('PUT', '/shopping/lists/' + listId(), { values: { name: value }, swap: 'none' });
                }
            });
            return;
        }

        var deleteListButton = event.target.closest('[data-action="delete-list"]');
        if (deleteListButton) {
            var listName = deleteListButton.dataset.listName;
            domus.confirmAction({
                title: 'Delete list?',
                text: 'Delete "' + listName + '" and all its items?',
                icon: 'warning',
                confirmButtonColor: '#d33',
                cancelButtonColor: '#3085d6',
                confirmButtonText: 'Yes, delete it',
                onConfirm: function () {
                    htmx.ajax('DELETE', '/shopping/lists/' + listId(), { swap: 'none' });
                }
            });
        }
    });

    document.addEventListener('change', function (event) {
        var selector = event.target.closest('[data-list-selector]');
        if (selector) {
            window.location.href = selector.value;
        }
    });

    function applyStoredSort() {
        var root = document.getElementById('shopping-list');
        if (!root) return;
        var sort = readSort();
        if (sort === 'recent') return;
        htmx.ajax('GET', '/shopping/lists/' + listId() + '/items?sort=' + sort, {
            target: '#shopping-list',
            swap: 'outerHTML'
        });
    }

    document.addEventListener('DOMContentLoaded', function () {
        applyStoredSort();
        initManualOrdering();
    });
    document.addEventListener('htmx:afterSwap', initManualOrdering);
})();
