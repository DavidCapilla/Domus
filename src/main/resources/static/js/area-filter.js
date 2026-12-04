var currentArea = 'ALL';

function filterByArea(area) {
    currentArea = area || 'ALL';
    applyAreaFilter();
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

function applyAreaFilter() {
    var list = document.getElementById('chore-list');
    if (!list) return;

    var cards = list.querySelectorAll('[data-area]');
    for (var i = 0; i < cards.length; i++) {
        var card = cards[i];
        var matches = currentArea === 'ALL' || card.getAttribute('data-area') === currentArea;
        toggleClass(card, 'hidden', !matches);
    }

    var sections = list.querySelectorAll('[data-section]');
    for (var j = 0; j < sections.length; j++) {
        var section = sections[j];
        if (currentArea === 'ALL') {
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

    var buttons = list.querySelectorAll('[data-filter-area]');
    for (var b = 0; b < buttons.length; b++) {
        var button = buttons[b];
        var active = button.getAttribute('data-filter-area') === currentArea;
        toggleClass(button, 'bg-blue-600', active);
        toggleClass(button, 'text-white', active);
        toggleClass(button, 'border-blue-600', active);
        toggleClass(button, 'bg-white', !active);
        toggleClass(button, 'text-gray-700', !active);
        toggleClass(button, 'border-gray-300', !active);
    }
}

document.addEventListener('htmx:afterSwap', function (e) {
    var target = e.target;
    if (!target || !target.closest) return;
    if (target.id === 'chore-list' ||
        target.closest('#chore-list') ||
        target.querySelector('#chore-list')) {
        applyAreaFilter();
    }
});
