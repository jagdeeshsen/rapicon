package com.example.rapicon.MaterialSupply.Controller;

import com.example.rapicon.MaterialSupply.DTO.CategoryRequest;
import com.example.rapicon.MaterialSupply.Entity.Category;
import com.example.rapicon.MaterialSupply.Service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @PostMapping("/category")
    public ResponseEntity<?> createCategory(@RequestBody CategoryRequest request){
        try{
            categoryService.createCategory(request);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(Map.of("message", "Category is created successfully"));
        }catch (RuntimeException e){
            throw new RuntimeException("Failed to create category for material products"+e.getMessage());
        }
    }

    @PutMapping("/category/update/{id}")
    public ResponseEntity<Category> updateCategory(@PathVariable("id") Integer id, @RequestBody String name){
        try{
            Category category = categoryService.updateCategory(id, name);
            return ResponseEntity.ok(category);
        }catch (RuntimeException e){
            throw new RuntimeException(e.getMessage());
        }
    }

    @DeleteMapping("/delete/{id}/category")
    public ResponseEntity<?> deleteCategory(@PathVariable("id") Integer id){
        try{
            return ResponseEntity.ok(categoryService.getCategoryById(id));
        }catch (RuntimeException e){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Failed to delete material product category"));
        }
    }

    @GetMapping("/categories")
    public ResponseEntity<List<Category>> getCategory(){
        return ResponseEntity.ok(categoryService.getAllCategory());
    }

}
