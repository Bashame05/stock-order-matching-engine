package com.makar.api.config;

import com.makar.api.util.PaiseConverter;
import com.makar.engine.book.MatchingEngine;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class EngineConfig {

    @Bean
    public MatchingEngine matchingEngine(){
        return new MatchingEngine();
    }

    @Bean
    public PaiseConverter paiseConverter(@Value("${exchange.tick-size-paise}")long tickSizePaise){
        return new PaiseConverter(tickSizePaise);
    }
}
