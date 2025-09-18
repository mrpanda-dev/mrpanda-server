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
 * 文件中控表
 *
 * @author dingpengkai
 * @since 2024-06-11
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("zynn_file_console")
@AllArgsConstructor
@NoArgsConstructor
public class FileConsole extends Model<FileConsole> {

    private static final long serialVersionUID=1L;

    /**
     * 自增主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 文件表名
     */
    @TableField("file_table_name")
    private String fileTableName;

    /**
     * ID下限（包含）
     */
    @TableField("lower_limit")
    private Long lowerLimit;

    /**
     * ID上限（包含）
     */
    @TableField("upper_limit")
    private Long upperLimit;


    @Override
    protected Serializable pkVal() {
        return this.id;
    }

}
