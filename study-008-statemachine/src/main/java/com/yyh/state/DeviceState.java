package com.yyh.state;

/**
 * @author meiko
 */

public enum DeviceState {
    /**
     * 初始化00
     */
    INIT,
    /**
     * 连接完成
     */
    CONNECTED,
    /**
     * 查询端口
     */
    PORT_QUERIED,
    /**
     * 查询adv ml 等
     */
    SPECIAL_QUERIED,
    /**
     * 校时
     */
    TIME_SYNCED,
    /**
     * 查询历史数据
     */
    HISTORY_QUERIED,
    /**
     * 完成
     */
    FINISHED,
    /**
     * 错误
     */
    ERROR,
}
