package edu.rutmiit.demo.events;

/**
 * Семейство событий, связанных с брендами-производителями гитар.
 *
 * Аналогично GuitarEvent — sealed interface гарантирует полный перечень вариантов.
 * Десериализация по eventType, а не через Jackson-аннотации.
 */
public sealed interface BrandEvent {

    /**
     * Бренд создан. Содержит основные атрибуты нового бренда.
     */
    record Created(
            Long brandId,
            String name,
            String country,
            Integer foundedYear
    ) implements BrandEvent {}

    /**
     * Бренд удалён. В нашей системе удаление каскадное — вместе с гитарами.
     */
    record Deleted(
            Long brandId,
            String name,
            int deletedGuitarsCount
    ) implements BrandEvent {}
}