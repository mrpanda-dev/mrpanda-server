package com.zynn.mrpanda.api.controller;


import com.zynn.mrpanda.common.exception.AppException;
import com.zynn.mrpanda.common.result.R;
import com.zynn.mrpanda.model.dto.activity.VerifyVoucherDTO;
import com.zynn.mrpanda.model.param.DirectorParam;
import com.zynn.mrpanda.model.param.ExploreParam;
import com.zynn.mrpanda.model.param.MerchantParam;
import com.zynn.mrpanda.model.vo.DashboardStatisticsVO;
import com.zynn.mrpanda.model.vo.ExploreVO;
import com.zynn.mrpanda.model.vo.MerchantInfoVO;
import com.zynn.mrpanda.model.vo.OrderQrcodeVerifyVO;
import com.zynn.mrpanda.model.vo.activity.RewardVoucherVO;
import com.zynn.mrpanda.service.MerchantService;
import com.zynn.mrpanda.service.OrderService;
import com.zynn.mrpanda.service.RewardVoucherService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * 商家相关接口
 */
@Slf4j
@RestController
@RequestMapping("/merchant")
public class MerchantController {


    @Resource
    private RewardVoucherService rewardVoucherService;

    @Resource
    private MerchantService merchantService;

    @Resource
    private OrderService orderService;

    /**
     * 核销活动凭证
     */
    @PostMapping("/verify")
    public R<RewardVoucherVO> verifyVoucher(@Valid @RequestBody VerifyVoucherDTO dto) {
        RewardVoucherVO rewardVoucherVO = rewardVoucherService.verifyVoucher(dto);
        return R.ok(rewardVoucherVO);
    }

    /**
     * 更新商家信息
     */
    @PostMapping("/update")
    public R<Boolean> updateMerchant(@Valid @RequestBody MerchantParam param) {
        try {
            Boolean result = merchantService.updateCurrentMerchant(param);
            return R.ok(result);
        } catch (Exception e) {
            log.error("更新商家信息失败", e);
            throw AppException.ofInternal("更新商家信息失败");
        }
    }

    /**
     * 获取当前商家信息
     */
    @GetMapping("/current")
    public R<MerchantInfoVO> getCurrentMerchant(@RequestParam(required = false) Long merchantId) {
        try {
            MerchantInfoVO merchantInfo = merchantService.getCurrentMerchantInfo(merchantId);
            return R.ok(merchantInfo);
        } catch (Exception e) {
            log.error("获取当前商家信息失败", e);
            return R.ok(null);
        }
    }


    /**
     * 探索商家信息
     */
    @PostMapping("/explore")
    public R<List<ExploreVO>> exploreMerchants(@Valid @RequestBody ExploreParam param) {
        try {
            List<ExploreVO> result = merchantService.exploreNearbyMerchants(param);
            return R.ok(result);
        } catch (Exception e) {
            log.error("探索商家失败", e);
            return R.ok(null);
        }
    }


    /**
     * 获取指定商家的统计数据（管理端查看）
     */
    @GetMapping("/dashboard-statistics")
    public R<DashboardStatisticsVO> getMerchantStatistics() {
        DashboardStatisticsVO statistics = merchantService.getDashboardStatistics(null);
        return R.ok(statistics);
    }


    /**
     * 商家绑定理事 并激活商家
     */
    @PostMapping("/bind")
    public R<Boolean> bindDirector(@RequestBody DirectorParam param) {
        Boolean result = merchantService.bindDirector(param);
        return R.ok(result);
    }

    /**
     * 商家核销订单二维码
     */
    @GetMapping("/verify-order-qrcode")
    public R<OrderQrcodeVerifyVO> verifyOrderQrcode(@RequestParam String orderNo) {
        OrderQrcodeVerifyVO result =orderService.verifyOrderQrcode(orderNo);
        return R.ok(result);
    }







}
