package com.ccb.slogan;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
@MapperScan("com.ccb.slogan.mapper")
public class SloganApplication {
    public static void main(String[] args) {
        SpringApplication.run(SloganApplication.class, args);
    }
}
