package com.example.ordermanagement.config;

import org.springframework.context.annotation.Configuration;

/**
 * Configuration for object mapping utilities
 * In a real application, you might use MapStruct or ModelMapper here
 */
@Configuration
public class MapperConfig {
    
    // For now, we're using manual mapping in services
    // In a larger application, you would configure MapStruct or ModelMapper here
    
    /*
    @Bean
    public ModelMapper modelMapper() {
        ModelMapper mapper = new ModelMapper();
        mapper.getConfiguration()
                .setMatchingStrategy(MatchingStrategies.STRICT)
                .setFieldMatchingEnabled(true)
                .setFieldAccessLevel(org.modelmapper.config.Configuration.AccessLevel.PRIVATE);
        return mapper;
    }
    */
}
