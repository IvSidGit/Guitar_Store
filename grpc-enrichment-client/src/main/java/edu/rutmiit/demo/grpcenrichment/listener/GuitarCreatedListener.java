package edu.rutmiit.demo.grpcenrichment.listener;

import edu.rutmiit.demo.events.EventMetadata;
import edu.rutmiit.demo.events.GuitarEvent;
import edu.rutmiit.demo.grpc.AnalyzeGuitarRequest;
import edu.rutmiit.demo.grpc.GuitarAnalysisResponse;
import edu.rutmiit.demo.grpc.GuitarAnalyticsGrpc;
import edu.rutmiit.demo.grpcenrichment.publisher.EnrichmentEventPublisher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * Слушатель событий guitar.created из RabbitMQ.
 *
 * Десериализация — ручная (как в audit-service), потому что EventEnvelope<T>
 * является generic-типом, и Jackson не может определить конкретный подтип T.
 */
@Component
public class GuitarCreatedListener {

    private static final Logger log = LoggerFactory.getLogger(GuitarCreatedListener.class);

    private final GuitarAnalyticsGrpc.GuitarAnalyticsBlockingStub analyticsStub;
    private final EnrichmentEventPublisher enrichmentPublisher;
    private final JsonMapper jsonMapper;

    public GuitarCreatedListener(GuitarAnalyticsGrpc.GuitarAnalyticsBlockingStub analyticsStub,
                                 EnrichmentEventPublisher enrichmentPublisher,
                                 JsonMapper jsonMapper) {
        this.analyticsStub = analyticsStub;
        this.enrichmentPublisher = enrichmentPublisher;
        this.jsonMapper = jsonMapper;
    }

    /**
     * Обрабатывает событие guitar.created:
     * 1. Десериализует событие из JSON
     * 2. Формирует gRPC-запрос
     * 3. Вызывает gRPC-сервер (синхронно)
     * 4. Публикует результат как событие guitar.enriched
     */
    @RabbitListener(queues = "q.enrichment.guitar-created", messageConverter = "")
    public void handleGuitarCreated(Message message) {
        try {
            // 1. Парсим JSON-конверт
            byte[] body = message.getBody();
            JsonNode root = jsonMapper.readTree(body);

            JsonNode metaNode = root.get("metadata");
            EventMetadata metadata = jsonMapper.treeToValue(metaNode, EventMetadata.class);

            JsonNode payloadNode = root.get("payload");
            GuitarEvent.Created guitarCreated = jsonMapper.treeToValue(payloadNode, GuitarEvent.Created.class);

            log.info("Получено событие guitar.created: guitarId={}, модель={} [eventId={}]",
                    guitarCreated.guitarId(), guitarCreated.model(), metadata.eventId());

            // 2. Формируем gRPC-запрос
            AnalyzeGuitarRequest grpcRequest = AnalyzeGuitarRequest.newBuilder()
                    .setGuitarId(guitarCreated.guitarId())
                    .setModel(guitarCreated.model() != null ? guitarCreated.model() : "")
                    .setType(guitarCreated.type() != null ? guitarCreated.type() : "")
                    .setPrice(guitarCreated.price() != null ? guitarCreated.price() : 0)
                    .setYear(guitarCreated.year() != null ? guitarCreated.year() : 0)
                    .setBrand(guitarCreated.brandName() != null ? guitarCreated.brandName() : "")
                    .build();

            // 3. Вызываем gRPC-сервер (синхронно)
            log.info("Вызов gRPC: GuitarAnalytics.AnalyzeGuitar(guitarId={})", guitarCreated.guitarId());
            GuitarAnalysisResponse grpcResponse = analyticsStub.analyzeGuitar(grpcRequest);

            log.info("gRPC ответ получен: guitarId={}, популярность={}/100, категория={}, эпоха={}, сложность={}",
                    grpcResponse.getGuitarId(),
                    grpcResponse.getPopularityScore(),
                    grpcResponse.getValueCategory(),
                    grpcResponse.getEraClassification(),
                    grpcResponse.getDifficultyLevel());

            // 4. Публикуем событие guitar.enriched
            // Создаём обогащённое событие (в контракте пока нет Enriched, но добавим)
            // В вашем контракте GuitarEvent пока нет Enriched, но для полноты добавим
            GuitarEvent.Enriched enrichedEvent = new GuitarEvent.Enriched(
                    grpcResponse.getGuitarId(),
                    guitarCreated.model(),
                    grpcResponse.getPopularityScore(),
                    grpcResponse.getValueCategory(),
                    grpcResponse.getEraClassification(),
                    grpcResponse.getDifficultyLevel()
            );

            enrichmentPublisher.publishEnriched(enrichedEvent);

            log.info("Гитара обогащена: guitarId={}, модель={} → guitar.enriched отправлено",
                    guitarCreated.guitarId(), guitarCreated.model());

        } catch (io.grpc.StatusRuntimeException e) {
            log.error("gRPC ошибка при обогащении гитары: {} ({})",
                    e.getStatus().getDescription(), e.getStatus().getCode());
            throw new RuntimeException("gRPC-вызов завершился ошибкой", e);

        } catch (Exception e) {
            log.error("Ошибка обработки события guitar.created: {}", e.getMessage(), e);
            throw new RuntimeException("Не удалось обработать событие guitar.created", e);
        }
    }
}