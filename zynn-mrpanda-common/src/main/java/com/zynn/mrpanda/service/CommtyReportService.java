package com.zynn.mrpanda.service;

import com.zynn.mrpanda.model.entity.CommtyReport;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zynn.mrpanda.model.param.commtyreport.CommtyReportSaveParam;

/**
 * 举报记录 服务类
 *
 * @author xingweilei
 * @since 2025-08-05
 */
public interface CommtyReportService extends IService<CommtyReport> {

    Boolean save(CommtyReportSaveParam param);

}
