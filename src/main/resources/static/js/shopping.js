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
                    htmx.ajax('DELETE', '/shopping/items/' + id + '?sort=' + readSort(), {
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
                        '/shopping/items/' +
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

        var sortButton = event.target.closest('[data-sort]');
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
                    htmx.ajax('DELETE', '/shopping/purchased?sort=' + readSort(), {
                        target: '#shopping-list',
                        swap: 'outerHTML'
                    });
                }
            });
        }
    });

    function applyStoredSort() {
        var sort = readSort();
        if (sort === 'recent') return;
        htmx.ajax('GET', '/shopping/items?sort=' + sort, {
            target: '#shopping-list',
            swap: 'outerHTML'
        });
    }

    document.addEventListener('DOMContentLoaded', applyStoredSort);
})();
