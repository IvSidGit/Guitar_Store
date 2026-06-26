package edu.rutmiit.demo.demorest.event;

import edu.rutmiit.demo.events.BrandEvent;
import edu.rutmiit.demo.events.EventEnvelope;
import edu.rutmiit.demo.events.RoutingKeys;
import edu.rutmiit.demo.guitarsapicontract.dto.BrandResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

/**
 * Публикация доменных событий брендов в RabbitMQ.
 *
 * Аналогичен GuitarEventPublisher — тот же fire-and-forget паттерн.
 */
@Component
public class BrandEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(BrandEventPublisher.class);
    private static final String SOURCE = "demo-rest";

    private final RabbitTemplate rabbitTemplate;

    public BrandEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    /**
     * Публикует событие «бренд создан».
     */
    public void publishCreated(BrandResponse brand) {
        var event = new BrandEvent.Created(
                brand.getId(),
                brand.getName(),
                brand.getCountry(),
                brand.getFoundedYear()
        );
        send(RoutingKeys.BRAND_CREATED, event);
    }

    /**
     * Публикует событие «бренд удалён» с количеством каскадно удалённых гитар.
     */
    public void publishDeleted(BrandResponse brand, int deletedGuitarsCount) {
        var event = new BrandEvent.Deleted(
                brand.getId(),
                brand.getName(),
                deletedGuitarsCount
        );
        send(RoutingKeys.BRAND_DELETED, event);
    }

    private void send(String routingKey, BrandEvent event) {
        try {
            EventEnvelope<BrandEvent> envelope = EventEnvelope.wrap(event, SOURCE, routingKey);
            rabbitTemplate.convertAndSend(RoutingKeys.EXCHANGE, routingKey, envelope);
            log.info("Событие отправлено: {} [eventId={}]", routingKey, envelope.metadata().eventId());
        } catch (Exception e) {
            log.error("Не удалось отправить событие {}: {}", routingKey, e.getMessage());
        }
    }
}