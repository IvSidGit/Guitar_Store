package edu.rutmiit.demo.demorest.controllers;

import edu.rutmiit.demo.guitarsapicontract.dto.*;
import edu.rutmiit.demo.demorest.assemblers.BrandModelAssembler;
import edu.rutmiit.demo.demorest.assemblers.GuitarModelAssembler;
import edu.rutmiit.demo.demorest.service.BrandService;
import edu.rutmiit.demo.demorest.service.GuitarService;
import edu.rutmiit.demo.guitarsapicontract.endpoints.BrandApi;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.web.PagedResourcesAssembler;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class BrandController implements BrandApi {

    private final BrandService brandService;
    private final GuitarService guitarService;
    private final BrandModelAssembler brandModelAssembler;
    private final GuitarModelAssembler guitarModelAssembler;
    private final PagedResourcesAssembler<BrandResponse> pagedBrandsAssembler;
    private final PagedResourcesAssembler<GuitarResponse> pagedGuitarsAssembler;

    public BrandController(BrandService brandService,
                           GuitarService guitarService,
                           BrandModelAssembler brandModelAssembler,
                           GuitarModelAssembler guitarModelAssembler,
                           PagedResourcesAssembler<BrandResponse> pagedBrandsAssembler,
                           PagedResourcesAssembler<GuitarResponse> pagedGuitarsAssembler) {
        this.brandService = brandService;
        this.guitarService = guitarService;
        this.brandModelAssembler = brandModelAssembler;
        this.guitarModelAssembler = guitarModelAssembler;
        this.pagedBrandsAssembler = pagedBrandsAssembler;
        this.pagedGuitarsAssembler = pagedGuitarsAssembler;
    }

    @Override
    public PagedModel<EntityModel<BrandResponse>> getAllBrands(int page, int size) {
        PagedResponse<BrandResponse> paged = brandService.findAll(page, size);
        Page<BrandResponse> springPage = new PageImpl<>(
                paged.content(),
                PageRequest.of(paged.pageNumber(), paged.pageSize()),
                paged.totalElements()
        );
        return pagedBrandsAssembler.toModel(springPage, brandModelAssembler);
    }

    @Override
    public EntityModel<BrandResponse> getBrandById(Long id) {
        return brandModelAssembler.toModel(brandService.findById(id));
    }

    @Override
    public ResponseEntity<EntityModel<BrandResponse>> createBrand(BrandRequest request) {
        BrandResponse created = brandService.create(request);
        EntityModel<BrandResponse> model = brandModelAssembler.toModel(created);
        return ResponseEntity
                .created(model.getRequiredLink("self").toUri())
                .body(model);
    }

    @Override
    public EntityModel<BrandResponse> updateBrand(Long id, BrandRequest request) {
        return brandModelAssembler.toModel(brandService.update(id, request));
    }

    @Override
    public EntityModel<BrandResponse> patchBrand(Long id, PatchBrandRequest request) {
        return brandModelAssembler.toModel(brandService.patchBrand(id, request));
    }

    @Override
    public void deleteBrand(Long id) {
        brandService.delete(id);
    }

    @Override
    public PagedModel<EntityModel<GuitarResponse>> getGuitarsByBrand(Long id, int page, int size) {
        brandService.findById(id);
        PagedResponse<GuitarResponse> paged = guitarService.findAllGuitars(id, null, null, null, page, size);
        Page<GuitarResponse> springPage = new PageImpl<>(
                paged.content(),
                PageRequest.of(paged.pageNumber(), paged.pageSize()),
                paged.totalElements()
        );
        return pagedGuitarsAssembler.toModel(springPage, guitarModelAssembler);
    }
}