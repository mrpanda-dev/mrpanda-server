package com.zynn.mrpanda.model.param.file;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.zynn.mrpanda.common.config.BigFieldSerializer;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotNull;

/**
 * @author dingpengkai
 * @date 2024-06-14
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class UploadFileParam extends UploadParam {
    /**
     * 文件
     */
    @JsonSerialize(using = BigFieldSerializer.class)
    @NotNull(message = "文件不能为空")
    private MultipartFile file;

}
