package api.config.response;

import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.ResponseSpecification;

public class ApiConfigResponse {
    public static ResponseSpecification getResponseSpec200() {
        return new ResponseSpecBuilder()
                .expectStatusCode(200)
                .expectContentType(ContentType.JSON)
                .build();
    }

    public static ResponseSpecification getResponseSpec404() {
        return new ResponseSpecBuilder()
                .expectStatusCode(404)
                .expectContentType(ContentType.JSON)
                .build();
    }

    public static ResponseSpecification getResponseSpec400() {
        return new ResponseSpecBuilder()
                .expectStatusCode(400)
                .expectContentType(ContentType.JSON)
                .build();
    }

    public static ResponseSpecification getResponseSpec403() {
        return new ResponseSpecBuilder()
                .expectStatusCode(403)
                .expectContentType(ContentType.JSON)
                .build();
    }

    public static ResponseSpecification getResponseSpec401() {
        return new ResponseSpecBuilder()
                .expectStatusCode(401)
                .expectContentType(ContentType.JSON)
                .build();
    }
}
