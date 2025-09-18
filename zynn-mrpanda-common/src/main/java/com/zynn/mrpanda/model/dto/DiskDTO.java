package com.zynn.mrpanda.model.dto;


import com.zynn.mrpanda.model.entity.File;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author dingpengkai
 * @version 1.0
 * @date 2024-05-29
 */
@Data
public class DiskDTO {
    /**
     * ID
     */
    private Long id;
    /**
     * IP地址
     */
    private String ip;

    /**
     * 数据位置
     */
    private String dataPath;

    /**
     * 资源访问路径
     */
    private String urlPath;

    /**
     * 活跃状态 (0: 活跃, 1: 冻结)
     */
    private Integer activeState;

    /**
     * 创建时间
     */
    private LocalDateTime addTime;

    /**
     * 磁盘下的文件列表
     */
    private List<File> fileList;


}
