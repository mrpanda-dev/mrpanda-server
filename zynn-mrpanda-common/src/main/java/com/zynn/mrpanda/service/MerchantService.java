package com.zynn.mrpanda.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zynn.mrpanda.model.entity.Merchant;
import com.zynn.mrpanda.model.param.DirectorParam;
import com.zynn.mrpanda.model.param.ExploreParam;
import com.zynn.mrpanda.model.param.MerchantParam;
import com.zynn.mrpanda.model.vo.DashboardStatisticsVO;
import com.zynn.mrpanda.model.vo.ExploreVO;
import com.zynn.mrpanda.model.vo.MerchantInfoVO;
import com.zynn.mrpanda.model.vo.OrderQrcodeVerifyVO;

import java.util.List;

/**
 * 商家表服务类
 *
 * @author dingpengkai
 * @since 2024-12-26
 */
public interface MerchantService extends IService<Merchant> {

    /**
     * 更新商家信息
     */
    Boolean updateCurrentMerchant(MerchantParam param);

    MerchantInfoVO getCurrentMerchantInfo(Long merchantId);

    /**
     * 根据坐标查询商家
     * @param param
     * @return
     */
    List<ExploreVO> exploreNearbyMerchants(ExploreParam param);

    /**
     * 绑定理事
     * @param param
     * @return
     */
    Boolean bindDirector(DirectorParam param);

    /**
     * 获取商家首页统计信息
     * @param merchantId
     * @return
     */
    DashboardStatisticsVO getDashboardStatistics(Long merchantId);
}