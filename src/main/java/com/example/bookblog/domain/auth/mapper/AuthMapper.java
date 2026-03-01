package com.example.bookblog.domain.auth.mapper;

import com.example.bookblog.domain.auth.vo.UserVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Optional;

@Mapper
public interface AuthMapper {

    int insert(UserVO userVO);

    Optional<UserVO> findByUsername(@Param("username") String username);

    Optional<UserVO> findByEmail(@Param("email") String email);

    Optional<UserVO> findByUsernameAndEmail(
            @Param("username") String username,
            @Param("email") String email
    );

    boolean existsByUsername(@Param("username") String username);

    boolean existsByEmail(@Param("email") String email);

    boolean existsByNickname(@Param("nickname") String nickname);

    int updatePasswordHash(
            @Param("id") Long id,
            @Param("passwordHash") String passwordHash
    );
}
