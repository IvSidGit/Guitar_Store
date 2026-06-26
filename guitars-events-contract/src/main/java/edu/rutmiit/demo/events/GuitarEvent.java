package edu.rutmiit.demo.events;

/**
 * Семейство событий, связанных с гитарами.
 *
 * Sealed interface (Java 17+) ограничивает набор наследников — компилятор гарантирует,
 * что GuitarEvent может быть ТОЛЬКО Created, Updated или Deleted.
 * Это делает switch/pattern matching исчерпывающим (exhaustive):
 *
 *   switch (event) {
 *       case GuitarEvent.Created c -> ...
 *       case GuitarEvent.Updated u -> ...
 *       case GuitarEvent.Deleted d -> ...
 *       // компилятор знает, что других вариантов нет
 *   }
 *
 * Полиморфная десериализация выполняется не через Jackson-аннотации,
 * а через поле eventType в EventMetadata — consumer определяет конкретный тип
 * по routing key и десериализует payload в нужный record напрямую.
 */
public sealed interface GuitarEvent {

    /**
     * Гитара создана. Содержит все ключевые атрибуты новой гитары.
     */
    record Created(
            Long guitarId,
            String model,
            Long brandId,
            String brandName,
            String type,
            Integer price,
            Integer year
    ) implements GuitarEvent {}

    /**
     * Гитара обновлена. Содержит актуальное состояние после обновления.
     * В промышленных системах здесь могут быть и старые значения (before/after),
     * но для демонстрации достаточно нового состояния.
     */
    record Updated(
            Long guitarId,
            String model,
            String type,
            Integer price,
            Integer year
    ) implements GuitarEvent {}

    /**
     * Гитара удалена. Достаточно идентификатора — после удаления данных нет.
     */
    record Deleted(
            Long guitarId,
            String model
    ) implements GuitarEvent {}

    /**
     * Гитара обогащена аналитикой — результат gRPC-вызова к analytics-серверу.
     *
     * Событие публикуется grpc-enrichment-client после получения ответа
     * от grpc-analytics-server. Содержит вычисленные метрики гитары.
     */
    record Enriched(
            Long guitarId,
            String model,
            int popularityScore,
            String valueCategory,
            String eraClassification,
            String difficultyLevel
    ) implements GuitarEvent {}
}