package com.inspirecamp7.myspringboot4lab.properties;

import lombok.Getter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties("myprop")
@Getter
public class MyPropProperties {
    private String username;
    private int port;

}
