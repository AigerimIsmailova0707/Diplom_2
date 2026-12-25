package api;

import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.apache.http.HttpStatus.SC_FORBIDDEN;
import static org.apache.http.HttpStatus.SC_OK;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class CreateUserTest {

    private StellarClient client;
    private String token;

    @Before
    public void setUp() {
        client = new StellarClient();
        token = null;
    }

    @After
    public void tearDown() {
        if (token != null) {
            client.deleteUser(token);
        }
    }

    @Test
    @DisplayName("Создание уникального пользователя")
    public void createUniqueUserReturns200() {
        Response response = client.createUser(User.random());
        token = response.path("accessToken");
        Boolean success = response.path("success");

        assertEquals(SC_OK, response.statusCode());
        assertTrue(success);
        assertNotNull(token);
    }

    @Test
    @DisplayName("Создание уже зарегистрированного пользователя")
    public void createExistingUserReturns403() {
        User user = User.random();
        token = client.createUser(user).path("accessToken");

        Response second = client.createUser(user);
        String message = second.path("message");

        assertEquals(SC_FORBIDDEN, second.statusCode());
        assertEquals("User already exists", message);
    }

    @Test
    @DisplayName("Создание пользователя без email")
    public void createUserWithoutEmailReturns403() {
        User user = User.random();
        user.setEmail(null);
        checkRequiredFieldsError(user);
    }

    @Test
    @DisplayName("Создание пользователя без пароля")
    public void createUserWithoutPasswordReturns403() {
        User user = User.random();
        user.setPassword(null);
        checkRequiredFieldsError(user);
    }

    @Test
    @DisplayName("Создание пользователя без имени")
    public void createUserWithoutNameReturns403() {
        User user = User.random();
        user.setName(null);
        checkRequiredFieldsError(user);
    }

    private void checkRequiredFieldsError(User user) {
        Response response = client.createUser(user);
        token = response.path("accessToken");
        String message = response.path("message");

        assertEquals(SC_FORBIDDEN, response.statusCode());
        assertEquals("Email, password and name are required fields", message);
    }
}