package com.yyh.state;

/**
 * @author meiko
 */

public enum DeviceEvent {

    /**
     * 连接
     */
    CONNECT_EVENT,

    /**
     * 查询端口
     */
    QUERY_PORTS_EVENT,

    /**
     * 查询adv ml 等
     */
    QUERY_SPECIAL_EVENT,
    /**
     * 校时
     */
    SYNC_TIME_EVENT,
    /**
     * 查询历史记录
     */
    QUERY_HISTORY_EVENT,
    /**
     * 完成
     */
    DONE_EVENT,

    /**
     * Watchdog 发起的超时事件
     */
    TIMEOUT,
    /**
     * Watchdog 发起回滚（可选）
     */
    ROLLBACK
}
