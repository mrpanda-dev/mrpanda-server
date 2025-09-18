package com.zynn.mrpanda.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableField;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * 社区聊天—群分类表
 *
 * @author xingweilei
 * @since 2025-06-23
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("zynn_commty_classify")
@AllArgsConstructor
@NoArgsConstructor
public class CommtyClassify extends Model<CommtyClassify> {

    private static final long serialVersionUID=1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 分类名称
     */
    @TableField("name")
    private String name;

    /**
     * 分类：0-官方群、1-美食、2-玩乐、3-出行、4-生活、5-健康
     */
    @TableField("type")
    private Integer type;

    /**
     * 分类图标：选中
     */
    @TableField("select_file_url")
    private String selectFileUrl;
    /**
     * 分类图标:未选中
     */
    @TableField("round_file_url")
    private String roundFileUrl;
    /**
     * 分类图标:未选中
     */
    @TableField("default_file_url")
    private String defaultFileUrl;
    /**
     * 聊天图标
     */
    @TableField("chat_file_url")
    private String chatFileUrl;

    /**
     * 排序
     */
    @TableField("order_num")
    private Integer orderNum;

    /**
     *
     */
    @TableField("is_delete")
    private Boolean isDelete;
    /**
     * 分类提示
     */
    @TableField("tips")
    private String tips;


    @Override
    protected Serializable pkVal() {
        return this.id;
    }

}
