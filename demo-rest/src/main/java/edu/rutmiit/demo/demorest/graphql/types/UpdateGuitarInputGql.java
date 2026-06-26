package edu.rutmiit.demo.demorest.graphql.types;

/**
 * Входной тип для обновления гитары.
 * Соответствует input UpdateGuitarInput в GraphQL-схеме.
 * Бренд изменить нельзя.
 */
public record UpdateGuitarInputGql(
        String model,
        String type,
        String color,
        Integer price,
        String year,
        String description
) {}