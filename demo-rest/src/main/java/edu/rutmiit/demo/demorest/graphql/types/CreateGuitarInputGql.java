package edu.rutmiit.demo.demorest.graphql.types;

/**
 * Входной тип для создания гитары.
 * Соответствует input CreateGuitarInput в GraphQL-схеме.
 */
public record CreateGuitarInputGql(
        String model,
        String brandId,
        String type,
        String color,
        Integer price,
        String year,
        String description
) {}