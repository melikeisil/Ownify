package com.ownify.config;

import com.ownify.Entity.Category;
import com.ownify.Entity.Product;
import com.ownify.Entity.User;
import com.ownify.Repository.CategoryRepository;
import com.ownify.Repository.ProductRepository;
import com.ownify.Repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final String DEMO_STORE_EMAIL = "demo-store@ownify.local";

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        if (categoryRepository.count() == 0) {
            List<Category> categories = Arrays.asList(
                new Category("Computer & Laptop", "All computer and laptop related products"),
                new Category("Car", "All car related products"),
                new Category("SmartPhone", "All smartphone related products"),
                new Category("TV & Home Appliances", "All TV and home appliances"),
                new Category("Electronic Accessories", "All electronic accessories"),
                new Category("House", "All house related listings"),
                new Category("Land", "All land related listings")
            );
            categoryRepository.saveAll(categories);
            System.out.println("Categories initialized successfully!");
        }

        if (productRepository.count() == 0) {
            seedDemoListings();
        }
    }

    /**
     * Sample listings so a fresh install has something to browse. They belong to a
     * demo store account whose password is random, so nobody can sign in as it.
     */
    private void seedDemoListings() {
        User store = userRepository.findByEmail(DEMO_STORE_EMAIL).orElseGet(() -> {
            User u = new User();
            u.setEmail(DEMO_STORE_EMAIL);
            u.setFirstName("Ownify");
            u.setLastName("Demo Store");
            u.setPassword(passwordEncoder.encode(UUID.randomUUID().toString()));
            return userRepository.save(u);
        });

        Object[][] listings = {
            {"iPhone 14 Pro Max - 256GB Space Black", "SmartPhone", "Apple", 32999, "photo-1592750475338-74b7b21085ab", "Istanbul"},
            {"Samsung Galaxy S23 Ultra - 512GB Phantom Black", "SmartPhone", "Samsung", 28999, "photo-1610945265064-0e34e5519bbf", "Ankara"},
            {"MacBook Pro 14-inch M2 Pro - Space Gray", "Computer & Laptop", "Apple", 45999, "photo-1496181133206-80ce9b88a853", "Istanbul"},
            {"Gaming PC - RTX 4080 | i7-13700K | 32GB RAM", "Computer & Laptop", "Custom Build", 75000, "photo-1587831990711-23ca6441447b", "Izmir"},
            {"Sony 65'' 4K Smart TV - OLED XR-65A80J", "TV & Home Appliances", "Sony", 42999, "photo-1593359677879-a4bb92f829d1", "Bursa"},
            {"Xiaomi Mi 13 Pro - 256GB Ceramic White", "SmartPhone", "Xiaomi", 18999, "photo-1511707171634-5f897ff02aa9", "Antalya"},
            {"BMW 3 Series 320i - 2020 Model", "Car", "BMW", 850000, "photo-1555215695-3004980ad54e", "Istanbul"},
            {"Mercedes C200 AMG - 2021 Model", "Car", "Mercedes", 920000, "photo-1618843479313-40f8afb4b4d8", "Ankara"},
            {"Luxury Villa with Sea View - 4+1", "House", "Premium", 2500000, "photo-1564013799919-ab600027ffc6", "Antalya"},
            {"Modern Apartment - 3+1 City Center", "House", "Standard", 750000, "photo-1502672260266-1c1ef2d93688", "Istanbul"},
            {"Agricultural Land - 5000m2", "Land", "Agricultural", 250000, "photo-1500382017468-9049fed747ef", "Izmir"},
            {"Wireless Noise-Cancelling Headphones", "Electronic Accessories", "Sony", 8999, "photo-1505740420928-5e560c06d30e", "Istanbul"}
        };

        for (Object[] l : listings) {
            Category category = categoryRepository.findByName((String) l[1]).orElse(null);
            if (category == null) {
                continue;
            }
            Product p = new Product((String) l[0], "Sample listing included with Ownify for demonstration.",
                    BigDecimal.valueOf(((Integer) l[3]).longValue()), (String) l[2], category, store);
            p.setImageUrl("https://images.unsplash.com/" + l[4] + "?w=600&h=600&fit=crop");
            p.setLocation((String) l[5]);
            productRepository.save(p);
        }
        System.out.println("Demo listings initialized successfully!");
    }
}
