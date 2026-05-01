package com.hjxh.srm;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * SRM系统启动类
 *
 * @author hjxh
 * @date 2024
 */
@SpringBootApplication
@MapperScan("com.hjxh.srm.mapper")
@EnableAsync
@EnableScheduling
public class SrmApplication {

    public static void main(String[] args) {
        SpringApplication.run(SrmApplication.class, args);
        System.out.println("====================================");
        System.out.println("   皇家小虎SRM系统启动成功！");
        System.out.println("====================================");
    }
}
