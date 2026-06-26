package edu.rutmiit.demo.demorest.controllers;

import edu.rutmiit.demo.guitarsapicontract.dto.*;
import edu.rutmiit.demo.demorest.assemblers.GuitarModelAssembler;
import edu.rutmiit.demo.demorest.service.GuitarService;
import edu.rutmiit.demo.guitarsapicontract.endpoints.GuitarApi;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.web.PagedResourcesAssembler;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class GuitarController implements GuitarApi {

    private final GuitarService guitarService;
    private final GuitarModelAssembler guitarModelAssembler;
    private final PagedResourcesAssembler<GuitarResponse> pagedResourcesAssembler;

    public GuitarController(GuitarService guitarService, GuitarModelAssembler guitarModelAssembler,
                            PagedResourcesAssembler<GuitarResponse> pagedResourcesAssembler) {
        this.guitarService = guitarService;
        this.guitarModelAssembler = guitarModelAssembler;
        this.pagedResourcesAssembler = pagedResourcesAssembler;
    }

    @Override
    public EntityModel<GuitarResponse> getGuitarById(Long id) {
        return guitarModelAssembler.toModel(guitarService.findGuitarById(id));
    }

    @Override
    public PagedModel<EntityModel<GuitarResponse>> getAllGuitars(Long brandId, String model, String type,
                                                                 Integer year, int page, int size) {
        PagedResponse<GuitarResponse> paged = guitarService.findAllGuitars(brandId, model, type, year, page, size);
        Page<GuitarResponse> springPage = new PageImpl<>(
                paged.content(),
                PageRequest.of(paged.pageNumber(), paged.pageSize()),
                paged.totalElements()
        );
        return pagedResourcesAssembler.toModel(springPage, guitarModelAssembler);
    }

    @Override
    public ResponseEntity<EntityModel<GuitarResponse>> createGuitar(GuitarRequest request) {
        GuitarResponse created = guitarService.createGuitar(request);
        EntityModel<GuitarResponse> model = guitarModelAssembler.toModel(created);
        return ResponseEntity
                .created(model.getRequiredLink("self").toUri())
                .body(model);
    }

    @Override
    public EntityModel<GuitarResponse> updateGuitar(Long id, UpdateGuitarRequest request) {
        return guitarModelAssembler.toModel(guitarService.updateGuitar(id, request));
    }

    @Override
    public EntityModel<GuitarResponse> patchGuitar(Long id, PatchGuitarRequest request) {
        return guitarModelAssembler.toModel(guitarService.patchGuitar(id, request));
    }

    @Override
    public void deleteGuitar(Long id) {
        guitarService.deleteGuitar(id);
    }
}