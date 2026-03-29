package com.englishionism;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

/**
 * 英语学习平台应用程序主类
 */
@SpringBootApplication
public class EnglishionApplication extends SpringBootServletInitializer {

    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
        return application.sources(EnglishionApplication.class);
    }

    public static void main(String[] args) {
        SpringApplication.run(EnglishionApplication.class, args);
    }

}