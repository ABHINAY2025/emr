package com.fisec_sse.config;

import com.fisec_sse.dto.views.StatusUpdateEvent;
import com.fisec_sse.entity.GoldLayer1;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.support.serializer.JsonDeserializer;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class KafkaConsumerConfig {

    // =====================================================
    // 🔥 GOLD CONSUMER (GoldLayer1 JSON → Object)
    // =====================================================
    @Bean
    public ConsumerFactory<String, GoldLayer1> consumerFactory() {

        JsonDeserializer<GoldLayer1> deserializer =
                new JsonDeserializer<>(GoldLayer1.class);

        deserializer.addTrustedPackages("*");
        deserializer.setUseTypeHeaders(false);

        return new DefaultKafkaConsumerFactory<>(
                baseProps("validation-group"),
                new StringDeserializer(),
                deserializer
        );
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, GoldLayer1>
    kafkaListenerContainerFactory() {

        ConcurrentKafkaListenerContainerFactory<String, GoldLayer1> factory =
                new ConcurrentKafkaListenerContainerFactory<>();

        factory.setConsumerFactory(consumerFactory());
        return factory;
    }

    // =====================================================
    // 🔥 RULE CONSUMER (String → Manual JSON parsing)
    // =====================================================
    @Bean
    public ConsumerFactory<String, String> ruleConsumerFactory() {

        return new DefaultKafkaConsumerFactory<>(
                baseProps("rule-checker-group"),
                new StringDeserializer(),
                new StringDeserializer()
        );
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, String>
    ruleKafkaListenerContainerFactory() {

        ConcurrentKafkaListenerContainerFactory<String, String> factory =
                new ConcurrentKafkaListenerContainerFactory<>();

        factory.setConsumerFactory(ruleConsumerFactory());
        return factory;
    }

    // =====================================================
    // COMMON PROPS
    // =====================================================
    private Map<String, Object> baseProps(String groupId) {

        Map<String, Object> props = new HashMap<>();

        props.put("bootstrap.servers", "localhost:9092");
        props.put("group.id", groupId);
        props.put("auto.offset.reset", "earliest");

        return props;
    }


    // =====================================================
// 🔥 DASHBOARD CONSUMER (StatusUpdateEvent JSON → Object)
// =====================================================
    @Bean
    public ConsumerFactory<String, StatusUpdateEvent> dashboardConsumerFactory() {

        JsonDeserializer<StatusUpdateEvent> deserializer =
                new JsonDeserializer<>(StatusUpdateEvent.class);

        deserializer.addTrustedPackages("*");
        deserializer.setUseTypeHeaders(false);

        return new DefaultKafkaConsumerFactory<>(
                baseProps("dashboard-metrics-group"),
                new StringDeserializer(),
                deserializer
        );
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, StatusUpdateEvent>
    dashboardKafkaListenerContainerFactory() {

        ConcurrentKafkaListenerContainerFactory<String, StatusUpdateEvent> factory =
                new ConcurrentKafkaListenerContainerFactory<>();

        factory.setConsumerFactory(dashboardConsumerFactory());

        return factory;
    }
}