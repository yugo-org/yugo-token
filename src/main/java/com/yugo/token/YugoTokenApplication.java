package com.yugo.token;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(
        exclude = {
                org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration.class,
                org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration.class
        }
)
public class YugoTokenApplication {

    public static void main(String[] args) {
        SpringApplication application = new SpringApplication(YugoTokenApplication.class);
        application.addInitializers(new DotEnvInitializer());
        application.run(args);
    }

}
