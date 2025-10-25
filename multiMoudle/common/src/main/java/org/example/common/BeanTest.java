package org.example.common;

import org.springframework.stereotype.Component;

@Component
public class BeanTest {
    public void dependencyTest() {
        System.out.println("성공적으로 로딩됐습니다.");
    }
}
