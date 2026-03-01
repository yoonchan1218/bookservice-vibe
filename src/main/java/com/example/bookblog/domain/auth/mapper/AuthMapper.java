package com.example.bookblog.domain.auth.mapper;

import com.example.bookblog.domain.auth.vo.UserVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Optional;

@Mapper
public interface AuthMapper {

    int insert(UserVO userVO);

    Optional<UserVO> findByUsername(@Param("username") String username);

    boolean existsByUsername(@Param("username") String username);

    boolean existsByNickname(@Param("nickname") String nickname);
}
