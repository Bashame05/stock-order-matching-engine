package com.makar.api.config;

import com.makar.engine.book.MatchingEngine;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class EngineConfig {

    @Bean
    public MatchingEngine matchingEngine(){
        return new MatchingEngine();
    }

}
