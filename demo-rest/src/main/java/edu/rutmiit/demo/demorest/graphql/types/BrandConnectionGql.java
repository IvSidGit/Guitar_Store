package edu.rutmiit.demo.demorest.graphql.types;

import edu.rutmiit.demo.guitarsapicontract.dto.BrandResponse;

import java.util.List;

/**
 * Тип-обёртка для постраничного ответа со списком брендов.
 * Соответствует типу BrandConnection в GraphQL-схеме.
 */
public record BrandConnectionGql(
        List<BrandResponse> content,
        PageInfoGql pageInfo,
        int totalElements
) {}