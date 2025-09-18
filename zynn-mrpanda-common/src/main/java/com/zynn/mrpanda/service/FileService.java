package com.zynn.mrpanda.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zynn.mrpanda.common.exception.AppException;
import com.zynn.mrpanda.model.dto.FileDTO;
import com.zynn.mrpanda.model.dto.SimpleFileDTO;
import com.zynn.mrpanda.model.entity.Disk;
import com.zynn.mrpanda.model.entity.File;
import com.zynn.mrpanda.model.param.file.BatchSaveParam;
import com.zynn.mrpanda.model.vo.BatchSaveFileVO;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Nullable;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

/**
 * 文件表 服务类
 *
 * @author dingpengkai
 * @since 2024-05-29
 */
public interface FileService extends IService<File> {

    /**
     * 上传文件
     *
     * @param file 文件
     * @return
     */
    FileDTO uploadFile(MultipartFile file);

    /**
     * 上传文件 (base64 方式)
     *
     * @param base64File base64文件码
     * @return
     */
    FileDTO uploadFileBase64(String base64File);

    /**
     * 上传文件 (网络文件 url)
     *
     * @param fileUrl 网络文件 url
     * @return
     */
    FileDTO uploadFileUrl(String fileUrl);

    /**
     * 上传文件 (网络文件 url)
     *
     * @param fileUrl 文件url
     * @param suffix  自定义后缀名
     * @return
     */
    FileDTO uploadFileUrl(String fileUrl, String suffix);

    /**
     * 上传文件 (流)
     *
     * @param in               输入流
     * @param originalFilename 文件名 带后缀
     * @return
     */
    FileDTO uploadFileStream(InputStream in, String originalFilename);

    /**
     * 批量获取文件信息
     *
     * @param fileIds 文件id集合
     * @return
     */
    List<SimpleFileDTO> getFiles(Long[] fileIds);

    /**
     * 批量获取文件信息
     *
     * @param fileIds 文件id集合
     * @return
     */
    List<SimpleFileDTO> getFiles(List<Long> fileIds);

    /**
     * 获取单个文件信息
     *
     * @param id 文件ID
     * @return
     */
//    FileDTO getFile(Long id);

    /**
     * 获取单个文件信息（简版）
     *
     * @param fileId 文件ID
     * @return
     */
    SimpleFileDTO getSimpleFile(Long fileId);

    /**
     * 删除文件（单个）
     *
     * @param fileId 文件id
     * @return
     */
    boolean deleteFile(Long fileId);

    /**
     * 删除文件（批量）
     *
     * @param fileIds 文件id集合
     * @return
     */
    boolean batchDeleteFile(Collection<Long> fileIds);

    SimpleFileDTO convertToSimpleFile(File f);

    List<BatchSaveFileVO> batchSave(List<BatchSaveParam> param);

    FileDTO convertToDto(File f);

    /**
     * 清理已删除文件
     * 1. 删除磁盘文件
     * 2. 删除 File 表记录 （state = 1 && del_time > 7天前）
     *
     * @return
     */
    boolean cleanup(LocalDateTime targetTime);

    /**
     * 清理文件（批量）
     * 1.删除服务器源文件
     * 2.删除文件表记录
     * 3.删除缓存记录
     *
     * @param delFiles  待删除文件记录
     * @param tableName 文件表名（可为空）
     */
    void cleanFile(List<File> delFiles, @Nullable String tableName);

    /**
     * 清理文件（单个）
     *
     * @param fileId   待删除文件id
     */
    void cleanFile(Long fileId);

    default FileDTO convertToDto(File f, Disk disk) {
        if (ObjectUtils.isEmpty(f)) {
            return null;
        }
        if (ObjectUtils.isNotEmpty(disk)) {
            if (!Objects.equals(f.getDiskId(), disk.getId())) {
                throw AppException.ofInternal("文件磁盘ID不匹配");
            }
        }
        FileDTO dto = new FileDTO();
        dto.setId(f.getId());
        dto.setDiskId(f.getDiskId());
        dto.setServerPath(f.getServerPath());
        dto.setFtype(f.getFtype());
        dto.setSize(f.getSize());
        dto.setMtime(f.getMtime());
        dto.setAddTime(f.getAddTime());
        dto.setAddUserId(f.getAddUserId());
        dto.setMark(f.getMark());
        dto.setState(0);
        if (ObjectUtils.isNotEmpty(disk)) {
            dto.setDiskInfo(new FileDTO.DiskInfo(disk.getId(), disk.getUrlPath()));
        }
        return dto;
    }

    default SimpleFileDTO convertToSimpleFile(FileDTO f) {
        if (ObjectUtils.isEmpty(f)) {
            return null;
        }
        SimpleFileDTO dto = new SimpleFileDTO();
        dto.setFileId(f.getId());
        dto.setServerPath(f.getServerPath());
        dto.setFtype(f.getFtype());
        dto.setSize(f.getSize());
        dto.setMtime(f.getMtime());
        dto.setUrlPath(ObjectUtils.isEmpty(f.getDiskInfo()) ? null : f.getDiskInfo().getUrlPath());
        return dto;
    }

    Boolean cache(String fileTableName);

    FileDTO uploadFileOBS(MultipartFile file);
}
