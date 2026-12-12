(function () {
    var toastTimer = null;

    function showToast(message) {
        var toast = document.getElementById('toast');
        var msg = document.getElementById('toast-message');
        if (!toast || !msg) return;
        msg.textContent = message;
        toast.classList.remove('hidden');
        setTimeout(function () { toast.classList.add('opacity-100'); }, 10);
        clearTimeout(toastTimer);
        toastTimer = setTimeout(dismissToast, 5000);
    }

    function dismissToast() {
        var toast = document.getElementById('toast');
        if (!toast) return;
        toast.classList.remove('opacity-100');
        setTimeout(function () { toast.classList.add('hidden'); }, 300);
        clearTimeout(toastTimer);
    }

    function confirmAction(options) {
        return Swal.fire({
            title: options.title,
            text: options.text,
            icon: options.icon || 'question',
            showCancelButton: true,
            confirmButtonColor: options.confirmButtonColor || '#3085d6',
            cancelButtonColor: options.cancelButtonColor || '#6b7280',
            confirmButtonText: options.confirmButtonText || 'Yes'
        }).then(function (result) {
            if (result.isConfirmed && options.onConfirm) options.onConfirm();
            return result.isConfirmed;
        });
    }

    function promptAction(options) {
        return Swal.fire({
            title: options.title,
            input: 'text',
            inputValue: options.inputValue || '',
            inputValidator: function (value) {
                return value && value.trim() ? null : 'Name is required';
            },
            showCancelButton: true,
            confirmButtonColor: options.confirmButtonColor || '#2563eb',
            cancelButtonColor: options.cancelButtonColor || '#6b7280',
            confirmButtonText: options.confirmButtonText || 'Save'
        }).then(function (result) {
            if (result.isConfirmed && options.onConfirm) options.onConfirm(result.value.trim());
            return result.isConfirmed;
        });
    }

    window.domus = {
        showToast: showToast,
        dismissToast: dismissToast,
        confirmAction: confirmAction,
        promptAction: promptAction
    };

    document.addEventListener('showToast', function (event) {
        showToast(event.detail.value);
    });

    document.addEventListener('click', function (event) {
        var dismiss = event.target.closest('[data-action="dismiss-toast"]');
        if (dismiss) dismissToast();
    });
})();
