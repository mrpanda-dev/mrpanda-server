package com.zynn.mrpanda.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * 文件表
 *
 * @author dingpengkai
 * @since 2024-06-11
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
public class File extends Model<File> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键，唯一标识每条记录
     */
    @TableId("id")
    private Long id;

    /**
     * 文件磁盘ID
     */
    @TableField("disk_id")
    private Long diskId;

    /**
     * 服务端文件路径
     */
    @TableField("server_path")
    private String serverPath;

    /**
     * 文件后缀名
     */
    @TableField("ftype")
    private String ftype;

    /**
     * 大小 (B)
     */
    @TableField("size")
    private Long size;

    /**
     * 最后修改时间 (到秒的时间戳，eg: 1719382697)
     */
    @TableField("mtime")
    private Long mtime;

    /**
     * 添加时间
     */
    @TableField("add_time")
    private LocalDateTime addTime;

    /**
     * 添加人ID
     */
    @TableField("add_user_id")
    private Long addUserId;

    /**
     * 文件标识符
     */
    @TableField("mark")
    private String mark;

    /**
     * 状态 0：可用，1：已删除
     */
    @TableField("state")
    private Integer state;

    /**
     * 删除时间
     */
    @TableField("del_time")
    private LocalDateTime delTime;

}
