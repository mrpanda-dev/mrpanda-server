package com.zynn.mrpanda.controller;

import cn.dev33.satoken.annotation.SaIgnore;
import com.zynn.mrpanda.common.result.R;
import com.zynn.mrpanda.model.vo.DictionaryOptionVO;
import com.zynn.mrpanda.service.DictionaryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author caibq
 * @date 2025/6/12
 * @description:  字典管理
 */
@RestController
@RequestMapping("/dictionary")
public class DictionaryController {

    @Autowired
    private DictionaryService dictionaryService;

    /**
     * 获取商家类型下拉框选项
     *
     * @return 商家类型选项列表
     */
    @GetMapping("/merchant-type")
    @SaIgnore
    public R<List<DictionaryOptionVO>> getMerchantTypeOptions(@RequestParam String dictType) {
        List<DictionaryOptionVO> options = dictionaryService.getOptions(dictType);
        return R.ok(options);
    }

    /**
     * 任务类型下拉框
     */
    @GetMapping("/task-type")
    @SaIgnore
    public R<List<DictionaryOptionVO>> getTaskTypeOptions(@RequestParam String dictType) {
        List<DictionaryOptionVO> options = dictionaryService.getOptions(dictType);
        return R.ok(options);
    }




}
