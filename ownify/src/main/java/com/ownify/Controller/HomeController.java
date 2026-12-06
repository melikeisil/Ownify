package com.ownify.Controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriUtils;

import java.nio.charset.StandardCharsets;

/**
 * Page routes. The UI is plain static HTML (no template engine), so every
 * route forwards or redirects to a file in src/main/resources/static.
 */
@Controller
public class HomeController {

    @GetMapping("/")
    public String home() {
        return "forward:/index.html";
    }

    @GetMapping("/shop")
    public String shop() {
        return "forward:/shopPage.html";
    }

    @GetMapping("/search")
    public String search(@RequestParam(defaultValue = "") String q) {
        return "redirect:/shopPage.html?search=" + UriUtils.encodeQueryParam(q.trim(), StandardCharsets.UTF_8);
    }

    @GetMapping("/category/{id}")
    public String categoryProducts(@PathVariable Long id) {
        return "redirect:/shopPage.html?categoryId=" + id;
    }

    @GetMapping("/product/{id}")
    public String productDetail(@PathVariable Long id) {
        return "redirect:/productDetail.html?id=" + id;
    }

    @GetMapping("/about")
    public String about() {
        return "forward:/aboutUs.html";
    }

    @GetMapping("/faqs")
    public String faqs() {
        return "forward:/faqs.html";
    }

    @GetMapping("/customer-support")
    public String customerSupport() {
        return "forward:/customerSupport.html";
    }
}
