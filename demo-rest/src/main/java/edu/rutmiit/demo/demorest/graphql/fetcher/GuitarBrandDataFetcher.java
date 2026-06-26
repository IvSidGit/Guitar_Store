package edu.rutmiit.demo.demorest.graphql.fetcher;

import com.netflix.graphql.dgs.DgsComponent;
import com.netflix.graphql.dgs.DgsData;
import com.netflix.graphql.dgs.DgsDataFetchingEnvironment;
import edu.rutmiit.demo.demorest.service.BrandService;
import edu.rutmiit.demo.guitarsapicontract.dto.BrandResponse;
import edu.rutmiit.demo.guitarsapicontract.dto.GuitarResponse;

/**
 * Вложенный резолвер для поля Guitar.brand.
 *
 * В GraphQL каждое поле может иметь свой резолвер. Когда клиент запрашивает
 * гитару вместе с брендом:
 *
 *   query {
 *     guitar(id: "1") {
 *       model
 *       brand {       ← этот резолвер срабатывает
 *         name
 *       }
 *     }
 *   }
 *
 * DGS вызывает этот метод для каждой гитары, передавая родительский объект
 * через DgsDataFetchingEnvironment. Если клиент НЕ запросил поле brand,
 * этот резолвер вообще не вызывается — экономия ресурсов.
 *
 * Аннотация @DgsData(parentType, field) привязывает метод к конкретному полю
 * конкретного типа в GraphQL-схеме.
 */
@DgsComponent
public class GuitarBrandDataFetcher {

    private final BrandService brandService;

    public GuitarBrandDataFetcher(BrandService brandService) {
        this.brandService = brandService;
    }

    /**
     * Загружает бренд для заданной гитары.
     *
     * Родительский объект (Guitar) извлекается из DgsDataFetchingEnvironment.
     * В нашем in-memory хранилище автор уже вложен в GuitarResponse,
     * поэтому мы просто его возвращаем. В реальном проекте здесь был бы
     * вызов к базе данных или внешнему сервису.
     */
    @DgsData(parentType = "Guitar", field = "brand")
    public BrandResponse brand(DgsDataFetchingEnvironment dfe) {
        GuitarResponse guitar = dfe.getSource();
        if (guitar.getBrand() != null) {
            return guitar.getBrand();
        }
        return null;
    }
}