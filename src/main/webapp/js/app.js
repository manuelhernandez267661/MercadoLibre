/**
 * Aplicación moderna del portal público: catálogo, búsqueda/filtros sin recarga,
 * carrito interactivo, envío de pedido con JWT y consulta de compras.
 */
const STORAGE_TOKEN = "ml_token";
const STORAGE_USER = "ml_user";
const STORAGE_CART = "ml_cart";

class PortalApi {
    constructor(baseUrl) {
        this.baseUrl = baseUrl;
    }

    async request(endpoint, options = {}) {
        const token = window.localStorage.getItem(STORAGE_TOKEN);
        const headers = {
            "Content-Type": "application/json",
            ...(options.headers || {})
        };
        if (token) {
            headers.Authorization = `Bearer ${token}`;
        }

        const response = await fetch(`${this.baseUrl}${endpoint}`, {
            ...options,
            headers
        });
        const data = await response.json();
        if (!response.ok) {
            throw new Error(data.error || `Error HTTP ${response.status}`);
        }
        return data;
    }
}

const api = new PortalApi("api");

const state = {
    products: [],
    categories: [],
    selectedCategory: "",
    search: "",
    cart: []
};

const formatCurrency = (amount) =>
    Number(amount).toLocaleString("es-MX", { style: "currency", currency: "MXN" });

const createEl = (tag, className, text) => {
    const el = document.createElement(tag);
    if (className) {
        el.className = className;
    }
    if (text !== undefined) {
        el.textContent = text;
    }
    return el;
};

const showAlert = (message, isError = false) => {
    const alertBox = document.getElementById("alerta-portal");
    alertBox.textContent = message;
    alertBox.className = `alerta ${isError ? "alerta-error" : "alerta-exito"}`;
    alertBox.hidden = false;
    window.scrollTo({ top: 0, behavior: "smooth" });
};

const clearAlert = () => {
    const alertBox = document.getElementById("alerta-portal");
    alertBox.hidden = true;
};

const setLoading = (visible, message = "Cargando catálogo...") => {
    const loader = document.getElementById("estado-carga");
    loader.textContent = message;
    loader.hidden = !visible;
};

const loadCartFromStorage = () => {
    try {
        const raw = window.localStorage.getItem(STORAGE_CART);
        state.cart = raw ? JSON.parse(raw) : [];
    } catch {
        state.cart = [];
    }
};

const saveCart = () => {
    window.localStorage.setItem(STORAGE_CART, JSON.stringify(state.cart));
    renderCart();
};

const getSessionUser = () => {
    const token = window.localStorage.getItem(STORAGE_TOKEN);
    const rawUser = window.localStorage.getItem(STORAGE_USER);
    if (!token || !rawUser) {
        return null;
    }
    try {
        return JSON.parse(rawUser);
    } catch {
        return null;
    }
};

const syncSessionUI = () => {
    const user = getSessionUser();
    const userLabel = document.getElementById("nombre-usuario");
    const ordersSection = document.getElementById("mis-compras-panel");

    if (user) {
        document.body.dataset.sesion = "activa";
        document.body.dataset.rol = user.rol || "cliente";
        userLabel.textContent = `Hola, ${user.nombre}`;
        ordersSection.hidden = false;
    } else {
        delete document.body.dataset.sesion;
        delete document.body.dataset.rol;
        userLabel.textContent = "";
        ordersSection.hidden = true;
    }
};

const renderCategories = () => {
    const container = document.getElementById("filtros-categorias");
    container.replaceChildren();

    const allBtn = createEl(
        "button",
        `chip-filtro ${state.selectedCategory === "" ? "activo" : ""}`,
        "Todas"
    );
    allBtn.type = "button";
    allBtn.addEventListener("click", () => {
        state.selectedCategory = "";
        renderCategories();
        loadProducts();
    });
    container.appendChild(allBtn);

    state.categories.forEach(([id, nombre]) => {
        const btn = createEl(
            "button",
            `chip-filtro ${state.selectedCategory === String(id) ? "activo" : ""}`,
            nombre
        );
        btn.type = "button";
        btn.addEventListener("click", () => {
            state.selectedCategory = String(id);
            renderCategories();
            loadProducts();
        });
        container.appendChild(btn);
    });
};

const addToCart = (product) => {
    const { id, nombre, precio, stock, imagen } = product;
    const existing = state.cart.find((item) => item.productoId === id);
    const nextQty = (existing ? existing.cantidad : 0) + 1;
    if (nextQty > stock) {
        showAlert(`No hay suficiente stock para "${nombre}". Disponible: ${stock}.`, true);
        return;
    }
    if (existing) {
        existing.cantidad = nextQty;
    } else {
        state.cart.push({ productoId: id, nombre, precio: Number(precio), cantidad: 1, imagen });
    }
    saveCart();
    showAlert(`"${nombre}" se agregó al carrito.`);
};

const updateCartQty = (productoId, delta) => {
    const item = state.cart.find((entry) => entry.productoId === productoId);
    if (!item) {
        return;
    }
    item.cantidad += delta;
    if (item.cantidad <= 0) {
        state.cart = state.cart.filter((entry) => entry.productoId !== productoId);
    }
    saveCart();
};

const renderProducts = () => {
    const grid = document.getElementById("catalogo");
    grid.replaceChildren();

    if (state.products.length === 0) {
        grid.appendChild(createEl("p", "mensaje-vacio", "No se encontraron productos con ese criterio."));
        return;
    }

    state.products.forEach((product) => {
        const { id, nombre, descripcion, precio, stock, imagen, categoria } = product;
        const card = createEl("article", "producto");

        const badgeCat = createEl("span", "etiqueta-categoria", categoria);
        const img = createEl("img");
        img.src = imagen && imagen.trim() !== "" ? imagen : "assets/img/delantal-orangutan.webp";
        img.alt = nombre;

        const priceEl = createEl("p", "precio", formatCurrency(precio));
        const shippingEl = createEl("p", "envio", stock > 0 ? `Stock disponible: ${stock}` : "Sin existencias");
        const nameEl = createEl("h3", "nombre", nombre);
        const descEl = createEl("p", "descripcion", descripcion || "");

        const addBtn = createEl("button", "btn btn-primary btn-sm btn-block", "Agregar al carrito");
        addBtn.type = "button";
        addBtn.disabled = stock <= 0;
        addBtn.addEventListener("click", (event) => {
            event.stopPropagation();
            addToCart(product);
        });

        card.append(badgeCat, img, priceEl, shippingEl, nameEl, descEl, addBtn);
        grid.appendChild(card);
    });
};

const renderCart = () => {
    const list = document.getElementById("lista-carrito");
    const countBadge = document.getElementById("contador-carrito");
    const totalEl = document.getElementById("total-carrito");
    const submitOrderBtn = document.getElementById("btn-confirmar-pedido");

    const totalItems = state.cart.reduce((sum, item) => sum + item.cantidad, 0);
    const totalAmount = state.cart.reduce((sum, item) => sum + item.precio * item.cantidad, 0);

    countBadge.textContent = String(totalItems);
    totalEl.textContent = formatCurrency(totalAmount);
    submitOrderBtn.disabled = state.cart.length === 0;

    list.replaceChildren();
    if (state.cart.length === 0) {
        list.appendChild(createEl("li", "carrito-vacio", "Tu carrito está vacío."));
        return;
    }

    state.cart.forEach(({ productoId, nombre, precio, cantidad }) => {
        const row = createEl("li", "carrito-item");
        const info = createEl("div", "carrito-item-info");
        info.appendChild(createEl("strong", "", nombre));
        info.appendChild(createEl("span", "", `${formatCurrency(precio)} × ${cantidad}`));

        const controls = createEl("div", "carrito-controles");
        const minusBtn = createEl("button", "btn btn-soft btn-sm", "-");
        minusBtn.type = "button";
        minusBtn.setAttribute("aria-label", `Disminuir cantidad de ${nombre}`);
        minusBtn.addEventListener("click", () => updateCartQty(productoId, -1));

        const plusBtn = createEl("button", "btn btn-soft btn-sm", "+");
        plusBtn.type = "button";
        plusBtn.setAttribute("aria-label", `Aumentar cantidad de ${nombre}`);
        plusBtn.addEventListener("click", () => updateCartQty(productoId, 1));

        const removeBtn = createEl("button", "btn btn-danger-soft btn-sm", "Quitar");
        removeBtn.type = "button";
        removeBtn.addEventListener("click", () => {
            state.cart = state.cart.filter((item) => item.productoId !== productoId);
            saveCart();
        });

        controls.append(minusBtn, plusBtn, removeBtn);
        row.append(info, controls);
        list.appendChild(row);
    });
};

const renderOrders = (orders) => {
    const tbody = document.getElementById("tabla-compras-body");
    tbody.replaceChildren();

    if (!orders || orders.length === 0) {
        const emptyRow = createEl("tr");
        const cell = createEl("td", "", "Aún no tienes compras registradas.");
        cell.colSpan = 4;
        emptyRow.appendChild(cell);
        tbody.appendChild(emptyRow);
        return;
    }

    orders.forEach(({ id, estado, total, items = [] }) => {
        const tr = createEl("tr");
        tr.appendChild(createEl("td", "", `#${id}`));

        const itemsCell = createEl("td");
        const ul = createEl("ul", "pedido-items-lista");
        items.forEach(({ productoNombre, cantidad, precio }) => {
            ul.appendChild(
                createEl("li", "", `${productoNombre} × ${cantidad} (${formatCurrency(precio)})`)
            );
        });
        itemsCell.appendChild(ul);

        tr.append(
            itemsCell,
            createEl("td", "", formatCurrency(total)),
            createEl("td", "", estado)
        );
        tbody.appendChild(tr);
    });
};

const loadCategories = async () => {
    try {
        state.categories = await api.request("/categories");
        renderCategories();
    } catch (err) {
        showAlert(`No se pudieron cargar las categorías: ${err.message}`, true);
    }
};

const loadProducts = async () => {
    setLoading(true, "Cargando productos desde la API...");
    try {
        const params = new URLSearchParams();
        if (state.search) {
            params.set("search", state.search);
        }
        if (state.selectedCategory) {
            params.set("categoryId", state.selectedCategory);
        }
        const query = params.toString();
        state.products = await api.request(`/products${query ? `?${query}` : ""}`);
        renderProducts();
    } catch (err) {
        showAlert(`Error al consultar productos: ${err.message}`, true);
    } finally {
        setLoading(false);
    }
};

const loadMyOrders = async () => {
    if (!getSessionUser()) {
        return;
    }
    try {
        const orders = await api.request("/orders");
        renderOrders(orders);
    } catch (err) {
        showAlert(`No se pudo cargar tu historial de compras: ${err.message}`, true);
    }
};

const setupDeliveryDateLimits = () => {
    const dateInput = document.getElementById("entrega-fecha");
    if (!dateInput) {
        return;
    }
    const today = new Date();
    const minDate = new Date(today.getTime() + 86400000).toISOString().split("T")[0];
    const maxDate = new Date(today.getTime() + 30 * 86400000).toISOString().split("T")[0];
    dateInput.min = minDate;
    dateInput.max = maxDate;
    dateInput.value = minDate;
};

const updateScreenInfo = () => {
    const infoEl = document.getElementById("bom-info");
    if (infoEl) {
        infoEl.textContent = `Pantalla: ${window.screen.width}×${window.screen.height} | Idioma: ${window.navigator.language}`;
    }
};

document.addEventListener("DOMContentLoaded", () => {
    const params = new URLSearchParams(window.location.search);
    state.search = params.get("q") ? params.get("q").trim() : "";

    const searchInput = document.getElementById("busqueda");
    searchInput.value = state.search;

    loadCartFromStorage();
    syncSessionUI();
    renderCart();
    setupDeliveryDateLimits();
    updateScreenInfo();
    loadCategories();
    loadProducts();
    loadMyOrders();

    document.getElementById("form-buscar").addEventListener("submit", (event) => {
        event.preventDefault();
        clearAlert();
        state.search = searchInput.value.trim();
        loadProducts();
    });

    searchInput.addEventListener("input", (event) => {
        state.search = event.target.value.trim();
        loadProducts();
    });

    document.getElementById("btn-cerrar-sesion").addEventListener("click", (event) => {
        event.preventDefault();
        window.localStorage.removeItem(STORAGE_TOKEN);
        window.localStorage.removeItem(STORAGE_USER);
        syncSessionUI();
        showAlert("Sesión cerrada correctamente.");
    });

    document.getElementById("checkout-form").addEventListener("submit", async (event) => {
        event.preventDefault();
        clearAlert();

        const user = getSessionUser();
        if (!user) {
            showAlert("Inicia sesión con una cuenta de cliente para finalizar tu compra.", true);
            window.location.href = "login.html";
            return;
        }
        if (state.cart.length === 0) {
            showAlert("Agrega al menos un producto al carrito antes de comprar.", true);
            return;
        }

        const btn = document.getElementById("btn-confirmar-pedido");
        btn.disabled = true;
        btn.textContent = "Procesando compra...";

        try {
            const payload = {
                items: state.cart.map(({ productoId, cantidad }) => ({ productoId, cantidad }))
            };
            const created = await api.request("/orders", {
                method: "POST",
                body: JSON.stringify(payload)
            });
            state.cart = [];
            saveCart();
            event.target.reset();
            setupDeliveryDateLimits();
            showAlert(`¡Pedido #${created.id} registrado con estado "${created.estado}"!`);
            await Promise.all([loadProducts(), loadMyOrders()]);
        } catch (err) {
            showAlert(`No se pudo completar el pedido: ${err.message}`, true);
        } finally {
            btn.disabled = false;
            btn.textContent = "Confirmar compra";
        }
    });
});
