var currentArea = 'ALL';
var currentAssignee = 'ALL';
var filtersOpen = false;
var MINE_AND_UNASSIGNED = 'MINE_AND_UNASSIGNED';

function toggleFilters() {
    filtersOpen = !filtersOpen;
    applyFilterVisibility();
}

function applyFilterVisibility() {
    var filters = document.getElementById('chore-filters');
    var toggle = document.getElementById('filter-toggle');
    if (filters) toggleClass(filters, 'hidden', !filtersOpen);
    if (toggle) toggle.setAttribute('aria-expanded', filtersOpen ? 'true' : 'false');
}

function filterByArea(area) {
    currentArea = area || 'ALL';
    applyFilters();
}

function filterByAssignee(assignee) {
    currentAssignee = assignee || 'ALL';
    applyFilters();
}

function toggleClass(element, className, enabled) {
    var classes = (element.getAttribute('class') || '').split(/\s+/).filter(Boolean);
    var index = classes.indexOf(className);
    if (enabled && index === -1) classes.push(className);
    if (!enabled && index !== -1) classes.splice(index, 1);
    element.setAttribute('class', classes.join(' '));
}

function hasClass(element, className) {
    return (element.getAttribute('class') || '').split(/\s+/).indexOf(className) !== -1;
}

function selectedMemberId() {
    var list = document.getElementById('chore-list');
    return list ? (list.getAttribute('data-selected-member') || '') : '';
}

function matchesAssignee(assignee) {
    if (currentAssignee === 'ALL') return true;
    if (currentAssignee === MINE_AND_UNASSIGNED) {
        var selected = selectedMemberId();
        return assignee === 'NONE' || (selected !== '' && assignee === selected);
    }
    return assignee === currentAssignee;
}

function matchesFilters(card) {
    var areaMatches = currentArea === 'ALL' || card.getAttribute('data-area') === currentArea;
    var assigneeMatches = matchesAssignee(card.getAttribute('data-assignee'));
    return areaMatches && assigneeMatches;
}

function applyFilters() {
    var list = document.getElementById('chore-list');
    if (!list) return;

    var cards = list.querySelectorAll('[data-area]');
    for (var i = 0; i < cards.length; i++) {
        toggleClass(cards[i], 'hidden', !matchesFilters(cards[i]));
    }

    var sections = list.querySelectorAll('[data-section]');
    for (var j = 0; j < sections.length; j++) {
        var section = sections[j];
        if (currentArea === 'ALL' && currentAssignee === 'ALL') {
            toggleClass(section, 'hidden', false);
            continue;
        }
        var sectionCards = section.querySelectorAll('[data-area]');
        var hasVisibleCard = false;
        for (var k = 0; k < sectionCards.length; k++) {
            if (!hasClass(sectionCards[k], 'hidden')) {
                hasVisibleCard = true;
                break;
            }
        }
        toggleClass(section, 'hidden', !hasVisibleCard);
    }

    updateFilterButtons(list, 'data-filter-area', currentArea);
    updateFilterButtons(list, 'data-filter-assignee', currentAssignee);
}

function updateFilterButtons(list, attribute, current) {
    var buttons = list.querySelectorAll('[' + attribute + ']');
    for (var b = 0; b < buttons.length; b++) {
        var button = buttons[b];
        var active = button.getAttribute(attribute) === current;
        toggleClass(button, 'bg-blue-600', active);
        toggleClass(button, 'text-white', active);
        toggleClass(button, 'border-blue-600', active);
        toggleClass(button, 'bg-white', !active);
        toggleClass(button, 'text-gray-700', !active);
        toggleClass(button, 'border-gray-300', !active);
    }
}

function initAssigneeFilter() {
    var list = document.getElementById('chore-list');
    if (!list) return;
    var defaultFilter = list.getAttribute('data-default-assignee-filter');
    if (defaultFilter && currentAssignee === 'ALL') {
        currentAssignee = defaultFilter;
    }
    applyFilters();
}

initAssigneeFilter();

document.addEventListener('htmx:afterSwap', function (e) {
    var target = e.target;
    if (!target || !target.closest) return;
    if (target.id === 'chore-list' ||
        target.closest('#chore-list') ||
        target.querySelector('#chore-list')) {
        applyFilters();
        applyFilterVisibility();
    }
});
