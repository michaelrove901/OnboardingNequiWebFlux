package co.com.bancolombia.dynamodb;

import co.com.bancolombia.dynamodb.helper.TemplateAdapterOperations;
import co.com.bancolombia.model.user.User;
import co.com.bancolombia.model.user.gateways.UserNoSqlRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.reactivecommons.utils.ObjectMapper;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedAsyncClient;

@Slf4j
@Repository
public class UserDynamoDBAdapter
        extends TemplateAdapterOperations<User, String, UserDynamoEntity>
        implements UserNoSqlRepository {

    public UserDynamoDBAdapter(DynamoDbEnhancedAsyncClient dynamoClient, ObjectMapper mapper) {
        super(dynamoClient,
                mapper,
                d -> mapper.map(d, User.class),
                "users_uppercase");
    }

    @Override
    public Mono<User> saveUppercase(User user) {
        User upper = new User(
                user.getId(),
                user.getEmail() != null ? user.getEmail().toUpperCase() : null,
                user.getFirstName() != null ? user.getFirstName().toUpperCase() : null,
                user.getLastName() != null ? user.getLastName().toUpperCase() : null,
                user.getAvatar()
        );

        log.info("Guardando usuario en DynamoDB users_uppercase id={}, email={}",
                upper.getId(), upper.getEmail());

        return save(upper).thenReturn(upper);
    }

}