package com.zynn.mrpanda.model.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 移动端版本更新表 VO
 * @author caibaiqiang
 * @date 2025-02-11
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AppVersionVO {
    /**
     * 版本ID
     */
    private Long id;
    /**
     * 平台（1-iOS, 2-Android, 3-HarmonyOS）
     */
    private Integer platform;
    /**
     * 内部版本号（纯数字，如：20240101）
     */
    private Integer versionCode;
    /**
     * 对外版本号（如：v2.1.3）
     */
    private String versionName;
    /**
     * 更新标题（如：全新功能上线！）
     */
    private String updateTitle;
    /**
     * 更新内容描述
     */
    private String updateDescription;
    /**
     * 更新类型（1-强制更新, 2-推荐更新, 3-静默更新）
     */
    private Integer updateType;

    /**
     * 最后版本号
     */
    private String lastVersionName;

}
