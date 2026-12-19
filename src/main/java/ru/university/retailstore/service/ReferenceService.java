package ru.university.retailstore.service;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.university.retailstore.dto.*;
import ru.university.retailstore.exception.ApiException;
import ru.university.retailstore.model.*;
import ru.university.retailstore.repository.*;

@Service @RequiredArgsConstructor @Transactional(readOnly = true)
public class ReferenceService {
    private final CategoryRepository categories;
    private final SupplierRepository suppliers;
    private final StoreRepository stores;
    private final ProductRepository products;
    private final ProductStockRepository stocks;
    private final SaleRepository sales;
    public List<Category> categories() { return categories.findAll(Sort.by("id")); }
    public Category category(Long id) { return categories.findById(id).orElseThrow(() -> missing("Категория")); }
    @Transactional public Category createCategory(CategoryRequest request) {
        return categories.save(Category.builder().name(request.name().strip()).build());
    }
    @Transactional public Category updateCategory(Long id, CategoryRequest request) {
        Category value = category(id); value.setName(request.name().strip()); return value;
    }
    @Transactional public void deleteCategory(Long id) {
        Category value = category(id);
        if (products.existsByCategoryId(id)) conflict("Категория используется товарами");
        categories.delete(value);
    }
    public List<Supplier> suppliers() { return suppliers.findAll(Sort.by("id")); }
    public Supplier supplier(Long id) { return suppliers.findById(id).orElseThrow(() -> missing("Поставщик")); }
    @Transactional public Supplier createSupplier(SupplierRequest request) {
        return suppliers.save(Supplier.builder().name(request.name().strip()).contactInfo(request.contactInfo()).build());
    }
    @Transactional public Supplier updateSupplier(Long id, SupplierRequest request) {
        Supplier value = supplier(id); value.setName(request.name().strip()); value.setContactInfo(request.contactInfo()); return value;
    }
    @Transactional public void deleteSupplier(Long id) {
        Supplier value = supplier(id);
        if (products.existsBySupplierId(id)) conflict("Поставщик используется товарами");
        suppliers.delete(value);
    }
    public List<Store> stores() { return stores.findAll(Sort.by("id")); }
    public Store store(Long id) { return stores.findById(id).orElseThrow(() -> missing("Магазин")); }
    @Transactional public Store createStore(StoreRequest request) { return stores.save(Store.builder().address(request.address().strip()).build()); }
    @Transactional public Store updateStore(Long id, StoreRequest request) {
        Store value = store(id); value.setAddress(request.address().strip()); return value;
    }
    @Transactional public void deleteStore(Long id) {
        Store value = store(id);
        if (sales.existsByStoreId(id) || stocks.existsByStoreIdAndQuantityGreaterThan(id, 0)) {
            conflict("У магазина есть продажи или ненулевые остатки");
        }
        stocks.deleteByStoreId(id); stores.delete(value);
    }
    private ApiException missing(String name) { return new ApiException(HttpStatus.NOT_FOUND, name + ": запись не найдена"); }
    private void conflict(String text) { throw new ApiException(HttpStatus.CONFLICT, text); }
}
