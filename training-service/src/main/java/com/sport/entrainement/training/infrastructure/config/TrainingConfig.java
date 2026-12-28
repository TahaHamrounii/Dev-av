package com.sport.entrainement.training.infrastructure.config;

import com.sport.entrainement.training.domain.factory.SeanceFactory;
import com.sport.entrainement.training.domain.strategy.CalculChargeStrategyResolver;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class TrainingConfig {

    @Bean
    public SeanceFactory seanceFactory() {
        return new SeanceFactory();
    }

    @Bean
    public CalculChargeStrategyResolver calculChargeStrategyResolver() {
        return new CalculChargeStrategyResolver();
    }

    @Bean
    public RestClient fitnessRestClient(@Value("${app.fitness-service.url}") String fitnessServiceUrl) {
        return RestClient.builder()
                .baseUrl(fitnessServiceUrl)
                .build();
    }

    @Bean
    public TopicExchange entrainementExchange(@Value("${app.messaging.exchange}") String exchangeName) {
        return new TopicExchange(exchangeName, true, false);
    }

    @Bean
    public MessageConverter jackson2JsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public OpenAPI trainingOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Training Service API - Entrainement")
                        .version("1.0.0")
                        .description("Bounded Context Entrainement : gestion des programmes, seances et calcul de charge d'entrainement."));
    }
}
