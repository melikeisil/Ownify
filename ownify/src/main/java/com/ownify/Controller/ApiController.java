package com.ownify.Controller;

import com.ownify.Entity.Category;
import com.ownify.Entity.Product;
import com.ownify.Entity.User;
import com.ownify.Service.CategoryService;
import com.ownify.Service.ProductService;
import com.ownify.Service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.math.BigDecimal;
import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api")
public class ApiController {

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private ProductService productService;

    @Autowired
    private UserService userService;

    @GetMapping("/categories")
    public ResponseEntity<List<Category>> getCategories() {
        List<Category> categories = categoryService.getAllCategories();
        return ResponseEntity.ok(categories);
    }

    @GetMapping("/categories/{id}/products")
    public ResponseEntity<List<Product>> getCategoryProducts(@PathVariable Long id) {
        List<Product> products = productService.getProductsByCategoryId(id);
        return ResponseEntity.ok(products);
    }

    @GetMapping("/search")
    public ResponseEntity<Map<String, Object>> searchProducts(@RequestParam String q) {
        Map<String, Object> response = new HashMap<>();

        if (q == null || q.trim().isEmpty()) {
            response.put("products", List.of());
            response.put("count", 0);
            return ResponseEntity.ok(response);
        }

        List<Product> products = productService.searchProducts(q.trim());
        response.put("products", products);
        response.put("count", products.size());
        response.put("query", q);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/products/featured")
    public ResponseEntity<List<Product>> getFeaturedProducts(@RequestParam(defaultValue = "8") int limit) {
        List<Product> allProducts = productService.getAllProducts();

        List<Product> featuredProducts = allProducts.stream()
                .sorted((p1, p2) -> p2.getCreatedAt().compareTo(p1.getCreatedAt()))
                .limit(limit)
                .toList();

        return ResponseEntity.ok(featuredProducts);
    }

    @GetMapping("/products/random")
    public ResponseEntity<List<Product>> getRandomProducts(@RequestParam(defaultValue = "6") int limit) {
        List<Product> allProducts = productService.getAllProducts();

       
        java.util.Collections.shuffle(allProducts);
        List<Product> randomProducts = allProducts.stream()
                .limit(limit)
                .toList();

        return ResponseEntity.ok(randomProducts);
    }

    @GetMapping("/products")
    public ResponseEntity<List<Product>> getAllProducts() {
        List<Product> products = productService.getAllProducts();
        return ResponseEntity.ok(products);
    }

    @PostMapping("/products")
    public ResponseEntity<?> createProduct(@RequestBody Map<String, Object> productData, HttpSession session) {
        try {
           
            User user = (User) session.getAttribute("user");
            if (user == null) {
                return ResponseEntity.status(401).body(Map.of("error", "User not logged in"));
            }

           
            String title = (String) productData.get("title");
            String description = (String) productData.get("description");
            BigDecimal price = new BigDecimal(productData.get("price").toString());
            Long categoryId = Long.valueOf(productData.get("categoryId").toString());
            String imageUrl = (String) productData.get("imageUrl");
            // The ad form sends a list of uploaded image URLs; keep the first one as the cover
            Object imageUrls = productData.get("imageUrls");
            if ((imageUrl == null || imageUrl.isBlank()) && imageUrls instanceof List<?> list && !list.isEmpty()) {
                imageUrl = String.valueOf(list.get(0));
            }

            // Validate required fields
            if (title == null || title.trim().isEmpty() || price == null || categoryId == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "Missing required fields"));
            }
            // Every listing needs at least one uploaded photo
            if (imageUrl == null || !imageUrl.startsWith("/uploads/")) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "error", "Please add at least one photo of your product"));
            }

            
            Category category = categoryService.getCategoryById(categoryId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid category ID"));

           
            Product product = new Product();
            product.setTitle(title);
            product.setDescription(description);
            product.setPrice(price);
            product.setCategory(category);
            product.setUser(user);
            product.setImageUrl(imageUrl);

          
            if (productData.get("brand") != null) {
                product.setBrand((String) productData.get("brand"));
            }

            if (productData.get("location") != null) {
                product.setLocation((String) productData.get("location"));
            }

            Product savedProduct = productService.saveProduct(product);

            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Product created successfully",
                "product", savedProduct
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/products/{id}")
    public ResponseEntity<?> getProduct(@PathVariable Long id) {
        try {
            return productService.getProductById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    private static final Path UPLOAD_DIR = Paths.get("uploads");
    private static final Map<String, String> IMAGE_TYPES = Map.of(
        "image/jpeg", ".jpg", "image/png", ".png", "image/webp", ".webp", "image/gif", ".gif"
    );

    @PostMapping("/upload-images")
    public ResponseEntity<?> uploadImages(@RequestParam("images") List<MultipartFile> images, HttpSession session) {
        if (session.getAttribute("user") == null) {
            return ResponseEntity.status(401).body(Map.of("success", false, "error", "User not logged in"));
        }
        if (images == null || images.isEmpty() || images.size() > 6) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "error", "Upload between 1 and 6 images"));
        }
        try {
            Files.createDirectories(UPLOAD_DIR);
            List<String> urls = new java.util.ArrayList<>();
            for (MultipartFile file : images) {
                String extension = IMAGE_TYPES.get(file.getContentType());
                if (file.isEmpty() || extension == null) {
                    return ResponseEntity.badRequest().body(Map.of("success", false, "error", "Only JPG, PNG, WEBP or GIF images are allowed"));
                }
                // Random file name: never trust the client-supplied name
                String name = UUID.randomUUID() + extension;
                Files.copy(file.getInputStream(), UPLOAD_DIR.resolve(name), StandardCopyOption.REPLACE_EXISTING);
                urls.add("/uploads/" + name);
            }
            return ResponseEntity.ok(Map.of("success", true, "imageUrls", urls));
        } catch (IOException e) {
            return ResponseEntity.internalServerError().body(Map.of("success", false, "error", "Could not save images"));
        }
    }

    @GetMapping("/products/{id}/seller-id")
    public ResponseEntity<?> getSellerId(@PathVariable Long id) {
        return productService.getProductById(id)
            .filter(p -> p.getUser() != null)
            .<ResponseEntity<?>>map(p -> ResponseEntity.ok(Map.of("sellerId", p.getUser().getId())))
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/products/{id}/seller-phone")
    public ResponseEntity<?> getSellerPhone(@PathVariable Long id, HttpSession session) {
        // Phone numbers are only shown to signed-in users
        if (session.getAttribute("user") == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Please sign in to see the phone number"));
        }
        return productService.getProductById(id)
            .filter(p -> p.getUser() != null && p.getUser().getPhone() != null && !p.getUser().getPhone().isBlank())
            .<ResponseEntity<?>>map(p -> ResponseEntity.ok(Map.of("phone", p.getUser().getPhone())))
            .orElse(ResponseEntity.ok(Map.of("message", "Phone number not available")));
    }

    @GetMapping("/products/mine")
    public ResponseEntity<?> getMyProducts(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return ResponseEntity.status(401).body(Map.of("error", "User not logged in"));
        }
        return ResponseEntity.ok(productService.getProductsByUser(user));
    }

    @DeleteMapping("/products/{id}")
    public ResponseEntity<?> deleteProduct(@PathVariable Long id, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return ResponseEntity.status(401).body(Map.of("success", false, "error", "User not logged in"));
        }
        Product product = productService.getProductById(id).orElse(null);
        if (product == null) {
            return ResponseEntity.notFound().build();
        }
        // Only the owner can remove a listing
        if (product.getUser() == null || !product.getUser().getId().equals(user.getId())) {
            return ResponseEntity.status(403).body(Map.of("success", false, "error", "Access denied"));
        }
        productService.deleteProduct(id);
        return ResponseEntity.ok(Map.of("success", true));
    }
}
