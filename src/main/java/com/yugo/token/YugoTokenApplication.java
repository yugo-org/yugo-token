package com.yugo.token;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class YugoTokenApplication {

    public static void main(String[] args) {
        SpringApplication application = new SpringApplication(YugoTokenApplication.class);
        application.addInitializers(new DotEnvInitializer());
        application.run(args);
    }

}
