package ru.stellarburgers.api;

import io.qameta.allure.Step;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class UserClient extends BaseApiTest {

    @Step("Создание пользователя")
    public Response createUser(User user) {
        return given()
                .contentType("application/json")
                .body(user)
                .when()
                .post("/api/auth/register");
    }

    @Step("Логин пользователя")
    public Response loginUser(User user) {
        return given()
                .contentType("application/json")
                .body(user)
                .when()
                .post("/api/auth/login");
    }

    @Step("Обновление данных пользователя")
    public Response updateUser(String accessToken, User user) {
        return given()
                .contentType("application/json")
                .header("Authorization", accessToken.startsWith("Bearer ") ? accessToken : "Bearer " + accessToken)
                .body(user)
                .when()
                .patch("/api/auth/user");
    }

    @Step("Обновление данных пользователя без авторизации")
    public Response updateUserWithoutAuth(User user) {
        return given()
                .contentType("application/json")
                .body(user)
                .when()
                .patch("/api/auth/user");
    }

    @Step("Удаление пользователя")
    public Response deleteUser(String accessToken) {
        return given()
                .header("Authorization", accessToken.startsWith("Bearer ") ? accessToken : "Bearer " + accessToken)
                .when()
                .delete("/api/auth/user");
    }

    @Step("Получение access токена")
    public String getAccessToken(User user) {
        Response response = loginUser(user);
        return response.then().extract().path("accessToken");
    }
}

