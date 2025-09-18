package com.zynn.mrpanda.model.param.file;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.zynn.mrpanda.common.config.BigFieldSerializer;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;

/**
 * @author dingpengkai
 * @date 2024-06-14
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class UploadFileBase64Param extends UploadParam {

    /**
     * base64文件字符串
     */
    @JsonSerialize(using = BigFieldSerializer.class)
    @NotBlank(message = "文件不可为空")
    private String base64File;

}
