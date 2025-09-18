package com.zynn.mrpanda.model.param.commtyreport;
import cn.hutool.core.util.ObjectUtil;
import com.zynn.mrpanda.common.annotation.NotBlankSpaces;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @author xingweilei
 * @date 2025-08-05
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
public class CommtyReportSaveParam {
        
    /**
     * 举报人账号ID
     */
    private Long accountId;

    /**
     * 被举报ID：群ID/人员ID
     */
    @NotNull(message = "{param.commty.report.id}")
    private Long reportId;

    /**
     * 举报类型：1-群、2-单聊
     */
    @NotNull(message = "{param.commty.report.type}")
    @Min(value = 1, message = "{param.commty.report.type.error}")
    @Max(value = 2, message = "{param.commty.report.type.error}")
    private Integer reportType;

    /**
     * 举报理由：1-政治敏感、2-违法违规、3-诈骗信息、4-网络暴力、5-色情低俗、6-侵害个人隐私、7-侵犯未成年人权益、8-其他违规
     */
    @NotNull(message = "{param.commty.report.reason}")
    @Min(value = 1, message = "{param.commty.report.reason.error}")
    @Max(value = 8, message = "{param.commty.report.reason.error}")
    private Integer reportReason;

    /**
     * 举报描述
     */
    @NotBlankSpaces(message = "{param.commty.report.desc}")
    @Size(max = 400, message = "{param.commty.report.desc.long}")
    private String reportDesc;

    /**
     * 举报图片地址
     */
    @Size(max = 9, message = "{param.commty.report.file.limit}")
    private List<String> reportFiles;

    public String getReportImages() {
        if (ObjectUtil.isNull(reportFiles)) {
            return null;
        }

        return String.join(",", reportFiles);
    }
}
