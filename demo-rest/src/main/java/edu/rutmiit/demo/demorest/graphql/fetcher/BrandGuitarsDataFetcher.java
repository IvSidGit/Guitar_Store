package edu.rutmiit.demo.demorest.graphql.fetcher;

import com.netflix.graphql.dgs.DgsComponent;
import com.netflix.graphql.dgs.DgsData;
import com.netflix.graphql.dgs.DgsDataFetchingEnvironment;
import com.netflix.graphql.dgs.InputArgument;
import edu.rutmiit.demo.demorest.graphql.types.GuitarConnectionGql;
import edu.rutmiit.demo.demorest.graphql.types.PageInfoGql;
import edu.rutmiit.demo.demorest.service.GuitarService;
import edu.rutmiit.demo.guitarsapicontract.dto.BrandResponse;
import edu.rutmiit.demo.guitarsapicontract.dto.GuitarResponse;
import edu.rutmiit.demo.guitarsapicontract.dto.PagedResponse;

/**
 * Вложенный резолвер для поля Brand.books.
 *
 * Срабатывает когда клиент запрашивает гитары бренда:
 *
 *   query {
 *     brand(id: "1") {
 *       fullName
 *       guitars(page: 0, size: 5) {    ← этот резолвер
 *         content {
 *           model
 *         }
 *         totalElements
 *       }
 *     }
 *   }
 *
 * Демонстрирует работу с аргументами вложенного поля (page, size)
 * и доступ к родительскому объекту (Brand).
 */
@DgsComponent
public class BrandGuitarsDataFetcher {

    private final GuitarService guitarService;

    public BrandGuitarsDataFetcher(GuitarService guitarService) {
        this.guitarService = guitarService;
    }

    /**
     * Загружает гитары указанного бренда с пагинацией.
     *
     * Аргументы (page, size) берутся из GraphQL-запроса через @InputArgument.
     * Родительский объект (Brand) берётся из DgsDataFetchingEnvironment.
     */
    @DgsData(parentType = "Brand", field = "guitars")
    public GuitarConnectionGql guitars(
            DgsDataFetchingEnvironment dfe,
            @InputArgument Integer page,
            @InputArgument Integer size) {

        BrandResponse brand = dfe.getSource();

        int pageNum = page != null ? page : 0;
        int pageSize = size != null ? size : 20;

        PagedResponse<GuitarResponse> paged = guitarService.findAllGuitars(
                brand.getId(), null, null, null, pageNum, pageSize);

        return new GuitarConnectionGql(
                paged.content(),
                new PageInfoGql(paged.pageNumber(), paged.pageSize(), paged.totalPages(), paged.last()),
                (int) paged.totalElements()
        );
    }
}