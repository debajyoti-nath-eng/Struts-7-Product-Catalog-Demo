// Shared page behaviour (no framework, no inline scripts).
'use strict';

document.addEventListener('DOMContentLoaded', () => {
    // Delete dialog: copy the id and name of the clicked row's button into the single delete form.
    const modal = document.getElementById('deleteModal');
    if (modal) {
        modal.addEventListener('show.bs.modal', (event) => {
            const button = event.relatedTarget;
            modal.querySelector('[data-delete-target="id"]').value = button.dataset.deleteId;
            modal.querySelector('[data-delete-target="name"]').textContent = button.dataset.deleteName;
        });
    }

    // Search form: changing the category or page size submits it straight away.
    const searchForm = document.getElementById('searchForm');
    if (searchForm) {
        searchForm.querySelectorAll('select').forEach((select) => {
            select.addEventListener('change', () => searchForm.requestSubmit());
        });
    }

    // Flash messages fade out after a few seconds.
    const flash = document.getElementById('flash-messages');
    if (flash && window.bootstrap) {
        setTimeout(() => bootstrap.Alert.getOrCreateInstance(flash).close(), 6000);
    }
});
