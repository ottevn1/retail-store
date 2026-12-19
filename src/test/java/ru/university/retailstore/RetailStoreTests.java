package ru.university.retailstore;

import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;
import ru.university.retailstore.dto.*;
import ru.university.retailstore.exception.ApiException;
import ru.university.retailstore.model.*;
import ru.university.retailstore.repository.*;
import ru.university.retailstore.service.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class RetailStoreTests {
    @Autowired MockMvc mvc;
    @Autowired org.springframework.web.context.WebApplicationContext context;
    @Autowired org.springframework.security.crypto.password.PasswordEncoder passwords;
    @Autowired AuthService auth;
    @Autowired ObjectMapper mapper;
    @Autowired ProductService products;
    @Autowired SaleService sales;
    @Autowired AnalyticsService analytics;
    @Autowired ReportService reports;
    @Autowired ProductRepository productRepository;
    @Autowired ProductStockRepository stocks;
    @Autowired SaleRepository saleRepository;
    @Autowired SaleItemRepository items;
    @Autowired CategoryRepository categories;
    @Autowired SupplierRepository suppliers;
    @Autowired StoreRepository stores;
    @Autowired UserRepository users;
    @Autowired ProductPhotoRepository photos;
    @Autowired AuthSessionRepository sessions;

    Category category;
    Supplier supplier;
    Store first;
    Store second;
    User cashier;

    @BeforeEach
    void prepare() {
        sessions.deleteAll();
        photos.deleteAll();
        items.deleteAll();
        saleRepository.deleteAll();
        stocks.deleteAll();
        productRepository.deleteAll();
        categories.deleteAll();
        suppliers.deleteAll();
        stores.deleteAll();
        users.deleteAll();
        category = categories.save(Category.builder().name("Футболки").build());
        supplier = suppliers.save(Supplier.builder().name("Текстиль").build());
        first = stores.save(Store.builder().address("Первый магазин").build());
        second = stores.save(Store.builder().address("Второй магазин").build());
        cashier = users.save(User.builder().username("cashier").build());
        users.save(User.builder().username("test-admin").fullName("Администратор тестов").role(Role.ADMIN)
                .passwordHash(passwords.encode("Admin12345!")).build());
        String token = auth.login(new LoginRequest("test-admin", "Admin12345!")).accessToken();
        mvc = org.springframework.test.web.servlet.setup.MockMvcBuilders.webAppContextSetup(context)
                .apply(org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity())
                .defaultRequest(get("/").header("Authorization", "Bearer " + token)).build();
    }

    @Test
    void productFilters() throws Exception {
        var request = new ProductRequest("Футболка", category.getId(), supplier.getId(), 500, null,
                List.of(new StockRequest(first.getId(), 3), new StockRequest(second.getId(), 20)));
        mvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(request)))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.stockQuantity").value(23))
                .andExpect(jsonPath("$.stocks[0].lowStock").value(true));
        mvc.perform(get("/api/products").param("category", category.getId().toString())
                        .param("supplier", supplier.getId().toString()).param("lowStock", "true"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get("/api/products").param("category", "999999"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void rejectInvalidRequests() throws Exception {
        mvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
        var request = new SaleRequest(first.getId(), cashier.getId(), List.of(new SaleItemRequest(1L, -2)));
        mvc.perform(post("/api/sales").contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(request))).andExpect(status().isBadRequest());
        mvc.perform(get("/api/sales").param("from", "wrong")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/reports/revenue/export").param("format", "csv"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void saleReducesOnlySelectedStore() throws Exception {
        var product = addProduct("Футболка", 500, 10, 7);
        var request = new SaleRequest(first.getId(), cashier.getId(), List.of(new SaleItemRequest(product.id(), 3)));
        mvc.perform(post("/api/sales").contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(request)))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.items[0].priceAtSaleTime").value(500));
        assertEquals(7, stocks.findByProductIdAndStoreId(product.id(), first.getId()).orElseThrow().getQuantity());
        assertEquals(7, stocks.findByProductIdAndStoreId(product.id(), second.getId()).orElseThrow().getQuantity());
        assertEquals(14, productRepository.findById(product.id()).orElseThrow().getStockQuantity());
    }

    @Test
    void rollbackAllItems() throws Exception {
        var a = addProduct("Футболка", 500, 10, 7);
        var b = addProduct("Брюки", 1000, 1, 7);
        var request = new SaleRequest(first.getId(), cashier.getId(), List.of(
                new SaleItemRequest(a.id(), 3), new SaleItemRequest(b.id(), 2)));
        mvc.perform(post("/api/sales").contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(request))).andExpect(status().isConflict());
        assertEquals(10, stocks.findByProductIdAndStoreId(a.id(), first.getId()).orElseThrow().getQuantity());
        assertEquals(17, productRepository.findById(a.id()).orElseThrow().getStockQuantity());
        assertEquals(0, saleRepository.count());
        assertEquals(0, items.count());
    }

    @Test
    void repeatedProductCountsTogether() {
        var product = addProduct("Футболка", 500, 5, 0);
        var request = new SaleRequest(first.getId(), cashier.getId(), List.of(
                new SaleItemRequest(product.id(), 3), new SaleItemRequest(product.id(), 3)));
        assertThrows(ApiException.class, () -> sales.create(request));
        assertEquals(5, productRepository.findById(product.id()).orElseThrow().getStockQuantity());
        assertEquals(0, saleRepository.count());
    }

    @Test
    void cannotSellStockOfAnotherStore() {
        var product = addProduct("Футболка", 500, 0, 10);
        assertThrows(ApiException.class, () -> sell(product.id(), first.getId(), 1));
        assertEquals(10, productRepository.findById(product.id()).orElseThrow().getStockQuantity());
    }

    @Test
    void concurrentSales() throws Exception {
        var product = addProduct("Футболка", 500, 5, 0);
        var executor = Executors.newFixedThreadPool(2);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<Boolean>> results = new ArrayList<>();
        try {
            for (int i = 0; i < 2; i++) {
                results.add(executor.submit(() -> {
                    start.await();
                    try {
                        sell(product.id(), first.getId(), 4);
                        return true;
                    } catch (ApiException e) {
                        return false;
                    }
                }));
            }
            start.countDown();
            int success = 0;
            for (var result : results) {
                if (result.get(20, TimeUnit.SECONDS)) {
                    success++;
                }
            }
            assertEquals(1, success);
            assertEquals(1, productRepository.findById(product.id()).orElseThrow().getStockQuantity());
            assertEquals(1, saleRepository.count());
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void historyDatesAndPages() throws Exception {
        var product = addProduct("Футболка", 500, 10, 10);
        var old = sell(product.id(), first.getId(), 1);
        var entity = saleRepository.findById(old.id()).orElseThrow();
        entity.setSoldAt(LocalDate.now().minusMonths(2).atTime(12, 0));
        saleRepository.save(entity);
        sell(product.id(), first.getId(), 1);
        sell(product.id(), first.getId(), 1);
        sell(product.id(), second.getId(), 1);
        mvc.perform(get("/api/sales").param("storeId", first.getId().toString())
                        .param("from", LocalDate.now().toString()).param("to", LocalDate.now().toString())
                        .param("page", "1").param("size", "1"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.content.length()").value(1));
    }

    @Test
    void topProductsUsesSalePriceAndPeriod() {
        var a = addProduct("Футболка", 100, 30, 0);
        var b = addProduct("Брюки", 200, 30, 0);
        sell(a.id(), first.getId(), 5);
        sell(b.id(), first.getId(), 2);
        var old = sell(b.id(), first.getId(), 10);
        var oldEntity = saleRepository.findById(old.id()).orElseThrow();
        oldEntity.setSoldAt(LocalDate.now().minusMonths(2).atTime(12, 0));
        saleRepository.save(oldEntity);
        var changed = productRepository.findById(a.id()).orElseThrow();
        changed.setPrice(9000);
        productRepository.save(changed);
        var top = analytics.topProducts("month");
        assertEquals(a.id(), top.get(0).product().getId());
        assertEquals(0, new BigDecimal("500").compareTo(top.get(0).totalRevenue()));
        assertEquals(0, new BigDecimal("400").compareTo(top.get(1).totalRevenue()));
    }

    @Test
    void topContainsTenProducts() {
        for (int i = 1; i <= 12; i++) {
            var product = addProduct("Товар " + i, i * 100, 2, 0);
            sell(product.id(), first.getId(), 1);
        }
        var top = analytics.topProducts("month");
        assertEquals(10, top.size());
        assertEquals(0, new BigDecimal("1200").compareTo(top.get(0).totalRevenue()));
    }

    @Test
    void abcIncludesUnsoldProducts() {
        var a = addProduct("Куртка", 800, 2, 0);
        var b = addProduct("Брюки", 150, 2, 0);
        var c = addProduct("Футболка", 50, 2, 0);
        var d = addProduct("Без продаж", 100, 2, 0);
        sell(a.id(), first.getId(), 1);
        sell(b.id(), first.getId(), 1);
        sell(c.id(), first.getId(), 1);
        var result = analytics.abc();
        assertEquals(List.of("A", "B", "C", "C"), result.stream().map(AbcAnalysisDTO::abcClass).toList());
        assertEquals(d.id(), result.get(3).product().getId());
    }

    @Test
    void excelHasRevenueAndHeatmap() throws Exception {
        var product = addProduct("Футболка", 500, 10, 10);
        sell(product.id(), first.getId(), 3);
        sell(product.id(), second.getId(), 2);
        LocalDate date = LocalDate.now();
        byte[] bytes = mvc.perform(get("/api/reports/revenue/export").param("format", "xlsx")
                        .param("from", date.toString()).param("to", date.toString())
                        .param("storeId", first.getId().toString()))
                .andExpect(status().isOk()).andExpect(header().string("Content-Disposition", "attachment; filename=revenue.xlsx"))
                .andReturn().getResponse().getContentAsByteArray();
        try (XSSFWorkbook workbook = new XSSFWorkbook(new ByteArrayInputStream(bytes))) {
            assertEquals(2, workbook.getNumberOfSheets());
            assertEquals(1500, workbook.getSheet("Выручка").getRow(1).getCell(3).getNumericCellValue());
            assertEquals(1500, workbook.getSheet("Выручка").getRow(2).getCell(3).getNumericCellValue());
            assertEquals(1500, workbook.getSheet("Тепловая карта").getRow(1).getCell(1).getNumericCellValue());
            assertEquals(1, workbook.getSheet("Тепловая карта").getSheetConditionalFormatting().getNumConditionalFormattings());
            assertNull(workbook.getProperties().getCoreProperties().getDescription());
        }
    }

    @Test
    void emptyAnalyticsAndReport() throws Exception {
        addProduct("Без продаж", 500, 0, 0);
        assertTrue(analytics.topProducts("month").isEmpty());
        assertEquals("C", analytics.abc().get(0).abcClass());
        try (XSSFWorkbook workbook = new XSSFWorkbook(new ByteArrayInputStream(reports.revenue(null, null, null)))) {
            assertEquals(0, workbook.getSheet("Выручка").getRow(1).getCell(3).getNumericCellValue());
        }
    }

    private ProductResponse addProduct(String title, int price, int a, int b) {
        return products.create(new ProductRequest(title, category.getId(), supplier.getId(), price, null,
                List.of(new StockRequest(first.getId(), a), new StockRequest(second.getId(), b))));
    }

    private SaleResponse sell(Long productId, Long storeId, int quantity) {
        return sales.create(new SaleRequest(storeId, cashier.getId(), List.of(new SaleItemRequest(productId, quantity))));
    }
}
