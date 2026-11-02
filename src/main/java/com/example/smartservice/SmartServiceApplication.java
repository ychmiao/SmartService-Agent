// 启动 Spring 应用并加载业务组件及数据访问配置。
package com.example.smartservice;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@MapperScan("com.example.smartservice.mapper")
@ConfigurationPropertiesScan
@SpringBootApplication
public class SmartServiceApplication {
  public static void main(String[] args) {
    SpringApplication.run(SmartServiceApplication.class, args);
  }
}
