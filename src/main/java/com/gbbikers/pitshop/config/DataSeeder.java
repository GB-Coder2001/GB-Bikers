package com.gbbikers.pitshop.config;

import com.gbbikers.pitshop.entity.Product;
import com.gbbikers.pitshop.entity.Role;
import com.gbbikers.pitshop.entity.User;
import com.gbbikers.pitshop.repository.ProductRepository;
import com.gbbikers.pitshop.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Seeds an initial ADMIN user and the starter product catalog
 * the very first time the application runs against an empty database.
 * Login with: admin@gbbikers.in / admin123
 */
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        seedAdmin();
        seedProducts();
    }

    private void seedAdmin() {
        if (userRepository.existsByEmail("admin@gbbikers.in")) return;
        User admin = User.builder()
                .name("Admin")
                .email("admin@gbbikers.in")
                .phone("9840012345")
                .password(passwordEncoder.encode("admin123"))
                .role(Role.ADMIN)
                .build();

        userRepository.save(admin);
    }

    private void seedProducts() {
        if (productRepository.count() > 0) return;

        productRepository.saveAll(java.util.List.of(
                product(
                        "Pro Performance Exhaust",
                        "Yoshimura",
                        "parts",
                        8999,
                        11999,
                        "hot",
                        "🔧",
                        15,
                        "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcRglA68uKwWsFSMEbH0ryu1NZ2CPeAw0MSClw&s"
                ),

                product(
                        "Full-Face Racing Helmet",
                        "AGV",
                        "gear",
                        4499,
                        5999,
                        "new",
                        "⛑️",
                        25,
                        "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcRaz6Wo5EL4xoP-JWdLESYn8FWgPvHaxZfL8Q&s"
                ),

                product(
                        "Michelin Pilot Power Tyre",
                        "Michelin",
                        "tyres",
                        6200,
                        7500,
                        "",
                        "🛞",
                        30,
                        "https://images-eu.ssl-images-amazon.com/images/I/41j1cALovzL._AC_UL165_SR165,165_.jpg"
                ),

                product(
                        "Engine Flush Oil",
                        "Motul",
                        "oils",
                        399,
                        499,
                        "sale",
                        "🛢️",
                        100,
                        "https://m.media-amazon.com/images/I/61abvZtau9L._AC_UF350,350_QL80_.jpg"
                ),

                product(
                        "Universal Bike Cover",
                        "Oxford",
                        "accessories",
                        1299,
                        1799,
                        "",
                        "🏍️",
                        40,
                        "https://m.media-amazon.com/images/I/81Byvu5vGZL._AC_UF1000,1000_QL80_.jpg"
                ),

                product(
                        "KTM Air Filter Kit",
                        "KTM",
                        "parts",
                        2100,
                        2800,
                        "new",
                        "⚙️",
                        20,
                        "https://lrlmotors.com/cdn/shop/products/kn-air-filter-ktm-duke-200-460030.jpg?v=1586095969"
                ),

                product(
                        "Riding Gloves — Pro Series",
                        "Alpinestars",
                        "gear",
                        2499,
                        3299,
                        "hot",
                        "🧤",
                        35,
                        "https://m.media-amazon.com/images/S/aplus-media-library-service-media/6e259397-700d-4c9a-8a5c-eeb5fabf17cb.__CR0,0,970,600_PT0_SX970_V1___.png"
                ),

                product(
                        "MRF Mogrip Tyres (R)",
                        "MRF",
                        "tyres",
                        3800,
                        4500,
                        "",
                        "🛞",
                        22,
                        "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcTy4xQnKBjRV0C2S9MUZuDm7n7BLVsmo07A5g&s"
                ),

                product(
                        "Motul 7100 4T 10W40",
                        "Motul",
                        "oils",
                        899,
                        1099,
                        "sale",
                        "🛢️",
                        80,
                        "https://m.media-amazon.com/images/I/61GAQ87SSTL._AC_UF350,350_QL80_.jpg"
                ),

                product(
                        "Handlebar Grip Set",
                        "ProGrip",
                        "accessories",
                        699,
                        999,
                        "",
                        "🎛️",
                        60,
                        "https://content.jdmagicbox.com/quickquotes/images_main/mtc1ntkzmtu4oq-1755931589-qn21nu1o.png"
                ),

                product(
                        "Brake Pad Set (Front)",
                        "EBC",
                        "parts",
                        1400,
                        1800,
                        "",
                        "🔩",
                        28,
                        "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQCTc0OsJGgxcdJb9bspElueNByyjv31B3BpA&s"
                ),

                product(
                        "Riding Jacket — Mesh",
                        "VR46",
                        "gear",
                        6999,
                        9499,
                        "new",
                        "🧥",
                        18,
                        "https://c4.wallpaperflare.com/wallpaper/822/261/163/moto-gp-valentino-rossi-motorcycle-motobike-race-motorclyes-hd-wallpaper-preview.jpg"
                )
        ));
    }

    private Product product(
            String name,
            String brand,
            String category,
            int price,
            int original,
            String badge,
            String emoji,
            int stock,
            String imageUrl)
    {
        return Product.builder()
                .name(name)
                .brand(brand)
                .category(category)
                .price(BigDecimal.valueOf(price))
                .originalPrice(BigDecimal.valueOf(original))
                .badge(badge)
                .emoji(emoji)
                .imageUrl(imageUrl)
                .inStock(true)
                .stockQuantity(stock)
                .build();
    }
}
