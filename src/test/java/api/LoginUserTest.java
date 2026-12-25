package api;

import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.apache.http.HttpStatus.SC_OK;
import static org.apache.http.HttpStatus.SC_UNAUTHORIZED;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class LoginUserTest {

    private StellarClient client;
    private User user;
    private String token;

    @Before
    public void setUp() {
        client = new StellarClient();
        user = User.random();
        token = client.createUser(user).path("accessToken");
    }

    @After
    public void tearDown() {
        if (token != null) {
            client.deleteUser(token);
        }
    }

    @Test
    @DisplayName("Вход под существующим пользователем")
    public void loginExistingUserReturns200() {
        Response response = client.login(user.getEmail(), user.getPassword());
        Boolean success = response.path("success");
        String accessToken = response.path("accessToken");

        assertEquals(SC_OK, response.statusCode());
        assertTrue(success);
        assertNotNull(accessToken);
    }

    @Test
    @DisplayName("Вход с неверным логином")
    public void loginWithWrongEmailReturns401() {
        Response response = client.login("wrong_" + user.getEmail(), user.getPassword());
        String message = response.path("message");

        assertEquals(SC_UNAUTHORIZED, response.statusCode());
        assertEquals("email or password are incorrect", message);
    }

    @Test
    @DisplayName("Вход с неверным паролем")
    public void loginWithWrongPasswordReturns401() {
        Response response = client.login(user.getEmail(), "wrongPassword");
        String message = response.path("message");

        assertEquals(SC_UNAUTHORIZED, response.statusCode());
        assertEquals("email or password are incorrect", message);
    }
}