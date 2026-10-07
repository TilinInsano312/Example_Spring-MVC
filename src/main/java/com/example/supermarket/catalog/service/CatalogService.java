package com.example.supermarket.catalog.service;

import com.example.supermarket.catalog.dto.CategoryRequest;
import com.example.supermarket.catalog.dto.CategoryResponse;
import com.example.supermarket.catalog.dto.ProductPage;
import com.example.supermarket.catalog.dto.ProductRequest;
import com.example.supermarket.catalog.dto.ProductResponse;
import com.example.supermarket.catalog.dto.StockRequest;
import com.example.supermarket.catalog.mapper.CategoryMapper;
import com.example.supermarket.catalog.mapper.ProductMapper;
import com.example.supermarket.catalog.model.Category;
import com.example.supermarket.catalog.model.Product;
import com.example.supermarket.catalog.repository.CategoryRepository;
import com.example.supermarket.catalog.repository.ProductRepository;

import com.example.supermarket.shared.ApiException;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CatalogService {
    private final CategoryRepository categories;
    private final ProductRepository products;
    private final CategoryMapper categoryMapper;
    private final ProductMapper productMapper;

    public CatalogService(CategoryRepository categories, ProductRepository products,
                          CategoryMapper categoryMapper, ProductMapper productMapper) {
        this.categories = categories; this.products = products;
        this.categoryMapper = categoryMapper; this.productMapper = productMapper;
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> categories() {
        return categories.findAll(Sort.by("name")).stream().map(categoryMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public CategoryResponse category(Integer id) { return categoryMapper.toResponse(requireCategory(id)); }

    @Transactional
    public CategoryResponse createCategory(CategoryRequest request) {
        String name = request.name().trim();
        if (categories.existsByNameIgnoreCase(name)) throw conflict("CATEGORY_EXISTS", "La categoría ya existe");
        return categoryMapper.toResponse(categories.save(new Category(name)));
    }

    @Transactional
    public CategoryResponse updateCategory(Integer id, CategoryRequest request) {
        Category category = requireCategory(id);
        String name = request.name().trim();
        if (!category.getName().equalsIgnoreCase(name) && categories.existsByNameIgnoreCase(name))
            throw conflict("CATEGORY_EXISTS", "La categoría ya existe");
        category.setName(name);
        return categoryMapper.toResponse(category);
    }

    @Transactional
    public void deleteCategory(Integer id) {
        Category category = requireCategory(id);
        if (products.existsByCategoryId(id)) throw conflict("CATEGORY_IN_USE", "La categoría tiene productos");
        categories.delete(category);
    }

    @Transactional(readOnly = true)
    public ProductPage products(Integer categoryId, int page, int size) {
        var pageable = PageRequest.of(page, size, Sort.by("name"));
        Page<Product> result = categoryId == null
            ? products.findByActiveTrue(pageable)
            : products.findByActiveTrueAndCategoryId(categoryId, pageable);
        return new ProductPage(result.map(productMapper::toResponse).getContent(),
            result.getNumber(), result.getSize(), result.getTotalElements(), result.getTotalPages());
    }

    @Transactional(readOnly = true)
    public ProductResponse product(Integer id) {
        return productMapper.toResponse(products.findByIdAndActiveTrue(id)
            .orElseThrow(() -> missing("PRODUCT_NOT_FOUND", "Producto no encontrado")));
    }

    @Transactional
    public ProductResponse createProduct(ProductRequest request) {
        validatePrice(request.price());
        Product product = new Product(requireCategory(request.categoryId()), request.name().trim(),
            request.description(), request.price(), request.stock());
        return productMapper.toResponse(products.save(product));
    }

    @Transactional
    public ProductResponse updateProduct(Integer id, ProductRequest request) {
        validatePrice(request.price());
        Product product = requireProduct(id);
        product.update(requireCategory(request.categoryId()), request.name().trim(), request.description(), request.price());
        product.setStock(request.stock());
        return productMapper.toResponse(product);
    }

    @Transactional
    public ProductResponse updateStock(Integer id, StockRequest request) {
        Product product = requireProduct(id);
        product.setStock(request.stock());
        return productMapper.toResponse(product);
    }

    @Transactional
    public void deactivateProduct(Integer id) { requireProduct(id).deactivate(); }

    private Category requireCategory(Integer id) {
        return categories.findById(id).orElseThrow(() -> missing("CATEGORY_NOT_FOUND", "Categoría no encontrada"));
    }
    private Product requireProduct(Integer id) {
        return products.findById(id).orElseThrow(() -> missing("PRODUCT_NOT_FOUND", "Producto no encontrado"));
    }
    private ApiException missing(String code, String message) { return new ApiException(HttpStatus.NOT_FOUND, code, message); }
    private ApiException conflict(String code, String message) { return new ApiException(HttpStatus.CONFLICT, code, message); }
    private void validatePrice(Float price) {
        if (price == null || !Float.isFinite(price) || price <= 0f)
            throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_PRICE", "El precio debe ser positivo y finito");
    }
}
