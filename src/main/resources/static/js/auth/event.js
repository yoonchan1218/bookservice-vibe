import {
    checkEmailAvailability,
    checkUsernameAvailability,
    validateLoginPayload,
    validateResetPasswordPayload,
    validateSignupPayload
} from "./service.js";
import {renderClientError, renderFieldMessage} from "./layout.js";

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
    const usernameInput = form.querySelector("input[name='username']");
    const emailInput = form.querySelector("input[name='email']");
    const usernameMessage = document.getElementById("usernameAvailability");
    const emailMessage = document.getElementById("emailAvailability");
    const checkUsernameButton = document.getElementById("checkUsernameButton");
    const checkEmailButton = document.getElementById("checkEmailButton");

    const runUsernameAvailabilityCheck = async () => {
        const username = usernameInput?.value ?? "";
        if (!username.trim()) {
            renderFieldMessage(usernameMessage, "아이디를 입력해 주세요.", false);
            return;
        }
        try {
            const result = await checkUsernameAvailability(username);
            renderFieldMessage(usernameMessage, result.message, result.available);
        } catch (error) {
            renderFieldMessage(usernameMessage, error.message, false);
        }
    };

    const runEmailAvailabilityCheck = async () => {
        const email = emailInput?.value ?? "";
        if (!email.trim()) {
            renderFieldMessage(emailMessage, "이메일을 입력해 주세요.", false);
            return;
        }
        try {
            const result = await checkEmailAvailability(email);
            renderFieldMessage(emailMessage, result.message, result.available);
        } catch (error) {
            renderFieldMessage(emailMessage, error.message, false);
        }
    };

    checkUsernameButton?.addEventListener("click", runUsernameAvailabilityCheck);
    checkEmailButton?.addEventListener("click", runEmailAvailabilityCheck);
    usernameInput?.addEventListener("blur", runUsernameAvailabilityCheck);
    emailInput?.addEventListener("blur", runEmailAvailabilityCheck);
    usernameInput?.addEventListener("input", () => renderFieldMessage(usernameMessage, null, false));
    emailInput?.addEventListener("input", () => renderFieldMessage(emailMessage, null, false));

    form.addEventListener("submit", (event) => {
        const payload = {
            username: form.querySelector("input[name='username']")?.value ?? "",
            email: form.querySelector("input[name='email']")?.value ?? "",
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

function bindResetPasswordForm() {
    const form = document.querySelector("form[action='/auth/reset-password']");
    if (!form) {
        return;
    }

    form.addEventListener("submit", (event) => {
        const payload = {
            username: form.querySelector("input[name='username']")?.value ?? "",
            email: form.querySelector("input[name='email']")?.value ?? "",
            newPassword: form.querySelector("input[name='newPassword']")?.value ?? "",
            newPasswordConfirm: form.querySelector("input[name='newPasswordConfirm']")?.value ?? ""
        };
        const error = validateResetPasswordPayload(payload);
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
    bindResetPasswordForm();
}
