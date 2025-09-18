package com.zynn.mrpanda.model.param;

import lombok.Data;

/**
 * @author caibq
 * @date 2025/6/30
 * @description:
 */
@Data
public class GameParam {


    /**
     * 场次id
     */
    private Long sessionId;

    /**
     * 区域id
     */
    private Long areaId;

    /**
     * 区域编号
     */
    private Integer areaNumber;

    /**
     * 经度
     */
    private Double longitude;

    /**
     * 纬度
     */
    private Double latitude;

    /**
     * 楼层号
     */
    private Integer floorNum;

    /**
     * 游戏轮数
     */
    private Integer gameRound;

    /**
     * 扫码维修带签名
     */
    private String data;


}
