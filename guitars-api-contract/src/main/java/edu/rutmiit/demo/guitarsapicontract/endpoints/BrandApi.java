package edu.rutmiit.demo.guitarsapicontract.endpoints;

import edu.rutmiit.demo.guitarsapicontract.config.GuitarsApiContractConfig;
import edu.rutmiit.demo.guitarsapicontract.dto.*;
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
 * Контракт API для управления брендами.
 * Реализующий контроллер в сервисе должен имплементировать этот интерфейс.
 */
@Tag(name = "Brands", description = "Управление брендами-производителями гитарного каталога")
@RequestMapping(
        value = "/api/brands",
        produces = MediaType.APPLICATION_JSON_VALUE
)
public interface BrandApi {

    @Operation(
            summary = "Список брендов",
            description = "Возвращает постраничный список брендов с HATEOAS-ссылками.",
            security = @SecurityRequirement(name = GuitarsApiContractConfig.SECURITY_SCHEME_BEARER)
    )
    @ApiResponse(responseCode = "200", description = "Список брендов")
    @GetMapping
    PagedModel<EntityModel<BrandResponse>> getAllBrands(
            @Parameter(description = "Номер страницы (0..N)", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Размер страницы", example = "20")
            @RequestParam(defaultValue = "20") int size
    );

    @Operation(
            summary = "Получить бренд по ID",
            security = @SecurityRequirement(name = GuitarsApiContractConfig.SECURITY_SCHEME_BEARER)
    )
    @ApiResponse(responseCode = "200", description = "Бренд найден")
    @ApiResponse(responseCode = "404", description = "Бренд не найден",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @GetMapping("/{id}")
    EntityModel<BrandResponse> getBrandById(
            @Parameter(description = "ID бренда", required = true, example = "1") @PathVariable Long id
    );

    @Operation(
            summary = "Создать бренд",
            security = @SecurityRequirement(name = GuitarsApiContractConfig.SECURITY_SCHEME_BEARER)
    )
    @ApiResponse(responseCode = "201", description = "Бренд создан. Location header содержит URI нового ресурса.")
    @ApiResponse(responseCode = "400", description = "Ошибка валидации",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    ResponseEntity<EntityModel<BrandResponse>> createBrand(@Valid @RequestBody BrandRequest request);

    @Operation(
            summary = "Полное обновление бренда (PUT)",
            description = "Заменяет все поля бренда. Для обновления отдельных полей используйте PATCH.",
            security = @SecurityRequirement(name = GuitarsApiContractConfig.SECURITY_SCHEME_BEARER)
    )
    @ApiResponse(responseCode = "200", description = "Бренд обновлён")
    @ApiResponse(responseCode = "400", description = "Ошибка валидации",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Бренд не найден",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    EntityModel<BrandResponse> updateBrand(
            @Parameter(description = "ID бренда", required = true, example = "1") @PathVariable Long id,
            @Valid @RequestBody BrandRequest request
    );

    @Operation(
            summary = "Частичное обновление бренда (PATCH)",
            description = """
                    Обновляет только переданные поля.
                    Непереданные поля остаются без изменений.
                    """,
            security = @SecurityRequirement(name = GuitarsApiContractConfig.SECURITY_SCHEME_BEARER)
    )
    @ApiResponse(responseCode = "200", description = "Бренд обновлён")
    @ApiResponse(responseCode = "400", description = "Ошибка валидации",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Бренд не найден",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PatchMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    EntityModel<BrandResponse> patchBrand(
            @Parameter(description = "ID бренда", required = true, example = "1") @PathVariable Long id,
            @Valid @RequestBody PatchBrandRequest request
    );

    @Operation(
            summary = "Удалить бренд",
            description = "Удаляет бренд и все его гитары (каскадное удаление).",
            security = @SecurityRequirement(name = GuitarsApiContractConfig.SECURITY_SCHEME_BEARER)
    )
    @ApiResponse(responseCode = "204", description = "Бренд удалён")
    @ApiResponse(responseCode = "404", description = "Бренд не найден",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void deleteBrand(
            @Parameter(description = "ID бренда", required = true, example = "1") @PathVariable Long id
    );

    @Operation(
            summary = "Гитары бренда",
            description = """
                    Возвращает постраничный список гитар указанного бренда.
                    """,
            security = @SecurityRequirement(name = GuitarsApiContractConfig.SECURITY_SCHEME_BEARER)
    )
    @ApiResponse(responseCode = "200", description = "Список гитар бренда")
    @ApiResponse(responseCode = "404", description = "Бренд не найден",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @GetMapping("/{id}/guitars")
    PagedModel<EntityModel<GuitarResponse>> getGuitarsByBrand(
            @Parameter(description = "ID бренда", required = true, example = "1") @PathVariable Long id,
            @Parameter(description = "Номер страницы (0..N)", example = "0") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Размер страницы", example = "20") @RequestParam(defaultValue = "20") int size
    );
}
