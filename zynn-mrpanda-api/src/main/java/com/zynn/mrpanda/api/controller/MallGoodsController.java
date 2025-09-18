package com.zynn.mrpanda.api.controller;

import com.zynn.mrpanda.common.result.R;
import com.zynn.mrpanda.model.entity.MallGoods;
import com.zynn.mrpanda.service.MallGoodsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author caibq
 * @date 2025/7/23
 * @description:
 */

@RestController
@RequestMapping("/mall")
public class MallGoodsController {

    @Autowired
    private MallGoodsService mallGoodsService;

    /**
     * 商城商品列表
     * @param clientType 端类型（app/h5）
     * @param currency 币种（HKD/USDT/ETH等）
     */
    @GetMapping("/goods-list")
    public R<List<MallGoods>> listGoods(
            @RequestParam String clientType,
            @RequestParam String currency) {
        List<MallGoods> goodsList = mallGoodsService.listGoods(clientType, currency);
        return R.ok(goodsList);
    }
}
