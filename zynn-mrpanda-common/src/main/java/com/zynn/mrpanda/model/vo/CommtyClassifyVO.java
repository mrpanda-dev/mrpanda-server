package com.zynn.mrpanda.model.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * 社区聊天—群分类表 VO
 * @author xingweilei
 * @date 2025-06-23
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
public class CommtyClassifyVO {
    /**
     * 分类名称
     */
    private String name;
    /**
     * 分类：0-官方群、1-美食、2-玩乐、3-出行、4-生活、5-健康
     */
    private Integer type;
    /**
     * 分类图标：选中
     */
    private String selectFileUrl;
    /**
     * 分类图标:未选中
     */
    private String roundFileUrl;
    /**
     * 分类图标:未选中
     */
    private String defaultFileUrl;
    /**
     * 聊天图标
     */
    private String chatFileUrl;

    /**
     * 排序
     */
    private Integer orderNum;
    /**
     * 分类提示
     */
    private String tips;
}
