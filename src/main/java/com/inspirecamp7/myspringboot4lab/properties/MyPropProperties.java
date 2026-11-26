package com.inspirecamp7.myspringboot4lab.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties("myprop")
@Getter
@Setter
public class MyPropProperties {
    private String username;
    private int port;

}
