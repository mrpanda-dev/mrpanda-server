package com.zynn.mrpanda.model.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * @author dingpengkai
 * @date 2024-07-05
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
public class BatchSaveFileVO {

    /**
     * 文件id
     */
    private Long fileId;

    /**
     * 服务端文件路径
     */
    private String serverPath;

}
