package com.zynn.mrpanda.common.consts;

import cn.hutool.core.lang.Singleton;
import com.zynn.mrpanda.common.exception.AppException;
import com.zynn.mrpanda.common.IConsts;
import com.zynn.mrpanda.common.Project;
import com.zynn.mrpanda.common.weixin.WxMiniApp;
import org.springframework.stereotype.Component;

/**
 * @author dingpengkai
 * @date 2024-07-26
 */
@Component
public class Consts implements IConsts {

    public static final String projectName = "zynn-mrpanda";

    @Override
    public WxMiniApp wxMiniApp() {
        throw AppException.ofInternal("未获取到微信小程序配置");
    }

    @Override
    public Project project() {
        return Singleton.get(Project.class.getName(), () -> Project.builder()
                .name(projectName)
                .desc("熊猫")
                .orderCode("19")
                .build());
    }
}
