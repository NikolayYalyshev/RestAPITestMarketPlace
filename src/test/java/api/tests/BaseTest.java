package api.tests;

import api.config.request.ApiConfigRequest;
import api.config.response.ApiConfigResponse;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;
import org.junit.jupiter.api.BeforeAll;

public class BaseTest {

    protected static RequestSpecification reqSpec;
    protected static RequestSpecification reqCatalog;
    protected static ResponseSpecification resSpec200;
    protected static ResponseSpecification recSpec404;
    protected static ResponseSpecification recSpec400;

    protected static ResponseSpecification resSpec403;
    protected static ResponseSpecification resSpec401;

    protected static RequestSpecification reqSpecBase;

    protected static RequestSpecification reqOrder;

    @BeforeAll
    public static void initSpecs() {
        reqSpec = ApiConfigRequest.specUsers;
        resSpec200 = ApiConfigResponse.getResponseSpec200();
        reqCatalog = ApiConfigRequest.specCatalog;
        recSpec404 = ApiConfigResponse.getResponseSpec404();
        recSpec400 = ApiConfigResponse.getResponseSpec400();
        resSpec403 = ApiConfigResponse.getResponseSpec403();
        resSpec401 = ApiConfigResponse.getResponseSpec401();
        reqSpecBase = ApiConfigRequest.getRequestSpecBase();
        reqOrder = ApiConfigRequest.specOrder;
    }

}
