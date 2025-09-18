package com.zynn.mrpanda.service.impl;

import cn.hutool.core.util.IdUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zynn.mrpanda.common.consts.RedisConsts;
import com.zynn.mrpanda.common.contentaudit.AliyunContentAuditUtil;
import com.zynn.mrpanda.common.enums.ResponseEnum;
import com.zynn.mrpanda.common.exception.AppException;
import com.zynn.mrpanda.dao.mapper.ProductMapper;
import com.zynn.mrpanda.model.dto.SimpleFileDTO;
import com.zynn.mrpanda.model.entity.Merchant;
import com.zynn.mrpanda.model.entity.Product;
import com.zynn.mrpanda.model.param.PublishProductParam;
import com.zynn.mrpanda.model.vo.ProductListVO;
import com.zynn.mrpanda.service.FileService;
import com.zynn.mrpanda.service.ProductService;
import com.zynn.mrpanda.service.UnifiedAuthService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;


/**
 * 商品表服务类
 */
@Service
@Slf4j
public class ProductServiceImpl extends ServiceImpl<ProductMapper, Product> implements ProductService {

    //华为云url
    private static final String HW_URL = "xxxxxxx/";

    @Resource
    private UnifiedAuthService unifiedAuthService;

    @Resource
    private AliyunContentAuditUtil aliyunContentAuditUtil;

    @Resource
    private FileService fileService;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public Boolean publishProduct(PublishProductParam param) {
        // 获取当前商家账户ID
        Long accountId = unifiedAuthService.currentUserId();

        Product product = new Product();
        BeanUtils.copyProperties(param, product);

        // 设置基本信息
        product.setAccountId(accountId);
        product.setProductCode(IdUtil.fastSimpleUUID());
        product.setProductTags(String.valueOf(param.getProductTagId()));
        product.setMainImageId(param.getMainImageId());
        product.setProductDescription(param.getProductName());

        Merchant merchant = unifiedAuthService.merchantByActive(accountId);
        String area = merchant.getArea();
        String key = RedisConsts.PointsEnum.points_exchange_rate.getKey();
        String rate = (String) stringRedisTemplate.opsForHash().get(key, area);
        if (rate == null){
            throw AppException.ofInternal();
        }
        BigDecimal point = param.getProductPrice().multiply(new BigDecimal(rate));
        product.setProductPrice(point);
        product.setProductValue(param.getProductPrice());


        // 设置默认状态
        product.setProductStatus(0); // 待审核
        product.setAuditStatus(0); // 待审核
        product.setSalesCount(0);
        product.setViewCount(0);
        product.setSortOrder(0);
        product.setIsRecommended(0);
        product.setIsDeleted(0);

        SimpleFileDTO coverFile = fileService.getSimpleFile(param.getMainImageId());
        if (coverFile != null){
            String serverPath = coverFile.getServerPath();
            //实时审核
            AliyunContentAuditUtil.AuditResult auditResult = aliyunContentAuditUtil.scanImage(HW_URL + serverPath, null);
            if (auditResult.isFailed()) {
                throw AppException.ofInternal(ResponseEnum.IMAGE_AUDIT_FAIL);
            }
        }


        return save(product);
    }

    @Override
    public List<ProductListVO> getProductList(Long merchantId, Long categoryId) {
        // 获取当前商家账户ID
        if(merchantId==null){
            merchantId=unifiedAuthService.currentUserId();
        }
        return baseMapper.selectProductList(merchantId, categoryId);
    }

    @Override
    public List<Product> getProductsByIds(List<Long> itemIds) {
        // 参数校验
        if (itemIds == null || itemIds.isEmpty()) {
            log.warn("商品ID列表为空");
            return new ArrayList<>();
        }

        // 去重并过滤无效ID
        List<Long> validIds = itemIds.stream()
                .filter(id -> id != null && id > 0)
                .distinct()
                .collect(Collectors.toList());

        if (validIds.isEmpty()) {
            log.warn("没有有效的商品ID");
            return new ArrayList<>();
        }

        try {
            // 使用MyBatis Plus内置方法批量查询
            List<Product> products = listByIds(validIds);

            // 过滤已删除的商品
            List<Product> result = products.stream()
                    .filter(product -> product.getIsDeleted() == 0)
                    .collect(Collectors.toList());

            log.info("批量查询商品成功，请求{}个，返回{}个有效商品", validIds.size(), result.size());
            return result;

        } catch (Exception e) {
            log.error("批量查询商品失败，商品IDs: {}", validIds, e);
            throw new RuntimeException("查询商品信息失败", e);
        }
    }
}
