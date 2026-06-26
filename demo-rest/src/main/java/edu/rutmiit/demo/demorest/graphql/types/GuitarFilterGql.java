package edu.rutmiit.demo.demorest.graphql.types;

/**
 * Входной тип для фильтрации гитар.
 * Соответствует input GuitarFilter в GraphQL-схеме.
 *
 * Все поля необязательны — клиент передаёт только нужные фильтры.
 */
public record GuitarFilterGql(
        String brandId,
        String model,
        String type,
        Integer year
) {}