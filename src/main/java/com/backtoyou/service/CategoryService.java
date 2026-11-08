package com.backtoyou.service;

import com.backtoyou.model.domain.Category;
import com.backtoyou.model.dto.CategoryRequest;
import com.backtoyou.model.dto.CategoryResponse;
import com.backtoyou.model.exception.BusinessRuleException;
import com.backtoyou.model.exception.ResourceNotFoundException;
import com.backtoyou.repository.CategoryRepository;
import com.backtoyou.repository.ReportRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {
    private final CategoryRepository categoryRepository;
    private final ReportRepository reportRepository;

    @Transactional(readOnly = true)
    public List<CategoryResponse> findAll() {
        return categoryRepository.findAllByOrderByNameAsc().stream()
                .map(CategoryResponse::from)
                .toList();
    }

    @Transactional
    public CategoryResponse create(CategoryRequest request) {
        String name = request.name().trim();

        if (categoryRepository.existsByNameIgnoreCase(name)) {
            throw new BusinessRuleException("Category already exists: " + name);
        }

        Category category = new Category();
        category.setName(name);

        return CategoryResponse.from(categoryRepository.save(category));
    }

    @Transactional
    public CategoryResponse update(Long id, CategoryRequest request) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found: " + id));

        String name = request.name().trim();

        if (categoryRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw new BusinessRuleException("Category already exists: " + name);
        }

        category.setName(name);

        return CategoryResponse.from(category);
    }

    @Transactional
    public void delete(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found: " + id));

        if (reportRepository.existsByCategoryId(id)) {
            throw new BusinessRuleException("Category is used by existing reports and cannot be deleted");
        }

        categoryRepository.delete(category);
    }
}