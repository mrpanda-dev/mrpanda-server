package com.zynn.mrpanda.model.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author dingpengkai
 * @description: 简版文件信息
 * @date 2024-06-12
 */
@Data
public class SimpleFileDTO {

    /**
     * 文件id
     */
    private Long fileId;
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
     * 资源访问路径
     */
    private String urlPath;

    /**
     * 最后修改时间 (到秒的时间戳，eg: 1719382697)
     */
    private Long mtime;

//    /**
//     * 添加人id
//     */
//    private Long addUserId;
//
//    /**
//     * 添加人名称
//     */
//    private String addUserName;

    /**
     * 添加时间
     */
    private LocalDateTime addTime;

}




