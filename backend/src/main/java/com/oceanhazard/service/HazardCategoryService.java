package com.oceanhazard.service;

import com.oceanhazard.dto.CategoryDto;
import com.oceanhazard.entity.HazardCategory;
import com.oceanhazard.exception.BadRequestException;
import com.oceanhazard.exception.ResourceNotFoundException;
import com.oceanhazard.repository.HazardCategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class HazardCategoryService {

    private final HazardCategoryRepository categoryRepository;

    public List<CategoryDto.CategoryResponse> getActiveCategories() {
        return categoryRepository.findByIsActiveTrue().stream().map(this::mapToResponse).toList();
    }

    public List<CategoryDto.CategoryResponse> getAllCategories() {
        return categoryRepository.findAll().stream().map(this::mapToResponse).toList();
    }

    @Transactional
    public CategoryDto.CategoryResponse createCategory(CategoryDto.CreateRequest request) {
        if (categoryRepository.existsByName(request.getName())) {
            throw new BadRequestException("Category with this name already exists.");
        }
        HazardCategory category = new HazardCategory();
        category.setName(request.getName());
        category.setDescription(request.getDescription());
        category.setIcon(request.getIcon());
        category.setSeverityLevel(request.getSeverityLevel());
        return mapToResponse(categoryRepository.save(category));
    }

    @Transactional
    public CategoryDto.CategoryResponse updateCategory(Long id, CategoryDto.CreateRequest request) {
        HazardCategory category = findById(id);
        if (request.getName() != null) category.setName(request.getName());
        if (request.getDescription() != null) category.setDescription(request.getDescription());
        if (request.getIcon() != null) category.setIcon(request.getIcon());
        if (request.getSeverityLevel() != null) category.setSeverityLevel(request.getSeverityLevel());
        return mapToResponse(categoryRepository.save(category));
    }

    @Transactional
    public CategoryDto.CategoryResponse toggleStatus(Long id) {
        HazardCategory category = findById(id);
        category.setActive(!category.isActive());
        return mapToResponse(categoryRepository.save(category));
    }

    @Transactional
    public void deleteCategory(Long id) {
        categoryRepository.delete(findById(id));
    }

    private HazardCategory findById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));
    }

    public CategoryDto.CategoryResponse mapToResponse(HazardCategory c) {
        CategoryDto.CategoryResponse response = new CategoryDto.CategoryResponse();
        response.setId(c.getId());
        response.setName(c.getName());
        response.setDescription(c.getDescription());
        response.setIcon(c.getIcon());
        response.setSeverityLevel(c.getSeverityLevel());
        response.setActive(c.isActive());
        return response;
    }
}
