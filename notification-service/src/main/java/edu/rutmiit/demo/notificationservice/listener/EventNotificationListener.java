package edu.rutmiit.demo.notificationservice.listener;

import edu.rutmiit.demo.events.*;
import edu.rutmiit.demo.notificationservice.websocket.NotificationWebSocketHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.time.Instant;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Слушатель всех доменных событий гитарного каталога из RabbitMQ.
 *
 * Получает события из очереди q.notifications.guitars.all (binding "#"),
 * формирует человекочитаемое JSON-уведомление и рассылает
 * всем подключённым WebSocket-клиентам через NotificationWebSocketHandler.
 *
 * Дедупликация — по eventId (на случай повторной доставки RabbitMQ).
 */
@Component
public class EventNotificationListener {

    private static final Logger log = LoggerFactory.getLogger(EventNotificationListener.class);

    private final NotificationWebSocketHandler webSocketHandler;
    private final JsonMapper jsonMapper;

    /** Набор обработанных eventId для дедупликации. */
    private final Set<String> processedEventIds = ConcurrentHashMap.newKeySet();

    public EventNotificationListener(NotificationWebSocketHandler webSocketHandler,
                                     JsonMapper jsonMapper) {
        this.webSocketHandler = webSocketHandler;
        this.jsonMapper = jsonMapper;
    }

    @RabbitListener(queues = "q.notifications.guitars.all", messageConverter = "")
    public void handleEvent(Message message) {
        try {
            byte[] body = message.getBody();
            JsonNode root = jsonMapper.readTree(body);

            // Парсим метаданные
            JsonNode metaNode = root.get("metadata");
            EventMetadata metadata = jsonMapper.treeToValue(metaNode, EventMetadata.class);

            // Дедупликация по eventId
            if (!processedEventIds.add(metadata.eventId())) {
                log.warn("Дубликат уведомления пропущен: eventId={}", metadata.eventId());
                return;
            }

            // Формируем уведомление
            JsonNode payloadNode = root.get("payload");
            String title = buildTitle(metadata.eventType());
            String description = buildDescription(metadata.eventType(), payloadNode);
            String icon = resolveIcon(metadata.eventType());
            String level = resolveLevel(metadata.eventType());

            // JSON для WebSocket-клиента
            String notificationJson = jsonMapper.writeValueAsString(
                    new NotificationPayload(
                            "NOTIFICATION",
                            metadata.eventId(),
                            metadata.eventType(),
                            title,
                            description,
                            icon,
                            level,
                            metadata.source(),
                            metadata.timestamp().toString(),
                            Instant.now().toString()
                    )
            );

            // Broadcast в WebSocket
            webSocketHandler.broadcast(notificationJson);

            log.info("[NOTIFY] {} | {} (клиентов: {})",
                    metadata.eventType(), description, webSocketHandler.getActiveConnectionCount());

        } catch (Exception e) {
            log.error("Ошибка обработки события для уведомлений: {}", e.getMessage(), e);
            throw new RuntimeException("Не удалось обработать событие", e);
        }
    }

    // Формирование заголовка уведомления

    private String buildTitle(String eventType) {
        return switch (eventType) {
            case "guitar.created"   -> "Новая гитара";
            case "guitar.updated"   -> "Гитара обновлена";
            case "guitar.deleted"   -> "Гитара удалена";
            case "guitar.enriched"  -> "Аналитика гитары";
            case "brand.created"    -> "Новый бренд";
            case "brand.deleted"    -> "Бренд удалён";
            default                 -> "Событие: " + eventType;
        };
    }

    // Формирование описания

    private String buildDescription(String eventType, JsonNode payload) {
        try {
            return switch (eventType) {
                case "guitar.created" -> {
                    GuitarEvent.Created e = jsonMapper.treeToValue(payload, GuitarEvent.Created.class);
                    yield "Создана гитара «%s» (бренд: %s, тип: %s, цена: %d руб.)".formatted(
                            e.model(),
                            e.brandName() != null ? e.brandName() : "неизвестен",
                            e.type() != null ? e.type() : "не указан",
                            e.price() != null ? e.price() : 0);
                }
                case "guitar.updated" -> {
                    GuitarEvent.Updated e = jsonMapper.treeToValue(payload, GuitarEvent.Updated.class);
                    yield "Обновлена гитара id=%d «%s» (тип: %s, цена: %d руб.)".formatted(
                            e.guitarId(), e.model(),
                            e.type() != null ? e.type() : "не указан",
                            e.price() != null ? e.price() : 0);
                }
                case "guitar.deleted" -> {
                    GuitarEvent.Deleted e = jsonMapper.treeToValue(payload, GuitarEvent.Deleted.class);
                    yield "Удалена гитара id=%d «%s»".formatted(e.guitarId(), e.model());
                }
                case "guitar.enriched" -> {
                    GuitarEvent.Enriched e = jsonMapper.treeToValue(payload, GuitarEvent.Enriched.class);
                    yield "Гитара «%s» — популярность: %d/100, категория: %s, эпоха: %s, сложность: %s".formatted(
                            e.model(), e.popularityScore(),
                            e.valueCategory(), e.eraClassification(), e.difficultyLevel());
                }
                case "brand.created" -> {
                    BrandEvent.Created e = jsonMapper.treeToValue(payload, BrandEvent.Created.class);
                    yield "Создан бренд «%s» (страна: %s, год основания: %d)".formatted(
                            e.name(),
                            e.country() != null ? e.country() : "не указана",
                            e.foundedYear() != null ? e.foundedYear() : 0);
                }
                case "brand.deleted" -> {
                    BrandEvent.Deleted e = jsonMapper.treeToValue(payload, BrandEvent.Deleted.class);
                    yield "Удалён бренд «%s» (удалено гитар: %d)".formatted(
                            e.name(), e.deletedGuitarsCount());
                }
                default -> "Неизвестное событие: " + eventType;
            };
        } catch (Exception e) {
            return "Событие " + eventType + " (ошибка парсинга)";
        }
    }

    // Иконка по типу события

    private String resolveIcon(String eventType) {
        return switch (eventType) {
            case "guitar.created"   -> "guitar-plus";
            case "guitar.updated"   -> "guitar-edit";
            case "guitar.deleted"   -> "guitar-remove";
            case "guitar.enriched"  -> "analytics";
            case "brand.created"    -> "brand-plus";
            case "brand.deleted"    -> "brand-remove";
            default                 -> "bell";
        };
    }

    // Уровень уведомления

    private String resolveLevel(String eventType) {
        return switch (eventType) {
            case "guitar.deleted", "brand.deleted" -> "warning";
            case "guitar.enriched"                  -> "info";
            default                                 -> "success";
        };
    }

    /**
     * Payload уведомления для WebSocket.
     */
    record NotificationPayload(
            String type,
            String eventId,
            String eventType,
            String title,
            String description,
            String icon,
            String level,
            String source,
            String eventTimestamp,
            String receivedAt
    ) {}
}