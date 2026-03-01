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

@Service
public class AuthServiceImpl implements AuthService {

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
        String password = normalize(form.getPassword());
        String passwordConfirm = normalize(form.getPasswordConfirm());
        String nickname = normalize(form.getNickname());

        validateSignup(username, password, passwordConfirm, nickname);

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

    private void validateSignup(String username, String password, String passwordConfirm, String nickname) {
        if (username.isEmpty()) {
            throw new IllegalArgumentException("아이디를 입력해 주세요.");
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
