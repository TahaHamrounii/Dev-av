package com.sport.entrainement.fitness.infrastructure.config;

import com.sport.entrainement.fitness.domain.strategy.EvaluationFormeStrategy;
import com.sport.entrainement.fitness.domain.strategy.StandardEvaluationFormeStrategy;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FitnessConfig {

    @Bean
    public EvaluationFormeStrategy evaluationFormeStrategy() {
        return new StandardEvaluationFormeStrategy();
    }

    @Bean
    public TopicExchange entrainementExchange(@Value("${app.messaging.exchange}") String exchangeName) {
        return new TopicExchange(exchangeName, true, false);
    }

    @Bean
    public Queue seanceTermineeQueue(@Value("${app.messaging.queue}") String queueName) {
        return new Queue(queueName, true);
    }

    @Bean
    public Binding seanceTermineeBinding(
            Queue seanceTermineeQueue,
            TopicExchange entrainementExchange,
            @Value("${app.messaging.routing-key}") String routingKey
    ) {
        return BindingBuilder.bind(seanceTermineeQueue).to(entrainementExchange).with(routingKey);
    }

    @Bean
    public MessageConverter jackson2JsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public OpenAPI fitnessOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Fitness Service API - Mise en Forme")
                        .version("1.0.0")
                        .description("Bounded Context Mise en Forme : profils physiques, bilans, evaluation d'aptitude et recuperation."));
    }
}
