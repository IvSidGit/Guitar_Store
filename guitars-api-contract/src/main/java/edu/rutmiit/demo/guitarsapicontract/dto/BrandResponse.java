package edu.rutmiit.demo.guitarsapicontract.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import org.springframework.hateoas.RepresentationModel;
import org.springframework.hateoas.server.core.Relation;

/**
 * Данные автора в ответе API.
 *
 * Расширяет RepresentationModel для поддержки HATEOAS-ссылок — поэтому здесь
 * обычный класс с Lombok, а не record (record не может расширять классы).
 * Поля со значением null не попадают в JSON ответа.
 */
@Getter
@Builder
@EqualsAndHashCode(callSuper = false) // не включаем HATEOAS-ссылки в сравнение equals
@JsonInclude(JsonInclude.Include.NON_NULL)
@Relation(collectionRelation = "brands", itemRelation = "brand")
@Schema(description = "Информация о бренде-производителе")
public class BrandResponse extends RepresentationModel<BrandResponse> {

    @Schema(description = "Уникальный идентификатор бренда", example = "1")
    private final Long id;

    @Schema(description = "Название бренда", example = "Yamaha")
    private final String name;

    @Schema(description = "Страна основания бренда", example = "Japan")
    private final String country;

    @Schema(description = "Год основания бренда", example = "1950")
    private final Integer foundedYear;

    @Schema(description = "Описание бренда")
    private final String description;

    @Schema(description = "Общее количество гитар бренда в каталоге", example = "50")
    private final Integer guitarsCount;
}

