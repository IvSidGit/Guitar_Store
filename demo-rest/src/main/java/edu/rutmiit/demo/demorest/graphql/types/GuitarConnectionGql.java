package edu.rutmiit.demo.demorest.graphql.types;

import edu.rutmiit.demo.guitarsapicontract.dto.GuitarResponse;

import java.util.List;

/**
 * Тип-обёртка для постраничного ответа со списком гитар.
 * Соответствует типу GuitarConnection в GraphQL-схеме.
 */
public record GuitarConnectionGql(
        List<GuitarResponse> content,
        PageInfoGql pageInfo,
        int totalElements
) {}