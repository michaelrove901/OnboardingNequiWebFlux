package co.com.bancolombia.consumer.mapper;

import co.com.bancolombia.consumer.dto.ReqResUserData;
import co.com.bancolombia.model.user.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapperExternal {

    public User toDomain(ReqResUserData data) {
        if (data == null) {
            return null;
        }
        return User.builder()
                .id(null)
                .email(data.getEmail())
                .firstName(data.getFirstName())
                .lastName(data.getLastName())
                .avatar(data.getAvatar())
                .build();
    }
}
