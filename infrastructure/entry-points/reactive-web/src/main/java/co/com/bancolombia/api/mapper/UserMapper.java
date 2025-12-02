package co.com.bancolombia.api.mapper;

import co.com.bancolombia.api.dto.UserDto;
import co.com.bancolombia.model.user.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
@Slf4j
@Component
public class UserMapper {

    public UserDto toDto(User user) {
        if (user == null) return null;
        return UserDto.builder()
                .id(user.getId())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .avatar(user.getAvatar())
                .build();
    }

    public User toDomain(UserDto dto) {
        if (dto == null) return null;
        return User.builder()
                .id(dto.getId())
                .email(dto.getEmail())
                .firstName(dto.getFirstName())
                .lastName(dto.getLastName())
                .avatar(dto.getAvatar())
                .build();
    }
}