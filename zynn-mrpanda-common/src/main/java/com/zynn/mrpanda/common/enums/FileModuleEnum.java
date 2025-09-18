package com.zynn.mrpanda.common.enums;


import lombok.Getter;

@Getter
public enum FileModuleEnum {
    /**
     * 账号模块
     */
    ACCOUNT("account"),
    USER("user"),
    OTHERS("others"),

    ;

    String code;

    FileModuleEnum(String code) {
        this.code = code;
    }

    public static FileModuleEnum getByCode(String code) {
        for (FileModuleEnum module : FileModuleEnum.values()) {
            if (module.getCode().equals(code)) {
                return module;
            }
        }
        return null;
    }
}