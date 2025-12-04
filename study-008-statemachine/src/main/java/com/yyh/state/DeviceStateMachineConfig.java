package com.yyh.state;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.statemachine.action.Action;
import org.springframework.statemachine.config.EnableStateMachine;
import org.springframework.statemachine.config.StateMachineConfigurerAdapter;
import org.springframework.statemachine.config.builders.StateMachineConfigurationConfigurer;
import org.springframework.statemachine.config.builders.StateMachineStateConfigurer;
import org.springframework.statemachine.config.builders.StateMachineTransitionConfigurer;
import org.springframework.statemachine.persist.StateMachineRuntimePersister;

/**
 * @author meiko
 */
@Slf4j
@Configuration
@EnableStateMachine
public class DeviceStateMachineConfig extends StateMachineConfigurerAdapter<DeviceState, DeviceEvent> {

    @Autowired
    private StateMachineRuntimePersister<DeviceState, DeviceEvent, String> redisPersister;

    @Override
    public void configure(StateMachineConfigurationConfigurer<DeviceState, DeviceEvent> config) throws Exception {
        config.withPersistence().runtimePersister(redisPersister);
    }

    @Override
    public void configure(StateMachineStateConfigurer<DeviceState, DeviceEvent> states) throws Exception {
        states.withStates()
                .initial(DeviceState.INIT)
                .state(DeviceState.CONNECTED)
                .state(DeviceState.PORT_QUERIED)
                .state(DeviceState.SPECIAL_QUERIED)
                .state(DeviceState.TIME_SYNCED)
                .state(DeviceState.HISTORY_QUERIED)
                .state(DeviceState.ERROR)
                .end(DeviceState.FINISHED);
    }

    @Override
    public void configure(StateMachineTransitionConfigurer<DeviceState, DeviceEvent> transitions) throws Exception {
        transitions
                .withExternal().source(DeviceState.INIT).target(DeviceState.CONNECTED).event(DeviceEvent.CONNECT_EVENT)
                .action(connectAction())

                .and().withExternal().source(DeviceState.CONNECTED).target(DeviceState.PORT_QUERIED).event(DeviceEvent.QUERY_PORTS_EVENT)
                .action(queryPortAction())

                .and().withExternal().source(DeviceState.PORT_QUERIED).target(DeviceState.SPECIAL_QUERIED).event(DeviceEvent.QUERY_SPECIAL_EVENT)
                .action(querySpecialAction())

                .and().withExternal().source(DeviceState.SPECIAL_QUERIED).target(DeviceState.TIME_SYNCED).event(DeviceEvent.SYNC_TIME_EVENT)
                .action(syncTimeAction())

                .and().withExternal().source(DeviceState.TIME_SYNCED).target(DeviceState.HISTORY_QUERIED).event(DeviceEvent.QUERY_HISTORY_EVENT)
                .action(queryHistoryAction())

                .and().withExternal().source(DeviceState.HISTORY_QUERIED).target(DeviceState.FINISHED).event(DeviceEvent.DONE_EVENT)

                // TIMEOUT 转到 ERROR（并执行 timeoutAction）
                .and().withExternal().source(DeviceState.CONNECTED).target(DeviceState.ERROR).event(DeviceEvent.TIMEOUT)
                .action(timeoutAction())
                .and().withExternal().source(DeviceState.PORT_QUERIED).target(DeviceState.ERROR).event(DeviceEvent.TIMEOUT)
                .action(timeoutAction())
                .and().withExternal().source(DeviceState.SPECIAL_QUERIED).target(DeviceState.ERROR).event(DeviceEvent.TIMEOUT)
                .action(timeoutAction())
                .and().withExternal().source(DeviceState.TIME_SYNCED).target(DeviceState.ERROR).event(DeviceEvent.TIMEOUT)
                .action(timeoutAction())
                .and().withExternal().source(DeviceState.HISTORY_QUERIED).target(DeviceState.ERROR).event(DeviceEvent.TIMEOUT)
                .action(timeoutAction())

                // ROLLBACK -> 回到 INIT（示例）
                .and().withExternal().source(DeviceState.ERROR).target(DeviceState.INIT).event(DeviceEvent.ROLLBACK)
                .action(rollbackAction());
    }

    // =========== actions ===========

    @Bean
    public Action<DeviceState, DeviceEvent> connectAction() {
        return (ctx) -> {
            String deviceId = (String) ctx.getMessageHeader("deviceId");
            log.info("连接设备：{}", deviceId);
        };
    }

    @Bean
    public Action<DeviceState, DeviceEvent> queryPortAction() {
        return (ctx) -> {
            int version = (int) ctx.getMessageHeader("version");
            String deviceId = (String) ctx.getMessageHeader("deviceId");

            if (version >= 20) {
                log.info("{}: 查询部分端口信息", deviceId);
                // 调用你的部分端口查询逻辑
            } else {
                log.info("{}: 查询全部端口信息", deviceId);
                // 调用你的所有端口查询逻辑
            }
        };
    }

    @Bean
    public Action<DeviceState, DeviceEvent> querySpecialAction() {
        return (ctx) -> {
            int version = (int) ctx.getMessageHeader("version");
            String deviceId = (String) ctx.getMessageHeader("deviceId");

            if (version >= 20) {
                log.info("{}: 查询部分特殊信息", deviceId);
                // 你的部分特殊信息逻辑
            } else {
                log.info("{}: 查询全部特殊信息", deviceId);
                // 你的全部特殊信息逻辑
            }
        };
    }

    @Bean
    public Action<DeviceState, DeviceEvent> syncTimeAction() {
        return (ctx) -> {
            String deviceId = (String) ctx.getMessageHeader("deviceId");
            log.info("正在校时：{}", deviceId);
            // 校时逻辑
        };
    }

    @Bean
    public Action<DeviceState, DeviceEvent> queryHistoryAction() {
        return (ctx) -> {
            String deviceId = (String) ctx.getMessageHeader("deviceId");
            log.info("查询历史数据：{}", deviceId);
            // 历史数据查询逻辑
        };
    }

    @Bean
    public Action<DeviceState, DeviceEvent> timeoutAction() {
        return ctx -> {
            String deviceId = (String) ctx.getMessageHeader("deviceId");
            log.info("TIMEOUT -> move to ERROR for {}", deviceId);
            // 可以发告警（Watchdog 也会发）
        };
    }

    @Bean
    public Action<DeviceState, DeviceEvent> rollbackAction() {
        return ctx -> {
            String deviceId = (String) ctx.getMessageHeader("deviceId");
            log.info("ROLLBACK executed for {}", deviceId);
        };
    }
}
