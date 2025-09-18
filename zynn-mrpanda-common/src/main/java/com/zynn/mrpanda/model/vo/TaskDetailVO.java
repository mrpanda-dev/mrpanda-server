package com.zynn.mrpanda.model.vo;


import com.fasterxml.jackson.annotation.JsonInclude;
import com.zynn.mrpanda.model.dto.SimpleFileDTO;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 任务详情VO
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TaskDetailVO {

    // ==================== 商家详细信息 ====================

    /**
     * 商家ID
     */
    private Long merchantId;

    /**
     * 商家名称
     */
    private String merchantName;

    /**
     * 商家地址
     */
    private String merchantAddress;

    /**
     * 营业时间（格式：08:00-22:00）
     */
    private String businessHours;

    /**
     * 商家联系电话
     */
    private String merchantPhone;

    /**
     * 商家Logo图片URL
     */
    private String merchantLogo;

    /**
     * 商家类型：1-美食，2-娱乐，3-出行，4-生活
     */
    private String merchantType;

    /**
     * 商家简介/描述
     */
    private String merchantDescription;

    /**
     * 商家经度坐标
     */
    private BigDecimal merchantLongitude;

    /**
     * 商家纬度坐标
     */
    private BigDecimal merchantLatitude;

    /**
     * 商家图片URL列表
     */
    private List<SimpleFileDTO> merchantImages;

    /**
     * 商家头图
     */
    private SimpleFileDTO coverImage;


    // ==================== 距离信息 ====================

    /**
     * 距离用户的距离（米）
     */
    private Double distance;

    /**
     * 距离描述（如：1.2km、500m）
     */
    private String distanceDesc;

    /**
     * 商家任务列表
     */
    private List<MerchantTask> merchantTaskList;


    @Getter
    @AllArgsConstructor
    @NoArgsConstructor
    @Setter
    public static class MerchantTask {

        // ==================== 基本任务信息 ====================

        /**
         * 任务ID
         */
        private Long id;

        /**
         * 任务标题
         */
        private String taskTitle;

        /**
         * 任务类型：CONSUMPTION:支付消费 NFC:NFC打卡
         */
        private String taskType;

        /**
         * 任务类型描述
         */
        private String taskTypeDesc;

        /**
         * 任务完成条件
         */
        private String taskCondition;

        /**
         * 奖励积分
         */
        private Integer rewardPoints;

        /**
         * 最大参与人数
         */
        private Integer maxParticipants;

        /**
         * 当前参与人数
         */
        private Integer currentParticipants;

        /**
         * 已完成任务人数
         */
        private Integer completedParticipants;

        /**
         * 剩余参与名额
         */
        private Integer remainingParticipants;

        /**
         * 任务开始时间
         */
        private LocalDateTime startTime;

        /**
         * 任务结束时间
         */
        private LocalDateTime endTime;

        /**
         * 剩余时间（秒）
         */
        private Long remainingTime;

        /**
         * 格式化的剩余时间（如：2天3小时15分钟）
         */
        private String remainingTimeDesc;

        /**
         * 任务状态：1-进行中，2-已结束
         */
        private Integer status;

        /**
         * 任务状态描述
         */
        private String statusDesc;

        /**
         * 任务图片URL列表
         */
        private List<String> taskImages;

        /**
         * 任务分类
         */
        private String taskCategory;



        // ==================== 用户参与状态 ====================

        /**
         * 用户是否已参与该任务
         */
        private Boolean hasParticipated = false;

        /**
         * 用户参与记录ID
         */
        private Long participationId;

        /**
         * 用户参与状态：1-进行中,2-任务完成待领奖励,3-已领取奖励，4-任务失败
         */
        private Integer participationStatus;

        /**
         * 用户参与状态描述
         */
        private String participationStatusDesc;

        /**
         * 用户参与任务时间
         */
        private LocalDateTime participateTime;

        /**
         * 用户完成任务时间
         */
        private LocalDateTime completeTime;

        /**
         * 用户领取奖励时间
         */
        private LocalDateTime rewardTime;

        /**
         * 用户获得的奖励积分
         */
        private Integer userRewardPoints;

        // ==================== 操作控制 ====================

        /**
         * 用户是否可以参与任务
         */
        private Boolean canParticipate = false;

//    /**
//     * 不能参与的原因（当canParticipate=false时）
//     */
//    private String cannotParticipateReason;

        /**
         * 可用操作：PARTICIPATE-参与，COMPLETE-完成，CLAIM-领取奖励，NONE-无操作
         */
        private String availableAction;

        /**
         * 操作按钮文案（如：立即参与、完成任务、领取奖励）
         */
        private String actionButtonText;

        /**
         * 任务创建时间
         */
        private LocalDateTime createTime;

        //=================== 图片文件信息 ==================
        //任务图片信息
        private List<SimpleFileDTO> files;

    }

}