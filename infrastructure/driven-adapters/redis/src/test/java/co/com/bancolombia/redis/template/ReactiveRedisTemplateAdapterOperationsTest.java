package co.com.bancolombia.redis.template;

import co.com.bancolombia.model.user.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.reactivecommons.utils.ObjectMapper;
import org.springframework.data.redis.connection.ReactiveRedisConnectionFactory;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class UserRedisTemplateAdapterTest {

    @Mock
    private ReactiveRedisConnectionFactory connectionFactory;

    @Mock
    private ObjectMapper mapper;

    private UserRedisTemplateAdapter adapter;

    @BeforeEach
    void setUp() {
        adapter = Mockito.spy(new UserRedisTemplateAdapter(connectionFactory, mapper));
    }

    @Test
    void getShouldBuildKeyWithPrefixUSER() {
        Long id = 123L;

        User expectedUser = User.builder()
                .id(id)
                .email("test@correo.com")
                .firstName("Test")
                .lastName("User")
                .avatar("avatar.png")
                .build();

        Mockito.doReturn(Mono.just(expectedUser))
                .when(adapter)
                .findById("USER:" + id);

        Mono<User> result = adapter.get(id);

        StepVerifier.create(result)
                .expectNext(expectedUser)
                .verifyComplete();

        verify(adapter).findById("USER:" + id);
    }

    @Test
    void saveShouldBuildKeyWithPrefixUSERAndUseFiveMinutesTtl() {
        Long id = 456L;

        User user = User.builder()
                .id(id)
                .email("another@correo.com")
                .firstName("Another")
                .lastName("User")
                .avatar("avatar2.png")
                .build();

        long expectedTtl = 300_000L;

        Mockito.doReturn(Mono.just(user))
                .when(adapter)
                .save("USER:" + id, user, expectedTtl);

        Mono<User> result = adapter.save(user);

        StepVerifier.create(result)
                .expectNext(user)
                .verifyComplete();

        verify(adapter).save(eq("USER:" + id), eq(user), eq(expectedTtl));
    }
}
