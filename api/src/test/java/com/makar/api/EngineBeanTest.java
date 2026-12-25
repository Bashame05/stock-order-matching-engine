package com.makar.api;

import com.makar.engine.book.MatchingEngine;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import static org.junit.jupiter.api.Assertions.assertSame;

@SpringBootTest
public class EngineBeanTest {
    @Autowired
    ApplicationContext applicationContext;

    @Test
    public void engineBeanSingletonTest(){
        MatchingEngine engine1 = applicationContext.getBean(MatchingEngine.class);
        MatchingEngine engine2 = applicationContext.getBean(MatchingEngine.class);
        assertSame(engine1, engine2);
    }
}
