package com.zynn.mrpanda.community.controller;

import cn.dev33.satoken.annotation.SaIgnore;
import com.zynn.mrpanda.common.result.R;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.zynn.mrpanda.service.CommtyClassifyService;
import com.zynn.mrpanda.model.dto.CommtyClassifyDTO;
import com.zynn.mrpanda.model.vo.CommtyClassifyVO;
import cn.hutool.core.bean.BeanUtil;
import java.util.List;
import cn.hutool.core.collection.CollUtil;

/**
 * @author xingweilei
 * @since 2025-06-23
 */
@RestController
@RequestMapping("/classify")
public class CommtyClassifyController {

    @Autowired
    private CommtyClassifyService commtyClassifyService;

    /**
     * 查询社区聊天—群分类表信息
     */
    @SaIgnore
    @GetMapping("/list")
    public R<List<CommtyClassifyVO>> list(@RequestParam(value = "hasOfficial",required = false) boolean hasOfficial) {
        List<CommtyClassifyDTO> dtos = commtyClassifyService.classifyList(hasOfficial);
        if (CollUtil.isEmpty(dtos)) {
            return R.ok(null);
        }
        List<CommtyClassifyVO> vos = BeanUtil.copyToList(dtos, CommtyClassifyVO.class);
        return R.ok(vos);
    }

}
