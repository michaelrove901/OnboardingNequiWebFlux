package co.com.bancolombia.api.mapper;

import co.com.bancolombia.api.dto.UserDto;
import co.com.bancolombia.model.user.User;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class UserMapperTest {

    private final UserMapper mapper = new UserMapper();

    @Test
    void shouldMapDomainToDto() {
        User user = User.builder()
                .id(1L)
                .email("test@example.com")
                .firstName("John")
                .lastName("Doe")
                .avatar("avatar.png")
                .build();

        UserDto dto = mapper.toDto(user);

        assertThat(dto).isNotNull();
        assertThat(dto.getId()).isEqualTo(1L);
        assertThat(dto.getEmail()).isEqualTo("test@example.com");
        assertThat(dto.getFirstName()).isEqualTo("John");
        assertThat(dto.getLastName()).isEqualTo("Doe");
        assertThat(dto.getAvatar()).isEqualTo("avatar.png");
    }

    @Test
    void shouldMapDtoToDomain() {
        UserDto dto = UserDto.builder()
                .id(2L)
                .email("other@example.com")
                .firstName("Jane")
                .lastName("Doe")
                .avatar("avatar2.png")
                .build();

        User user = mapper.toDomain(dto);

        assertThat(user).isNotNull();
        assertThat(user.getId()).isEqualTo(2L);
        assertThat(user.getEmail()).isEqualTo("other@example.com");
        assertThat(user.getFirstName()).isEqualTo("Jane");
        assertThat(user.getLastName()).isEqualTo("Doe");
        assertThat(user.getAvatar()).isEqualTo("avatar2.png");
    }

    @Test
    void shouldReturnNullWhenInputIsNull() {
        assertThat(mapper.toDto(null)).isNull();
        assertThat(mapper.toDomain(null)).isNull();
    }
}
