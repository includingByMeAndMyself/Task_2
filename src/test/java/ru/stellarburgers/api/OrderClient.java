package ru.stellarburgers.api;

import io.qameta.allure.Step;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class OrderClient extends BaseApiTest {

    @Step("Создание заказа с авторизацией")
    public Response createOrderWithAuth(String accessToken, Object ingredients) {
        return given()
                .contentType("application/json")
                .header("Authorization", accessToken.startsWith("Bearer ") ? accessToken : "Bearer " + accessToken)
                .body(ingredients)
                .when()
                .post("/api/orders");
    }

    @Step("Создание заказа без авторизации")
    public Response createOrderWithoutAuth(Object ingredients) {
        return given()
                .contentType("application/json")
                .body(ingredients)
                .when()
                .post("/api/orders");
    }

    @Step("Получение заказов пользователя")
    public Response getUserOrders(String accessToken) {
        return given()
                .header("Authorization", accessToken.startsWith("Bearer ") ? accessToken : "Bearer " + accessToken)
                .when()
                .get("/api/orders");
    }

    @Step("Получение заказов без авторизации")
    public Response getUserOrdersWithoutAuth() {
        return given()
                .when()
                .get("/api/orders");
    }
}

