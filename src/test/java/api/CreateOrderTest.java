package api;

import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.List;

import static org.apache.http.HttpStatus.SC_BAD_REQUEST;
import static org.apache.http.HttpStatus.SC_INTERNAL_SERVER_ERROR;
import static org.apache.http.HttpStatus.SC_OK;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class CreateOrderTest {

    private StellarClient client;
    private String token;
    private List<String> ingredients;

    @Before
    public void setUp() {
        client = new StellarClient();
        token = client.createUser(User.random()).path("accessToken");
        List<String> allIds = client.getIngredients().path("data._id");
        ingredients = Arrays.asList(allIds.get(0), allIds.get(1));
    }

    @After
    public void tearDown() {
        if (token != null) {
            client.deleteUser(token);
        }
    }

    @Test
    @DisplayName("Создание заказа с авторизацией и ингредиентами")
    public void createOrderWithAuthAndIngredientsReturns200() {
        Response response = client.createOrder(token, ingredients);
        Boolean success = response.path("success");
        Object orderNumber = response.path("order.number");

        assertEquals(SC_OK, response.statusCode());
        assertTrue(success);
        assertNotNull(orderNumber);
    }

    @Test
    @DisplayName("Создание заказа без авторизации")
    public void createOrderWithoutAuthReturns200() {
        Response response = client.createOrder(null, ingredients);

        assertEquals(SC_OK, response.statusCode());
    }

    @Test
    @DisplayName("Создание заказа без ингредиентов")
    public void createOrderWithoutIngredientsReturns400() {
        Response response = client.createOrder(token, null);
        String message = response.path("message");

        assertEquals(SC_BAD_REQUEST, response.statusCode());
        assertEquals("Ingredient ids must be provided", message);
    }

    @Test
    @DisplayName("Создание заказа с неверным хешем ингредиентов")
    public void createOrderWithInvalidHashReturns500() {
        Response response = client.createOrder(token, Arrays.asList("invalidHash123", "invalidHash456"));

        assertEquals(SC_INTERNAL_SERVER_ERROR, response.statusCode());
    }
}