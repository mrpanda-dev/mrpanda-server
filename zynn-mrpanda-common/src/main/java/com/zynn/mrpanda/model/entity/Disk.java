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
import java.time.LocalDateTime;

/**
 * 磁盘表
 *
 * @author dingpengkai
 * @since 2024-05-28
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("zynn_disk")
@AllArgsConstructor
@NoArgsConstructor
public class Disk extends Model<Disk> {

    private static final long serialVersionUID=1L;

    /**
     * 主键，唯一标识每条记录
     */
    @TableId(value = "id",type = IdType.AUTO)
    private Long id;

    /**
     * IP地址
     */
    @TableField("ip")
    private String ip;

    /**
     * 数据位置
     */
    @TableField("data_path")
    private String dataPath;

    /**
     * 资源访问路径
     */
    @TableField("url_path")
    private String urlPath;

    /**
     * 活跃状态 (0: 活跃, 1: 冻结)
     */
    @TableField("active_state")
    private Integer activeState;

    /**
     * 创建时间
     */
    @TableField("add_time")
    private LocalDateTime addTime;


    @Override
    protected Serializable pkVal() {
        return this.id;
    }

}
