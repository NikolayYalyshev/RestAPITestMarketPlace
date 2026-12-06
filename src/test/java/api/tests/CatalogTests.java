package api.tests;

import api.model.catalog.*;
import api.steps.Catalog;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.assertj.core.api.Assertions.assertThat;


public class CatalogTests extends BaseTest{

    private Catalog catalog;

    @BeforeEach
    public void setUpSteps() {
        catalog = new Catalog(reqCatalog, resSpec200, recSpec404, reqSpecBase);
    }

    @DisplayName("Товар успешно получен")
    @ParameterizedTest(name = "Получение товара с ID: {0}")
    @MethodSource("api.providers.CatalogProvider#providerCatalog")
    public void testGetProduct(String productId, String brand) {
        CatalogResponseDto responseDto = catalog.getProducts(productId);

        // 2. Делаем assertions (проверки) над полями Java-объекта
        assertAll("Проверка полей товаров",
                () -> assertEquals(productId, responseDto.product().id(), "ID продукта несовпадает"),
                () -> assertNotNull(responseDto.product(), "Вложенный объект 'product' не должен быть null"),
                () -> assertEquals(brand, responseDto.product().brand(), "Бренд не совпадает")
        );
    }

    @DisplayName("Ошибка: такого товара нет")
    @ParameterizedTest(name = "Получение товара с ID: {0}")
    @MethodSource("api.providers.CatalogProvider#providerErrorCatalog")
    public void testGetInvalidProduct(String productId){
        ErrorCatalogDto responseDto = catalog.getProductsError(productId);

        assertAll("Проверка полей товаров",
                () -> assertNotNull(responseDto.code(), "ID ошибки не пустой"),
                () -> assertTrue(
                        responseDto.message().contains(productId),
                        String.format("Сообщение об ошибке '%s' не содержит ID товара '%s'", responseDto.message(), productId)
                )
        );
    }

    @Feature("По запросу получаем все продукты")
    @DisplayName("Запрос без параметров")
    @Test
    void shouldGetProductsWithDefaultPagination() {
        Map<String, Object> noParams = Map.of();
        ProductWithParamResponseDto response = catalog.getProducts(noParams);
        assertEquals(20, response.products().size());
//        System.out.println(response.totalCount());
    }

    @DisplayName("Фильтрация товара")
    @ParameterizedTest(name = "Запрос c параметром : {brand}")
    @MethodSource("api.providers.CatalogProvider#providerCatalogWithParamBrand")
    void shouldGetProductsWithSomeParameters(String brand, int pageSize) {
        Map<String, Object> partialParams = Map.of(
                "brand", brand,
                "page_size", pageSize
        );
        ProductWithParamResponseDto response = catalog.getProducts(partialParams);

        response.products().forEach(product ->
                assertThat(product.brand()).isEqualTo(brand)
        );
//        System.out.println(response.totalCount());
    }

    @DisplayName("Фильтрация товара")
    @ParameterizedTest(name = "Запрос со всеми параметрами")
    @MethodSource("api.providers.CatalogProvider#providerCatalogWithAllParam")
    void shouldGetProductsWithAllPossibleParameters(int pageSize, String brand, int minPriceCents, int maxPriceCents,
                                                    String q, String sort) {
        Map<String, Object> allParams = Map.of(
                "page_size", pageSize,
                "brand", brand,
                "min_price_cents", minPriceCents,
                "max_price_cents", maxPriceCents,
                "q", q,
                "sort", sort
        );
        ProductWithParamResponseDto response = catalog.getProducts(allParams);
        assertThat(response.products()).isNotEmpty();
    }

    @DisplayName("Категория успешно получена")
    @ParameterizedTest(name = "Получение категории с ID: {0}")
    @MethodSource("api.providers.CatalogProvider#providerCategory")
    public void testGetCategory(String categoryId, String name) {
        CategoryResponseDto responseDto = catalog.getCategory(categoryId);

        // 2. Делаем assertions (проверки) над полями Java-объекта
        assertAll("Проверка полей катеории",
                () -> assertEquals(categoryId, responseDto.category().id(), "ID продукта несовпадает"),
                () -> assertNotNull(responseDto.category(), "Вложенный объект 'category' не должен быть null"),
                () -> assertEquals(name, responseDto.category().name(), "Название категории не совпадает")
        );
    }

    @Feature("Категория успешно получена")
    @DisplayName("Получение списка категорий")
    @Test
    public void testGetCategory() {
        CategoriesResponseDto response = catalog.getCategories();
        assertEquals(6, response.categories().size());

    }
}
