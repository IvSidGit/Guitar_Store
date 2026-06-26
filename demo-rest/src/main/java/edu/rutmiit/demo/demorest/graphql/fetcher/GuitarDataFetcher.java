package edu.rutmiit.demo.demorest.graphql.fetcher;

import com.netflix.graphql.dgs.DgsComponent;
import com.netflix.graphql.dgs.DgsMutation;
import com.netflix.graphql.dgs.DgsQuery;
import com.netflix.graphql.dgs.InputArgument;
import edu.rutmiit.demo.demorest.graphql.types.GuitarConnectionGql;
import edu.rutmiit.demo.demorest.graphql.types.GuitarFilterGql;
import edu.rutmiit.demo.demorest.graphql.types.CreateGuitarInputGql;
import edu.rutmiit.demo.demorest.graphql.types.PageInfoGql;
import edu.rutmiit.demo.demorest.graphql.types.UpdateGuitarInputGql;
import edu.rutmiit.demo.demorest.service.GuitarService;
import edu.rutmiit.demo.guitarsapicontract.dto.GuitarRequest;
import edu.rutmiit.demo.guitarsapicontract.dto.GuitarResponse;
import edu.rutmiit.demo.guitarsapicontract.dto.PagedResponse;
import edu.rutmiit.demo.guitarsapicontract.dto.UpdateGuitarRequest;

/**
 * DataFetcher для операций с гитарами.
 *
 * Аннотация @DgsComponent регистрирует этот класс как компонент DGS-фреймворка.
 * Каждый метод с @DgsQuery или @DgsMutation привязывается к соответствующему полю
 * в GraphQL-схеме. DGS находит их по имени метода (или по явному параметру field).
 *
 * Этот DataFetcher обрабатывает корневые поля Query и Mutation для гитар.
 * Вложенные поля (Guitar.brand) обрабатываются в отдельном резолвере.
 */
@DgsComponent
public class GuitarDataFetcher {

    private final GuitarService guitarService;

    public GuitarDataFetcher(GuitarService guitarService) {
        this.guitarService = guitarService;
    }

    /**
     * Получение гитары по идентификатору.
     * Соответствует полю Query.guitar(id: ID!) в схеме.
     * Возвращает null если книга не найдена (вместо исключения, как принято в GraphQL).
     */
    @DgsQuery
    public GuitarResponse guitar(@InputArgument String id) {
        return guitarService.findGuitarById(Long.parseLong(id));
    }

    /**
     * Список гитар с фильтрацией и пагинацией.
     * Соответствует полю Query.guitars(filter, page, size) в схеме.
     *
     * @InputArgument автоматически маппит GraphQL-аргументы на Java-параметры.
     * Для сложных типов (input GuitarFilter) DGS сам десериализует JSON в объект.
     */
    @DgsQuery
    public GuitarConnectionGql guitars(
            @InputArgument GuitarFilterGql filter,
            @InputArgument Integer page,
            @InputArgument Integer size) {

        int pageNum = page != null ? page : 0;
        int pageSize = size != null ? size : 20;

        Long brandId = null;
        String model = null;
        String type = null;
        Integer year = null;

        if (filter != null) {
            brandId = filter.brandId() != null ? Long.parseLong(filter.brandId()) : null;
            model = filter.model();
            type = filter.type();
            year = filter.year();
        }

        PagedResponse<GuitarResponse> paged = guitarService.findAllGuitars(
                brandId, model, type, year, pageNum, pageSize);

        return new GuitarConnectionGql(
                paged.content(),
                new PageInfoGql(paged.pageNumber(), paged.pageSize(), paged.totalPages(), paged.last()),
                (int) paged.totalElements()
        );
    }

    /**
     * Создание гитары.
     * Соответствует полю Mutation.createGuitar(input: CreateGuitarInput!) в схеме.
     */
    @DgsMutation
    public GuitarResponse createGuitar(@InputArgument CreateGuitarInputGql input) {
        GuitarRequest request = new GuitarRequest(
                input.model(),
                Long.parseLong(input.brandId()),
                input.type(),
                input.color(),
                input.price(),
                input.year(),
                input.description()
        );
        return guitarService.createGuitar(request);
    }

    /**
     * Обновление гитары.
     * Соответствует полю Mutation.updateGuitar(id, input) в схеме.
     */
    @DgsMutation
    public GuitarResponse updateGuitar(@InputArgument String id, @InputArgument UpdateGuitarInputGql input) {
        UpdateGuitarRequest request = new UpdateGuitarRequest(
                input.model(),
                input.type(),
                input.color(),
                input.price(),
                input.year(),
                input.description()
        );
        return guitarService.updateGuitar(Long.parseLong(id), request);
    }

    /**
     * Удаление гитары.
     * Соответствует полю Mutation.deleteGuitar(id) в схеме.
     * Возвращает true при успешном удалении.
     */
    @DgsMutation
    public boolean deleteGuitar(@InputArgument String id) {
        guitarService.deleteGuitar(Long.parseLong(id));
        return true;
    }
}