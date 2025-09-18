package com.zynn.mrpanda.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.zxing.WriterException;
import com.zynn.mrpanda.common.enums.PointsOperationTypeEnum;
import com.zynn.mrpanda.common.enums.PointsRecordTypeEnum;
import com.zynn.mrpanda.common.enums.PointsSourceTypeEnum;
import com.zynn.mrpanda.common.exception.AppException;
import com.zynn.mrpanda.common.util.QRCodeUtil;
import com.zynn.mrpanda.common.util.VoucherUtil;
import com.zynn.mrpanda.dao.mapper.ActivitySessionMapper;
import com.zynn.mrpanda.dao.mapper.RewardVoucherMapper;
import com.zynn.mrpanda.dao.mapper.UserActivityRecordMapper;
import com.zynn.mrpanda.model.dto.activity.VerifyVoucherDTO;
import com.zynn.mrpanda.model.entity.ActivitySession;
import com.zynn.mrpanda.model.entity.RewardVoucher;
import com.zynn.mrpanda.model.entity.UserActivityRecord;
import com.zynn.mrpanda.model.mq.PointsChangeMessage;
import com.zynn.mrpanda.model.param.RewardVoucherParam;
import com.zynn.mrpanda.model.vo.activity.RewardVoucherVO;
import com.zynn.mrpanda.service.PointsService;
import com.zynn.mrpanda.service.RewardVoucherService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

@Service
@Slf4j
public class RewardVoucherServiceImpl extends ServiceImpl<RewardVoucherMapper, RewardVoucher> implements RewardVoucherService {


    @Resource
    private UserActivityRecordMapper userActivityRecordMapper;

    @Resource
    private ActivitySessionMapper activitySessionMapper;

    @Resource
    private PointsService pointsService;

    @Override
    public Boolean generateVoucher(RewardVoucherParam param) {
        //幂等检查
        RewardVoucher one = this.lambdaQuery().eq(RewardVoucher::getUserId, param.getUserId()).eq(RewardVoucher::getSessionId, param.getSessionId()).one();
        if (Objects.isNull(one)){
            param.setUserId(StpUtil.getLoginIdAsLong());
            // 创建凭证实体
            RewardVoucher voucher = new RewardVoucher();
            voucher.setUserId(param.getUserId());
            voucher.setVoucherCode(VoucherUtil.generateVoucherCode());
            voucher.setStatus(0); // 未使用
            voucher.setRewardType(param.getRewardType());
            voucher.setRewardDesc(param.getRewardDesc());
            voucher.setSessionId(param.getSessionId());
            voucher.setExpireTime(LocalDateTime.now().plusDays(param.getValidDays()));
            // 保存到数据库
            save(voucher);

            PointsChangeMessage pointsChangeMessage = PointsChangeMessage.builder()
                    .userId(param.getUserId())
                    .pointsChange(BigDecimal.valueOf(10))
                    .recordType(PointsRecordTypeEnum.ACTIVITY_GAME_EARN.getCode())
                    .sourceType(PointsSourceTypeEnum.GAME.getCode())
                    .sourceId(param.getSessionId())
                    .title("用户完成游戏获得积分奖励")
                    .description("用户完成游戏获得积分奖励")
                    .operationType(PointsOperationTypeEnum.ADD.getCode())
                    .build();

            return pointsService.addPoints(pointsChangeMessage);
        }
        return true;
    }

    @Override
    public byte[] getQRCode(String voucherCode) {
        try {
            String qrContent = VoucherUtil.generateQRContent(voucherCode);
            return QRCodeUtil.generateQRCode(qrContent);
        } catch (Exception e) {
            throw AppException.ofInternal("生成二维码失败");
        }
    }

    @Override
    public RewardVoucherVO verifyVoucher(VerifyVoucherDTO dto) {
        RewardVoucherVO rewardVoucherVO = new RewardVoucherVO();
        // 查询凭证
        RewardVoucher voucher = getVoucherByCode(dto.getVoucherCode());
        if (voucher == null) {
            log.error("凭证不存在，凭证编号：{}", dto.getVoucherCode());
            rewardVoucherVO.setVerifyStatus(0);
            return rewardVoucherVO;
        }

        // 检查凭证状态
        if (voucher.getStatus() != 0) {
            log.warn("凭证已使用或已过期，凭证编号：{}，状态：{}", dto.getVoucherCode(), voucher.getStatus());
            rewardVoucherVO.setVerifyStatus(2);
            return rewardVoucherVO;
        }


        // 核销凭证
        voucher.setStatus(1); // 已使用
        voucher.setMerchantId(0L);
        voucher.setVerifyTime(LocalDateTime.now());
        boolean re = updateById(voucher);

        if (re) {
            LambdaQueryWrapper<ActivitySession> activitySessionLambdaQueryWrapper = new LambdaQueryWrapper<>();
            activitySessionLambdaQueryWrapper.eq(ActivitySession::getId, voucher.getSessionId());
            ActivitySession activitySession = activitySessionMapper.selectOne(activitySessionLambdaQueryWrapper);
            rewardVoucherVO.setStartTime(activitySession.getStartTime());
            rewardVoucherVO.setEndTime(activitySession.getEndTime());
            rewardVoucherVO.setSessionDate(activitySession.getSessionDate());
            rewardVoucherVO.setSessionSort(activitySession.getSort());
            rewardVoucherVO.setVerifyStatus(1);
        }
        return rewardVoucherVO;
    }

    @Override
    public RewardVoucherVO getVoucherStatus(String voucherCode) {
        RewardVoucher voucher = getVoucherByCode(voucherCode);
        if (voucher == null) {
            return null;
        }

        RewardVoucherVO vo = new RewardVoucherVO();
        BeanUtils.copyProperties(voucher, vo);
        return vo;
    }

    /**
     * 根据凭证编号获取凭证
     */
    private RewardVoucher getVoucherByCode(String voucherCode) {
        LambdaQueryWrapper<RewardVoucher> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RewardVoucher::getVoucherCode, voucherCode);
        return getOne(wrapper);
    }


}
