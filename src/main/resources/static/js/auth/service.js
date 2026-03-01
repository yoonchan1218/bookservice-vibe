const USERNAME_PATTERN = /^[a-zA-Z0-9_]{4,20}$/;
const EMAIL_PATTERN = /^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$/;

export function validateLoginPayload(payload) {
    if (!payload.username || payload.username.trim().length === 0) {
        return "아이디를 입력해 주세요.";
    }
    if (!payload.password || payload.password.trim().length === 0) {
        return "비밀번호를 입력해 주세요.";
    }
    return null;
}

export function validateSignupPayload(payload) {
    if (!payload.username || payload.username.trim().length === 0) {
        return "아이디를 입력해 주세요.";
    }
    if (!USERNAME_PATTERN.test(payload.username.trim())) {
        return "아이디는 영문/숫자/밑줄 조합 4~20자여야 합니다.";
    }
    if (!payload.email || payload.email.trim().length === 0) {
        return "이메일을 입력해 주세요.";
    }
    if (!EMAIL_PATTERN.test(payload.email.trim())) {
        return "유효한 이메일 형식이 아닙니다.";
    }
    if (!payload.nickname || payload.nickname.trim().length === 0) {
        return "닉네임을 입력해 주세요.";
    }
    if (!payload.password || payload.password.length < 8) {
        return "비밀번호는 8자 이상이어야 합니다.";
    }
    if (payload.password !== payload.passwordConfirm) {
        return "비밀번호 확인이 일치하지 않습니다.";
    }
    return null;
}

export function validateResetPasswordPayload(payload) {
    if (!payload.username || payload.username.trim().length === 0) {
        return "아이디를 입력해 주세요.";
    }
    if (!payload.email || payload.email.trim().length === 0) {
        return "이메일을 입력해 주세요.";
    }
    if (!EMAIL_PATTERN.test(payload.email.trim())) {
        return "유효한 이메일 형식이 아닙니다.";
    }
    if (!payload.newPassword || payload.newPassword.length < 8) {
        return "새 비밀번호는 8자 이상이어야 합니다.";
    }
    if (payload.newPassword !== payload.newPasswordConfirm) {
        return "새 비밀번호 확인이 일치하지 않습니다.";
    }
    return null;
}

export async function checkUsernameAvailability(username) {
    const value = username == null ? "" : username.trim();
    const response = await fetch(`/api/auth/check-username?username=${encodeURIComponent(value)}`);
    if (!response.ok) {
        throw new Error("아이디 중복 확인 요청에 실패했습니다.");
    }
    return response.json();
}

export async function checkEmailAvailability(email) {
    const value = email == null ? "" : email.trim();
    const response = await fetch(`/api/auth/check-email?email=${encodeURIComponent(value)}`);
    if (!response.ok) {
        throw new Error("이메일 중복 확인 요청에 실패했습니다.");
    }
    return response.json();
}
