package com.zynn.mrpanda.model.param;

import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

/**
 * @author dingpengkai
 * @description: 分页 + 排序公共参数
 * @date 2024-06-21
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class PageOrderParam extends SortParam {
    /**
     * 页码
     */
    @Min(value = 1, message = "{param.pageNum.size}")
    private Integer pageNum = 1;
    /**
     * 分页大小
     */
    @NotNull(message = "{param.pageSize.size}")
    private Integer pageSize = 10;

}
