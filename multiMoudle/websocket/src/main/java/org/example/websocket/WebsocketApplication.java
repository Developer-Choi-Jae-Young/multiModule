package org.example.websocket;

import jakarta.annotation.PostConstruct;
import org.example.common.BeanTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = {"org.example.websocket", "org.example.common"})
public class WebsocketApplication {
    private final BeanTest beanTest;

    @Autowired
    public WebsocketApplication(BeanTest beanTest) {
        this.beanTest = beanTest;
    }

    @PostConstruct
    public void dependencyTest() {
        beanTest.dependencyTest();
    }

    public static void main(String[] args) {
        SpringApplication.run(WebsocketApplication.class, args);
    }

}
