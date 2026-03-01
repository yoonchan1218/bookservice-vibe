package com.example.bookblog.domain.auth.converter;

import com.example.bookblog.domain.auth.dto.SignupForm;
import com.example.bookblog.domain.auth.enums.UserRole;
import com.example.bookblog.domain.auth.model.SessionUser;
import com.example.bookblog.domain.auth.vo.UserVO;
import org.springframework.stereotype.Component;

@Component
public class AuthConverter {

    public UserVO toUserVO(SignupForm signupForm, String encodedPassword, UserRole userRole) {
        UserVO userVO = new UserVO();
        userVO.setUsername(trim(signupForm.getUsername()));
        userVO.setEmail(trim(signupForm.getEmail()));
        userVO.setPasswordHash(encodedPassword);
        userVO.setNickname(trim(signupForm.getNickname()));
        userVO.setRole(userRole);
        return userVO;
    }

    public SessionUser toSessionUser(UserVO userVO) {
        return new SessionUser(
                userVO.getId(),
                userVO.getUsername(),
                userVO.getNickname(),
                userVO.getRole() == null ? UserRole.EDITOR : userVO.getRole()
        );
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
