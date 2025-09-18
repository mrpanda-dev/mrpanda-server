package com.zynn.mrpanda.api.controller;

import com.alibaba.fastjson.JSON;
import com.zynn.mrpanda.common.enums.ResponseEnum;
import com.zynn.mrpanda.common.exception.AppException;
import com.zynn.mrpanda.common.result.R;
import com.zynn.mrpanda.common.util.AesUtil;
import com.zynn.mrpanda.model.param.NfcDecryptParam;
import com.zynn.mrpanda.model.param.NfcTaskParam;
import com.zynn.mrpanda.service.task.strategy.NFCTaskCompletionStrategy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author caibq
 * @date 2025/7/10
 * @description:
 */
@RestController
@RequestMapping("/Nft")
public class NfcController {

    @Autowired
    private NFCTaskCompletionStrategy nfcTaskCompletionStrategy;


    /**
     * NFC打卡验证接口
     * 接收加密的打卡数据，解密后进行业务处理
     *
     * @param param 包含加密打卡数据的参数
     * @return 打卡验证结果
     */
    @PostMapping("/checkin")
    public R<String> checkin(@RequestBody @Validated NfcDecryptParam param) {
        try {
            String decryptedData = AesUtil.decrypt(param.getData());
            NfcTaskParam  nfcTaskParam = JSON.parseObject(decryptedData, NfcTaskParam.class);
            if (nfcTaskParam.getUserId() == null || nfcTaskParam.getMerchantId() == null) {
                throw AppException.ofInternal(ResponseEnum.ARGUMENT_NOT_VALID);
            }

            nfcTaskCompletionStrategy.isTaskCompleted(nfcTaskParam) ;

            return R.ok("打卡成功");

        } catch (Exception e) {
           throw AppException.ofInternal("打卡失败");
        }
    }





}
