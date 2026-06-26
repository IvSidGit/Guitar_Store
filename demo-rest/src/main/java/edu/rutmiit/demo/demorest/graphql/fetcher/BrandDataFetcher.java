package edu.rutmiit.demo.demorest.graphql.fetcher;

import com.netflix.graphql.dgs.DgsComponent;
import com.netflix.graphql.dgs.DgsMutation;
import com.netflix.graphql.dgs.DgsQuery;
import com.netflix.graphql.dgs.InputArgument;
import edu.rutmiit.demo.demorest.graphql.types.BrandConnectionGql;
import edu.rutmiit.demo.demorest.graphql.types.CreateBrandInputGql;
import edu.rutmiit.demo.demorest.graphql.types.PageInfoGql;
import edu.rutmiit.demo.demorest.graphql.types.UpdateBrandInputGql;
import edu.rutmiit.demo.demorest.service.BrandService;
import edu.rutmiit.demo.guitarsapicontract.dto.BrandRequest;
import edu.rutmiit.demo.guitarsapicontract.dto.BrandResponse;
import edu.rutmiit.demo.guitarsapicontract.dto.PagedResponse;

/**
 * DataFetcher для операций с брендами.
 *
 * Обрабатывает корневые поля Query и Mutation, связанные с брендами.
 * Вложенные поля (Author.guitars) обрабатываются в BrandGuitarsDataFetcher.
 *
 * Принцип разделения: один DataFetcher — одна группа связанных операций.
 * Это делает код более читаемым и тестируемым.
 */
@DgsComponent
public class BrandDataFetcher {

    private final BrandService brandService;

    public BrandDataFetcher(BrandService brandService) {
        this.brandService = brandService;
    }

    /**
     * Получение бренда по идентификатору.
     * Соответствует полю Query.brand(id: ID!) в схеме.
     */
    @DgsQuery
    public BrandResponse brand(@InputArgument String id) {
        return brandService.findById(Long.parseLong(id));
    }

    /**
     * Список брендов с пагинацией.
     * Соответствует полю Query.brands(page, size) в схеме.
     */
    @DgsQuery
    public BrandConnectionGql brands(
            @InputArgument Integer page,
            @InputArgument Integer size) {

        int pageNum = page != null ? page : 0;
        int pageSize = size != null ? size : 20;

        PagedResponse<BrandResponse> paged = brandService.findAll(pageNum, pageSize);

        return new BrandConnectionGql(
                paged.content(),
                new PageInfoGql(paged.pageNumber(), paged.pageSize(), paged.totalPages(), paged.last()),
                (int) paged.totalElements()
        );
    }

    /**
     * Создание бренда.
     * Соответствует полю Mutation.createBrand(input) в схеме.
     */
    @DgsMutation
    public BrandResponse createBrand(@InputArgument CreateBrandInputGql input) {
        BrandRequest request = new BrandRequest(
                input.name(),
                input.country(),
                input.foundedYear(),
                input.description()
        );
        return brandService.create(request);
    }

    /**
     * Обновление бренда.
     * Соответствует полю Mutation.updateBrand(id, input) в схеме.
     */
    @DgsMutation
    public BrandResponse updateBrand(@InputArgument String id, @InputArgument UpdateBrandInputGql input) {
        BrandRequest request = new BrandRequest(
                input.name(),
                input.country(),
                input.foundedYear(),
                input.description()
        );
        return brandService.update(Long.parseLong(id), request);
    }

    /**
     * Удаление бренда и всех его гитар (каскадно).
     * Соответствует полю Mutation.deleteBrand(id) в схеме.
     */
    @DgsMutation
    public boolean deleteBrand(@InputArgument String id) {
        brandService.delete(Long.parseLong(id));
        return true;
    }
}