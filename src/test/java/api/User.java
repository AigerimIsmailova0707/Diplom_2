package api;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class User {
    private String email;
    private String password;
    private String name;

    public static User random() {
        String id = UUID.randomUUID().toString().substring(0, 8);
        return new User("aigerim_" + id + "@example.com", "Pass" + id, "Name" + id);
    }
}