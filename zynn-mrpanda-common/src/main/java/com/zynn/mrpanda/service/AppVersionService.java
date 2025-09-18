package com.zynn.mrpanda.service;



import com.baomidou.mybatisplus.extension.service.IService;
import com.zynn.mrpanda.model.entity.AppVersion;
import com.zynn.mrpanda.model.vo.AppVersionVO;

import java.util.List;
import java.util.Map;

/**
 * 移动端版本更新表 服务类
 *
 * @author caibaiqiang
 * @since 2025-02-11
 */
public interface AppVersionService extends IService<AppVersion> {


    /**
     * 获取最新版本信息
     * @return
     */
    Map<String, AppVersionVO> getLatestVersion();
}
