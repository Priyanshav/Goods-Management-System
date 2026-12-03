document.addEventListener("DOMContentLoaded", () => {
    const checkoutForm = document.getElementById("shopCheckoutForm");
    if (!checkoutForm) {
        return;
    }

    let activeCategory = "all";
    const prodSearch = document.getElementById("shopProdSearch");
    const productCards = document.querySelectorAll("#shopProductGrid .product-card");

    function filterShop() {
        const query = prodSearch ? prodSearch.value.trim().toLowerCase() : "";
        productCards.forEach((card) => {
            const matchesCat = activeCategory === "all" || card.dataset.categoryId === activeCategory;
            const matchesText = (card.dataset.search || "").includes(query);
            card.style.display = matchesCat && matchesText ? "" : "none";
        });
    }

    if (prodSearch) {
        prodSearch.addEventListener("input", filterShop);
    }

    document.querySelectorAll("#shopCategoryPills .filter-pill").forEach((pill) => {
        pill.addEventListener("click", () => {
            document.querySelectorAll("#shopCategoryPills .filter-pill")
                .forEach((p) => p.classList.remove("active"));
            pill.classList.add("active");
            activeCategory = pill.dataset.category;
            filterShop();
        });
    });

    const cart = [];

    function renderShopCart() {
        const tbody = document.getElementById("shopCartBody");
        const hiddenInputs = document.getElementById("shopHiddenInputs");
        const totalLabel = document.getElementById("shopTotalLabel");
        const badge = document.getElementById("shopCartBadge");

        tbody.innerHTML = "";
        hiddenInputs.innerHTML = "";
        badge.textContent = cart.length + (cart.length === 1 ? " item" : " items");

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
                renderShopCart();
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

    document.querySelectorAll(".shop-add-btn").forEach((btn) => {
        btn.addEventListener("click", () => {
            const qtyInput = btn.closest(".qty-control").querySelector(".qty-input");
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
                window.alert("Only " + stock + " units left in stock.");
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
            renderShopCart();
        });
    });

    checkoutForm.addEventListener("submit", (event) => {
        if (cart.length === 0) {
            event.preventDefault();
            window.alert("Please add at least one product to your cart.");
        }
    });
});
