package co.com.bancolombia.model.user;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class User {
    private Long id;
    private String email;
    private String firstName;
    private String lastName;
    private String avatar;
}
