package com.zynn.mrpanda.controller;


import cn.dev33.satoken.annotation.SaIgnore;
import cn.hutool.core.date.DatePattern;
import com.zynn.mrpanda.common.result.R;
import com.zynn.mrpanda.model.dto.FileDTO;
import com.zynn.mrpanda.model.dto.SimpleFileDTO;
import com.zynn.mrpanda.model.param.file.BatchSaveParam;
import com.zynn.mrpanda.model.param.file.UploadFileBase64Param;
import com.zynn.mrpanda.model.param.file.UploadFileParam;
import com.zynn.mrpanda.model.vo.BatchSaveFileVO;
import com.zynn.mrpanda.service.FileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author dingpengkai
 * @since 2024-05-29
 */
@ConditionalOnExpression(
        "#{@environment.getProperty('biz.segment').contains('file')}"
)
@RestController
@RequestMapping("/file")
public class FileController {

    @Autowired
    public FileService fileService;

//    /**
//     * 上传文件
//     *
//     * @param param
//     * @return
//     */
//    @SaIgnore
//    @PostMapping("/upload-file")
//    public R<FileDTO> uploadFile(@Validated UploadFileParam param) {
//        return R.ok(fileService.uploadFile(param.getFile()));
//    }
//
//    /**
//     * 上传文件 (base64)
//     *
//     * @param param
//     * @return
//     */
//    @PostMapping(value = "/upload-file-base64")
//    public R<FileDTO> uploadFileBase64(@Validated UploadFileBase64Param param) {
//        return R.ok(fileService.uploadFileBase64(param.getBase64File()));
//    }
//
//    /**
//     * 上传文件 (网络文件 url)
//     *
//     * @param fileUrl 网络文件 url
//     * @return
//     */
//    @PostMapping(value = "/upload-file-url")
//    public R<FileDTO> uploadFileUrl(@Validated String fileUrl) {
//        return R.ok(fileService.uploadFileUrl(fileUrl));
//    }
    /**
     * 上传文件到ObS
     */
    @PostMapping(value = "/upload-file-obs")
    public R<FileDTO> uploadFileOBS(@RequestParam("file") MultipartFile file) {
        return R.ok(fileService.uploadFileOBS(file));
    }

    /**
     * 批量添加系统文件
     *
     * @param param
     * @return
     */
    @PostMapping("/batch-save")
    public R<List<BatchSaveFileVO>> batchSave(@Validated @RequestBody List<BatchSaveParam> param) {
        return R.ok(fileService.batchSave(param));
    }

    /**
     * 获取文件信息（批量）
     *
     * @param ids 文件 ids
     * @return
     */
    @GetMapping(value = "/get-files")
    public R<List<SimpleFileDTO>> getFiles(Long[] ids) {
        return R.ok(fileService.getFiles(ids));
    }

    /**
     * 获取文件信息（单个）
     *
     * @param id 文件 id
     * @return
     */
    @GetMapping(value = "/get-file")
    public R<SimpleFileDTO> getFile(Long id) {
        return R.ok(fileService.getSimpleFile(id));
    }

    /**
     * 清理已删除文件
     *
     * @param targetTime 清理时间节点 格式：yyyy-MM-dd HH:mm:ss (清理该时间点前的数据，传空默认清理 7 天前数据)
     * @return
     */
    @SaIgnore
    @PostMapping("/cleanup")
    public R<Boolean> cleanup(@DateTimeFormat(pattern = DatePattern.NORM_DATETIME_PATTERN) LocalDateTime targetTime) {
        return R.ok(fileService.cleanup(targetTime));
    }

    /**
     * 缓存文件信息到 redis
     *
     * @param fileTableName 文件表名
     * @return
     */
    @PostMapping("/cache")
    public R<Boolean> cache(String fileTableName) {
        return R.ok(fileService.cache(fileTableName));
    }
}


