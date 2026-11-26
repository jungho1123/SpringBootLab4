package com.inspirecamp7.myspringboot4lab.config;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@ToString
@Builder
public class MyEnvironment {
    private final String mode;
}
