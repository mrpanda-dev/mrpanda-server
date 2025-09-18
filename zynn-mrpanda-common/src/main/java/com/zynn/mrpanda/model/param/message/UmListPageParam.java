package com.zynn.mrpanda.model.param.message;


import com.zynn.mrpanda.model.param.PageOrderParam;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * @author dingpengkai
 * @date 2024-10-17
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
public class UmListPageParam extends PageOrderParam {
    /**
     * 分类 BIZ:业务消息 ，SYSTEM:系统消息
     */
    private String type;
    /**
     * 标题
     */
    private String title;
    /**
     * 是否已读
     */
    private Integer isRead;
}
