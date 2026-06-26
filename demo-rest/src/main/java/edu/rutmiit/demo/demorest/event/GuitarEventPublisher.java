package edu.rutmiit.demo.demorest.event;

import edu.rutmiit.demo.events.GuitarEvent;
import edu.rutmiit.demo.events.EventEnvelope;
import edu.rutmiit.demo.events.RoutingKeys;
import edu.rutmiit.demo.guitarsapicontract.dto.GuitarResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

/**
 * Публикация доменных событий гитар в RabbitMQ.
 *
 * Паттерн: GuitarService вызывает publish-метод ПОСЛЕ успешного завершения
 * бизнес-операции. Если RabbitMQ недоступен — событие логируется как ошибка,
 * но основная операция (создание/удаление гитары) НЕ откатывается.
 *
 * Это паттерн «fire-and-forget» — допустимая потеря события лучше,
 * чем отказ бизнес-операции из-за недоступности брокера.
 *
 * В промышленных системах для гарантированной доставки используют:
 * - Transactional Outbox (запись события в БД в одной транзакции с данными),
 * - Change Data Capture (Debezium/Kafka Connect).
 */
@Component
public class GuitarEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(GuitarEventPublisher.class);
    private static final String SOURCE = "demo-rest";

    private final RabbitTemplate rabbitTemplate;

    public GuitarEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    /**
     * Публикует событие «гитара создана».
     */
    public void publishCreated(GuitarResponse guitar) {
        var event = new GuitarEvent.Created(
                guitar.getId(),
                guitar.getModel(),
                guitar.getBrand() != null ? guitar.getBrand().getId() : null,
                guitar.getBrand() != null ? guitar.getBrand().getName() : "Неизвестен",
                guitar.getType(),
                guitar.getPrice(),
                guitar.getYear()
        );
        send(RoutingKeys.GUITAR_CREATED, event);
    }

    /**
     * Публикует событие «гитара обновлена».
     */
    public void publishUpdated(GuitarResponse guitar) {
        var event = new GuitarEvent.Updated(
                guitar.getId(),
                guitar.getModel(),
                guitar.getType(),
                guitar.getPrice(),
                guitar.getYear()
        );
        send(RoutingKeys.GUITAR_UPDATED, event);
    }

    /**
     * Публикует событие «гитара удалена».
     */
    public void publishDeleted(Long guitarId, String model) {
        var event = new GuitarEvent.Deleted(guitarId, model);
        send(RoutingKeys.GUITAR_DELETED, event);
    }

    /**
     * Отправляет событие в RabbitMQ, обёрнутое в EventEnvelope.
     *
     * convertAndSend:
     * - 1й аргумент: имя exchange
     * - 2й аргумент: routing key (определяет, в какие очереди попадёт сообщение)
     * - 3й аргумент: объект, который Jackson сериализует в JSON
     *
     * try-catch гарантирует, что ошибка публикации не сломает основной бизнес-поток.
     */
    private void send(String routingKey, GuitarEvent event) {
        try {
            EventEnvelope<GuitarEvent> envelope = EventEnvelope.wrap(event, SOURCE, routingKey);
            rabbitTemplate.convertAndSend(RoutingKeys.EXCHANGE, routingKey, envelope);
            log.info("Событие отправлено: {} [eventId={}]", routingKey, envelope.metadata().eventId());
        } catch (Exception e) {
            log.error("Не удалось отправить событие {}: {}", routingKey, e.getMessage());
        }
    }
}