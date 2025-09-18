package com.zynn.mrpanda.model.param;

import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 发布任务参数
 *
 * @author
 * @since 2024-12-19
 */
@Data
public class PublishTaskParam {

    /**
     * 任务标题
     */
    private String taskTitle;

    /**
     * 任务类型 看枚举值
     */
    @NotNull(message = "任务类型不能为空")
    private String taskType;

    /**
     *  任务条件
     */
    @NotBlank(message = "任务条件不能为空")
    private String taskCondition;

    /**
     * 奖励积分
     */
//    @NotNull(message = "奖励积分不能为空")
//    @Min(value = 1, message = "奖励积分至少0.1积分")
    private Integer rewardPoints = 0;

    /**
     * 参与人数上限
     */
//    @NotNull(message = "参与人数上限不能为空")
//    @Min(value = 1, message = "参与人数上限必须大于0")
    private Integer maxParticipants = 1000000;

    /**
     * 任务时长
     */
//    @NotNull(message = "任务时长不能为空")
//    @Min(value = 1, message = "任务时长必须大于0")
    private Integer taskDuration =31536000;

    /**
     * 商品id
     */
    private Long productId;

    /**
     * 商品数量
     */
    private Integer productQuantity;

    /**
     * 上传图片后返回的ids
     */
    private Long taskImages;




}
