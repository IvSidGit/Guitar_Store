package edu.rutmiit.demo.grpcanalytics.service;

import edu.rutmiit.demo.grpc.AnalyzeGuitarRequest;
import edu.rutmiit.demo.grpc.GuitarAnalysisResponse;
import edu.rutmiit.demo.grpc.GuitarAnalyticsGrpc;
import io.grpc.stub.StreamObserver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Реализация gRPC-сервиса GuitarAnalytics для гитарного каталога.
 *
 * Наследует сгенерированный базовый класс GuitarAnalyticsImplBase —
 * аналог того, как REST-контроллер реализует интерфейс контракта:
 *
 *   REST:    BrandController implements BrandApi
 *   GraphQL: GuitarDataFetcher с @DgsQuery
 *   gRPC:    GuitarAnalyticsServiceImpl extends GuitarAnalyticsGrpc.GuitarAnalyticsImplBase
 *
 * Ключевые отличия от REST/GraphQL:
 * - Бинарный протокол (protobuf) вместо JSON — компактнее и быстрее
 * - Строго типизированный контракт (.proto) — несовместимость обнаруживается при компиляции
 * - HTTP/2 с мультиплексированием — несколько запросов в одном TCP-соединении
 * - Поддержка streaming (server, client, bidirectional) — здесь используем unary (простой запрос-ответ)
 */
public class GuitarAnalyticsServiceImpl extends GuitarAnalyticsGrpc.GuitarAnalyticsImplBase {

    private static final Logger log = LoggerFactory.getLogger(GuitarAnalyticsServiceImpl.class);

    /**
     * Обрабатывает запрос на анализ гитары.
     *
     * Паттерн gRPC: метод получает request и StreamObserver для ответа.
     * StreamObserver — это callback-интерфейс:
     *   - onNext(response) — отправить ответ (для unary RPC вызывается один раз)
     *   - onCompleted()    — завершить RPC
     *   - onError(t)       — сообщить об ошибке
     *
     * Для unary RPC (один запрос → один ответ) всегда:
     *   responseObserver.onNext(response);
     *   responseObserver.onCompleted();
     */
    @Override
    public void analyzeGuitar(AnalyzeGuitarRequest request,
                              StreamObserver<GuitarAnalysisResponse> responseObserver) {

        log.info("gRPC запрос: анализ гитары id={} модель={} (тип: {}, цена: {}, год: {})",
                request.getGuitarId(), request.getModel(),
                request.getType(), request.getPrice(), request.getYear());

        // ─── Вычисление метрик (демонстрационная логика) ─────────────
        int popularityScore = calculatePopularityScore(request.getType(), request.getPrice(), request.getYear());
        String valueCategory = classifyValueCategory(request.getPrice());
        String era = classifyEra(request.getYear());
        String difficultyLevel = classifyDifficultyLevel(request.getType());

        // ─── Формируем ответ ─────────────────────────────────────────
        GuitarAnalysisResponse response = GuitarAnalysisResponse.newBuilder()
                .setGuitarId(request.getGuitarId())
                .setPopularityScore(popularityScore)
                .setValueCategory(valueCategory)
                .setEraClassification(era)
                .setDifficultyLevel(difficultyLevel)
                .build();

        log.info("gRPC ответ: гитара id={}, популярность={}/100, категория={}, эпоха={}, сложность={}",
                response.getGuitarId(), popularityScore, valueCategory, era, difficultyLevel);

        // Отправляем ответ клиенту и завершаем RPC
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }



    /**
     * Расчёт индекса популярности гитары (0-100) на основе типа, цены и года.
     *
     * В реальном приложении — ML-модель или API внешнего сервиса.
     */
    private int calculatePopularityScore(String type, int price, int year) {
        int base = 50; // Базовая популярность

        // Бонус за тип гитары
        if (type != null) {
            base += switch (type.toLowerCase()) {
                case "electric" -> 25;   // Электрогитары популярнее
                case "acoustic" -> 20;
                case "bass"     -> 15;
                case "classical" -> 10;
                default -> 0;
            };
        }

        // Бонус за цену (оптимальный диапазон 30 000 - 80 000 руб.)
        if (price > 0) {
            if (price >= 30000 && price <= 80000) {
                base += 15;  // Сладкий спот
            } else if (price > 80000 && price <= 150000) {
                base += 8;   // Дорогие, но не премиум
            } else if (price > 150000) {
                base += 5;   // Очень дорогие — нишевый сегмент
            } else if (price < 30000 && price >= 10000) {
                base += 3;   // Бюджетные
            }
        }

        // Бонус за год выпуска (новые гитары)
        if (year > 0) {
            int currentYear = java.time.Year.now().getValue();
            int age = currentYear - year;
            if (age <= 5) {
                base += 15;  // Новые модели
            } else if (age <= 10) {
                base += 10;  // Относительно новые
            } else if (age <= 20) {
                base += 5;   // Винтажные
            }
            // Старые (>20 лет) - без бонуса
        }

        return Math.min(Math.max(base, 0), 100); // Ограничиваем 0-100
    }

    /**
     * Классификация ценовой категории гитары.
     */
    private String classifyValueCategory(int price) {
        if (price <= 0) return "UNKNOWN";
        if (price < 15000) return "BUDGET";
        if (price < 40000) return "ENTRY";
        if (price < 80000) return "MID_RANGE";
        if (price < 150000) return "PREMIUM";
        return "LUXURY";
    }

    /**
     * Классификация эпохи по году выпуска гитары.
     */
    private String classifyEra(int year) {
        if (year <= 0) return "UNKNOWN";
        if (year < 1960) return "VINTAGE";
        if (year < 1980) return "CLASSIC";
        if (year < 2000) return "MODERN";
        if (year < 2015) return "CONTEMPORARY";
        return "NEW_WAVE";
    }

    /**
     * Определение уровня сложности игры на гитаре.
     */
    private String classifyDifficultyLevel(String type) {
        if (type == null) return "UNKNOWN";
        return switch (type.toLowerCase()) {
            case "classical" -> "ADVANCED";    // Классическая — сложная техника
            case "electric"  -> "INTERMEDIATE"; // Электро — средняя сложность
            case "acoustic"  -> "BEGINNER";     // Акустическая — подходит для начинающих
            case "bass"      -> "INTERMEDIATE"; // Бас — средняя сложность
            default -> "UNKNOWN";
        };
    }
}