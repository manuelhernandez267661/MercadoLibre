/**
 * Módulo de autenticación moderna para el portal público (login y registro vía API REST + JWT).
 */
const STORAGE_TOKEN = "ml_token";
const STORAGE_USER = "ml_user";

class AuthService {
    constructor(baseUrl) {
        this.baseUrl = baseUrl;
    }

    async postJson(endpoint, payload) {
        const response = await fetch(`${this.baseUrl}${endpoint}`, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(payload)
        });
        const data = await response.json();
        if (!response.ok) {
            throw new Error(data.error || `Error HTTP ${response.status}`);
        }
        return data;
    }
}

const authService = new AuthService("api");

const showFeedback = (element, message, type) => {
    element.textContent = message;
    element.className = `alerta ${type === "error" ? "alerta-error" : "alerta-exito"}`;
    element.hidden = false;
};

const saveSession = ({ token, nombre, email, rol }) => {
    window.localStorage.setItem(STORAGE_TOKEN, token);
    window.localStorage.setItem(STORAGE_USER, JSON.stringify({ nombre, email, rol }));
};

const switchTab = (tabName) => {
    const loginPanel = document.getElementById("panel-login");
    const registerPanel = document.getElementById("panel-registro");
    const btnLogin = document.getElementById("tab-login");
    const btnRegister = document.getElementById("tab-registro");

    const isRegister = tabName === "registro";
    loginPanel.hidden = isRegister;
    registerPanel.hidden = !isRegister;
    btnLogin.classList.toggle("activo", !isRegister);
    btnRegister.classList.toggle("activo", isRegister);
    btnLogin.setAttribute("aria-selected", String(!isRegister));
    btnRegister.setAttribute("aria-selected", String(isRegister));
};

document.addEventListener("DOMContentLoaded", () => {
    const loginForm = document.getElementById("form-login-api");
    const registerForm = document.getElementById("form-registro-api");
    const feedback = document.getElementById("auth-feedback");
    const btnLogin = document.getElementById("tab-login");
    const btnRegister = document.getElementById("tab-registro");
    const linkIrRegistro = document.getElementById("link-ir-registro");

    if (window.location.hash === "#registro") {
        switchTab("registro");
    }

    btnLogin.addEventListener("click", (event) => {
        event.preventDefault();
        switchTab("login");
    });

    btnRegister.addEventListener("click", (event) => {
        event.preventDefault();
        switchTab("registro");
    });

    if (linkIrRegistro) {
        linkIrRegistro.addEventListener("click", (event) => {
            event.preventDefault();
            switchTab("registro");
        });
    }

    loginForm.addEventListener("submit", async (event) => {
        event.preventDefault();
        if (!window.navigator.onLine) {
            showFeedback(feedback, "Sin conexión a internet.", "error");
            return;
        }
        const email = document.getElementById("login-email").value.trim();
        const password = document.getElementById("login-password").value;
        const submitBtn = loginForm.querySelector("button[type='submit']");
        submitBtn.disabled = true;
        submitBtn.textContent = "Verificando...";

        try {
            const data = await authService.postJson("/auth/login", { email, password });
            saveSession(data);
            showFeedback(feedback, `¡Bienvenido, ${data.nombre}! Redirigiendo...`, "ok");
            window.location.href = data.rol === "admin" ? "admin/products" : "index.html";
        } catch (err) {
            showFeedback(feedback, err.message, "error");
        } finally {
            submitBtn.disabled = false;
            submitBtn.textContent = "Ingresar";
        }
    });

    registerForm.addEventListener("submit", async (event) => {
        event.preventDefault();
        const nombre = document.getElementById("reg-nombre").value.trim();
        const email = document.getElementById("reg-email").value.trim();
        const password = document.getElementById("reg-password").value;
        const submitBtn = registerForm.querySelector("button[type='submit']");
        submitBtn.disabled = true;
        submitBtn.textContent = "Creando cuenta...";

        try {
            const data = await authService.postJson("/auth/register", { nombre, email, password });
            saveSession(data);
            showFeedback(feedback, `Cuenta creada para ${data.nombre}. Redirigiendo al portal...`, "ok");
            window.location.href = "index.html";
        } catch (err) {
            showFeedback(feedback, err.message, "error");
        } finally {
            submitBtn.disabled = false;
            submitBtn.textContent = "Crear cuenta";
        }
    });
});
