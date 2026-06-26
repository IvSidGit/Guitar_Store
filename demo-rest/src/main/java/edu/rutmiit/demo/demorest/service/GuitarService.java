package edu.rutmiit.demo.demorest.service;

import edu.rutmiit.demo.guitarsapicontract.dto.*;
import edu.rutmiit.demo.demorest.event.GuitarEventPublisher;
import edu.rutmiit.demo.demorest.storage.InMemoryStorage;
import edu.rutmiit.demo.guitarsapicontract.exception.ResourceNotFoundException;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

@Service
public class GuitarService {

    private final InMemoryStorage storage;
    private final BrandService brandService;
    private final GuitarEventPublisher eventPublisher;

    public GuitarService(InMemoryStorage storage,
                         @Lazy BrandService brandService,
                         GuitarEventPublisher eventPublisher) {
        this.storage = storage;
        this.brandService = brandService;
        this.eventPublisher = eventPublisher;
    }

    public GuitarResponse findGuitarById(Long id) {
        return Optional.ofNullable(storage.guitars.get(id))
                .orElseThrow(() -> new ResourceNotFoundException("Guitar", id));
    }

    public PagedResponse<GuitarResponse> findAllGuitars(Long brandId, String model, String type, Integer year,
                                                        int page, int size) {
        Stream<GuitarResponse> stream = storage.guitars.values().stream()
                .sorted((g1, g2) -> g1.getId().compareTo(g2.getId()));

        if (brandId != null) {
            stream = stream.filter(g -> g.getBrand() != null && g.getBrand().getId().equals(brandId));
        }
        if (model != null && !model.isBlank()) {
            stream = stream.filter(g -> g.getModel() != null && g.getModel().toLowerCase().contains(model.toLowerCase()));
        }
        if (type != null && !type.isBlank()) {
            stream = stream.filter(g -> type.equalsIgnoreCase(g.getType()));
        }
        if (year != null) {
            stream = stream.filter(g -> year.equals(g.getYear()));
        }

        List<GuitarResponse> allGuitars = stream.toList();
        int totalElements = allGuitars.size();
        int totalPages = size > 0 ? (int) Math.ceil((double) totalElements / size) : 1;
        int from = page * size;
        int to = Math.min(from + size, totalElements);
        List<GuitarResponse> content = (from >= totalElements) ? List.of() : allGuitars.subList(from, to);
        return new PagedResponse<>(content, page, size, totalElements, totalPages, page >= totalPages - 1);
    }

    public GuitarResponse createGuitar(GuitarRequest request) {
        BrandResponse brand = brandService.findById(request.brandId());

        long id = storage.guitarSequence.incrementAndGet();

        // Парсим year из String в Integer
        Integer year = null;
        if (request.year() != null && !request.year().isBlank()) {
            try {
                year = Integer.parseInt(request.year());
            } catch (NumberFormatException ignored) {}
        }

        GuitarResponse guitar = GuitarResponse.builder()
                .id(id)
                .model(request.model())
                .brand(brand)
                .type(request.type())
                .color(request.color())
                .price(request.price())
                .year(year)
                .description(request.description())
                .createdAt(LocalDateTime.now())
                .build();
        storage.guitars.put(id, guitar);

        eventPublisher.publishCreated(guitar);
        return guitar;
    }

    public GuitarResponse updateGuitar(Long id, UpdateGuitarRequest request) {
        GuitarResponse existing = findGuitarById(id);

        Integer year = null;
        if (request.year() != null && !request.year().isBlank()) {
            try {
                year = Integer.parseInt(request.year());
            } catch (NumberFormatException ignored) {}
        }

        GuitarResponse updated = GuitarResponse.builder()
                .id(id)
                .model(request.model())
                .brand(existing.getBrand())
                .type(request.type())
                .color(request.color())
                .price(request.price())
                .year(year)
                .description(request.description())
                .createdAt(existing.getCreatedAt())
                .updatedAt(LocalDateTime.now())
                .build();
        storage.guitars.put(id, updated);
        eventPublisher.publishUpdated(updated);
        return updated;
    }

    public GuitarResponse patchGuitar(Long id, PatchGuitarRequest request) {
        GuitarResponse existing = findGuitarById(id);

        Integer year = existing.getYear();
        if (request.year() != null && !request.year().isBlank()) {
            try {
                year = Integer.parseInt(request.year());
            } catch (NumberFormatException ignored) {}
        }

        GuitarResponse updated = GuitarResponse.builder()
                .id(id)
                .model(request.model() != null ? request.model() : existing.getModel())
                .brand(existing.getBrand())
                .type(request.type() != null ? request.type() : existing.getType())
                .color(request.color() != null ? request.color() : existing.getColor())
                .price(request.price() != null ? request.price() : existing.getPrice())
                .year(year)
                .description(request.description() != null ? request.description() : existing.getDescription())
                .createdAt(existing.getCreatedAt())
                .updatedAt(LocalDateTime.now())
                .build();
        storage.guitars.put(id, updated);
        eventPublisher.publishUpdated(updated);
        return updated;
    }

    public void deleteGuitar(Long id) {
        GuitarResponse guitar = findGuitarById(id);
        storage.guitars.remove(id);
        eventPublisher.publishDeleted(id, guitar.getModel());
    }

    public void deleteGuitarsByBrandId(Long brandId) {
        List<Long> toDelete = storage.guitars.values().stream()
                .filter(g -> g.getBrand() != null && g.getBrand().getId().equals(brandId))
                .map(GuitarResponse::getId)
                .toList();
        toDelete.forEach(storage.guitars::remove);
    }
}