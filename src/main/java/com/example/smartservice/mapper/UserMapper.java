// 按用户名加载认证需要的账户记录。
package com.example.smartservice.mapper;

import com.example.smartservice.entity.AppUser;
import org.apache.ibatis.annotations.*;

public interface UserMapper {
  @Select(
      "SELECT id,username,password_hash,role,created_at FROM app_user WHERE username=#{username}")
  AppUser findByUsername(String username);
}
