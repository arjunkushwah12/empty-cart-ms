package com.emptycart.product_service.service;

import com.emptycart.platform.commons.exception.BadRequestException;
import com.emptycart.platform.commons.exception.ConflictException;
import com.emptycart.platform.commons.exception.NotFoundException;
import com.emptycart.product_service.domain.Category;
import com.emptycart.product_service.dto.CategoryRequest;
import com.emptycart.product_service.dto.CategoryResponse;
import com.emptycart.product_service.repository.CategoryRepository;
import com.emptycart.product_service.repository.ProductRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class CategoryService {

    private final CategoryRepository categories;
    private final ProductRepository products;

    public CategoryService(CategoryRepository categories, ProductRepository products) {
        this.categories = categories;
        this.products = products;
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> tree() {
        Map<Long, List<Category>> byParent = new HashMap<>();
        List<Category> roots = new ArrayList<>();
        for(Category c : categories.findAll(Sort.by("name"))){
            if(c.getParent() == null)
            {
                roots.add(c);
            }
            else
            {
                Long parentId = c.getParent().getId();
                List<Category> childList = byParent.get(parentId);
                if (childList == null) {
                    childList = new ArrayList<>();
                }
                childList.add(c);
                byParent.put(parentId, childList);
                //byParent.computeIfAbsent(c.getParent().getId(), k -> new ArrayList<>()).add(c);
            }
        }

        return roots.stream()
                .map(r -> build(r,byParent)).toList();
    }

    @Transactional(readOnly = true)
    public CategoryResponse get(Long id)
    {
        Category c = find(id);
        List<CategoryResponse> kids = c.getChildren().stream()
                .map(ch -> CategoryResponse.of(ch,List.of())).toList();
        return CategoryResponse.of(c, kids);
    }

    @Transactional
    public CategoryResponse create(CategoryRequest req) {
        Category parent = req.parentId() == null ? null : find(req.parentId());
        String slug = slugify(req.name());
        if(categories.existsBySlug(slug)) {
            throw new ConflictException("Category already exists: " + slug);
        }
        Category c = categories.save(new Category(req.name().trim(), req.description(),slug, parent));
        c.setPath((parent == null ? "/" : parent.getPath()) + c.getId() + "/");
        return CategoryResponse.of(c, List .of());
    }

    @Transactional
    @CacheEvict(value = "categoryTree", allEntries = true)
    public CategoryResponse update(Long id,CategoryRequest req) {
        Category category = find(id);
        Long currentParent =  category.getParent() == null ? null : category.getParent().getId();
        if(!Objects.equals(currentParent,req.parentId())) {
            throw new BadRequestException("Moving a category is not supported yet");
        }
        category.setName(req.name().trim());
        category.setDescription(req.description());
        return CategoryResponse.of(category, List.of());
    }

    public void delete(Long id) {
        Category category = find(id);
        if(categories.existsByParentId(id)){
            throw  new ConflictException(" Category has sub-categories");
        }
        if(products.existsByCategoryId(id)){
            throw  new ConflictException(" Category has Products");
        }

        categories.delete(category);
    }

    private CategoryResponse build(Category category, Map<Long,List<Category>> byParent) {
        List<CategoryResponse> kids = byParent.getOrDefault(category.getId(), List.of()).stream()
                .map(category2 -> build(category2,byParent)).toList();
        return CategoryResponse.of(category, kids);
    }

    private Category find(Long id) {
        return categories.findById(id)
                .orElseThrow(() -> new NotFoundException("Category not found: " +id));
    }

    private static String slugify(String name) {
        String slug =
                name
                .trim()
                .toLowerCase()
                        .replaceAll("[^a-z0-9]+","-").replaceAll("^-|-$","");
        if(slug.isEmpty()){
            throw new BadRequestException("Category name must contain letters or digits");
        }
        return slug;
    }
}
