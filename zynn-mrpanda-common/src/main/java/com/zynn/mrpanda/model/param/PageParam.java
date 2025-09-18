package com.zynn.mrpanda.model.param;

import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

/**
 * @description: 分页公共参数
 * @author: dingpengkai
 * @date: 2024/5/29 14:47
 */
@Data
public class PageParam {
    /**
     * 页码
     */
    @Min(value = 1, message = "pageNum 必须大于 0")
    private Integer pageNum = 1;
    /**
     * 分页大小
     */
    @NotNull(message = "pageSize 不能为空")
    private Integer pageSize = 10;
}
