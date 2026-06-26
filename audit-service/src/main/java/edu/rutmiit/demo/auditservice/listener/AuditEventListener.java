package edu.rutmiit.demo.auditservice.listener;

import edu.rutmiit.demo.auditservice.model.AuditEntry;
import edu.rutmiit.demo.auditservice.storage.AuditStorage;
import edu.rutmiit.demo.events.BrandEvent;
import edu.rutmiit.demo.events.GuitarEvent;
import edu.rutmiit.demo.events.EventMetadata;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.time.Instant;

/**
 * Единый слушатель всех доменных событий гитарного каталога из RabbitMQ.
 *
 * Принимает «сырое» AMQP-сообщение (Message) и десериализует его вручную.
 * Это необходимо, потому что EventEnvelope<T> — generic тип, и Jackson
 * не может определить конкретный подтип T при автоматической десериализации.
 *
 * Промышленная альтернатива:
 * - отдельные очереди для разных типов событий (не generic listener),
 * - Spring Cloud Stream с content-type routing,
 * - Apache Avro/Protobuf с Schema Registry.
 */
@Component
public class AuditEventListener {

    private static final Logger log = LoggerFactory.getLogger(AuditEventListener.class);

    private final AuditStorage auditStorage;
    private final JsonMapper jsonMapper;

    public AuditEventListener(AuditStorage auditStorage, JsonMapper jsonMapper) {
        this.auditStorage = auditStorage;
        this.jsonMapper = jsonMapper;
    }

    /**
     * Принимает все события из очереди q.audit.guitars.events.
     *
     * Десериализация выполняется в два этапа:
     * 1. Парсим JSON в дерево узлов (JsonNode) — быстро и безопасно.
     * 2. Извлекаем metadata и определяем тип payload по полю eventType.
     * 3. Десериализуем payload в конкретный record по выявленному типу.
     */
    @RabbitListener(queues = "q.audit.guitars.events", messageConverter = "")
    public void handleEvent(Message message) {
        try {
            byte[] body = message.getBody();
            JsonNode root = jsonMapper.readTree(body);

            // Извлекаем метаданные из JSON-конверта
            JsonNode metaNode = root.get("metadata");
            EventMetadata metadata = jsonMapper.treeToValue(metaNode, EventMetadata.class);

            // Дедупликация — если событие уже обработано, пропускаем
            if (auditStorage.isDuplicate(metadata.eventId())) {
                log.warn("Дубликат события пропущен: eventId={}", metadata.eventId());
                return;
            }

            // Определяем тип события и формируем описание
            JsonNode payloadNode = root.get("payload");
            String description = buildDescription(metadata.eventType(), payloadNode);

            AuditEntry entry = auditStorage.save(new AuditEntry(
                    0,
                    metadata.eventId(),
                    metadata.eventType(),
                    metadata.source(),
                    metadata.timestamp(),
                    Instant.now(),
                    description
            ));

            log.info("[AUDIT #{}] {} | {}", entry.sequenceNumber(), metadata.eventType(), description);

        } catch (Exception e) {
            log.error("Ошибка обработки события: {}", e.getMessage(), e);
            // Исключение пробросится, сообщение уйдёт в DLQ после исчерпания retries
            throw new RuntimeException("Не удалось обработать событие", e);
        }
    }

    /**
     * Формирует человекочитаемое описание события для аудит-лога гитарного каталога.
     *
     * Десериализует payload в конкретный тип на основе eventType,
     * затем формирует описание через pattern matching по sealed interface.
     */
    private String buildDescription(String eventType, JsonNode payloadNode) throws Exception {
        return switch (eventType) {
            // ─── События гитар ──────────────────────────────────────────────

            case "guitar.created" -> {
                GuitarEvent.Created e = jsonMapper.treeToValue(payloadNode, GuitarEvent.Created.class);
                yield String.format("Создана гитара «%s» (бренд: %s, тип: %s, цена: %d руб.)",
                        e.model(), e.brandName(),
                        e.type() != null ? e.type() : "не указан",
                        e.price() != null ? e.price() : 0);
            }
            case "guitar.updated" -> {
                GuitarEvent.Updated e = jsonMapper.treeToValue(payloadNode, GuitarEvent.Updated.class);
                yield String.format("Обновлена гитара id=%d «%s» (тип: %s, цена: %d руб.)",
                        e.guitarId(), e.model(),
                        e.type() != null ? e.type() : "не указан",
                        e.price() != null ? e.price() : 0);
            }
            case "guitar.deleted" -> {
                GuitarEvent.Deleted e = jsonMapper.treeToValue(payloadNode, GuitarEvent.Deleted.class);
                yield String.format("Удалена гитара id=%d «%s»", e.guitarId(), e.model());
            }
            case "guitar.enriched" -> {
                GuitarEvent.Enriched e = jsonMapper.treeToValue(payloadNode, GuitarEvent.Enriched.class);
                yield String.format("Обогащена гитара id=%d «%s»", e.guitarId(), e.model());
            }

            // ─── События брендов ────────────────────────────────────────────

            case "brand.created" -> {
                BrandEvent.Created e = jsonMapper.treeToValue(payloadNode, BrandEvent.Created.class);
                yield String.format("Создан бренд «%s» (страна: %s, год основания: %d)",
                        e.name(),
                        e.country() != null ? e.country() : "не указана",
                        e.foundedYear() != null ? e.foundedYear() : 0);
            }
            case "brand.deleted" -> {
                BrandEvent.Deleted e = jsonMapper.treeToValue(payloadNode, BrandEvent.Deleted.class);
                yield String.format("Удалён бренд «%s» (удалено гитар: %d)",
                        e.name(), e.deletedGuitarsCount());
            }

            // ─── Неизвестное событие ────────────────────────────────────────

            default -> "Неизвестное событие: " + eventType;
        };
    }
}