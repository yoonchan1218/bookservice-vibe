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
