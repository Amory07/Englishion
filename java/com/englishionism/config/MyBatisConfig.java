package com.englishionism.config;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@MapperScan("com.englishionism.dao")
public class MyBatisConfig {
}