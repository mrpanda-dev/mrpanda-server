package com.zynn.mrpanda.community.controller;

import com.zynn.mrpanda.common.result.R;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RestController;
import com.zynn.mrpanda.service.CommtyReportService;
import com.zynn.mrpanda.model.param.commtyreport.CommtyReportSaveParam;

/**
 * @author xingweilei
 * @since 2025-08-05
 */
@RestController
@RequestMapping("/report")
public class CommtyReportController {

    @Autowired
    private CommtyReportService commtyReportService;

    /**
     * 新增举报记录信息
     */
    @PostMapping("/save")
    public R<Boolean> save(@Validated @RequestBody CommtyReportSaveParam param) {
        return R.ok(commtyReportService.save(param));
    }


}
