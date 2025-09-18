package com.zynn.mrpanda.common.enums;


import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum StateEnum {
    NORMAL(0, "正常"),
    DELETE(1, "删除");

    private final Integer state;
    private final String desc;
    public static StateEnum of(Integer state) {
        if (state == null) {
            return null;
        }
        for (StateEnum stateEnum : StateEnum.values()) {
            if (stateEnum.getState().equals(state)) {
                return stateEnum;
            }
        }
        return null;
    }
}
