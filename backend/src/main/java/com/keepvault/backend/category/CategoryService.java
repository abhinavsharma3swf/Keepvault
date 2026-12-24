package com.keepvault.backend.category;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public List<Category> findAll() {
        return categoryRepository.findAll();
    }

    public Category findById(UUID id) {
        return categoryRepository.findById(id)
                .orElseThrow(()-> new NoSuchElementException("Category not found"));
    }

    public Category findByName(String name) {
        return categoryRepository.findByName(name)
                .orElseThrow(()-> new NoSuchElementException("Category not found"));
    }

    public Category create(String submitName) {
        return categoryRepository.create(submitName.strip());
    }

    public Category update(UUID id, String submitName) {
        return categoryRepository.update(id, submitName.strip())
                .orElseThrow(()-> new NoSuchElementException("Category not found to make an update"));
    }

    public void delete(UUID id) {
        if(!categoryRepository.delete(id)){
            throw new NoSuchElementException("Category not found to delete");
        }
    }
}
