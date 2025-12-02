package co.com.bancolombia.redis.template;

import co.com.bancolombia.model.user.User;
import co.com.bancolombia.model.user.gateways.UserCacheGateway;
import co.com.bancolombia.redis.template.helper.ReactiveTemplateAdapterOperations;
import co.com.bancolombia.redis.template.model.UserCacheData;
import lombok.RequiredArgsConstructor;
import org.reactivecommons.utils.ObjectMapper;
import org.springframework.data.redis.connection.ReactiveRedisConnectionFactory;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
public class UserRedisTemplateAdapter
        extends ReactiveTemplateAdapterOperations<User, String, UserCacheData>
        implements UserCacheGateway {

    private static final String USER_KEY_PREFIX = "USER:";
    private static final long TTL_MILLIS = 5 * 60 * 1000;

    public UserRedisTemplateAdapter(ReactiveRedisConnectionFactory connectionFactory,
                                    ObjectMapper mapper) {

        super(connectionFactory, mapper, d -> mapper.map(d, User.class));
    }

    private String buildKey(Long id) {
        return USER_KEY_PREFIX + id;
    }

    @Override
    public Mono<User> get(Long id) {
        return findById(buildKey(id));
    }

    @Override
    public Mono<User> save(User user) {
        return save(buildKey(user.getId()), user, TTL_MILLIS);
    }
}