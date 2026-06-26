package edu.rutmiit.demo.guitarsapicontract.dto;

import edu.rutmiit.demo.guitarsapicontract.validation.ValidGuitarType;
import edu.rutmiit.demo.guitarsapicontract.validation.ValidYearGutar;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Запрос для полного обновления книги (PUT).
 *
 * Все обязательные поля должны быть переданы.
 * Бренд изменить нельзя — для смены бренда создайте новую гитару.
 * Для изменения только отдельных полей используйте PATCH (PatchGuitarRequest).
 */
@Schema(description = "Полное обновление гитары (PUT). Все обязательные поля должны присутствовать. "
        + "Бренд-производитель гитары не меняется.")
public record UpdateGuitarRequest(
        @Schema(description = "Название модели", example = "RG550", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Название модели не может быть пустым")
        @Size(max = 30, message = "Название модели не может превышать 30 символов")
        String model,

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
) {}