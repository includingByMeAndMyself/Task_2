package ru.stellarburgers.api;

import io.qameta.allure.junit4.DisplayName;
import io.qameta.allure.junit4.AllureJunit4;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.hamcrest.Matchers.equalTo;

@DisplayName("Тесты создания заказа")
public class OrderCreationTest extends BaseApiTest {

    private UserClient userClient;
    private OrderClient orderClient;
    private IngredientClient ingredientClient;
    private String accessToken;
    private User testUser;
    private List<String> validIngredientIds;

    @Before
    public void setUp() {
        super.setUp();
        userClient = new UserClient();
        orderClient = new OrderClient();
        ingredientClient = new IngredientClient();
        
        // Получаем валидные ингредиенты из API
        Response ingredientsResponse = ingredientClient.getIngredients();
        validIngredientIds = ingredientsResponse.then()
                .extract()
                .jsonPath()
                .getList("data._id");
        
        // Создаем пользователя для тестов
        testUser = new User(
                "order_test_" + System.currentTimeMillis() + "@test.com",
                "password123",
                "OrderTestUser"
        );
        
        Response createResponse = userClient.createUser(testUser);
        accessToken = createResponse.then().extract().path("accessToken");
    }

    @After
    public void tearDown() {
        if (accessToken != null) {
            userClient.deleteUser(accessToken);
        }
    }

    @Test
    @DisplayName("Создание заказа с авторизацией и с ингредиентами")
    public void testCreateOrderWithAuthAndIngredients() {
        // Используем валидные ингредиенты из API
        List<String> ingredients = validIngredientIds.subList(0, Math.min(2, validIngredientIds.size()));
        
        Map<String, Object> orderData = new HashMap<>();
        orderData.put("ingredients", ingredients);

        Response response = orderClient.createOrderWithAuth(accessToken, orderData);

        response.then()
                .statusCode(200)
                .body("success", equalTo(true));
    }

    @Test
    @DisplayName("Создание заказа без авторизации и с ингредиентами")
    public void testCreateOrderWithoutAuthWithIngredients() {
        // Используем валидные ингредиенты из API
        List<String> ingredients = validIngredientIds.subList(0, Math.min(2, validIngredientIds.size()));
        
        Map<String, Object> orderData = new HashMap<>();
        orderData.put("ingredients", ingredients);

        Response response = orderClient.createOrderWithoutAuth(orderData);

        response.then()
                .statusCode(200)
                .body("success", equalTo(true));
    }

    @Test
    @DisplayName("Создание заказа с авторизацией без ингредиентов")
    public void testCreateOrderWithAuthWithoutIngredients() {
        Map<String, Object> orderData = new HashMap<>();
        orderData.put("ingredients", Arrays.asList());

        Response response = orderClient.createOrderWithAuth(accessToken, orderData);

        response.then()
                .statusCode(400)
                .body("success", equalTo(false))
                .body("message", equalTo("Ingredient ids must be provided"));
    }

    @Test
    @DisplayName("Создание заказа без авторизации без ингредиентов")
    public void testCreateOrderWithoutAuthWithoutIngredients() {
        Map<String, Object> orderData = new HashMap<>();
        orderData.put("ingredients", Arrays.asList());

        Response response = orderClient.createOrderWithoutAuth(orderData);

        response.then()
                .statusCode(400)
                .body("success", equalTo(false))
                .body("message", equalTo("Ingredient ids must be provided"));
    }

    @Test
    @DisplayName("Создание заказа с неверным хешем ингредиентов")
    public void testCreateOrderWithInvalidIngredientHash() {
        List<String> invalidIngredients = Arrays.asList(
                "invalid_hash_123",
                "another_invalid_hash"
        );
        
        Map<String, Object> orderData = new HashMap<>();
        orderData.put("ingredients", invalidIngredients);

        Response response = orderClient.createOrderWithAuth(accessToken, orderData);

        response.then()
                .statusCode(500);
    }
}

