package edu.rutmiit.demo.guitarsapicontract.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import org.springframework.hateoas.RepresentationModel;
import org.springframework.hateoas.server.core.Relation;

import java.time.LocalDateTime;

/**
 * Данные гитары в ответе API.
 *
 * Расширяет RepresentationModel для поддержки HATEOAS-ссылок — поэтому здесь
 * обычный класс с Lombok, а не record.
 * Поля со значением null не попадают в JSON ответа.
 */
@Getter
@Builder
@EqualsAndHashCode(callSuper = false)
@JsonInclude(JsonInclude.Include.NON_NULL)
@Relation(collectionRelation = "guitars", itemRelation = "guitar")
@Schema(description = "Информация о гитаре")
public class GuitarResponse extends RepresentationModel<GuitarResponse> {

    @Schema(description = "Уникальный идентификатор гитары", example = "1")
    private final Long id;

    @Schema(description = "Название модели", example = "RG550")
    private final String model;

    @Schema(description = "Бренд-производитель гитары", example = "Yamaha")
    private final BrandResponse brand;

    @Schema(description = "Тип гитары", example = "acoustic")
    private final String type;

    @Schema(description = "Цвет гитары", example = "red")
    private final String color;

    @Schema(description = "Цена в рублях", example = "18690")
    private final Integer price;

    @Schema(description = "Год выпуска", example = "2010")
    private final Integer year;

    @Schema(description = "Описание гитары")
    private final String description;

    @Schema(description = "Момент создания записи в каталоге")
    private final LocalDateTime createdAt;

    @Schema(description = "Момент последнего обновления записи")
    private final LocalDateTime updatedAt;
}
