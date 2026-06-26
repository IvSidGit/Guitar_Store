package edu.rutmiit.demo.demorest.assemblers;

import edu.rutmiit.demo.demorest.controllers.BrandController;
import edu.rutmiit.demo.demorest.controllers.GuitarController;
import edu.rutmiit.demo.guitarsapicontract.dto.BrandResponse;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class BrandModelAssembler implements RepresentationModelAssembler<BrandResponse, EntityModel<BrandResponse>> {

    @Override
    public EntityModel<BrandResponse> toModel(BrandResponse brand) {
        return EntityModel.of(brand,
                linkTo(methodOn(BrandController.class).getBrandById(brand.getId())).withSelfRel(),
                linkTo(methodOn(GuitarController.class).getAllGuitars(brand.getId(), null, null, null, 0, 20)).withRel("guitars"),
                linkTo(methodOn(BrandController.class).getAllBrands(0, 20)).withRel("collection")
        );
    }
}