package org.example.rest;

import jakarta.annotation.PostConstruct;
import org.example.common.BeanTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = {"org.example.rest", "org.example.common"})
public class RestApplication {
    private final BeanTest beanTest;

    @Autowired
    public RestApplication(BeanTest beanTest) {
        this.beanTest = beanTest;
    }

    @PostConstruct
    public void dependencyTest() {
        beanTest.dependencyTest();
    }
    public static void main(String[] args) {
        SpringApplication.run(RestApplication.class, args);
    }

}
