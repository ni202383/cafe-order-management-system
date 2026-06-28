package com.example.databasepractice.mapper;

import com.example.databasepractice.domain.UserAccount;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface UserMapper {

    @Select("""
            SELECT id, username, password_hash, display_name, role, status, created_at, updated_at
            FROM users
            WHERE username = #{username}
            """)
    UserAccount findByUsername(@Param("username") String username);

    @Select("""
            SELECT id, username, password_hash, display_name, role, status, created_at, updated_at
            FROM users
            WHERE id = #{id}
            """)
    UserAccount findById(@Param("id") Long id);
}
