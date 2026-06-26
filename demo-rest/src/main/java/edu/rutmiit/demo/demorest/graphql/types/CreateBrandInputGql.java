package edu.rutmiit.demo.demorest.graphql.types;

/**
 * Входной тип для создания бренда.
 * Соответствует input CreateBrandInput в GraphQL-схеме.
 */
public record CreateBrandInputGql(
        String name,
        String country,
        Integer foundedYear,
        String description
) {}