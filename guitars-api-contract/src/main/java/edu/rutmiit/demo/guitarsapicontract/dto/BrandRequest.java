package edu.rutmiit.demo.guitarsapicontract.dto;

import edu.rutmiit.demo.guitarsapicontract.validation.ValidYearBrand;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO для создания или полного обновления бренда (POST / PUT).
 * Все обязательные поля должны присутствовать.
 */
@Schema(description = "Запрос на создание или полное обновление автора")
public record BrandRequest(
        @Schema(description = "Название бренда", example = "Yamaha", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Название бренда не может быть пустым")
        @Size(max = 100, message = "Название бренда не может превышать 100 символов")
        String name,

        @Schema(description = "Страна основания бренда", example = "Japan")
        @Size(max = 100, message = "Страна основания бренда не может превышать 100 символов")
        String country,

        @Schema(description = "Год основания бренда", example = "1950")
        @ValidYearBrand
        Integer foundedYear,

        @Schema(description = "Описание бренда")
        @Size(max = 300, message = "Описание бренда не может превышать 300 символов")
        String description
){}