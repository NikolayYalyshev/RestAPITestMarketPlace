package api.steps;

import api.model.catalog.*;
import io.qameta.allure.Step;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;
import java.util.Map;

import static io.restassured.RestAssured.given;

public class Catalog {

    private final RequestSpecification reqCatalog;
    private final ResponseSpecification resSpec200;

    private final ResponseSpecification resSpec404;

    private final RequestSpecification reqBaseSpec;

    public Catalog(RequestSpecification reqCatalog, ResponseSpecification resSpec200, ResponseSpecification resSpec404, RequestSpecification recBaseSpec) {
        this.reqCatalog = reqCatalog;
        this.resSpec200 = resSpec200;
        this.resSpec404 = resSpec404;
        this.reqBaseSpec = recBaseSpec;
    }

    @Step("Отправка API запроса для получения товара с ID: {productId}")
    public CatalogResponseDto getProducts(String productId) {
        return given()
                .spec(reqCatalog)
                .pathParam("product_id", productId)
                .when()
                .get("{product_id}")
                .then()
                .spec(resSpec200)
                .extract()
                .as(CatalogResponseDto.class);
    }


    @Step("Отправка API запроса c невалидным ID: {productId}")
    public ErrorCatalogDto getProductsError(String productId) {
        return given()
                .spec(reqCatalog)
                .pathParam("product_id", productId)
                .when()
                .get("{product_id}")
                .then()
                .spec(resSpec404)
                .extract()
                .as(ErrorCatalogDto.class);
    }

    @Step("Отправка запроса с параметрами")
    public ProductWithParamResponseDto getProducts(Map<String, Object> queryParams) {
        return given()
                .spec(reqCatalog)
                .queryParams(queryParams)
                .when()
                .get()
                .then()
                .spec(resSpec200)
                .extract()
                .as(ProductWithParamResponseDto.class);
    }

    @Step("Отправка API запроса для получения категории с ID: {productId}")
    public CategoryResponseDto getCategory(String categoryId){
        return given()
                .spec(reqBaseSpec)
                .pathParam("category_id", categoryId)
                .when()
                .get("/categories/{category_id}")
                .then()
                .spec(resSpec200)
                .extract()
                .as(CategoryResponseDto.class);
    }

    @Step("Отправка API запроса для получения категорий ")
    public CategoriesResponseDto getCategories(){
        return given()
                .spec(reqBaseSpec)
                .when()
                .get("/categories")
                .then()
                .spec(resSpec200)
                .extract()
                .as(CategoriesResponseDto.class);
    }
}
