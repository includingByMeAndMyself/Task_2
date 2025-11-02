package ru.stellarburgers.api;

import io.qameta.allure.junit4.DisplayName;
import io.qameta.allure.junit4.AllureJunit4;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.hamcrest.Matchers.equalTo;

@DisplayName("Тесты получения заказов пользователя")
public class UserOrdersTest extends BaseApiTest {

    private UserClient userClient;
    private OrderClient orderClient;
    private IngredientClient ingredientClient;
    private String accessToken;
    private User testUser;

    @Before
    public void setUp() {
        super.setUp();
        userClient = new UserClient();
        orderClient = new OrderClient();
        ingredientClient = new IngredientClient();
        
        Response ingredientsResponse = ingredientClient.getIngredients();
        List<String> validIngredientIds = ingredientsResponse.then()
                .extract()
                .jsonPath()
                .getList("data._id");
        
        testUser = new User(
                "orders_test_" + System.currentTimeMillis() + "@test.com",
                "password123",
                "OrdersTestUser"
        );
        
        Response createResponse = userClient.createUser(testUser);
        accessToken = createResponse.then().extract().path("accessToken");
        
        List<String> ingredients = validIngredientIds.subList(0, Math.min(2, validIngredientIds.size()));
        Map<String, Object> orderData = new HashMap<>();
        orderData.put("ingredients", ingredients);
        orderClient.createOrderWithAuth(accessToken, orderData);
    }

    @After
    public void tearDown() {
        if (accessToken != null) {
            userClient.deleteUser(accessToken);
        }
    }

    @Test
    @DisplayName("Получение заказов авторизованного пользователя")
    public void testGetUserOrdersWithAuth() {
        Response response = orderClient.getUserOrders(accessToken);

        response.then()
                .statusCode(200)
                .body("success", equalTo(true));
    }

    @Test
    @DisplayName("Получение заказов неавторизованного пользователя")
    public void testGetUserOrdersWithoutAuth() {
        Response response = orderClient.getUserOrdersWithoutAuth();

        response.then()
                .statusCode(401)
                .body("success", equalTo(false))
                .body("message", equalTo("You should be authorised"));
    }
}

