package co.com.bancolombia.usecase.user;

import co.com.bancolombia.model.user.User;
import co.com.bancolombia.model.user.gateways.*;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
public class UserUseCase {
    private final UserRepository userRepository;
    private final ExternalUserGateway externalUserGateway;
    private final UserCacheGateway userCacheGateway;
    private final String USER_NOT_FOUND="USUARIO NO ENCONTRADO";
    private final String USER_NOT_SAVED="USUARIO NO GUARDADO";
    private final UserEventGateway userEventGateway;
    private final UserNoSqlRepository userNoSqlRepository;

    public Mono<User> createUserFromExternal(Long id) {
        return userRepository.findById(id)
                .flatMap(existingUser ->
                        userCacheGateway.save(existingUser)
                                .thenReturn(existingUser)
                )
                .switchIfEmpty(
                        externalUserGateway.fetchUserByExternalId(id)
                                .switchIfEmpty(Mono.error(
                                        new RuntimeException("USUARIO NO EXISTE EN REQRES")
                                ))
                                .flatMap(userRepository::saveUser)
                                .flatMap(user ->
                                        Mono.when(
                                                        userCacheGateway.save(user),
                                                        userNoSqlRepository.saveUppercase(user),
                                                        userEventGateway.sendUserCreatedEvent(user)
                                                )
                                                .thenReturn(user)
                                )
                );
    }

    public Mono<User> createUser(User user) {
        return userRepository.saveUser(user)
                .switchIfEmpty(Mono.error(new IllegalArgumentException(USER_NOT_SAVED)))
                .flatMap(saved ->
                        userEventGateway.sendUserCreatedEvent(saved)
                                .thenReturn(saved)
                );
    }

    public Mono<User> findUserById(Long id) {
        return userCacheGateway.get(id)
                .switchIfEmpty(
                        userRepository.findById(id)
                                .switchIfEmpty(Mono.error(new RuntimeException(USER_NOT_FOUND)))
                                .flatMap(userCacheGateway::save)
                );
    }

    public Flux<User> findAllUsers() {
        return userRepository.findAll();
    }

    public Flux<User> findUsersByFirstName(String name) {
        return userRepository.findByFirstName(name);
    }

}
