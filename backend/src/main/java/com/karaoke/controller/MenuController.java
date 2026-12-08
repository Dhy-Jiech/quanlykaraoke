package com.karaoke.controller;

import com.karaoke.dto.response.ApiResponse;
import com.karaoke.entity.MenuCategory;
import com.karaoke.entity.MenuItem;
import com.karaoke.repository.MenuCategoryRepository;
import com.karaoke.repository.MenuItemRepository;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/menu")
@RequiredArgsConstructor
@Tag(name = "Menu", description = "Food and beverage menu management")
@SecurityRequirement(name = "Bearer Authentication")
public class MenuController {

    private final MenuCategoryRepository menuCategoryRepository;
    private final MenuItemRepository menuItemRepository;

    @GetMapping("/categories")
    public ResponseEntity<ApiResponse<List<MenuCategory>>> getCategories(
            @RequestParam(required = false) Boolean activeOnly) {
        List<MenuCategory> categories;
        if (Boolean.TRUE.equals(activeOnly)) {
            categories = menuCategoryRepository.findByIsActiveOrderBySortOrder(true);
        } else {
            categories = menuCategoryRepository.findAll();
        }
        return ResponseEntity.ok(ApiResponse.ok(categories));
    }

    @GetMapping("/items")
    public ResponseEntity<ApiResponse<List<MenuItem>>> getItems(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Boolean availableOnly) {
        List<MenuItem> items;
        if (categoryId != null && availableOnly != null) {
            items = menuItemRepository.findByCategoryIdAndIsAvailable(categoryId, availableOnly);
        } else if (categoryId != null) {
            items = menuItemRepository.findByCategoryId(categoryId);
        } else if (availableOnly != null) {
            items = menuItemRepository.findByIsAvailable(availableOnly);
        } else {
            items = menuItemRepository.findAll();
        }
        return ResponseEntity.ok(ApiResponse.ok(items));
    }
}
