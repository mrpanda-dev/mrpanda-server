package com.zynn.mrpanda.model.entity;


import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * 场次淘汰记录实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("zynn_session_elimination")
public class SessionElimination implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 场次ID
     */
    @TableField("session_id")
    private Long sessionId;

    /**
     * 游戏轮次（第几轮）
     */
    @TableField("game_round")
    private Integer gameRound;

    /**
     * 区域编号（第几个区域）
     */
    @TableField("area_number")
    private Integer areaNumber;

    /**
     * 区域ID（关联活动区域表）
     */
    @TableField("area_id")
    private Long areaId;

    /**
     * 是否被淘汰：0-未淘汰，1-已淘汰
     */
    @TableField("is_eliminated")
    private Boolean isEliminated;

    /**
     * 淘汰时间
     */
    @TableField("elimination_time")
    private Date eliminationTime;

    /**
     * 创建时间
     */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private Date createTime;

    /**
     * 更新时间
     */
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;


    // 淘汰状态枚举
    public enum EliminationStatus {
        NOT_ELIMINATED(0, "未淘汰"),
        ELIMINATED(1, "已淘汰");

        private final Integer code;
        private final String desc;

        EliminationStatus(Integer code, String desc) {
            this.code = code;
            this.desc = desc;
        }

        public Integer getCode() {
            return code;
        }

        public String getDesc() {
            return desc;
        }
    }
}
