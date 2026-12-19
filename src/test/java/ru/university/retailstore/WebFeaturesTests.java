package ru.university.retailstore;

import java.awt.image.BufferedImage;
import jakarta.servlet.http.Cookie;
import java.nio.charset.StandardCharsets;
import java.io.ByteArrayOutputStream;
import java.time.Instant;
import java.util.*;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.*;
import tools.jackson.databind.*;
import ru.university.retailstore.model.*;
import ru.university.retailstore.repository.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class WebFeaturesTests {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @Autowired PasswordEncoder passwords;
    @Autowired UserRepository users;
    @Autowired AuthSessionRepository sessions;
    @Autowired ProductPhotoRepository photos;
    @Autowired SaleItemRepository items;
    @Autowired SaleRepository sales;
    @Autowired ProductStockRepository stocks;
    @Autowired ProductRepository products;
    @Autowired CategoryRepository categories;
    @Autowired SupplierRepository suppliers;
    @Autowired StoreRepository stores;
    User admin, cashier;
    Category category;
    Supplier supplier;
    Store store, second;
    String token;

    @BeforeEach void prepare() throws Exception {
        sessions.deleteAll(); photos.deleteAll(); items.deleteAll(); sales.deleteAll(); stocks.deleteAll();
        products.deleteAll(); categories.deleteAll(); suppliers.deleteAll(); stores.deleteAll(); users.deleteAll();
        admin = users.save(User.builder().username("admin").fullName("Администратор").role(Role.ADMIN)
                .passwordHash(passwords.encode("Admin12345!")).build());
        cashier = users.save(User.builder().username("cashier").fullName("Кассир").role(Role.CASHIER)
                .passwordHash(passwords.encode("Cashier12345!")).build());
        category = categories.save(Category.builder().name("Одежда").build());
        supplier = suppliers.save(Supplier.builder().name("Поставщик").build());
        store = stores.save(Store.builder().address("Первый магазин").build());
        second = stores.save(Store.builder().address("Второй магазин").build());
        token = login("admin", "Admin12345!").get("accessToken").asString();
    }

    @Test void publicSwaggerAndProtectedApi() throws Exception {
        mvc.perform(get("/")).andExpect(status().is3xxRedirection());
        mvc.perform(get("/swagger-ui/index.html")).andExpect(status().isOk());
        mvc.perform(get("/v3/api-docs")).andExpect(status().isOk());
        mvc.perform(get("/api/products")).andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Требуется вход в систему"));
        mvc.perform(get("/api/products").header("Authorization", "Bearer invalid"))
                .andExpect(status().isUnauthorized());
    }

    @Test void browserLoginCatalogRefreshLogoutWithoutAuthorize() throws Exception {
        var loggedIn = mvc.perform(json(post("/api/auth/login"), Map.of("username", "admin", "password", "Admin12345!")))
                .andExpect(status().isOk()).andReturn();
        Cookie access = cookie(loggedIn, "access_token");
        Cookie refresh = cookie(loggedIn, "refresh_token");
        assertTrue(loggedIn.getResponse().getHeaders("Set-Cookie").stream()
                .allMatch(h -> h.contains("HttpOnly") && h.contains("SameSite=Strict")));
        mvc.perform(get("/api/auth/info").cookie(access)).andExpect(status().isOk());
        mvc.perform(get("/api/products").cookie(access)).andExpect(status().isOk());
        var rotated = mvc.perform(post("/api/auth/refresh").cookie(refresh))
                .andExpect(status().isOk()).andReturn();
        mvc.perform(get("/api/products").cookie(access)).andExpect(status().isUnauthorized());
        Cookie newAccess = cookie(rotated, "access_token");
        mvc.perform(get("/api/products").cookie(newAccess)).andExpect(status().isOk());
        var logout = mvc.perform(post("/api/auth/logout").cookie(newAccess))
                .andExpect(status().isNoContent()).andReturn();
        assertTrue(logout.getResponse().getHeaders("Set-Cookie").stream().allMatch(h -> h.contains("Max-Age=0")));
        mvc.perform(get("/api/products").cookie(newAccess)).andExpect(status().isUnauthorized());
    }

    @Test void crossOriginCookieWriteIsRejected() throws Exception {
        var loggedIn = mvc.perform(json(post("/api/auth/login"), Map.of("username", "admin", "password", "Admin12345!")))
                .andExpect(status().isOk()).andReturn();
        mvc.perform(json(post("/api/categories"), Map.of("name", "Не должна создаться"))
                .cookie(cookie(loggedIn, "access_token")).header("Origin", "http://localhost:9000"))
                .andExpect(status().isForbidden());
        mvc.perform(json(post("/api/categories"), Map.of("name", "Должна создаться"))
                .cookie(cookie(loggedIn, "access_token")).header("Origin", "http://localhost"))
                .andExpect(status().isCreated());
    }

    @Test void csvImportsValidRowsAndReportsInvalidRows() throws Exception {
        String header = "title,categoryId,supplierId,price,storeId,quantity\n";
        String row = "," + category.getId() + "," + supplier.getId() + ",500," + store.getId() + ",";
        String csv = header + "\"Футболка, хлопок\"" + row + "12\n"
                + "Ошибочный товар" + row + "-1\n" + "Брюки" + row + "3\n"
                + "Не хватает колонок,1\n";
        var file = new MockMultipartFile("file", "catalog.csv", "text/csv", csv.getBytes(StandardCharsets.UTF_8));
        mvc.perform(multipart("/api/products/import").file(file).header("Authorization", bearer(token)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.total").value(4))
                .andExpect(jsonPath("$.imported").value(2)).andExpect(jsonPath("$.failed").value(2))
                .andExpect(jsonPath("$.errors[0].lineNumber").value(3))
                .andExpect(jsonPath("$.errors[1].lineNumber").value(5));
        assertEquals(2, products.count());
        assertTrue(products.findAll().stream().anyMatch(p -> p.getTitle().equals("Футболка, хлопок") && p.getStockQuantity() == 12));
        var cashierToken = login("cashier", "Cashier12345!").get("accessToken").asString();
        mvc.perform(multipart("/api/products/import").file(file).header("Authorization", bearer(cashierToken)))
                .andExpect(status().isForbidden());
    }

    private Cookie cookie(MvcResult result, String name) {
        String header = result.getResponse().getHeaders("Set-Cookie").stream()
                .filter(value -> value.startsWith(name + "=")).findFirst().orElseThrow();
        return new Cookie(name, header.substring(name.length() + 1, header.indexOf(';')));
    }

    @Test void loginInfoAndPasswordsAreNotExposed() throws Exception {
        mvc.perform(json(post("/api/auth/login"), Map.of("username", "admin", "password", "wrong")))
                .andExpect(status().isUnauthorized());
        var result = login("ADMIN", "Admin12345!");
        assertEquals(3, result.get("accessToken").asString().split("\\.").length);
        mvc.perform(get("/api/auth/info").header("Authorization", bearer(result.get("accessToken").asString())))
                .andExpect(status().isOk()).andExpect(jsonPath("$.username").value("admin"))
                .andExpect(jsonPath("$.role").value("ADMIN"))
                .andExpect(jsonPath("$.passwordHash").doesNotExist()).andExpect(jsonPath("$.password").doesNotExist());
        String list = mvc.perform(get("/api/users").header("Authorization", bearer(token)))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        assertFalse(list.contains("password"));
        assertFalse(list.contains("$2a$"));
    }

    @Test void refreshRotatesBothTokensAndLogoutRevokesSession() throws Exception {
        var old = login("cashier", "Cashier12345!");
        var rotated = read(mvc.perform(json(post("/api/auth/refresh"), Map.of("refreshToken", old.get("refreshToken").asString()))
                .header("Authorization", "Bearer expired"))
                .andExpect(status().isOk()).andReturn());
        mvc.perform(get("/api/auth/info").header("Authorization", bearer(old.get("accessToken").asString())))
                .andExpect(status().isUnauthorized());
        mvc.perform(json(post("/api/auth/refresh"), Map.of("refreshToken", old.get("refreshToken").asString())))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/api/auth/info").header("Authorization", bearer(rotated.get("accessToken").asString())))
                .andExpect(status().isOk());
        mvc.perform(post("/api/auth/logout").header("Authorization", bearer(rotated.get("accessToken").asString())))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/auth/info").header("Authorization", bearer(rotated.get("accessToken").asString())))
                .andExpect(status().isUnauthorized());
        mvc.perform(json(post("/api/auth/refresh"), Map.of("refreshToken", rotated.get("refreshToken").asString())))
                .andExpect(status().isUnauthorized());
    }

    @Test void passwordChangeRevokesAllSessions() throws Exception {
        var a = login("cashier", "Cashier12345!");
        var b = login("cashier", "Cashier12345!");
        mvc.perform(json(put("/api/auth/change_password"), Map.of("currentPassword", "wrong", "newPassword", "NewPassword123!"))
                .header("Authorization", bearer(a.get("accessToken").asString()))).andExpect(status().isUnauthorized());
        mvc.perform(json(put("/api/auth/change_password"), Map.of("currentPassword", "Cashier12345!", "newPassword", "NewPassword123!"))
                .header("Authorization", bearer(a.get("accessToken").asString()))).andExpect(status().isNoContent());
        mvc.perform(get("/api/auth/info").header("Authorization", bearer(b.get("accessToken").asString())))
                .andExpect(status().isUnauthorized());
        mvc.perform(json(post("/api/auth/login"), Map.of("username", "cashier", "password", "Cashier12345!")))
                .andExpect(status().isUnauthorized());
        assertNotNull(login("cashier", "NewPassword123!").get("accessToken"));
    }

    @Test void expiredStoredTokensAreRejected() throws Exception {
        var pair = login("cashier", "Cashier12345!");
        var session = sessions.findAll().stream().filter(s -> s.getUser().getId().equals(cashier.getId())).findFirst().orElseThrow();
        session.setAccessExpiresAt(Instant.now().minusSeconds(10)); sessions.save(session);
        mvc.perform(get("/api/auth/info").header("Authorization", bearer(pair.get("accessToken").asString())))
                .andExpect(status().isUnauthorized());
        session.setRefreshExpiresAt(Instant.now().minusSeconds(10)); sessions.save(session);
        mvc.perform(json(post("/api/auth/refresh"), Map.of("refreshToken", pair.get("refreshToken").asString())))
                .andExpect(status().isUnauthorized());
    }

    @Test void usersCrudAndDeletionRevokesTokens() throws Exception {
        var created = read(mvc.perform(json(post("/api/users"), Map.of("username", "newuser", "password", "Password123!",
                "fullName", "Новый кассир", "role", "CASHIER")).header("Authorization", bearer(token)))
                .andExpect(status().isCreated()).andReturn());
        long id = created.get("id").asLong();
        mvc.perform(get("/api/users/" + id).header("Authorization", bearer(token))).andExpect(status().isOk());
        var pair = login("newuser", "Password123!");
        mvc.perform(json(put("/api/users/" + id), Map.of("username", "renamed", "fullName", "Изменённый кассир", "role", "CASHIER"))
                .header("Authorization", bearer(token))).andExpect(status().isOk()).andExpect(jsonPath("$.username").value("renamed"));
        mvc.perform(get("/api/auth/info").header("Authorization", bearer(pair.get("accessToken").asString())))
                .andExpect(status().isUnauthorized());
        var after = login("renamed", "Password123!");
        mvc.perform(delete("/api/users/"+id).header("Authorization", bearer(token))).andExpect(status().isNoContent());
        mvc.perform(get("/api/users/"+id).header("Authorization", bearer(token))).andExpect(status().isNotFound());
        mvc.perform(get("/api/auth/info").header("Authorization", bearer(after.get("accessToken").asString())))
                .andExpect(status().isUnauthorized());
    }

    @Test void duplicateUsernameLastAdminAndInvalidPasswords() throws Exception {
        mvc.perform(json(post("/api/users"), Map.of("username", "ADMIN", "password", "Password123!", "fullName", "Дубль", "role", "CASHIER"))
                .header("Authorization", bearer(token))).andExpect(status().isConflict());
        mvc.perform(delete("/api/users/"+admin.getId()).header("Authorization", bearer(token))).andExpect(status().isConflict());
        mvc.perform(json(put("/api/users/"+admin.getId()), Map.of("username", "admin", "fullName", "Администратор", "role", "CASHIER"))
                .header("Authorization", bearer(token))).andExpect(status().isConflict());
        mvc.perform(json(post("/api/users"), Map.of("username", "weak", "password", "123", "fullName", "Кассир", "role", "CASHIER"))
                .header("Authorization", bearer(token))).andExpect(status().isBadRequest());
    }

    @Test void referenceCrudForAllThreeDirectories() throws Exception {
        for (String resource : List.of("categories", "suppliers", "stores")) {
            String field = resource.equals("stores") ? "address" : "name";
            var created = read(mvc.perform(json(post("/api/"+resource), Map.of(field, "Новая запись"))
                    .header("Authorization", bearer(token))).andExpect(status().isCreated()).andReturn());
            String path = "/api/" + resource + "/" + created.get("id").asLong();
            mvc.perform(get(path).header("Authorization", bearer(token))).andExpect(status().isOk());
            mvc.perform(get("/api/"+resource).header("Authorization", bearer(token))).andExpect(status().isOk());
            mvc.perform(json(put(path), Map.of(field, "Изменённая запись")).header("Authorization", bearer(token)))
                    .andExpect(status().isOk()).andExpect(jsonPath("$."+field).value("Изменённая запись"));
            mvc.perform(delete(path).header("Authorization", bearer(token))).andExpect(status().isNoContent());
            mvc.perform(get(path).header("Authorization", bearer(token))).andExpect(status().isNotFound());
        }
    }

    @Test void productUpdateReconcilesStoresAndDeleteUnusedProduct() throws Exception {
        long id = createProduct();
        mvc.perform(get("/api/products/"+id).header("Authorization", bearer(token))).andExpect(status().isOk());
        Map<String,Object> update = product("Обновлённый товар", 900, List.of(Map.of("storeId", second.getId(), "quantity", 4)));
        update.put("id", id);
        mvc.perform(json(put("/api/products"), update).header("Authorization", bearer(token)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.title").value("Обновлённый товар"))
                .andExpect(jsonPath("$.stockQuantity").value(4)).andExpect(jsonPath("$.stocks.length()").value(1));
        assertTrue(stocks.findByProductIdAndStoreId(id, store.getId()).isEmpty());
        mvc.perform(delete("/api/products").param("id", Long.toString(id)).header("Authorization", bearer(token)))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/products/"+id).header("Authorization", bearer(token))).andExpect(status().isNotFound());
        assertTrue(stocks.findByProductIdOrderByStoreId(id).isEmpty());
    }

    @Test void failedProductUpdateAndCreateDoNotLeavePartialChanges() throws Exception {
        long id = createProduct();
        Map<String,Object> update = product("Не сохранять", 999, List.of(Map.of("storeId", 999999, "quantity", 1)));
        update.put("id", id);
        mvc.perform(json(put("/api/products"), update).header("Authorization", bearer(token))).andExpect(status().isNotFound());
        mvc.perform(get("/api/products/"+id).header("Authorization", bearer(token))).andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Футболка")).andExpect(jsonPath("$.stockQuantity").value(17));
        mvc.perform(json(post("/api/products"), product("Не создавать", 100,
                List.of(Map.of("storeId", store.getId(), "quantity", 1), Map.of("storeId", 999999, "quantity", 1))))
                .header("Authorization", bearer(token))).andExpect(status().isNotFound());
        assertEquals(1, products.count());
    }

    @Test void deletingLinkedRecordsPreservesSalesHistory() throws Exception {
        long id = createProduct();
        mvc.perform(json(post("/api/sales"), sale(id, store.getId(), cashier.getId(), 1)).header("Authorization", bearer(token)))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.cashier.passwordHash").doesNotExist());
        for (String path : List.of("/api/categories/"+category.getId(), "/api/suppliers/"+supplier.getId(),
                "/api/stores/"+store.getId(), "/api/users/"+cashier.getId())) {
            mvc.perform(delete(path).header("Authorization", bearer(token))).andExpect(status().isConflict());
        }
        mvc.perform(delete("/api/products").param("id", Long.toString(id)).header("Authorization", bearer(token)))
                .andExpect(status().isConflict());
        assertEquals(1, sales.count()); assertEquals(1, items.count());
        assertEquals(16, products.findById(id).orElseThrow().getStockQuantity());
    }

    @Test void cashierPermissionsAndOwnSale() throws Exception {
        long id = createProduct();
        String cashToken = login("cashier", "Cashier12345!").get("accessToken").asString();
        mvc.perform(get("/api/products").header("Authorization", bearer(cashToken))).andExpect(status().isOk());
        mvc.perform(get("/api/users").header("Authorization", bearer(cashToken))).andExpect(status().isForbidden());
        mvc.perform(json(post("/api/categories"), Map.of("name", "Запрещено")).header("Authorization", bearer(cashToken)))
                .andExpect(status().isForbidden());
        mvc.perform(json(post("/api/sales"), sale(id, store.getId(), admin.getId(), 1)).header("Authorization", bearer(cashToken)))
                .andExpect(status().isForbidden());
        mvc.perform(json(post("/api/sales"), sale(id, store.getId(), cashier.getId(), 1)).header("Authorization", bearer(cashToken)))
                .andExpect(status().isCreated());
        assertEquals(1, sales.count());
    }

    @Test void managerCanMaintainCatalogButCannotManageUsers() throws Exception {
        users.save(User.builder().username("manager").fullName("Управляющий").role(Role.MANAGER)
                .passwordHash(passwords.encode("Manager123!")).build());
        String manager = login("manager", "Manager123!").get("accessToken").asString();
        mvc.perform(json(post("/api/categories"), Map.of("name", "Новая категория")).header("Authorization", bearer(manager)))
                .andExpect(status().isCreated());
        mvc.perform(get("/api/users").header("Authorization", bearer(manager))).andExpect(status().isForbidden());
    }

    @Test void photoUploadReadReplaceAndDeletion() throws Exception {
        long id = createProduct();
        byte[] first = png(0xff0000), replacement = png(0x00ff00);
        mvc.perform(multipart("/api/products/"+id+"/photo").file(new MockMultipartFile("file", "red.png", "image/png", first))
                .header("Authorization", bearer(token))).andExpect(status().isOk())
                .andExpect(jsonPath("$.contentType").value("image/png"));
        mvc.perform(get("/api/products/"+id+"/photo").header("Authorization", bearer(token)))
                .andExpect(status().isOk()).andExpect(content().contentType("image/png")).andExpect(content().bytes(first));
        mvc.perform(get("/api/products/"+id).header("Authorization", bearer(token))).andExpect(status().isOk())
                .andExpect(jsonPath("$.photoUrl").value("/api/products/"+id+"/photo"));
        mvc.perform(multipart("/api/products/"+id+"/photo").file(new MockMultipartFile("file", "green.png", "image/png", replacement))
                .header("Authorization", bearer(token))).andExpect(status().isOk());
        mvc.perform(get("/api/products/"+id+"/photo").header("Authorization", bearer(token)))
                .andExpect(status().isOk()).andExpect(content().bytes(replacement));
        BufferedImage image = new BufferedImage(2, 2, BufferedImage.TYPE_INT_RGB);
        ByteArrayOutputStream jpegBytes = new ByteArrayOutputStream();
        assertTrue(ImageIO.write(image, "jpeg", jpegBytes));
        byte[] jpeg = jpegBytes.toByteArray();
        mvc.perform(multipart("/api/products/"+id+"/photo").file(new MockMultipartFile("file", "photo.jpg", "image/jpeg", jpeg))
                .header("Authorization", bearer(token))).andExpect(status().isOk())
                .andExpect(jsonPath("$.contentType").value("image/jpeg"));
        mvc.perform(get("/api/products/"+id+"/photo").header("Authorization", bearer(token)))
                .andExpect(status().isOk()).andExpect(content().contentType("image/jpeg")).andExpect(content().bytes(jpeg));
        assertEquals(1, photos.count());
        mvc.perform(delete("/api/products").param("id", Long.toString(id)).header("Authorization", bearer(token)))
                .andExpect(status().isNoContent());
        assertEquals(0, photos.count());
    }

    @Test void invalidPhotoRejectedWithoutReplacingOriginal() throws Exception {
        long id = createProduct(); byte[] original = png(0x0000ff);
        mvc.perform(multipart("/api/products/"+id+"/photo").file(new MockMultipartFile("file", "photo.png", "image/png", original))
                .header("Authorization", bearer(token))).andExpect(status().isOk());
        mvc.perform(multipart("/api/products/"+id+"/photo").file(new MockMultipartFile("file", "fake.png", "image/png", "<script>bad</script>".getBytes()))
                .header("Authorization", bearer(token))).andExpect(status().isBadRequest());
        mvc.perform(multipart("/api/products/"+id+"/photo").header("Authorization", bearer(token)))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/products/"+id+"/photo").header("Authorization", bearer(token)))
                .andExpect(status().isOk()).andExpect(content().bytes(original));
    }

    @Test void openApiMatchesLabOrderAndScope() throws Exception {
        JsonNode docs = read(mvc.perform(get("/v3/api-docs")).andExpect(status().isOk()).andReturn());
        JsonNode paths = docs.get("paths");
        Map<String,List<String>> required = new LinkedHashMap<>();
        required.put("/api/auth/login", List.of("post")); required.put("/api/auth/refresh", List.of("post"));
        required.put("/api/auth/logout", List.of("post")); required.put("/api/auth/info", List.of("get"));
        required.put("/api/auth/change_password", List.of("put"));
        for (String ref : List.of("users", "suppliers", "stores", "categories")) {
            required.put("/api/"+ref, List.of("get", "post"));
            required.put("/api/"+ref+"/{id}", List.of("get", "put", "delete"));
        }
        required.put("/api/products", List.of("get", "post", "put", "delete"));
        required.put("/api/products/{id}", List.of("get"));
        required.put("/api/products/{id}/photo", List.of("post")); required.put("/api/products/import", List.of("post"));
        required.put("/api/sales", List.of("get", "post"));
        required.put("/api/analytics/top-products", List.of("get")); required.put("/api/analytics/abc", List.of("get"));
        required.put("/api/reports/revenue/export", List.of("get"));
        int operations = 0;
        for (var entry : required.entrySet()) {
            assertNotNull(paths.get(entry.getKey()), entry.getKey());
            for (String method : entry.getValue()) {
                JsonNode op = paths.get(entry.getKey()).get(method); assertNotNull(op, entry.getKey()+method);
                assertTrue(op.get("summary").asString().matches("(?s).*[А-Яа-яЁё].*"), entry.getKey());
                assertTrue(op.get("description").asString().matches("(?s).*[А-Яа-яЁё].*"), entry.getKey());
                assertTrue(op.get("tags").get(0).asString().matches("(?s).*[А-Яа-яЁё].*") || op.get("tags").get(0).asString().equals("Authentication")); operations++;
            }
        }
        assertEquals(37, operations);
        assertFalse(docs.toString().contains("/forecast"));
        assertTrue(paths.get("/api/products/{id}/photo").path("get").isMissingNode());
        List<String> tagNames = new ArrayList<>();
        docs.get("tags").forEach(tag -> tagNames.add(tag.get("name").asString()));
        assertEquals(List.of("Authentication", "Кассиры и пользователи", "Поставщики", "Магазины",
                "Каталог товаров", "Категории", "Продажи", "Аналитика", "Отчёты"), tagNames);
        String orderedPaths = paths.toString();
        assertTrue(orderedPaths.indexOf("\"/api/auth/change_password\"") < orderedPaths.indexOf("\"/api/auth/login\""));
        assertTrue(orderedPaths.indexOf("\"/api/products/import\"") < orderedPaths.indexOf("\"/api/products/{id}\""));
        assertFalse(docs.toString().contains("/stream"));
        assertEquals("http", docs.at("/components/securitySchemes/bearerAuth/type").asString());
        assertEquals("bearer", docs.at("/components/securitySchemes/bearerAuth/scheme").asString());
        assertTrue(docs.at("/components/schemas/User/properties/passwordHash").isMissingNode());
        assertEquals("3.0.1", docs.get("openapi").asString());
        assertEquals("integer", docs.at("/components/schemas/ProductRequest/properties/price/type").asString());
        assertEquals("array", docs.at("/components/schemas/ProductRequest/properties/stocks/type").asString());
        assertEquals("string", docs.at("/components/schemas/LoginRequest/properties/password/type").asString());
    }

    private long createProduct() throws Exception {
        return read(mvc.perform(json(post("/api/products"), product("Футболка", 500,
                List.of(Map.of("storeId", store.getId(), "quantity", 10), Map.of("storeId", second.getId(), "quantity", 7))))
                .header("Authorization", bearer(token))).andExpect(status().isCreated()).andReturn()).get("id").asLong();
    }
    private Map<String,Object> product(String title, int price, List<?> quantities) {
        Map<String,Object> map = new HashMap<>(); map.put("title", title); map.put("price", price);
        map.put("categoryId", category.getId()); map.put("supplierId", supplier.getId()); map.put("stocks", quantities); return map;
    }
    private Map<String,Object> sale(long product, long store, long cashier, int quantity) {
        return Map.of("storeId", store, "cashierId", cashier, "items", List.of(Map.of("productId", product, "quantity", quantity)));
    }
    private JsonNode login(String username, String password) throws Exception {
        return read(mvc.perform(json(post("/api/auth/login"), Map.of("username", username, "password", password)))
                .andExpect(status().isOk()).andReturn());
    }
    private org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder json(
            org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder request, Object value) {
        return request.contentType(MediaType.APPLICATION_JSON).content(mapper.writeValueAsString(value));
    }
    private JsonNode read(MvcResult result) { return mapper.readTree(result.getResponse().getContentAsByteArray()); }
    private String bearer(String token) { return "Bearer "+token; }
    private byte[] png(int color) throws Exception {
        BufferedImage image = new BufferedImage(2, 2, BufferedImage.TYPE_INT_RGB);
        image.setRGB(0, 0, color); ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        ImageIO.write(image, "png", bytes); return bytes.toByteArray();
    }
}
