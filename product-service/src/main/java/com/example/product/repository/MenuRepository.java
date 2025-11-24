package com.example.product.repository;

import com.example.product.model.Menu;
import com.example.product.model.MenuCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MenuRepository extends JpaRepository<Menu, Long> {

    // 메뉴 코드로 조회
    Optional<Menu> findByMenuCode(String menuCode);

    // 카테고리별 조회
    List<Menu> findByCategory(MenuCategory category);

    // 판매 가능한 메뉴만 조회
    List<Menu> findByAvailableTrue();

    // 카테고리별 판매 가능한 메뉴 조회
    List<Menu> findByCategoryAndAvailableTrue(MenuCategory category);

    // 메뉴명으로 검색 (LIKE)
    List<Menu> findByNameContaining(String name);

    // 가격 범위로 검색
    List<Menu> findByPriceBetween(Integer minPrice, Integer maxPrice);
}