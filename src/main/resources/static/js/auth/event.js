import {validateLoginPayload, validateSignupPayload} from "./service.js";
import {renderClientError} from "./layout.js";

function bindLoginForm() {
    const form = document.querySelector("form[action='/auth/login']");
    if (!form) {
        return;
    }

    form.addEventListener("submit", (event) => {
        const payload = {
            username: form.querySelector("input[name='username']")?.value ?? "",
            password: form.querySelector("input[name='password']")?.value ?? ""
        };
        const error = validateLoginPayload(payload);
        if (error) {
            event.preventDefault();
            renderClientError(error);
            return;
        }
        renderClientError(null);
    });
}

function bindSignupForm() {
    const form = document.querySelector("form[action='/auth/signup']");
    if (!form) {
        return;
    }

    form.addEventListener("submit", (event) => {
        const payload = {
            username: form.querySelector("input[name='username']")?.value ?? "",
            nickname: form.querySelector("input[name='nickname']")?.value ?? "",
            password: form.querySelector("input[name='password']")?.value ?? "",
            passwordConfirm: form.querySelector("input[name='passwordConfirm']")?.value ?? ""
        };
        const error = validateSignupPayload(payload);
        if (error) {
            event.preventDefault();
            renderClientError(error);
            return;
        }
        renderClientError(null);
    });
}

export function bindAuthEvents() {
    bindLoginForm();
    bindSignupForm();
}
