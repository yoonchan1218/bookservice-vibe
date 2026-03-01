package com.example.bookblog.domain.auth.service;

import com.example.bookblog.common.security.PasswordHasher;
import com.example.bookblog.domain.auth.converter.AuthConverter;
import com.example.bookblog.domain.auth.dto.LoginForm;
import com.example.bookblog.domain.auth.dto.SignupForm;
import com.example.bookblog.domain.auth.enums.UserRole;
import com.example.bookblog.domain.auth.model.SessionUser;
import com.example.bookblog.domain.auth.vo.UserVO;
import com.example.bookblog.repository.auth.AuthDAO;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.regex.Pattern;

@Service
public class AuthServiceImpl implements AuthService {

    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[a-zA-Z0-9_]{4,20}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private final AuthDAO authDAO;
    private final AuthConverter authConverter;
    private final PasswordHasher passwordHasher;

    public AuthServiceImpl(
            AuthDAO authDAO,
            AuthConverter authConverter,
            PasswordHasher passwordHasher
    ) {
        this.authDAO = authDAO;
        this.authConverter = authConverter;
        this.passwordHasher = passwordHasher;
    }

    @Override
    public Long signup(SignupForm form) {
        String username = normalize(form.getUsername());
        String email = normalize(form.getEmail()).toLowerCase();
        String password = normalize(form.getPassword());
        String passwordConfirm = normalize(form.getPasswordConfirm());
        String nickname = normalize(form.getNickname());

        validateSignup(username, email, password, passwordConfirm, nickname);
        form.setEmail(email);

        UserVO userVO = authConverter.toUserVO(form, passwordHasher.hash(password), UserRole.EDITOR);
        authDAO.save(userVO);
        return userVO.getId();
    }

    @Override
    public Optional<SessionUser> login(LoginForm form) {
        String username = normalize(form.getUsername());
        String password = normalize(form.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            return Optional.empty();
        }

        Optional<UserVO> found = authDAO.findByUsername(username);
        if (found.isEmpty()) {
            return Optional.empty();
        }

        UserVO userVO = found.get();
        if (!passwordHasher.matches(password, userVO.getPasswordHash())) {
            return Optional.empty();
        }

        return Optional.of(authConverter.toSessionUser(userVO));
    }

    @Override
    public boolean isUsernameAvailable(String username) {
        String normalizedUsername = normalize(username);
        if (!USERNAME_PATTERN.matcher(normalizedUsername).matches()) {
            return false;
        }
        return !authDAO.existsByUsername(normalizedUsername);
    }

    @Override
    public boolean isEmailAvailable(String email) {
        String normalizedEmail = normalize(email).toLowerCase();
        if (!EMAIL_PATTERN.matcher(normalizedEmail).matches()) {
            return false;
        }
        return !authDAO.existsByEmail(normalizedEmail);
    }

    @Override
    public Optional<String> findUsernameByEmail(String email) {
        String normalizedEmail = normalize(email).toLowerCase();
        if (normalizedEmail.isEmpty()) {
            return Optional.empty();
        }
        return authDAO.findByEmail(normalizedEmail).map(UserVO::getUsername);
    }

    @Override
    public void resetPassword(
            String username,
            String email,
            String newPassword,
            String newPasswordConfirm
    ) {
        String normalizedUsername = normalize(username);
        String normalizedEmail = normalize(email).toLowerCase();
        String normalizedPassword = normalize(newPassword);
        String normalizedPasswordConfirm = normalize(newPasswordConfirm);

        if (normalizedUsername.isEmpty()) {
            throw new IllegalArgumentException("아이디를 입력해 주세요.");
        }
        if (normalizedEmail.isEmpty()) {
            throw new IllegalArgumentException("이메일을 입력해 주세요.");
        }
        if (!EMAIL_PATTERN.matcher(normalizedEmail).matches()) {
            throw new IllegalArgumentException("유효한 이메일 형식이 아닙니다.");
        }
        if (normalizedPassword.length() < 8) {
            throw new IllegalArgumentException("비밀번호는 8자 이상이어야 합니다.");
        }
        if (!normalizedPassword.equals(normalizedPasswordConfirm)) {
            throw new IllegalArgumentException("비밀번호 확인이 일치하지 않습니다.");
        }

        UserVO userVO = authDAO.findByUsernameAndEmail(normalizedUsername, normalizedEmail)
                .orElseThrow(() -> new IllegalArgumentException("아이디와 이메일이 일치하지 않습니다."));

        authDAO.updatePasswordHash(userVO.getId(), passwordHasher.hash(normalizedPassword));
    }

    private void validateSignup(
            String username,
            String email,
            String password,
            String passwordConfirm,
            String nickname
    ) {
        if (username.isEmpty()) {
            throw new IllegalArgumentException("아이디를 입력해 주세요.");
        }
        if (!USERNAME_PATTERN.matcher(username).matches()) {
            throw new IllegalArgumentException("아이디는 영문/숫자/밑줄 조합 4~20자여야 합니다.");
        }
        if (email.isEmpty()) {
            throw new IllegalArgumentException("이메일을 입력해 주세요.");
        }
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            throw new IllegalArgumentException("유효한 이메일 형식이 아닙니다.");
        }
        if (password.isEmpty()) {
            throw new IllegalArgumentException("비밀번호를 입력해 주세요.");
        }
        if (password.length() < 8) {
            throw new IllegalArgumentException("비밀번호는 8자 이상이어야 합니다.");
        }
        if (!password.equals(passwordConfirm)) {
            throw new IllegalArgumentException("비밀번호 확인이 일치하지 않습니다.");
        }
        if (nickname.isEmpty()) {
            throw new IllegalArgumentException("닉네임을 입력해 주세요.");
        }
        if (authDAO.existsByUsername(username)) {
            throw new IllegalArgumentException("이미 사용 중인 아이디입니다.");
        }
        if (authDAO.existsByEmail(email.toLowerCase())) {
            throw new IllegalArgumentException("이미 사용 중인 이메일입니다.");
        }
        if (authDAO.existsByNickname(nickname)) {
            throw new IllegalArgumentException("이미 사용 중인 닉네임입니다.");
        }
    }

    private String normalize(String value) {
        if (value == null) {
            return "";
        }
        return value.trim();
    }
}
