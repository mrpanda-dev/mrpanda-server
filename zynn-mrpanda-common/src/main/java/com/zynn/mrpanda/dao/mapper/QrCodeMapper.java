package com.zynn.mrpanda.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zynn.mrpanda.model.entity.QrCode;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 二维码存储表 Mapper 接口
 */
@Mapper
public interface QrCodeMapper extends BaseMapper<QrCode> {

    /**
     * 根据商户号(账户ID)查询二维码数据
     * @param accountId 账户ID
     * @return 二维码数据
     */
    QrCode selectByAccountId(@Param("accountId") Long accountId);

    /**
     * 保存或更新二维码数据
     * @param qrCode 二维码数据
     * @return 影响行数
     */
    int saveOrUpdate(@Param("qrCode") QrCode qrCode);
}
