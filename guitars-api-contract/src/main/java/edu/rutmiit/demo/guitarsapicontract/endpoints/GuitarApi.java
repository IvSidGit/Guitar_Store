package edu.rutmiit.demo.guitarsapicontract.endpoints;

import edu.rutmiit.demo.guitarsapicontract.config.GuitarsApiContractConfig;
import edu.rutmiit.demo.guitarsapicontract.dto.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
/**
 * Контракт API для управления гитарами.
 * Реализующий контроллер в сервисе должен имплементировать этот интерфейс.
 */
@Tag(name = "Guitars", description = "Управление гитарами в каталоге")
@RequestMapping(
        value = "/api/guitars",
        produces = MediaType.APPLICATION_JSON_VALUE
)
public interface GuitarApi {

    @Operation(
            summary = "Получить гитару по ID",
            security = @SecurityRequirement(name = GuitarsApiContractConfig.SECURITY_SCHEME_BEARER)
    )
    @ApiResponse(responseCode = "200", description = "Гитара найдена")
    @ApiResponse(responseCode = "404", description = "Гитара не найдена",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @GetMapping("/{id}")
    EntityModel<GuitarResponse> getGuitarById(
            @Parameter(description = "ID гитары", required = true, example = "1") @PathVariable Long id
    );

    @Operation(
            summary = "Список гитар",
            description = """
                    Возвращает постраничный список гитар с HATEOAS-ссылками.
                    Поддерживает комбинирование фильтров: brandId, model, type и year
                    можно передавать одновременно.
                    """,
            security = @SecurityRequirement(name = GuitarsApiContractConfig.SECURITY_SCHEME_BEARER)
    )
    @ApiResponse(responseCode = "200", description = "Постраничный список гитар")
    @GetMapping
    PagedModel<EntityModel<GuitarResponse>> getAllGuitars(
            @Parameter(description = "Фильтр по ID бренда") @RequestParam(required = false) Long brandId,
            @Parameter(description = "Фильтр по модели", example = "R310") @RequestParam(required = false) String model,
            @Parameter(description = "Фильтр по типу гитары", example = "acoustic") @RequestParam(required = false) String type,
            @Parameter(description = "Фильтр по году выпуска", example = "2010") @RequestParam(required = false) Integer year,
            @Parameter(description = "Номер страницы (0..N)", example = "0") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Размер страницы", example = "20") @RequestParam(defaultValue = "20") int size
    );

    @Operation(
            summary = "Создать гитару",
            security = @SecurityRequirement(name = GuitarsApiContractConfig.SECURITY_SCHEME_BEARER)
    )
    @ApiResponse(responseCode = "201", description = "Гитара создана. Location header содержит URI нового ресурса.")
    @ApiResponse(responseCode = "400", description = "Ошибка валидации",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Бренд с указанным brandId не найден",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    ResponseEntity<EntityModel<GuitarResponse>> createGuitar(@Valid @RequestBody GuitarRequest request);

    @Operation(
            summary = "Полное обновление гитары (PUT)",
            description = "Заменяет все поля гитары. Бренд изменить нельзя. "
                    + "Для обновления отдельных полей используйте PATCH.",
            security = @SecurityRequirement(name = GuitarsApiContractConfig.SECURITY_SCHEME_BEARER)
    )
    @ApiResponse(responseCode = "200", description = "Гитара обновлена")
    @ApiResponse(responseCode = "400", description = "Ошибка валидации",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Гитара не найдена",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    EntityModel<GuitarResponse> updateGuitar(
            @Parameter(description = "ID гитары", required = true, example = "1") @PathVariable Long id,
            @Valid @RequestBody UpdateGuitarRequest request
    );

    @Operation(
            summary = "Частичное обновление гитары (PATCH)",
            description = """
                    Обновляет только переданные поля.
                    Непереданные поля остаются без изменений. Бренд гитары изменить нельзя.
                    """,
            security = @SecurityRequirement(name = GuitarsApiContractConfig.SECURITY_SCHEME_BEARER)
    )
    @ApiResponse(responseCode = "200", description = "Гитара обновлена")
    @ApiResponse(responseCode = "400", description = "Ошибка валидации",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Гитара не найдена",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PatchMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    EntityModel<GuitarResponse> patchGuitar(
            @Parameter(description = "ID гитары", required = true, example = "1") @PathVariable Long id,
            @Valid @RequestBody PatchGuitarRequest request
    );

    @Operation(
            summary = "Удалить гитару",
            security = @SecurityRequirement(name = GuitarsApiContractConfig.SECURITY_SCHEME_BEARER)
    )
    @ApiResponse(responseCode = "204", description = "Гитара удалена")
    @ApiResponse(responseCode = "404", description = "Гитара не найдена",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void deleteGuitar(
            @Parameter(description = "ID гитары", required = true, example = "1") @PathVariable Long id
    );
}

  