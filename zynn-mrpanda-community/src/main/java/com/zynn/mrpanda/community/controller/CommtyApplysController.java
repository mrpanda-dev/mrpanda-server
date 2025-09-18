package com.zynn.mrpanda.community.controller;

import cn.dev33.satoken.stp.StpUtil;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import com.zynn.mrpanda.service.CommtyApplysService;
import com.zynn.mrpanda.common.result.PageResult;
import com.zynn.mrpanda.common.result.R;
import com.zynn.mrpanda.model.param.commtyapplys.CommtyApplysSaveParam;
import com.zynn.mrpanda.model.param.commtyapplys.CommtyApplysUpdateParam;
import com.zynn.mrpanda.model.param.commtyapplys.CommtyApplysListPageParam;
import com.zynn.mrpanda.model.dto.CommtyApplysDTO;
import com.zynn.mrpanda.model.vo.CommtyApplysVO;
import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import java.util.List;
import org.apache.commons.lang3.ObjectUtils;
import cn.hutool.core.collection.CollUtil;

/**
 * @author xingweilei
 * @since 2025-06-23
 */
@RestController
@RequestMapping("/applys")
public class CommtyApplysController {

    @Autowired
    private CommtyApplysService commtyApplysService;

    /**
     * 新增社区聊天-好友申请记录表信息
     */
    @PostMapping("/save")
    public R<String> save(@Validated @RequestBody CommtyApplysSaveParam param) {
        param.setFromId(StpUtil.getLoginIdAsLong());
        return R.ok(commtyApplysService.save(param));
    }

    /**
     * 修改社区聊天-好友申请记录表信息
     */
    @PostMapping("/update")
    public R<String> update(@Validated @RequestBody CommtyApplysUpdateParam param) {
        return R.ok(commtyApplysService.update(param));
    }

    /**
     * 分页查询社区聊天-好友申请记录表信息
     */
    @Deprecated
    @PostMapping("/list-page")
    public R<PageResult<CommtyApplysVO>> listPage(@Validated @RequestBody CommtyApplysListPageParam param) {
        param.setFromId(StpUtil.getLoginIdAsLong());
        Page<CommtyApplysDTO> page = commtyApplysService.listPage(param);
        if (ObjectUtils.isEmpty(page) || CollUtil.isEmpty(page.getRecords())) {
            return R.ok(PageResult.of(0, null));
        }
        List<CommtyApplysVO> vos = BeanUtil.copyToList(page.getRecords(), CommtyApplysVO.class);
        return R.ok(PageResult.of(page.getTotal(), vos));
    }

    /**
     * 查询社区聊天-好友申请记录表信息
     */
    @GetMapping("/list")
    public R<List<CommtyApplysVO>> list() {
        List<CommtyApplysDTO> dtos = commtyApplysService.queryApplyInfo();
        if (CollUtil.isEmpty(dtos)) {
            return R.ok(null);
        }
        List<CommtyApplysVO> vos = BeanUtil.copyToList(dtos, CommtyApplysVO.class);
        return R.ok(vos);
    }

    /**
     * 查询是否已申请或被申请为好友
     * @param targetId
     * @return
     */
    @GetMapping("/apply/{targetId}")
    public R<Boolean> queryIsApply(@PathVariable(value = "targetId") Long targetId) {
        return R.ok(commtyApplysService.queryIsApply(targetId));
    }

}
