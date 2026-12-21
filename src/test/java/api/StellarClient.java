package api;

import io.qameta.allure.Step;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;

public class StellarClient {

    public static final String BASE_URI = "https://stellarburgers.education-services.ru";

    private RequestSpecification spec() {
        return given()
                .filter(new AllureRestAssured())
                .contentType(ContentType.JSON)
                .baseUri(BASE_URI);
    }

    @Step("Создать пользователя")
    public Response createUser(User user) {
        return spec().body(user).post("/api/auth/register");
    }

    @Step("Войти в систему")
    public Response login(String email, String password) {
        Map<String, String> body = new HashMap<>();
        body.put("email", email);
        body.put("password", password);
        return spec().body(body).post("/api/auth/login");
    }

    @Step("Удалить пользователя")
    public Response deleteUser(String token) {
        return spec().header("Authorization", token).delete("/api/auth/user");
    }

    @Step("Получить список ингредиентов")
    public Response getIngredients() {
        return spec().get("/api/ingredients");
    }

    @Step("Создать заказ")
    public Response createOrder(String token, List<String> ingredients) {
        Map<String, Object> body = new HashMap<>();
        if (ingredients != null) {
            body.put("ingredients", ingredients);
        }
        RequestSpecification request = spec();
        if (token != null) {
            request = request.header("Authorization", token);
        }
        return request.body(body).post("/api/orders");
    }
}