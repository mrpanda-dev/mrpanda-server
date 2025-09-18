package com.zynn.mrpanda.api.controller;

import cn.hutool.core.bean.BeanUtil;
import com.zynn.mrpanda.common.result.R;
import com.zynn.mrpanda.model.entity.Banner;
import com.zynn.mrpanda.model.entity.BannerTask;
import com.zynn.mrpanda.model.vo.BannerTaskVO;
import com.zynn.mrpanda.model.vo.BannerVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/banner")
@Slf4j
public class BannerController {


    @GetMapping("/list")
    public R<List<BannerVO>> getBannerList() {
        Banner banner = new Banner();
        List<Banner> banners = banner.selectAll();
        List<BannerVO> vos = BeanUtil.copyToList(banners, BannerVO.class);
        return R.ok(vos);
    }


    @GetMapping("/fixed-task")
    public R<List<BannerTaskVO>> getFixedTaskList() {
        BannerTask bannerTask = new BannerTask();
        List<BannerTask> bannerTasks = bannerTask.selectAll();
        List<BannerTaskVO> vos = BeanUtil.copyToList(bannerTasks, BannerTaskVO.class);
        return R.ok(vos);
    }




}
