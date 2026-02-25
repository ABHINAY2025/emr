package com.fisec_sse.config;

import com.fisec_sse.entity.GoldLayer1;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;

@Configuration
public class KafkaConsumerConfig {

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, GoldLayer1>
    kafkaListenerContainerFactory(
            ConsumerFactory<String, GoldLayer1> consumerFactory) {

        ConcurrentKafkaListenerContainerFactory<String, GoldLayer1> factory =
                new ConcurrentKafkaListenerContainerFactory<>();

        factory.setConsumerFactory(consumerFactory);

        return factory;
    }
}