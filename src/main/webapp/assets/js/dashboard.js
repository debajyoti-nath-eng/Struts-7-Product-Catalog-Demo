// Dashboard: reads the struts2-json-plugin endpoints with fetch() and renders them with plain DOM calls.
'use strict';

(() => {
    const money = new Intl.NumberFormat(document.documentElement.lang || 'en', {style: 'currency', currency: 'USD'});

    function cell(text, className) {
        const td = document.createElement('td');
        td.textContent = text;
        if (className) {
            td.className = className;
        }
        return td;
    }

    async function getJson(url) {
        const response = await fetch(url, {headers: {Accept: 'application/json'}});
        if (!response.ok) {
            throw new Error(`${url} answered ${response.status}`);
        }
        return response.json();
    }

    async function loadStats() {
        const table = document.getElementById('statsTable');
        const body = table.querySelector('tbody');
        try {
            const stats = await getJson(table.dataset.statsUrl);
            const max = Math.max(1, ...stats.map((s) => Number(s.stockValue)));
            body.replaceChildren(...stats.map((s) => {
                const row = document.createElement('tr');
                const name = document.createElement('td');
                const link = document.createElement('a');
                link.href = `${table.dataset.listUrl}?categoryId=${encodeURIComponent(s.categoryId)}`;
                link.textContent = s.category;
                link.className = 'text-decoration-none';
                name.append(link);

                const bar = document.createElement('td');
                const percent = (100 * Number(s.stockValue)) / max;
                bar.innerHTML = '<div class="d-flex align-items-center gap-2"><div class="progress flex-grow-1" role="progressbar">'
                    + '<div class="progress-bar"></div></div><span class="small text-nowrap"></span></div>';
                bar.querySelector('.progress-bar').style.width = `${percent.toFixed(1)}%`;
                bar.querySelector('.progress').setAttribute('aria-valuenow', percent.toFixed(0));
                bar.querySelector('span').textContent = money.format(Number(s.stockValue));

                row.append(name, cell(s.products, 'text-end'), cell(s.units, 'text-end'), bar);
                return row;
            }));
        } catch (e) {
            const row = document.createElement('tr');
            const error = cell(e.message, 'text-danger');
            error.colSpan = 4;
            row.append(error);
            body.replaceChildren(row);
        }
    }

    function setUpQuickSearch() {
        const input = document.getElementById('quickSearch');
        const results = document.getElementById('quickResults');
        let timer;
        let latest = 0;

        async function search() {
            const requestNo = ++latest;
            const url = `${input.dataset.apiUrl}?size=8&q=${encodeURIComponent(input.value)}`;
            const page = await getJson(url);
            if (requestNo !== latest) {
                return; // a newer search has started meanwhile
            }
            if (page.items.length === 0) {
                const none = document.createElement('div');
                none.className = 'list-group-item text-secondary';
                none.textContent = input.dataset.noneText;
                results.replaceChildren(none);
                return;
            }
            results.replaceChildren(...page.items.map((p) => {
                const a = document.createElement('a');
                a.className = 'list-group-item list-group-item-action d-flex justify-content-between align-items-center';
                a.href = `${input.dataset.viewUrl}?id=${encodeURIComponent(p.id)}`;
                const left = document.createElement('span');
                const sku = document.createElement('code');
                sku.className = 'me-2';
                sku.textContent = p.sku;
                left.append(sku, document.createTextNode(p.name));
                const price = document.createElement('span');
                price.className = 'badge text-bg-light border';
                price.textContent = money.format(Number(p.price));
                a.append(left, price);
                return a;
            }));
        }

        input.addEventListener('input', () => {
            clearTimeout(timer);
            timer = setTimeout(() => search().catch(console.error), 200);
        });
        search().catch(console.error);
    }

    document.addEventListener('DOMContentLoaded', () => {
        loadStats();
        setUpQuickSearch();
    });
})();
