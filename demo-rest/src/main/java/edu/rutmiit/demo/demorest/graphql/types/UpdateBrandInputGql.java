package edu.rutmiit.demo.demorest.graphql.types;

/**
 * Входной тип для обновления бренда.
 * Соответствует input UpdateBrandInput в GraphQL-схеме.
 */
public record UpdateBrandInputGql(
        String name,
        String country,
        Integer foundedYear,
        String description
) {}