package com.zynn.mrpanda.common;


import com.zynn.mrpanda.common.weixin.WxMiniApp;

/**
 * @author dingpengkai
 * @description: 常量
 * @date 2024-05-31
 */
public interface IConsts {
    //密码盐
    String PASS_SALT = "******";
    //文件表名
    String FILE_TABLE_NAME_KEY = "FileTableName";

    /**
     * 获取项目枚举
     *
     * @return
     */
    Project project();

    /**
     * 获取微信小程序配置
     * @return
     */
    WxMiniApp wxMiniApp();





}
