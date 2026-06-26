package edu.rutmiit.demo.guitarsapicontract.dto;

import edu.rutmiit.demo.guitarsapicontract.validation.ValidYearBrand;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;

@Schema(description = "Частичное обновление бренда (PATCH). Передайте только те поля, которые нужно изменить.")
public record PatchBrandRequest(
        @Schema(description = "Новое название бренда", example = "Yamaha", requiredMode = Schema.RequiredMode.REQUIRED)
        @Size(max = 100, message = "Название бренда не может превышать 100 символов")
        String name,

        @Schema(description = "Новая страна основания бренда", example = "Japan")
        @Size(max = 100, message = "Страна основания бренда не может превышать 100 символов")
        String country,

        @Schema(description = "Новый год основания бренда", example = "1950")
        @ValidYearBrand
        Integer foundedYear,

        @Schema(description = "Новое описание бренда")
        @Size(max = 300, message = "Описание бренда не может превышать 300 символов")
        String description
) {}
