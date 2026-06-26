package edu.rutmiit.demo.demorest.storage;

import edu.rutmiit.demo.guitarsapicontract.dto.BrandResponse;
import edu.rutmiit.demo.guitarsapicontract.dto.GuitarResponse;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Component
public class InMemoryStorage {
    public final Map<Long, BrandResponse> brands = new ConcurrentHashMap<>();
    public final Map<Long, GuitarResponse> guitars = new ConcurrentHashMap<>();

    public final AtomicLong brandSequence = new AtomicLong(0);
    public final AtomicLong guitarSequence = new AtomicLong(0);

    @PostConstruct
    public void init() {
        // Создаем бренды
        BrandResponse brand1 = BrandResponse.builder()
                .id(brandSequence.incrementAndGet())
                .name("Yamaha")
                .country("Japan")
                .foundedYear(1887)
                .description("Японский бренд, один из крупнейших производителей музыкальных инструментов")
                .guitarsCount(2)
                .build();

        BrandResponse brand2 = BrandResponse.builder()
                .id(brandSequence.incrementAndGet())
                .name("Fender")
                .country("USA")
                .foundedYear(1946)
                .description("Американский бренд, основатель современной электрогитары")
                .guitarsCount(1)
                .build();

        BrandResponse brand3 = BrandResponse.builder()
                .id(brandSequence.incrementAndGet())
                .name("Gibson")
                .country("USA")
                .foundedYear(1902)
                .description("Американский бренд, известный своими Les Paul и акустическими гитарами")
                .guitarsCount(1)
                .build();

        brands.put(brand1.getId(), brand1);
        brands.put(brand2.getId(), brand2);
        brands.put(brand3.getId(), brand3);

        // Создаем гитары
        long guitarId1 = guitarSequence.incrementAndGet();
        guitars.put(guitarId1, GuitarResponse.builder()
                .id(guitarId1)
                .model("FG800")
                .brand(brand1)
                .type("acoustic")
                .color("natural")
                .price(15900)
                .year(2020)
                .description("Отличная акустическая гитара для начинающих")
                .createdAt(LocalDateTime.now())
                .build());

        long guitarId2 = guitarSequence.incrementAndGet();
        guitars.put(guitarId2, GuitarResponse.builder()
                .id(guitarId2)
                .model("Stratocaster")
                .brand(brand2)
                .type("electric")
                .color("red")
                .price(85000)
                .year(2021)
                .description("Культовая электрогитара с узнаваемым звуком")
                .createdAt(LocalDateTime.now())
                .build());

        long guitarId3 = guitarSequence.incrementAndGet();
        guitars.put(guitarId3, GuitarResponse.builder()
                .id(guitarId3)
                .model("Les Paul")
                .brand(brand3)
                .type("electric")
                .color("golden")
                .price(120000)
                .year(2022)
                .description("Классическая электрогитара с мощным звуком")
                .createdAt(LocalDateTime.now())
                .build());

        long guitarId4 = guitarSequence.incrementAndGet();
        guitars.put(guitarId4, GuitarResponse.builder()
                .id(guitarId4)
                .model("Yamaha Pacifica")
                .brand(brand1)
                .type("electric")
                .color("black")
                .price(32000)
                .year(2023)
                .description("Универсальная электрогитара для любых стилей")
                .createdAt(LocalDateTime.now())
                .build());
    }
}