package com.zynn.mrpanda.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zynn.mrpanda.dao.mapper.AppVersionMapper;
import com.zynn.mrpanda.model.entity.AppVersion;
import com.zynn.mrpanda.model.vo.AppVersionVO;
import com.zynn.mrpanda.service.AppVersionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 移动端版本更新表 服务实现类
 *
 * @author caibaiqiang
 * @since 2025-02-11
 */
@Service
public class AppVersionServiceImpl extends ServiceImpl<AppVersionMapper, AppVersion> implements AppVersionService {

    @Autowired
    private AppVersionMapper appVersionMapper;

    @Override
    public Map<String, AppVersionVO> getLatestVersion() {
        List<AppVersionVO> appVersionVOS = appVersionMapper.selectLatestVersion();

        return appVersionVOS.stream()
                .collect(Collectors.toMap(vo -> {
                    if (vo.getPlatform() == 1) {
                        return "iOS";
                    } else if (vo.getPlatform() == 2) {
                        return "Android";
                    }
                    return "未知平台";
                }, vo -> vo, (existing, replacement) -> existing, HashMap::new));
    }


}
