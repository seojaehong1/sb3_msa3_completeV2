package com.example.product.controller;

import com.example.product.model.Menu;
import com.example.product.model.MenuCategory;
import com.example.product.service.MenuService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/menus")
@RequiredArgsConstructor
public class MenuController {

    private final MenuService menuService;

    /**
     * 전체 메뉴 조회
     * GET /api/menus
     */
    @GetMapping
    public ResponseEntity<List<Menu>> getAllMenus() {
        return ResponseEntity.ok(menuService.getAllMenus());
    }

    /**
     * 판매 가능한 메뉴만 조회
     * GET /api/menus/available
     */
    @GetMapping("/available")
    public ResponseEntity<List<Menu>> getAvailableMenus() {
        return ResponseEntity.ok(menuService.getAvailableMenus());
    }

    /**
     * ID로 메뉴 조회
     * GET /api/menus/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<Menu> getMenuById(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(menuService.getMenuById(id));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * 메뉴 코드로 조회
     * GET /api/menus/code/{menuCode}
     */
    @GetMapping("/code/{menuCode}")
    public ResponseEntity<Menu> getMenuByCode(@PathVariable String menuCode) {
        try {
            return ResponseEntity.ok(menuService.getMenuByCode(menuCode));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * 카테고리별 메뉴 조회
     * GET /api/menus/category/{category}
     * 예: /api/menus/category/COFFEE
     */
    @GetMapping("/category/{category}")
    public ResponseEntity<List<Menu>> getMenusByCategory(@PathVariable MenuCategory category) {
        return ResponseEntity.ok(menuService.getMenusByCategory(category));
    }

    /**
     * 메뉴명으로 검색
     * GET /api/menus/search?name=아메리카노
     */
    @GetMapping("/search")
    public ResponseEntity<List<Menu>> searchMenus(@RequestParam String name) {
        return ResponseEntity.ok(menuService.searchMenusByName(name));
    }

    /**
     * 가격 범위로 검색
     * GET /api/menus/price?min=2000&max=4000
     */
    @GetMapping("/price")
    public ResponseEntity<List<Menu>> getMenusByPriceRange(
            @RequestParam Integer min,
            @RequestParam Integer max) {
        return ResponseEntity.ok(menuService.getMenusByPriceRange(min, max));
    }

    /**
     * 메뉴 생성 (관리자용)
     * POST /api/menus
     */
    @PostMapping
    public ResponseEntity<Menu> createMenu(@RequestBody Menu menu) {
        try {
            Menu created = menuService.createMenu(menu);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * 메뉴 수정 (관리자용)
     * PUT /api/menus/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<Menu> updateMenu(
            @PathVariable Long id,
            @RequestBody Menu menu) {
        try {
            Menu updated = menuService.updateMenu(id, menu);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * 메뉴 판매 상태 변경 (관리자용)
     * PATCH /api/menus/{id}/availability?available=true
     */
    @PatchMapping("/{id}/availability")
    public ResponseEntity<Menu> updateAvailability(
            @PathVariable Long id,
            @RequestParam Boolean available) {
        try {
            Menu updated = menuService.updateAvailability(id, available);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * 메뉴 재고 조정 (관리자용)
     * PATCH /api/menus/{id}/stock?quantity=10&type=increase
     */
    @PatchMapping("/{id}/stock")
    public ResponseEntity<Void> updateStock(
            @PathVariable Long id,
            @RequestParam Integer quantity,
            @RequestParam String type) {
        try {
            if ("increase".equals(type)) {
                menuService.increaseStock(id, quantity);
            } else if ("decrease".equals(type)) {
                menuService.decreaseStock(id, quantity);
            } else {
                return ResponseEntity.badRequest().build();
            }
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * 메뉴 삭제 (관리자용)
     * DELETE /api/menus/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMenu(@PathVariable Long id) {
        try {
            menuService.deleteMenu(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
}