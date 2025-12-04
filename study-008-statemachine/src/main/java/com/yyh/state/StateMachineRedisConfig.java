package com.yyh.state;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.statemachine.data.redis.RedisStateMachineContextRepository;
import org.springframework.statemachine.data.redis.RedisStateMachinePersister;
import org.springframework.statemachine.persist.StateMachineRuntimePersister;

/**
 * @author meiko
 */
@Configuration
public class StateMachineRedisConfig {

    @Bean
    public RedisStateMachineContextRepository<DeviceState, DeviceEvent> redisStateMachineContextRepository(RedisConnectionFactory cf) {
        return new RedisStateMachineContextRepository<>(cf);
    }

    @Bean
    public StateMachineRuntimePersister<DeviceState, DeviceEvent, String> stateMachineRuntimePersister(
            RedisStateMachineContextRepository<DeviceState, DeviceEvent> repo) {
        return new RedisStateMachinePersister<>(repo);
    }
}
