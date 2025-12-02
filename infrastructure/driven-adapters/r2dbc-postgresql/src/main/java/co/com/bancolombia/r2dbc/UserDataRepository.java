package co.com.bancolombia.r2dbc;

import co.com.bancolombia.r2dbc.entity.UserData;
import org.springframework.data.repository.query.ReactiveQueryByExampleExecutor;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;

public interface UserDataRepository extends ReactiveCrudRepository<UserData, Long>, ReactiveQueryByExampleExecutor<UserData> {
    Flux<UserData> findByFirstNameContainingIgnoreCase(String firstName);
}
