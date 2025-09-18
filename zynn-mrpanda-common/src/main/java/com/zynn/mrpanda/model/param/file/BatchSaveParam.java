package com.zynn.mrpanda.model.param.file;

import lombok.Data;

/**
 * @author dingpengkai
 * @date 2024-07-05
 */
@Data
public class BatchSaveParam {
    /**
     * 文件磁盘ID
     */
    private Long diskId;

    /**
     * 服务端文件路径
     */
    private String serverPath;

    /**
     * 文件后缀名
     */
    private String ftype;

    /**
     * 大小 (B)
     */
    private Long size;

    /**
     * 最后修改时间 (到秒的时间戳，eg: 1719382697)
     */
    private Long mtime;


}
