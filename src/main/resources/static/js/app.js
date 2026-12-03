document.addEventListener("DOMContentLoaded", () => {
    const sidebar = document.getElementById("appSidebar");
    const menuToggle = document.getElementById("mobileMenuToggle");
    if (sidebar && menuToggle) {
        menuToggle.addEventListener("click", () => {
            sidebar.classList.toggle("open");
        });
    }

    document.querySelectorAll("[data-table-search]").forEach((input) => {
        const tbodyId = input.dataset.tableSearch;
        const tbody = document.getElementById(tbodyId);
        if (!tbody) {
            return;
        }
        input.addEventListener("input", () => {
            const query = input.value.trim().toLowerCase();
            tbody.querySelectorAll("tr").forEach((row) => {
                if (row.dataset.empty === "true") {
                    return;
                }
                const text = row.textContent.toLowerCase();
                row.style.display = text.includes(query) ? "" : "none";
            });
        });
    });

    document.querySelectorAll("[data-confirm]").forEach((button) => {
        button.addEventListener("click", (event) => {
            if (!window.confirm(button.dataset.confirm)) {
                event.preventDefault();
            }
        });
    });
});
