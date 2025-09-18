package com.zynn.mrpanda.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 消息息类型枚举
 *
 * @author dingpengkai
 * @date 2024-10-18
 */
@Getter
@AllArgsConstructor
public enum MessageTypeEnum {
    BIZ("业务消息"),
    SYSTEM("系统消息");

    private final String intro;
}
