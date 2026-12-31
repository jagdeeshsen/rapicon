package com.example.rapicon.MaterialSupply.Service;

import com.example.rapicon.CustomExceptions.ResourceNotFoundException;
import com.example.rapicon.MaterialSupply.DTO.CategoryRequest;
import com.example.rapicon.MaterialSupply.Entity.Category;
import com.example.rapicon.MaterialSupply.Repository.CategoryRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepo categoryRepo;

    public void createCategory(CategoryRequest request){
        Category ctg = new Category();

        if(request.getName() == null || request.getName().isEmpty()){
            throw new RuntimeException("Category is required");
        }

        if(categoryRepo.existsByName(request.getName())){
            throw new RuntimeException("Category already exists with name: " + request.getName());
        }

        ctg.setName(request.getName());
        ctg.setCategoryCode(request.getCategoryCode());
        categoryRepo.save(ctg);
    }

    public Category getCategoryById(Integer id){
        return categoryRepo.findById(id)
                .orElseThrow( () -> new ResourceNotFoundException("Category not found with this id: " + id));
    }

    public Category updateCategory(Integer id, String name){
        Category ctg = getCategoryById(id);

        ctg.setName(name);
        return categoryRepo.save(ctg);
    }

    public String deleteCategoryById(Integer id){
        categoryRepo.deleteById(id);
        return "Category is deleted successfully";
    }

    public List<Category> getAllCategory(){
        return categoryRepo.findAll();
    }

}
