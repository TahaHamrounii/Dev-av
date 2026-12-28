package com.sport.entrainement.training.infrastructure.messaging;

import com.sport.entrainement.training.domain.event.SeanceTermineeEvent;
import com.sport.entrainement.training.domain.port.out.TrainingEventPublisher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Adaptateur asynchrone RabbitMQ publiant SeanceTermineeEvent vers le broker.
 */
@Component
public class RabbitTrainingEventPublisher implements TrainingEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(RabbitTrainingEventPublisher.class);

    private final RabbitTemplate rabbitTemplate;
    private final boolean messagingEnabled;
    private final String exchange;
    private final String routingKey;

    public RabbitTrainingEventPublisher(
            RabbitTemplate rabbitTemplate,
            @Value("${app.messaging.enabled:false}") boolean messagingEnabled,
            @Value("${app.messaging.exchange}") String exchange,
            @Value("${app.messaging.routing-key-seance-terminee}") String routingKey
    ) {
        this.rabbitTemplate = rabbitTemplate;
        this.messagingEnabled = messagingEnabled;
        this.exchange = exchange;
        this.routingKey = routingKey;
    }

    @Override
    public void publierSeanceTerminee(SeanceTermineeEvent event) {
        if (!messagingEnabled) {
            log.info("[Messaging local desactive] Evenement SeanceTermineeEvent genere: {}", event);
            return;
        }
        try {
            rabbitTemplate.convertAndSend(exchange, routingKey, event);
            log.info("Evenement SeanceTermineeEvent publie sur exchange={} key={} pour athlete={}",
                    exchange, routingKey, event.athleteId());
        } catch (Exception ex) {
            log.error("Echec de publication RabbitMQ pour seance={}: {}", event.seanceId(), ex.getMessage());
        }
    }
}
