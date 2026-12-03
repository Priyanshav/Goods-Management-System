document.addEventListener("DOMContentLoaded", () => {
    const orderForm = document.getElementById("orderForm");
    if (!orderForm) {
        return;
    }

    let activeCategory = "all";
    const prodSearch = document.getElementById("orderProdSearch");
    const prodRows = document.querySelectorAll("#orderProdBody tr");

    function filterProducts() {
        const query = prodSearch ? prodSearch.value.trim().toLowerCase() : "";
        prodRows.forEach((row) => {
            const matchesCat = activeCategory === "all" || row.dataset.categoryId === activeCategory;
            const matchesText = row.textContent.toLowerCase().includes(query);
            row.style.display = matchesCat && matchesText ? "" : "none";
        });
    }

    if (prodSearch) {
        prodSearch.addEventListener("input", filterProducts);
    }

    document.querySelectorAll("#categoryFilterPills .filter-pill").forEach((pill) => {
        pill.addEventListener("click", () => {
            document.querySelectorAll("#categoryFilterPills .filter-pill")
                .forEach((p) => p.classList.remove("active"));
            pill.classList.add("active");
            activeCategory = pill.dataset.category;
            filterProducts();
        });
    });

    const cart = [];
    const custIdInput = document.getElementById("customerIdInput");
    const custBannerName = document.getElementById("custBannerName");
    const custBannerMeta = document.getElementById("custBannerMeta");

    document.querySelectorAll(".select-customer-btn").forEach((btn) => {
        btn.addEventListener("click", () => {
            document.querySelectorAll(".customer-row").forEach((r) => r.classList.remove("selected-row"));
            btn.closest("tr").classList.add("selected-row");
            custIdInput.value = btn.dataset.id;
            custBannerName.textContent = btn.dataset.name;
            custBannerMeta.textContent = btn.dataset.mobile + " \u2022 " + btn.dataset.email;
        });
    });

    function renderCart() {
        const tbody = document.getElementById("cartBody");
        const hiddenInputs = document.getElementById("hiddenCartInputs");
        const totalLabel = document.getElementById("totalPriceLabel");
        const countBadge = document.getElementById("cartCountBadge");

        tbody.innerHTML = "";
        hiddenInputs.innerHTML = "";
        countBadge.textContent = cart.length + (cart.length === 1 ? " item" : " items");

        if (cart.length === 0) {
            tbody.innerHTML = '<tr><td colspan="4" class="empty-state">Your cart is empty.</td></tr>';
            totalLabel.textContent = "0";
            return;
        }

        let total = 0;
        cart.forEach((item, index) => {
            const subTotal = item.price * item.quantity;
            total += subTotal;

            const tr = document.createElement("tr");

            const itemTd = document.createElement("td");
            const titleDiv = document.createElement("div");
            titleDiv.className = "fw-semibold";
            titleDiv.textContent = item.name;
            const unitDiv = document.createElement("div");
            unitDiv.className = "muted";
            unitDiv.textContent = item.price + " / unit";
            itemTd.append(titleDiv, unitDiv);

            const qtyTd = document.createElement("td");
            qtyTd.className = "num";
            qtyTd.textContent = String(item.quantity);

            const subTd = document.createElement("td");
            subTd.className = "num";
            subTd.textContent = String(subTotal);

            const actionTd = document.createElement("td");
            const removeBtn = document.createElement("button");
            removeBtn.type = "button";
            removeBtn.className = "btn btn-danger btn-sm";
            removeBtn.textContent = "Remove";
            removeBtn.addEventListener("click", () => {
                cart.splice(index, 1);
                renderCart();
            });
            actionTd.appendChild(removeBtn);

            tr.append(itemTd, qtyTd, subTd, actionTd);
            tbody.appendChild(tr);

            const idInput = document.createElement("input");
            idInput.type = "hidden";
            idInput.name = "productId";
            idInput.value = item.id;
            hiddenInputs.appendChild(idInput);

            const qtyInput = document.createElement("input");
            qtyInput.type = "hidden";
            qtyInput.name = "quantity";
            qtyInput.value = String(item.quantity);
            hiddenInputs.appendChild(qtyInput);
        });

        totalLabel.textContent = String(total);
    }

    document.querySelectorAll(".add-product-btn").forEach((btn) => {
        btn.addEventListener("click", () => {
            const qtyInput = btn.closest("tr").querySelector(".qty-input");
            const qty = parseInt(qtyInput.value, 10);
            const stock = parseInt(btn.dataset.stock, 10);
            const id = btn.dataset.id;

            if (!qty || qty <= 0) {
                window.alert("Please enter a valid positive quantity.");
                return;
            }

            const existing = cart.find((i) => i.id === id);
            const newTotalQty = (existing ? existing.quantity : 0) + qty;
            if (newTotalQty > stock) {
                window.alert("Product is out of stock. Only " + stock + " left.");
                return;
            }

            if (existing) {
                existing.quantity = newTotalQty;
            } else {
                cart.push({
                    id: id,
                    name: btn.dataset.name,
                    price: parseInt(btn.dataset.price, 10),
                    quantity: qty
                });
            }

            qtyInput.value = "1";
            renderCart();
        });
    });

    orderForm.addEventListener("submit", (event) => {
        if (!custIdInput.value) {
            event.preventDefault();
            window.alert("Please select a customer first.");
            return;
        }
        if (cart.length === 0) {
            event.preventDefault();
            window.alert("Please add at least one product to the cart.");
        }
    });
});
