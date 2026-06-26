package edu.rutmiit.demo.events;
/**
 * Константы для маршрутизации событий в RabbitMQ для гитарного каталога.
 *
 * Routing key в topic exchange работает как почтовый индекс:
 * - "guitar.created" — конкретное событие
 * - "guitar.*"       — все события гитар
 * - "brand.*"        — все события брендов
 * - "#"              — все события вообще
 *
 * Вынесены в контракт, чтобы publisher и consumer использовали одни и те же строки.
 * Рассогласование routing key — частая ошибка, которую трудно отследить.
 */
public final class RoutingKeys {

    private RoutingKeys() {
        // утилитарный класс — экземпляры не создаём
    }

    // Имя общего topic exchange для доменных событий гитарного каталога
    public static final String EXCHANGE = "guitars.events";

    // Routing keys для событий гитар
    public static final String GUITAR_CREATED = "guitar.created";
    public static final String GUITAR_UPDATED = "guitar.updated";
    public static final String GUITAR_DELETED = "guitar.deleted";
    public static final String GUITAR_ENRICHED = "guitar.enriched";

    // Routing keys для событий брендов
    public static final String BRAND_CREATED = "brand.created";
    public static final String BRAND_DELETED = "brand.deleted";

    // Паттерны для подписки (wildcard)
    public static final String ALL_GUITAR_EVENTS = "guitar.*";
    public static final String ALL_BRAND_EVENTS = "brand.*";
    public static final String ALL_EVENTS = "#";
}