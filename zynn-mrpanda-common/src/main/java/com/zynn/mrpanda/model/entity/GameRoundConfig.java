package com.zynn.mrpanda.model.entity;


import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * 游戏轮次配置实体类
 *
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("zynn_game_round_config")
public class GameRoundConfig implements Serializable {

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
     * 游戏轮次
     */
    @TableField("game_round")
    private Integer gameRound;

    /**
     * 轮次开始时间
     */
    @TableField("round_start_time")
    private Date roundStartTime;

    /**
     * 轮次结束时间
     */
    @TableField("round_end_time")
    private Date roundEndTime;

    /**
     * 本轮淘汰的区域编号
     */
    @TableField("eliminated_area_number")
    private Integer eliminatedAreaNumber;

    /**
     * 剩余区域编号（逗号分隔）
     */
    @TableField("remaining_areas")
    private String remainingAreas;

    /**
     * 轮次状态：0-未开始，1-进行中，2-已结束
     */
    @TableField("status")
    private Integer status;

    /**
     * 创建时间
     */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private Date createTime;

    /**
     * 当前论的区域ids
     */
    @TableField("area_ids")
    private String areaIds;

    /**
     * 更新时间
     */
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;

    // 游戏状态枚举
    public enum RoundStatus {
        NOT_STARTED(0, "未开始"),
        IN_PROGRESS(1, "进行中"),
        FINISHED(2, "已结束");

        private final Integer code;
        private final String desc;

        RoundStatus(Integer code, String desc) {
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