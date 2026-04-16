package com.carrental;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 稳驾到汽车租赁服务系统 - 启动类
 * 
 * @author AI Full-Stack Engineer
 * @since 2026-01-31
 */
@SpringBootApplication
@MapperScan("com.carrental.mapper")
public class CarRentalApplication {

    public static void main(String[] args) {
        SpringApplication.run(CarRentalApplication.class, args);
        System.out.println("\n========================================");
        System.out.println("    稳驾到汽车租赁系统启动成功！");
        System.out.println("    API地址: http://localhost:8080/api");
        System.out.println("========================================\n");
    }
}
