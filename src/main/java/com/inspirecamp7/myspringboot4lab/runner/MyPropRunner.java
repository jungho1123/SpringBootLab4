package com.inspirecamp7.myspringboot4lab.runner;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class MyPropRunner implements ApplicationRunner {

    @Value("${myprop.username}")
    String username;
    @Value("${myprop.port}")
    int port;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        System.out.println(username);
        System.out.println(port);

    }
}
