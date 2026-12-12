package api.tests;

import api.model.cart.CartItemDto;
import api.model.cart.CartResponseDto;
import api.model.cart.ErrorCartDto;
import api.model.catalog.CatalogResponseDto;
import api.model.user.TokenResponseDto;
import api.model.user.UserResponseDto;
import api.steps.Cart;
import api.steps.Catalog;
import api.steps.User;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

public class CartTests extends BaseTest {

    Cart cart;
    User user;
    Catalog catalog;

    @BeforeEach
    public void setUpSteps() {
        cart = new Cart(reqSpec, resSpec200);
        user = new User(reqSpec);
        catalog = new Catalog(reqCatalog, resSpec200, recSpec404, reqSpecBase);
    }

    @Feature("Проверки товаров в корзине")
    @ParameterizedTest(name = "Проверяем наличие товаров в корзине пользователя {0}")
    @MethodSource("api.providers.CartProvider#providerGetOrder")
    public void checkingUserHasItemsInCart(String email,
                                           String pass, String nameUser) {
        UserResponseDto createUser = user.registerUser(email, pass, nameUser, resSpec200).extract()
                .as(UserResponseDto.class);
        TokenResponseDto getToken = user.getUserToken(email, pass, resSpec200);
        CartResponseDto response = cart.getCarts(createUser.user().id(), getToken.accessToken());

        assertNotNull(response.items(), "Вложенный объект 'items' не должен быть null");
    }


    @Feature("Проверки товаров в корзине")
    @ParameterizedTest(name = "Проверяем наличие товаров в корзине пользователя {0}")
    @MethodSource("api.providers.CartProvider#providerAddItemsUserCart")
    public void addUserItemsInCart(String email,
                                   String pass, String nameUser, String productId, int quantity) {
        Map<String, Object> params = Map.of(
                "productId", productId,
                "quantity", quantity
        );

        UserResponseDto createUser = user.registerUser(email, pass, nameUser, resSpec200).extract()
                .as(UserResponseDto.class);
        TokenResponseDto getToken = user.getUserToken(email, pass, resSpec200);
        CartResponseDto response = cart.addItemInCart(createUser.user().id(), getToken.accessToken(), params, resSpec200);

        assertThat(response).isNotNull();
        assertThat(response.items())
                .hasSize(1)
                .element(0).satisfies(item -> {
                    assertThat(item.productId()).isEqualTo(productId);
                    assertThat(item.quantity()).isEqualTo(quantity);
                });
    }

    @Feature("Проверки товаров в корзине")
    @ParameterizedTest(name = "Проверяем удаление товара из корзины пользователя {0}")
    @MethodSource("api.providers.CartProvider#providerDeleteItemsUserCart")
    public void deleteItem(String email,
                           String pass, String nameUser, String productIdIphone, int quantityIphone, String productIdPods, int quantityPods) {
        Map<String, Object> productIphone = Map.of(
                "productId", productIdIphone,
                "quantity", quantityIphone
        );
        Map<String, Object> productAirPods = Map.of(
                "productId", productIdPods,
                "quantity", quantityPods
        );

        UserResponseDto createUser = user.registerUser(email, pass, nameUser, resSpec200).extract()
                .as(UserResponseDto.class);
        TokenResponseDto getToken = user.getUserToken(email, pass, resSpec200);
        CartResponseDto createCartIphone = cart.addItemInCart(createUser.user().id(), getToken.accessToken(), productIphone, resSpec200);
        cart.addItemInCart(createUser.user().id(), getToken.accessToken(), productAirPods, resSpec200);

        CartResponseDto deleteIphone = cart.deleteItem(createUser.user().id(), getToken.accessToken(), createCartIphone.items().get(0).productId());
        assertThat(deleteIphone).isNotNull();

        assertThat(deleteIphone.items())
                .as("В корзине должен остаться только один товар")
                .hasSize(1);

        CartItemDto remainingItem = deleteIphone.items().get(0);
        assertThat(remainingItem.productId())
                .as("Оставшийся товар должен быть AirPods")
                .isEqualTo(productIdPods);

        assertThat(remainingItem.quantity())
                .as("Количество AirPods не должно измениться")
                .isEqualTo(quantityPods);

        assertThat(deleteIphone.items())
                .extracting(CartItemDto::productId)
                .as("iPhone должен быть полностью удален из корзины")
                .doesNotContain(productIdIphone);
    }

    @Feature("Проверки товаров в корзине")
    @ParameterizedTest(name = "Проверяем удаление товаров из корзины пользователя {0}")
    @MethodSource("api.providers.CartProvider#providerDeleteItemsUserCart")
    public void deleteItems(String email,
                            String pass, String nameUser, String productIdIphone, int quantityIphone, String productIdPods, int quantityPods) {
        Map<String, Object> productIphone = Map.of(
                "productId", productIdIphone,
                "quantity", quantityIphone
        );
        Map<String, Object> productAirPods = Map.of(
                "productId", productIdPods,
                "quantity", quantityPods
        );

        UserResponseDto createUser = user.registerUser(email, pass, nameUser, resSpec200).extract()
                .as(UserResponseDto.class);
        TokenResponseDto getToken = user.getUserToken(email, pass, resSpec200);
        cart.addItemInCart(createUser.user().id(), getToken.accessToken(), productIphone, resSpec200);
        cart.addItemInCart(createUser.user().id(), getToken.accessToken(), productAirPods, resSpec200);

        CartResponseDto deleteAllProduct = cart.deleteItems(createUser.user().id(), getToken.accessToken());

        assertThat(deleteAllProduct.items())
                .as("После удаления последнего товара корзина должна быть пустой")
                .isEmpty();

        assertThat(deleteAllProduct.totalPriceCents())
                .as("Итоговая цена пустой корзины должна быть '0'")
                .isEqualTo("0");

        assertThat(deleteAllProduct.subtotalCents())
                .as("Subtotal пустой корзины должен быть '0'")
                .isEqualTo("0");
    }

    @Feature("Проверки товаров в корзине")
    @ParameterizedTest(name = "Проверяем добавление промокода к товарам пользователя {0}")
    @MethodSource("api.providers.CartProvider#providerAddPromo")
    public void addPromocode(String email,
                             String pass, String nameUser, String productIdIphone, int quantityIphone) {
        Map<String, Object> productIphone = Map.of(
                "productId", productIdIphone,
                "quantity", quantityIphone
        );
        Map<String, Object> promo = Map.of(
                "code", "SAVE10",
                "discount_type", "percent",
                "discout_value", "10"
        );

        UserResponseDto createUser = user.registerUser(email, pass, nameUser, resSpec200).extract()
                .as(UserResponseDto.class);
        TokenResponseDto getToken = user.getUserToken(email, pass, resSpec200);
        cart.addItemInCart(createUser.user().id(), getToken.accessToken(), productIphone, resSpec200);
        CartResponseDto addPromocode = cart.addPromoInCart(createUser.user().id(), getToken.accessToken(), promo, resSpec200)
                .extract().as(CartResponseDto.class);

        assertThat(addPromocode).isNotNull();
        assertThat(addPromocode.items())
                .hasSize(1)
                .element(0).satisfies(item -> {
                    assertThat(item.productId()).isEqualTo(productIdIphone);
                    assertThat(item.quantity()).isEqualTo(quantityIphone);
                });

        assertThat(addPromocode.appliedPromocode())
                .as("В ответе должен быть зафиксирован промокод SAVE10")
                .isEqualTo("SAVE10");

        assertThat(addPromocode.comboDiscountApplied())
                .as("Флаг комбо-скидки должен быть false")
                .isFalse();
    }

    @Feature("Проверки товаров в корзине")
    @ParameterizedTest(name = "Проверяем удаление промокода с товаров для пользователя {0}")
    @MethodSource("api.providers.CartProvider#providerDeletePromo")
    public void deletePromocode(String email,
                                String pass, String nameUser, String productIdIphone, int quantityIphone) {
        Map<String, Object> productIphone = Map.of(
                "productId", productIdIphone,
                "quantity", quantityIphone
        );
        Map<String, Object> promo = Map.of(
                "code", "SAVE10",
                "discount_type", "percent",
                "discout_value", "10"
        );

        UserResponseDto createUser = user.registerUser(email, pass, nameUser, resSpec200).extract()
                .as(UserResponseDto.class);
        TokenResponseDto getToken = user.getUserToken(email, pass, resSpec200);
        cart.addItemInCart(createUser.user().id(), getToken.accessToken(), productIphone, resSpec200);
        cart.addPromoInCart(createUser.user().id(), getToken.accessToken(), promo, resSpec200);
        CartResponseDto response = cart.deletePromoInCart(createUser.user().id(), getToken.accessToken());

        assertThat(response).isNotNull();
        assertThat(response.items())
                .hasSize(1)
                .element(0).satisfies(item -> {
                    assertThat(item.productId()).isEqualTo(productIdIphone);
                    assertThat(item.quantity()).isEqualTo(quantityIphone);
                });

        assertThat(response.appliedPromocode())
                .as("Поле примененного промокода должно быть пустым")
                .isEmpty();
    }

    @Feature("Проверки товаров в корзине")
    @ParameterizedTest(name = "Проверяем что нельзя добавить товаров больше чем в корзине {0}")
    @MethodSource("api.providers.CartProvider#provideNotMoreItems")
    public void notPossibleAddMoreItems(String email,
                                        String pass, String nameUser, String productIdPods) {
        CatalogResponseDto getProduct = catalog.getProduct(productIdPods);
        Map<String, Object> productIphone = Map.of(
                "productId", productIdPods,
                "quantity", getProduct.product().stockQuantity() + 1
        );

        UserResponseDto createUser = user.registerUser(email, pass, nameUser, resSpec200).extract()
                .as(UserResponseDto.class);
        TokenResponseDto getToken = user.getUserToken(email, pass, resSpec200);
        CartResponseDto response = cart.addItemInCart(createUser.user().id(), getToken.accessToken(), productIphone, recSpec400);
        assertThat(response.items())
                .as("Сервер не должен возвращать успешный CartResponseDto при превышении лимита склада! Ожидалась ошибка 400.")
                .isNull();
    }

    @Feature("Проверки товаров в корзине")
    @ParameterizedTest(name = "Проверяем удаление промокода с товаров для пользователя {0}")
    @MethodSource("api.providers.CartProvider#providerCleanPromoWithDeleteItems")
    public void cleanPromoWithDeleteItems(String email,
                                          String pass, String nameUser, String productIdIphone, int quantityIphone) {
        Map<String, Object> productIphone = Map.of(
                "productId", productIdIphone,
                "quantity", quantityIphone
        );
        Map<String, Object> promo = Map.of(
                "code", "SAVE10",
                "discount_type", "percent",
                "discout_value", "10"
        );
        UserResponseDto createUser = user.registerUser(email, pass, nameUser, resSpec200).extract()
                .as(UserResponseDto.class);
        TokenResponseDto getToken = user.getUserToken(email, pass, resSpec200);
        cart.addItemInCart(createUser.user().id(), getToken.accessToken(), productIphone, resSpec200);
        cart.addPromoInCart(createUser.user().id(), getToken.accessToken(), promo, resSpec200);
        CartResponseDto deleteAllProduct = cart.deleteItems(createUser.user().id(), getToken.accessToken());
        assertThat(deleteAllProduct.appliedPromocode())
                .as("Промокод должен быть удален совместно с товаром")
                .isNull();
    }

    @Feature("Проверки товаров в корзине")
    @ParameterizedTest(name = "проверяем добавление невалидного промокода {0}")
    @MethodSource("api.providers.CartProvider#providerAddInvalidPromo")
    public void addInvalidPromo(String email,
                                String pass, String nameUser, String productIdIphone, int quantityIphone, String invalidPromo) {
        Map<String, Object> productIphone = Map.of(
                "productId", productIdIphone,
                "quantity", quantityIphone
        );
        Map<String, Object> promo = Map.of(
                "code", invalidPromo,
                "discount_type", "percent",
                "discout_value", "10"
        );

        UserResponseDto createUser = user.registerUser(email, pass, nameUser, resSpec200).extract()
                .as(UserResponseDto.class);
        TokenResponseDto getToken = user.getUserToken(email, pass, resSpec200);
        cart.addItemInCart(createUser.user().id(), getToken.accessToken(), productIphone, resSpec200);
        ErrorCartDto response = cart.addPromoInCart(createUser.user().id(), getToken.accessToken(), promo, recSpec404)
                .extract().as(ErrorCartDto.class);
        assertThat(response.message()).isEqualTo("промокод не найден");
        assertThat(response.details()).isEmpty();
    }

    @Feature("Проверки товаров в корзине")
    @ParameterizedTest(name = "Проверка корректной суммы скидки {0}")
    @MethodSource("api.providers.CartProvider#providerFinalCost")
    public void verificationFinalCost(String email,
                                      String pass, String nameUser, String productIdIphone, int quantityIphone) {
        Map<String, Object> productIphone = Map.of(
                "productId", productIdIphone,
                "quantity", quantityIphone
        );
        Map<String, Object> promo = Map.of(
                "code", "SAVE10",
                "discount_type", "percent",
                "discout_value", "10"
        );
        UserResponseDto createUser = user.registerUser(email, pass, nameUser, resSpec200).extract()
                .as(UserResponseDto.class);
        TokenResponseDto getToken = user.getUserToken(email, pass, resSpec200);
        cart.addItemInCart(createUser.user().id(), getToken.accessToken(), productIphone, resSpec200);
        CartResponseDto addPromocode = cart.addPromoInCart(createUser.user().id(), getToken.accessToken(), promo, resSpec200)
                .extract().as(CartResponseDto.class);

        long subtotal = Long.parseLong(addPromocode.subtotalCents());
        long discount = Long.parseLong(addPromocode.discountCents());
        long totalPrice = Long.parseLong(addPromocode.totalPriceCents());

        org.assertj.core.api.Assertions.assertThat(subtotal - discount)
                .withFailMessage("Итоговая сумма (%s) не равна разнице subtotal (%s) и discount (%s)", totalPrice, subtotal, discount)
                .isEqualTo(totalPrice);

        double discountPercent = Double.parseDouble(promo.get("discout_value").toString()) / 100.0;
        long expectedDiscount = (long) (subtotal * discountPercent);

        org.assertj.core.api.Assertions.assertThat(discount)
                .withFailMessage("Сумма скидки (%s) не соответствует %s%% от subtotal (%s)", discount, promo.get("discout_value"), subtotal)
                .isEqualTo(expectedDiscount);

        org.assertj.core.api.Assertions.assertThat(addPromocode.appliedPromocode())
                .isEqualTo(promo.get("code"));

        org.assertj.core.api.Assertions.assertThat(addPromocode.items())
                .hasSize(1)
                .first()
                .satisfies(item -> {
                    org.assertj.core.api.Assertions.assertThat(item.productId()).isEqualTo(productIdIphone);
                    org.assertj.core.api.Assertions.assertThat(item.quantity()).isEqualTo(quantityIphone);
                });
    }

    @Feature("Проверки товаров в корзине")
    @ParameterizedTest(name = "Работа с корзиной без токена пользователя {0}")
    @MethodSource("api.providers.CartProvider#providerWorkWithoutToken")
    public void workItemWithoutToken(String email,
                                     String pass, String nameUser, String productIdIphone, int quantityIphone) {
        Map<String, Object> productIphone = Map.of(
                "productId", productIdIphone,
                "quantity", quantityIphone
        );
        Map<String, Object> promo = Map.of(
                "code", "SAVE10",
                "discount_type", "percent",
                "discout_value", "10"
        );
        UserResponseDto createUser = user.registerUser(email, pass, nameUser, resSpec200).extract()
                .as(UserResponseDto.class);
        ErrorCartDto response = cart.addItemWithoutToken(createUser.user().id(), productIphone, resSpec401);
        assertThat(response.message()).isEqualTo("требуется Authorization: Bearer <token>");
        assertThat(response.details()).isEmpty();
    }

    @Feature("Проверки товаров в корзине")
    @ParameterizedTest(name = "Проверка корректной суммы скидки {0}")
    @MethodSource("api.providers.CartProvider#providerSomeoneElseUserId")
    public void someoneElseUserId(String email,
                                  String pass, String nameUser,
                                  String emailUserTwo,
                                  String passUserTwo, String nameUserUserTwo,
                                  String productIdIphone, int quantityIphone) {
        Map<String, Object> productIphone = Map.of(
                "productId", productIdIphone,
                "quantity", quantityIphone
        );
        Map<String, Object> promo = Map.of(
                "code", "SAVE10",
                "discount_type", "percent",
                "discout_value", "10"
        );
        UserResponseDto createUser = user.registerUser(email, pass, nameUser, resSpec200).extract()
                .as(UserResponseDto.class);
        TokenResponseDto getToken = user.getUserToken(email, pass, resSpec200);
        UserResponseDto createUserTwo = user.registerUser(emailUserTwo, passUserTwo, nameUserUserTwo, resSpec200).extract()
                .as(UserResponseDto.class);
        cart.addItemInCart(createUser.user().id(), getToken.accessToken(), productIphone, resSpec200);
        ErrorCartDto response = cart.addPromoInCart(createUserTwo.user().id(), getToken.accessToken(), promo, resSpec403).extract()
                .as(ErrorCartDto.class);
        assertThat(response.message()).isEqualTo("user_id не совпадает с токеном");
        assertThat(response.details()).isEmpty();
    }

    @Feature("Проверки товаров в корзине")
    @ParameterizedTest(name = "Проверка применения скидки по комбо товарам {0}")
    @MethodSource("api.providers.CartProvider#providerDiscountWithPromoAndComboItems")
    public void checkingComboProductsInCart(String email,
                                            String pass, String nameUser,
                                            String productIdIphone, int quantityIphone, String productIdNvidia, int quantityNvidia) {
        Map<String, Object> productIphone = Map.of(
                "productId", productIdIphone,
                "quantity", quantityIphone
        );

        Map<String, Object> productNvidia = Map.of(
                "productId", productIdNvidia,
                "quantity", quantityNvidia
        );
        UserResponseDto createUser = user.registerUser(email, pass, nameUser, resSpec200).extract()
                .as(UserResponseDto.class);
        TokenResponseDto getToken = user.getUserToken(email, pass, resSpec200);

        CartResponseDto responseBeforeApplyComboDiscount = cart.addItemInCart(createUser.user().id(), getToken.accessToken(), productIphone, resSpec200);

        assertFalse(
                responseBeforeApplyComboDiscount.comboDiscountApplied(),
                "Комбо-скидка не должна применяться, если в корзине только iPhone"
        );
        assertEquals(
                "0",
                responseBeforeApplyComboDiscount.discountCents(),
                "Сумма скидки должна быть равна 0"
        );

        CartResponseDto responseApplyComboDiscount = cart.addItemInCart(createUser.user().id(), getToken.accessToken(), productNvidia, resSpec200);

        org.junit.jupiter.api.Assertions.assertTrue(
                responseApplyComboDiscount.comboDiscountApplied(),
                "Комбо-скидка должна успешно примениться (флаг равен true)"
        );

        long subtotal = Long.parseLong(responseApplyComboDiscount.subtotalCents());
        long actualDiscount = Long.parseLong(responseApplyComboDiscount.discountCents());
        long actualTotalPrice = Long.parseLong(responseApplyComboDiscount.totalPriceCents());
        long expectedDiscount = Math.round(subtotal * 0.10);
        long expectedTotalPrice = subtotal - expectedDiscount;

        assertEquals(
                expectedDiscount,
                actualDiscount,
                "Сумма комбо-скидки (10%) рассчитана неверно"
        );
        assertEquals(
                expectedTotalPrice,
                actualTotalPrice,
                "Итоговая сумма после применения комбо-скидки рассчитана неверно"
        );
    }

    @Feature("Проверки товаров в корзине")
    @ParameterizedTest(name = "Проверка добавления товара не из комбо набора {0}")
    @MethodSource("api.providers.CartProvider#providerNotPartComboSet")
    public void checkingNotPartComboSet(String email,
                                        String pass, String nameUser,
                                        String productIdIpod, int quantityIphone, String productIdNvidia, int quantityNvidia) {
        Map<String, Object> productIpod = Map.of(
                "productId", productIdIpod,
                "quantity", quantityIphone
        );

        Map<String, Object> productNvidia = Map.of(
                "productId", productIdNvidia,
                "quantity", quantityNvidia
        );
        UserResponseDto createUser = user.registerUser(email, pass, nameUser, resSpec200).extract()
                .as(UserResponseDto.class);
        TokenResponseDto getToken = user.getUserToken(email, pass, resSpec200);

        cart.addItemInCart(createUser.user().id(), getToken.accessToken(), productIpod, resSpec200);
        CartResponseDto responseApplyComboDiscount = cart.addItemInCart(createUser.user().id(), getToken.accessToken(), productNvidia, resSpec200);
        assertFalse(
                responseApplyComboDiscount.comboDiscountApplied(),
                "Комбо-скидка НЕ должна примениться, так как в корзине iPad, а не iPhone"
        );

        org.junit.jupiter.api.Assertions.assertEquals(
                "0",
                responseApplyComboDiscount.discountCents(),
                "Сумма скидки должна быть равна 0, так как условия комбо не выполнены"
        );

        org.junit.jupiter.api.Assertions.assertEquals(
                responseApplyComboDiscount.subtotalCents(),
                responseApplyComboDiscount.totalPriceCents(),
                "Итоговая цена должна совпадать с сабтоталом (скидка отсутствует)"
        );
    }

    @Feature("Проверки товаров в корзине")
    @ParameterizedTest(name = "Проверка скидки с добавленным промокодом и комбо товарами {0}")
    @MethodSource("api.providers.CartProvider#providerComboProductsInCart")
    public void checkingDiscountWithPromoAndComboItems(String email,
                                                       String pass, String nameUser,
                                                       String productIdIphone, int quantityIphone, String productIdNvidia, int quantityNvidia) {
        Map<String, Object> productIphone = Map.of(
                "productId", productIdIphone,
                "quantity", quantityIphone
        );

        Map<String, Object> productNvidia = Map.of(
                "productId", productIdNvidia,
                "quantity", quantityNvidia
        );

        Map<String, Object> promo = Map.of(
                "code", "SAVE10",
                "discount_type", "percent",
                "discout_value", "10"
        );

        UserResponseDto createUser = user.registerUser(email, pass, nameUser, resSpec200).extract()
                .as(UserResponseDto.class);
        TokenResponseDto getToken = user.getUserToken(email, pass, resSpec200);

        cart.addItemInCart(createUser.user().id(), getToken.accessToken(), productIphone, resSpec200);
        cart.addItemInCart(createUser.user().id(), getToken.accessToken(), productNvidia, resSpec200);
        CartResponseDto addPromocode = cart.addPromoInCart(createUser.user().id(), getToken.accessToken(), promo, resSpec200).extract()
                .as(CartResponseDto.class);

        long subtotal = Long.parseLong(addPromocode.subtotalCents());
        long actualDiscount = Long.parseLong(addPromocode.discountCents());
        long actualTotalPrice = Long.parseLong(addPromocode.totalPriceCents());

        long expectedPromoDiscount = Math.round(subtotal * 0.10);
        long expectedTotalPrice = subtotal - expectedPromoDiscount;

        assertFalse(
                addPromocode.comboDiscountApplied(),
                "Флаг comboDiscountApplied должен быть false, так как промокод должен вытеснить комбо-скидку"
        );

        assertEquals(
                "SAVE10",
                addPromocode.appliedPromocode(),
                "В поле appliedPromocode должен быть указан код SAVE10"
        );

        assertEquals(
                expectedPromoDiscount,
                actualDiscount,
                "Сумма скидки рассчитана неверно. Похоже, скидки просуммировались (баг бэкенда)!"
        );

        assertEquals(
                expectedTotalPrice,
                actualTotalPrice,
                "Итоговая сумма в корзине рассчитана неверно"
        );

    }
}