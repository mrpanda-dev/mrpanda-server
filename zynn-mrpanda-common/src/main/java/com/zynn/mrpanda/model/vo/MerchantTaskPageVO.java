package com.zynn.mrpanda.model.vo;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.Data;

import java.util.List;

/**
 * 商家任务列表分页结果VO
 */
@Data
public class MerchantTaskPageVO {

    /**
     * 任务记录列表
     */
    private List<MerchantTaskListVO> records;

    /**
     * 总记录数
     */
    private Long total;

    /**
     * 每页大小
     */
    private Long size;

    /**
     * 当前页
     */
    private Long current;

    /**
     * 总页数
     */
    private Long pages;

    /**
     * 进行中任务数量
     */
    private Integer runningTaskNum;

    /**
     * 总任务数量
     */
    private Integer totalTaskNum;

    /**
     * 从MyBatis-Plus的Page对象构建
     */
    public static MerchantTaskPageVO build(Page<MerchantTaskListVO> page, Integer runningTaskNum, Integer totalTaskNum) {
        MerchantTaskPageVO vo = new MerchantTaskPageVO();
        vo.setRecords(page.getRecords());
        vo.setTotal(page.getTotal());
        vo.setSize(page.getSize());
        vo.setCurrent(page.getCurrent());
        vo.setPages(page.getPages());
        vo.setRunningTaskNum(runningTaskNum);
        vo.setTotalTaskNum(totalTaskNum);
        return vo;
    }





}
