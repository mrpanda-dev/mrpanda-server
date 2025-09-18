package com.zynn.mrpanda.model.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

/**
 * 举报记录
 *
 * @author xingweilei
 * @since 2025-08-05
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
public class CommtyReportDTO {
    /**
     * 主键
     */
    private Long id;
    /**
     * 举报人账号ID
     */
    private Long accountId;
    /**
     * 举报类型ID：群ID/人员ID
     */
    private Long reportId;
    /**
     * 举报类型：1-群、2-单聊
     */
    private Integer reportType;
    /**
     * 举报理由：1-政治敏感、2-、、、、
     */
    private Integer reportReason;
    /**
     * 举报描述
     */
    private String reportDesc;
    /**
     * 举报图片地址
     */
    private String reportImages;
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
