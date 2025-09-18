package com.zynn.mrpanda.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @author dingpengkai
 * @description:
 * @date 2024-06-12
 */
@Data
public class FileDTO {
    /**
     * 主键，唯一标识每条记录
     */
    private Long id;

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

    /**
     * 添加时间
     */
    private LocalDateTime addTime;

    /**
     * 添加人ID
     */
    private Long addUserId;

    /**
     * 文件标识符
     */
    private String mark;

    /**
     * 状态 0：可用，1：已删除
     */
    private Integer state;

    /**
     * 文件名
     */
    private String fileName;


    /**
     * 所在磁盘信息
     */
    private DiskInfo diskInfo;


    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class DiskInfo {
        /**
         * 磁盘ID
         */
        private Long id;
        /**
         * 资源访问路径
         */
        private String urlPath;
    }

}




