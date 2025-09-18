package com.zynn.mrpanda.model.param.vippkg;
import com.zynn.mrpanda.model.param.PageOrderParam;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.math.BigDecimal;

/**
 * @author dingpengkai
 * @date 2024-08-16
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
public class VipPkgListPageParam extends PageOrderParam {
    /**
     * 套餐id
     */
    private Long id;
    /**
     * 套餐名
     */
    private String name;
    /**
     * 描述
     */
    private String intro;
    /**
     * 价格
     */
    private BigDecimal price;
    /**
     * 排序
     */
    private Integer sort;
    /**
     * 状态 0:启用，1:禁用
     */
    private Integer state;
}
