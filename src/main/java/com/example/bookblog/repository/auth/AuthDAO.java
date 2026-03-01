package com.example.bookblog.repository.auth;

import com.example.bookblog.domain.auth.mapper.AuthMapper;
import com.example.bookblog.domain.auth.vo.UserVO;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class AuthDAO {

    private final AuthMapper authMapper;

    public AuthDAO(AuthMapper authMapper) {
        this.authMapper = authMapper;
    }

    public void save(UserVO userVO) {
        authMapper.insert(userVO);
    }

    public Optional<UserVO> findByUsername(String username) {
        return authMapper.findByUsername(username);
    }

    public Optional<UserVO> findByEmail(String email) {
        return authMapper.findByEmail(email);
    }

    public Optional<UserVO> findByUsernameAndEmail(String username, String email) {
        return authMapper.findByUsernameAndEmail(username, email);
    }

    public boolean existsByUsername(String username) {
        return authMapper.existsByUsername(username);
    }

    public boolean existsByEmail(String email) {
        return authMapper.existsByEmail(email);
    }

    public boolean existsByNickname(String nickname) {
        return authMapper.existsByNickname(nickname);
    }

    public void updatePasswordHash(Long id, String passwordHash) {
        authMapper.updatePasswordHash(id, passwordHash);
    }
}
