package edu.rutmiit.demo.demorest.service;

import edu.rutmiit.demo.guitarsapicontract.dto.*;
import edu.rutmiit.demo.demorest.event.BrandEventPublisher;
import edu.rutmiit.demo.demorest.storage.InMemoryStorage;
import edu.rutmiit.demo.guitarsapicontract.exception.ResourceNotFoundException;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
public class BrandService {
    private final InMemoryStorage storage;
    private final GuitarService guitarService;
    private final BrandEventPublisher eventPublisher;

    public BrandService(InMemoryStorage storage,
                        @Lazy GuitarService guitarService,
                        BrandEventPublisher eventPublisher) {
        this.storage = storage;
        this.guitarService = guitarService;
        this.eventPublisher = eventPublisher;
    }

    public PagedResponse<BrandResponse> findAll(int page, int size) {
        List<BrandResponse> all = storage.brands.values().stream()
                .sorted(Comparator.comparingLong(BrandResponse::getId))
                .toList();
        int totalElements = all.size();
        int totalPages = size > 0 ? (int) Math.ceil((double) totalElements / size) : 1;
        int from = page * size;
        int to = Math.min(from + size, totalElements);
        List<BrandResponse> content = (from >= totalElements) ? List.of() : all.subList(from, to);
        return new PagedResponse<>(content, page, size, totalElements, totalPages, page >= totalPages - 1);
    }

    public BrandResponse findById(Long id) {
        return Optional.ofNullable(storage.brands.get(id))
                .orElseThrow(() -> new ResourceNotFoundException("Brand", id));
    }

    public BrandResponse create(BrandRequest request) {
        long id = storage.brandSequence.incrementAndGet();
        BrandResponse brand = BrandResponse.builder()
                .id(id)
                .name(request.name())
                .country(request.country())
                .foundedYear(request.foundedYear())
                .description(request.description())
                .guitarsCount(0)
                .build();
        storage.brands.put(id, brand);
        eventPublisher.publishCreated(brand);
        return brand;
    }

    public BrandResponse update(Long id, BrandRequest request) {
        BrandResponse existing = findById(id);
        BrandResponse updated = BrandResponse.builder()
                .id(id)
                .name(request.name())
                .country(request.country())
                .foundedYear(request.foundedYear())
                .description(request.description())
                .guitarsCount(existing.getGuitarsCount())
                .build();
        storage.brands.put(id, updated);
        return updated;
    }

    public BrandResponse patchBrand(Long id, PatchBrandRequest request) {
        BrandResponse existing = findById(id);
        BrandResponse updated = BrandResponse.builder()
                .id(id)
                .name(request.name() != null ? request.name() : existing.getName())
                .country(request.country() != null ? request.country() : existing.getCountry())
                .foundedYear(request.foundedYear() != null ? request.foundedYear() : existing.getFoundedYear())
                .description(request.description() != null ? request.description() : existing.getDescription())
                .guitarsCount(existing.getGuitarsCount())
                .build();
        storage.brands.put(id, updated);
        return updated;
    }

    public void delete(Long id) {
        BrandResponse brand = findById(id);

        int guitarsCount = (int) storage.guitars.values().stream()
                .filter(g -> g.getBrand() != null && g.getBrand().getId().equals(id))
                .count();

        guitarService.deleteGuitarsByBrandId(id);
        storage.brands.remove(id);
        eventPublisher.publishDeleted(brand, guitarsCount);
    }
}