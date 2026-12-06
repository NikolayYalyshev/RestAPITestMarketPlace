package api.tests;

import api.model.Cart.CartItemDto;
import api.model.Cart.CartResponseDto;
import api.model.user.TokenResponseDto;
import api.model.user.UserResponseDto;
import api.steps.Cart;
import api.steps.User;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.assertj.core.api.Assertions.assertThat;

public class CartTests extends BaseTest {

    Cart cart;
    User user;

    @BeforeEach
    public void setUpSteps() {
        cart = new Cart(reqSpec, resSpec200);
        user = new User(reqSpec, resSpec200);
    }

    @Feature("Проверки товаров в корзине")
    @ParameterizedTest(name ="Проверяем наличие товаров в корзине пользователя {0}")
    @MethodSource("api.providers.CartProvider#providerGetOrder")
    public void checkingUserHasItemsInCart(String email,
                                           String pass, String nameUser) {
        UserResponseDto createUser = user.registerUser(email, pass, nameUser);
        TokenResponseDto getToken = user.getUserToken(email, pass);
        CartResponseDto response = cart.getOrders(createUser.user().id(), getToken.accessToken());

        assertNotNull(response.items(), "Вложенный объект 'items' не должен быть null");
    }


    @Feature("Проверки товаров в корзине")
    @ParameterizedTest(name ="Проверяем наличие товаров в корзине пользователя {0}")
    @MethodSource("api.providers.CartProvider#providerAddItemsUserCart")
    public void addUserItemsInCart(String email,
                                           String pass, String nameUser, String productId, int quantity){
        Map<String, Object> params = Map.of(
                "productId", productId,
                "quantity", quantity
        );

        UserResponseDto createUser = user.registerUser(email, pass, nameUser);
        TokenResponseDto getToken = user.getUserToken(email, pass);
        CartResponseDto response = cart.addItemInCart(createUser.user().id(), getToken.accessToken(), params);

        assertThat(response).isNotNull();
        assertThat(response.items())
                .hasSize(1)
                .element(0).satisfies(item -> {
                    assertThat(item.productId()).isEqualTo(productId);
                    assertThat(item.quantity()).isEqualTo(quantity);
                });
    }

    @Feature("Проверки товаров в корзине")
    @ParameterizedTest(name ="Проверяем удаление товара из корзины пользователя {0}")
    @MethodSource("api.providers.CartProvider#providerDeleteItemsUserCart")
    public void deleteItem(String email,
                                   String pass, String nameUser, String productIdIphone, int quantityIphone, String productIdPods, int quantityPods){
        Map<String, Object> productIphone = Map.of(
                "productId", productIdIphone,
                "quantity", quantityIphone
        );
        Map<String, Object> productAirPods = Map.of(
                "productId", productIdPods,
                "quantity", quantityPods
        );

        UserResponseDto createUser = user.registerUser(email, pass, nameUser);
        TokenResponseDto getToken = user.getUserToken(email, pass);
        CartResponseDto createCartIphone = cart.addItemInCart(createUser.user().id(), getToken.accessToken(), productIphone);
        cart.addItemInCart(createUser.user().id(), getToken.accessToken(), productAirPods);

        CartResponseDto deleteIphone = cart.deleteItem(createUser.user().id(), getToken.accessToken(), createCartIphone.items().get(0).productId());

        assertThat(deleteIphone).isNotNull();

// 2. Проверяем, что в корзине остался ровно 1 товар (AirPods)
        assertThat(deleteIphone.items())
                .as("В корзине должен остаться только один товар")
                .hasSize(1);

// 3. Проверяем, что оставшийся товар — это именно AirPods, и его количество верное
        CartItemDto remainingItem = deleteIphone.items().get(0);
        assertThat(remainingItem.productId())
                .as("Оставшийся товар должен быть AirPods")
                .isEqualTo(productIdPods);

        assertThat(remainingItem.quantity())
                .as("Количество AirPods не должно измениться")
                .isEqualTo(quantityPods);

// 4. Проверяем, что iPhone в списке больше нет
        assertThat(deleteIphone.items())
                .extracting(CartItemDto::productId)
                .as("iPhone должен быть полностью удален из корзины")
                .doesNotContain(productIdIphone);
    }

    @Feature("Проверки товаров в корзине")
    @ParameterizedTest(name ="Проверяем удаление товаров из корзины пользователя {0}")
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

        UserResponseDto createUser = user.registerUser(email, pass, nameUser);
        TokenResponseDto getToken = user.getUserToken(email, pass);
        cart.addItemInCart(createUser.user().id(), getToken.accessToken(), productIphone);
        cart.addItemInCart(createUser.user().id(), getToken.accessToken(), productAirPods);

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
    @ParameterizedTest(name ="Проверяем добавление промокода к товарам пользователя {0}")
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

        UserResponseDto createUser = user.registerUser(email, pass, nameUser);
        TokenResponseDto getToken = user.getUserToken(email, pass);
        cart.addItemInCart(createUser.user().id(), getToken.accessToken(), productIphone);
        CartResponseDto addPromocode = cart.addPromoInCart(createUser.user().id(), getToken.accessToken(),promo);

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
    @ParameterizedTest(name ="Проверяем удаление промокода с товаров для пользователя {0}")
    @MethodSource("api.providers.CartProvider#provideDeletePromo")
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

        UserResponseDto createUser = user.registerUser(email, pass, nameUser);
        TokenResponseDto getToken = user.getUserToken(email, pass);
        cart.addItemInCart(createUser.user().id(), getToken.accessToken(), productIphone);
        cart.addPromoInCart(createUser.user().id(), getToken.accessToken(), promo);
        CartResponseDto response = cart.deletePromoInCart(createUser.user().id(), getToken.accessToken());

        assertThat(response).isNotNull();
        assertThat(response.items())
                .hasSize(1)
                .element(0).satisfies(item -> {
                    assertThat(item.productId()).isEqualTo(productIdIphone);
                    assertThat(item.quantity()).isEqualTo(quantityIphone);
                });

// 2. Проверяем, что промокод полностью удален из корзины
        assertThat(response.appliedPromocode())
                .as("Поле примененного промокода должно быть пустым")
                .isEmpty();
    }
}
