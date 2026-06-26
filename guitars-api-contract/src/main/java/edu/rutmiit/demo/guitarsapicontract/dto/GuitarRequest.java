package edu.rutmiit.demo.guitarsapicontract.dto;

import edu.rutmiit.demo.guitarsapicontract.validation.ValidGuitarType;
import edu.rutmiit.demo.guitarsapicontract.validation.ValidYearGutar;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

/**
 * DTO для создания новой гитары.
 */
@Schema(description = "Запрос на создание гитары")
public record GuitarRequest(

        @Schema(description = "Название модели", example = "RG550", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Название модели не может быть пустым")
        @Size(max = 30, message = "Название модели не может превышать 30 символов")
        String model,

        @Schema(description = "ID бренда-производителя гитары", example = "Yamaha", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "ID бренда-производителя гитары не может быть пустым")
        Long brandId,

        @Schema(description = "Тип гитары", example = "acoustic")
        @ValidGuitarType
        String type,

        @Schema(description = "Цвет гитары")
        @Size(max = 20, message = "Цвет гитары не может превышать 20 символов")
        String color,

        @Schema(description = "Цена гитары", example = "18690")
        @Min(value = 5000, message = "Цена гитары должна быть не меньше 5000")
        @Max(value = 200_000, message = "Цена гитары должна быть не больше 200_000")
        Integer price,

        @Schema(description = "Год выпуска гитары", example = "2000")
        @ValidYearGutar
        String year,

        @Schema(description = "Описание гитары")
        @Size(min = 10, max = 300, message = "Описание гитары должно содержать 10-300 символов")
        String description
) {
}