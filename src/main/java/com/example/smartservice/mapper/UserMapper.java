package com.example.smartservice.mapper;

import com.example.smartservice.entity.AppUser;
import org.apache.ibatis.annotations.*;

public interface UserMapper {
  @Select(
      "SELECT id,username,password_hash,role,created_at FROM app_user WHERE username=#{username}")
  AppUser findByUsername(String username);
}
