package edu.rutmiit.demo.demorest.assemblers;

import edu.rutmiit.demo.demorest.controllers.BrandController;
import edu.rutmiit.demo.demorest.controllers.GuitarController;
import edu.rutmiit.demo.guitarsapicontract.dto.GuitarResponse;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class GuitarModelAssembler implements RepresentationModelAssembler<GuitarResponse, EntityModel<GuitarResponse>> {

    @Override
    public EntityModel<GuitarResponse> toModel(GuitarResponse guitar) {
        EntityModel<GuitarResponse> model = EntityModel.of(guitar,
                linkTo(methodOn(GuitarController.class).getGuitarById(guitar.getId())).withSelfRel(),
                linkTo(methodOn(GuitarController.class).getAllGuitars(null, null, null, null, 0, 20)).withRel("collection")
        );
        if (guitar.getBrand() != null) {
            model.add(linkTo(methodOn(BrandController.class)
                    .getBrandById(guitar.getBrand().getId())).withRel("brand"));
        }
        return model;
    }
}