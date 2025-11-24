package com.example.product.service;

import com.example.product.model.Menu;
import com.example.product.model.MenuCategory;
import com.example.product.repository.MenuRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MenuService {

    private final MenuRepository menuRepository;

    // 전체 메뉴 조회
    public List<Menu> getAllMenus() {
        return menuRepository.findAll();
    }

    // 판매 가능한 메뉴만 조회
    public List<Menu> getAvailableMenus() {
        return menuRepository.findByAvailableTrue();
    }

    // ID로 메뉴 조회
    public Menu getMenuById(Long id) {
        return menuRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("메뉴를 찾을 수 없습니다. ID: " + id));
    }

    // 메뉴 코드로 조회
    public Menu getMenuByCode(String menuCode) {
        return menuRepository.findByMenuCode(menuCode)
                .orElseThrow(() -> new RuntimeException("메뉴를 찾을 수 없습니다. 코드: " + menuCode));
    }

    // 카테고리별 메뉴 조회
    public List<Menu> getMenusByCategory(MenuCategory category) {
        return menuRepository.findByCategoryAndAvailableTrue(category);
    }

    // 메뉴명으로 검색
    public List<Menu> searchMenusByName(String name) {
        return menuRepository.findByNameContaining(name);
    }

    // 가격 범위로 검색
    public List<Menu> getMenusByPriceRange(Integer minPrice, Integer maxPrice) {
        return menuRepository.findByPriceBetween(minPrice, maxPrice);
    }

    // 메뉴 생성
    @Transactional
    public Menu createMenu(Menu menu) {
        // 메뉴 코드 중복 체크
        if (menuRepository.findByMenuCode(menu.getMenuCode()).isPresent()) {
            throw new RuntimeException("이미 존재하는 메뉴 코드입니다: " + menu.getMenuCode());
        }
        return menuRepository.save(menu);
    }

    // 메뉴 수정
    @Transactional
    public Menu updateMenu(Long id, Menu menuDetails) {
        Menu menu = getMenuById(id);

        menu.setName(menuDetails.getName());
        menu.setCategory(menuDetails.getCategory());
        menu.setPrice(menuDetails.getPrice());
        menu.setCapacity(menuDetails.getCapacity());
        menu.setAllergyInfo(menuDetails.getAllergyInfo());
        menu.setDescription(menuDetails.getDescription());
        menu.setStock(menuDetails.getStock());
        menu.setTemperature(menuDetails.getTemperature());
        menu.setAvailable(menuDetails.getAvailable());
        menu.setPreparationTime(menuDetails.getPreparationTime());

        return menuRepository.save(menu);
    }

    // 메뉴 재고 감소
    @Transactional
    public void decreaseStock(Long menuId, Integer quantity) {
        Menu menu = getMenuById(menuId);

        if (menu.getStock() < quantity) {
            throw new RuntimeException("재고가 부족합니다. 메뉴: " + menu.getName() + ", 현재 재고: " + menu.getStock());
        }

        menu.setStock(menu.getStock() - quantity);

        // 재고가 0이면 판매 중지
        if (menu.getStock() == 0) {
            menu.setAvailable(false);
        }

        menuRepository.save(menu);
    }

    // 메뉴 재고 증가
    @Transactional
    public void increaseStock(Long menuId, Integer quantity) {
        Menu menu = getMenuById(menuId);
        menu.setStock(menu.getStock() + quantity);

        // 재고가 생기면 판매 가능으로 변경
        if (menu.getStock() > 0 && !menu.getAvailable()) {
            menu.setAvailable(true);
        }

        menuRepository.save(menu);
    }

    // 메뉴 판매 상태 변경
    @Transactional
    public Menu updateAvailability(Long id, Boolean available) {
        Menu menu = getMenuById(id);
        menu.setAvailable(available);
        return menuRepository.save(menu);
    }

    // 메뉴 삭제
    @Transactional
    public void deleteMenu(Long id) {
        Menu menu = getMenuById(id);
        menuRepository.delete(menu);
    }
}