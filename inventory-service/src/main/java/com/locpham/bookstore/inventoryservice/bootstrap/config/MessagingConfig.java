package com.locpham.bookstore.inventoryservice.bootstrap.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.support.converter.ByteArrayJacksonJsonMessageConverter;

@Configuration
public class MessagingConfig {

    @Bean
    ByteArrayJacksonJsonMessageConverter kafkaMessageConverter() {
        return new ByteArrayJacksonJsonMessageConverter();
    }
}
