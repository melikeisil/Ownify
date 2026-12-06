package com.ownify.Controller;

import com.ownify.Entity.User;
import com.ownify.Entity.Product;
import com.ownify.Entity.Category;
import com.ownify.Entity.Wishlist;
import com.ownify.Service.UserService;
import com.ownify.Service.ProductService;
import com.ownify.Service.CategoryService;
import com.ownify.Service.WishlistService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.http.ResponseEntity;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

@Controller
public class DashboardController {

    @Autowired
    private UserService userService;

    @Autowired
    private ProductService productService;

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private WishlistService wishlistService;

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/signin";
        }

        List<Product> userProducts = productService.getProductsByUser(user);
        List<Category> categories = categoryService.getAllCategories();
        List<Wishlist> wishlistItems = wishlistService.getUserWishlist(user);

        model.addAttribute("user", user);
        model.addAttribute("userProducts", userProducts);
        model.addAttribute("categories", categories);
        model.addAttribute("wishlistItems", wishlistItems);

        return "forward:/dashboard.html";
    }

    @GetMapping("/dashboard/settings")
    public String dashboardSettings(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/signin";
        }

        model.addAttribute("user", user);
        return "forward:/dashboardSetting.html";
    }

    @PostMapping("/dashboard/update-profile")
    @ResponseBody
    public ResponseEntity<?> updateProfile(@RequestParam(required = false) String firstName,
                                           @RequestParam(required = false) String lastName,
                                           @RequestParam(required = false) String phone,
                                           HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return ResponseEntity.status(401).body(Map.of("success", false, "message", "User not logged in"));
        }
        if (phone != null && !phone.isBlank() && !phone.trim().matches("[0-9]+")) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Phone number must contain digits only"));
        }
        try {
            // only overwrite what the form actually sent
            if (firstName != null && !firstName.isBlank()) {
                user.setFirstName(firstName.trim());
            }
            if (lastName != null && !lastName.isBlank()) {
                user.setLastName(lastName.trim());
            }
            if (phone != null) {
                user.setPhone(phone.isBlank() ? null : phone.trim());
            }
            User savedUser = userService.updateUser(user);
            session.setAttribute("user", savedUser);
            return ResponseEntity.ok(Map.of("success", true));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Could not update profile"));
        }
    }

    @PostMapping("/dashboard/change-password")
    public ResponseEntity<?> changePassword(@RequestParam String currentPassword,
                                          @RequestParam String newPassword,
                                          HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return ResponseEntity.status(401).body(Map.of("success", false, "message", "User not logged in"));
        }

        try {
            // Verify current password
            if (!userService.verifyPassword(user, currentPassword)) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Current password is incorrect"));
            }

            // Update password
            userService.updatePassword(user, newPassword);
            return ResponseEntity.ok(Map.of("success", true, "message", "Password changed successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @GetMapping("/dashboard/my-products")
    public String myProducts(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }

        List<Product> userProducts = productService.getProductsByUser(user);
        model.addAttribute("userProducts", userProducts);
        model.addAttribute("user", user);

        return "redirect:/dashboard";
    }

    @GetMapping("/dashboard/add-product")
    public String addProductPage(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/signin";
        }

        List<Category> categories = categoryService.getAllCategories();
        model.addAttribute("categories", categories);
        model.addAttribute("product", new Product());

        return "forward:/adPosting.html";
    }

    @PostMapping("/dashboard/add-product")
    public String addProduct(@ModelAttribute Product product,
                           @RequestParam Long categoryId,
                           HttpSession session,
                           RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }

        try {
            Category category = categoryService.getCategoryById(categoryId).orElse(null);
            if (category == null) {
                redirectAttributes.addFlashAttribute("error", "Invalid category selected");
                return "redirect:/dashboard/add-product";
            }

            product.setCategory(category);
            product.setUser(user);
            productService.saveProduct(product);

            redirectAttributes.addFlashAttribute("success", "Product added successfully!");
            return "redirect:/dashboard/my-products";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error adding product: " + e.getMessage());
            return "redirect:/dashboard/add-product";
        }
    }

    @GetMapping("/getUserInfo")
    @ResponseBody
    public ResponseEntity<?> getUserInfo(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return ResponseEntity.status(401).body(Map.of("error", "User not logged in"));
        }

        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("name", user.getFirstName());
        userInfo.put("surname", user.getLastName());
        userInfo.put("email", user.getEmail());
        userInfo.put("phone", user.getPhone());
        userInfo.put("address", user.getAddress());

        return ResponseEntity.ok(userInfo);
    }
}
