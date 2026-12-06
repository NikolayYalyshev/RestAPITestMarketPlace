package api.config.request;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

public class ApiConfigRequest {
    public static RequestSpecification getRequestSpecBase() {
        return new RequestSpecBuilder()
                .setBaseUri("http://localhost:8081/v1")
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .setRelaxedHTTPSValidation()
                .build();
    }

    public static RequestSpecification specUsers = new RequestSpecBuilder()
            .addRequestSpecification(getRequestSpecBase())
            .setBasePath("/users")
            .build();


    public static RequestSpecification specCatalog = new RequestSpecBuilder()
            .addRequestSpecification(getRequestSpecBase())
            .setBasePath("/products")
            .build();

    public static RequestSpecification specOrder = new RequestSpecBuilder()
            .addRequestSpecification(getRequestSpecBase())
            .setBasePath("/orders")
            .build();
}
