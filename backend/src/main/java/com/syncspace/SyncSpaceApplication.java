package com.syncspace;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@MapperScan("com.syncspace.mapper")
@EnableScheduling
public class SyncSpaceApplication {

    public static void main(String[] args) {
        SpringApplication.run(SyncSpaceApplication.class, args);
    }
}
