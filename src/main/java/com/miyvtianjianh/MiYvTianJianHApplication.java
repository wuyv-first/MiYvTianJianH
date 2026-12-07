package com.miyvtianjianh;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@MapperScan("com.miyvtianjianh.mapper")
public class MiYvTianJianHApplication {

	public static void main(String[] args) {
		SpringApplication.run(MiYvTianJianHApplication.class, args);
	}

}