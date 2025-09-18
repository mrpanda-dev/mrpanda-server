package com.zynn.mrpanda.api.controller;

import cn.dev33.satoken.annotation.SaIgnore;
import com.zynn.mrpanda.common.result.R;
import com.zynn.mrpanda.model.vo.AppVersionVO;
import com.zynn.mrpanda.service.AppVersionService;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * @author caibaiqiang
 * @since 2025-02-11
 */
@RestController
@RequestMapping("/appVersion")
public class AppVersionController {

    @Autowired
    private AppVersionService appVersionService;
    /**
     * 返回对应app的最新版本号
     */
    @GetMapping("/getLatestVersion")
    @SaIgnore
    public R<Map<String, AppVersionVO>> getLatestVersion() {
        Map<String, AppVersionVO> vo = appVersionService.getLatestVersion();
        if (ObjectUtils.isEmpty(vo)) {
            return R.ok(new HashMap<>());
        }
        return R.ok(vo);
    }





}
