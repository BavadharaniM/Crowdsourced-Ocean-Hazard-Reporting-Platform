package com.oceanhazard.repository;

import com.oceanhazard.entity.HazardCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HazardCategoryRepository extends JpaRepository<HazardCategory, Long> {
    List<HazardCategory> findByIsActiveTrue();
    boolean existsByName(String name);
}
