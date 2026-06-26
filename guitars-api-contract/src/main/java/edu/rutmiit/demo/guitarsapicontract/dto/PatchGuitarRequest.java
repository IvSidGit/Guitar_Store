package edu.rutmiit.demo.guitarsapicontract.dto;

import edu.rutmiit.demo.guitarsapicontract.validation.ValidGuitarType;
import edu.rutmiit.demo.guitarsapicontract.validation.ValidYearGutar;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

/**
 * Запрос для частичного обновления гитары (PATCH, семантика JSON Merge Patch).
 *
 * Передайте только те поля, которые нужно изменить.
 * Поля, отсутствующие в запросе, десериализуются как null — сервис их не трогает.
 *
 * Ограничение: стандартный Jackson не различает «поле не пришло» и «пришло явно null».
 * В этом контракте оба случая означают «не менять». Для точного различения
 * можно использовать JsonNullable из библиотеки jackson-databind-nullable.
 *
 * Сменить бренд через PATCH нельзя — для этого создайте новую гитару.
 */
@Schema(description = "Частичное обновление гитары (PATCH). Передайте только те поля, которые нужно изменить. "
        + "Непереданные поля остаются без изменений.")
public record PatchGuitarRequest(
        @Schema(description = "Новое название модели", example = "RG550", requiredMode = Schema.RequiredMode.REQUIRED)
        @Size(max = 30, message = "Название модели не может превышать 30 символов")
        String model,

        @Schema(description = "Новый тип гитары", example = "acoustic")
        @ValidGuitarType
        String type,

        @Schema(description = "Новый цвет гитары")
        @Size(max = 20, message = "Цвет гитары не может превышать 20 символов")
        String color,

        @Schema(description = "Новая цена гитары", example = "18690")
        @Min(value = 5000, message = "Цена гитары должна быть не меньше 5000")
        @Max(value = 200_000, message = "Цена гитары должна быть не больше 200_000")
        Integer price,

        @Schema(description = "Новый год выпуска гитары", example = "2000")
        @ValidYearGutar
        String year,

        @Schema(description = "Новое описание гитары")
        @Size(min = 10, max = 300, message = "Описание гитары должно содержать 10-300 символов")
        String description
) {}
