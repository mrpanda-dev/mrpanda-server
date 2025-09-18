package com.zynn.mrpanda.model.vo.activity;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.zynn.mrpanda.model.dto.SessionsByDateDTO;
import com.zynn.mrpanda.model.dto.activity.ActivitySessionDTO;
import lombok.Data;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 活动VO
 */
@Data
public class ActivityVO {

    /**
     * 活动ID
     */
    private Long id;

    /**
     * 活动名称
     */
    private String name;

    /**
     * 活动描述
     */
    private String description;

    /**
     * 活动地点
     */
    private String location;

    /**
     * 活动开始日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date startDate;

    /**
     * 活动结束日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date endDate;

    /**
     * 活动状态：0-未开始，1-进行中，2-已结束
     */
    private Integer status;

    /**
     * 活动规则
     */
    private String rules;

    /**
     * 场次列表
     */
    private List<ActivitySessionDTO> sessions;
    /**
     * 按日期分组的场次列表
     */
    private List<SessionsByDateDTO> sessionsByDate;
} 