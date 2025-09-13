package com.asrevo.todoproxy;

import org.springframework.boot.SpringApplication;

public class TestTodoproxyApplication {

    public static void main(String[] args) {
        SpringApplication.from(TodoproxyApplication::main).with(TestcontainersConfiguration.class).run(args);
    }

}
