package com.zynn.mrpanda.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 移动端版本更新表
 *
 * @author caibaiqiang
 * @since 2025-02-11
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("zynn_app_version")
@AllArgsConstructor
@NoArgsConstructor
public class AppVersion extends Model<AppVersion> {

    private static final long serialVersionUID=1L;

    /**
     * 版本ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 平台（1-iOS, 2-Android, 3-HarmonyOS）
     */
    @TableField("platform")
    private Integer platform;

    /**
     * 内部版本号（纯数字，如：20240101）
     */
    @TableField("version_code")
    private Integer versionCode;

    /**
     * 对外版本号（如：v2.1.3）
     */
    @TableField("version_name")
    private String versionName;

    /**
     * 更新标题（如：全新功能上线！）
     */
    @TableField("update_title")
    private String updateTitle;

    /**
     * 更新内容描述
     */
    @TableField("update_description")
    private String updateDescription;

    /**
     * 更新类型（1-强制更新, 2-推荐更新, 3-静默更新）
     */
    @TableField("update_type")
    private Integer updateType;


    @Override
    protected Serializable pkVal() {
        return this.id;
    }

}
