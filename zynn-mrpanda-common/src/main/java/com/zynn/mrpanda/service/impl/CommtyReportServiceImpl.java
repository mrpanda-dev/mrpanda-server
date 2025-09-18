package com.zynn.mrpanda.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.zynn.mrpanda.model.entity.CommtyReport;
import com.zynn.mrpanda.dao.mapper.CommtyReportMapper;
import com.zynn.mrpanda.service.CommtyReportService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import com.zynn.mrpanda.model.param.commtyreport.CommtyReportSaveParam;

import java.time.LocalDateTime;


/**
 * 举报记录 服务实现类
 *
 * @author xingweilei
 * @since 2025-08-05
 */
@Service
public class CommtyReportServiceImpl extends ServiceImpl<CommtyReportMapper, CommtyReport> implements CommtyReportService {

    @Autowired
    private CommtyReportMapper commtyReportMapper;

    @Override
    public Boolean save(CommtyReportSaveParam param) {
        Long accountId = StpUtil.getLoginIdAsLong();
        CommtyReport commtyReport = new CommtyReport();
        BeanUtils.copyProperties(param, commtyReport);
        commtyReport.setAccountId(accountId);
        commtyReport.setCreateTime(LocalDateTime.now());
        commtyReport.setUpdateTime(LocalDateTime.now());
        return save(commtyReport);
    }


}
