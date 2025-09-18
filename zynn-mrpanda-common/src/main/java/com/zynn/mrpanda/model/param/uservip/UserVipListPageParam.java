package com.zynn.mrpanda.model.param.uservip;
import com.zynn.mrpanda.model.param.PageOrderParam;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDate;

/**
 * @author dingpengkai
 * @date 2024-08-19
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
public class UserVipListPageParam extends PageOrderParam {
    /**
     * 用户会员关联表id
     */
    private Long id;
    /**
     * 用户id
     */
    private Long userId;
    /**
     * 会员套餐id
     */
    private Long vipPkgId;
    /**
     * 会员生效日期
     */
    private LocalDate vipStartDate;
    /**
     * 会员过期日期
     */
    private LocalDate vipEndDate;
    /**
     * 会员状态 0:生效中，1:已失效
     */
    private Integer state;
}
