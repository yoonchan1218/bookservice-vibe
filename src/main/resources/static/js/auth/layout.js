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
