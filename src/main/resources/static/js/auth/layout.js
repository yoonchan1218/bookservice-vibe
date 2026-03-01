export function renderClientError(message) {
    const errorElement = document.getElementById("authClientError");
    if (!errorElement) {
        return;
    }
    if (!message) {
        errorElement.hidden = true;
        errorElement.textContent = "";
        return;
    }
    errorElement.hidden = false;
    errorElement.textContent = message;
}

export function renderFieldMessage(element, message, isSuccess) {
    if (!element) {
        return;
    }
    if (!message) {
        element.hidden = true;
        element.textContent = "";
        element.classList.remove("is-success", "is-error");
        return;
    }
    element.hidden = false;
    element.textContent = message;
    element.classList.toggle("is-success", Boolean(isSuccess));
    element.classList.toggle("is-error", !isSuccess);
}
