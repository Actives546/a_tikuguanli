package com.tikuguanli;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.tikuguanli.mapper")
public class TikuguanliApplication {

    public static void main(String[] args) {
        SpringApplication.run(TikuguanliApplication.class, args);
    }
}