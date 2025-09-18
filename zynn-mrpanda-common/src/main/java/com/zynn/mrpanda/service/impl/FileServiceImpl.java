package com.zynn.mrpanda.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.text.StrPool;
import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Lists;
import com.obs.services.ObsClient;
import com.obs.services.model.ObjectMetadata;
import com.obs.services.model.PutObjectRequest;
import com.zynn.mrpanda.common.exception.AppException;
import com.zynn.mrpanda.common.IConsts;
import com.zynn.mrpanda.common.consts.RedisConsts;
import com.zynn.mrpanda.common.config.OkHttpConfig;
import com.zynn.mrpanda.common.enums.StateEnum;
import com.zynn.mrpanda.common.util.Base64ToMultipartFile;
import com.zynn.mrpanda.common.util.ThreadLocalDataHelper;
import com.zynn.mrpanda.dao.mapper.FileMapper;
import com.zynn.mrpanda.model.dto.FileDTO;
import com.zynn.mrpanda.model.dto.SimpleFileDTO;
import com.zynn.mrpanda.model.entity.Disk;
import com.zynn.mrpanda.model.entity.File;
import com.zynn.mrpanda.model.entity.FileConsole;
import com.zynn.mrpanda.model.param.file.BatchSaveParam;
import com.zynn.mrpanda.model.vo.BatchSaveFileVO;
import com.zynn.mrpanda.service.DiskService;
import com.zynn.mrpanda.service.FileConsoleService;
import com.zynn.mrpanda.service.FileService;
import lombok.extern.slf4j.Slf4j;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.util.UriComponents;
import org.springframework.web.util.UriComponentsBuilder;

import javax.annotation.Nullable;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 文件表 服务实现类
 *
 * @author dingpengkai
 * @since 2024-05-29
 */
@Slf4j
@Service
@ConditionalOnExpression(
        "#{@environment.getProperty('biz.segment').contains('file')}"
)
public class FileServiceImpl extends ServiceImpl<FileMapper, File> implements FileService {

    @Autowired
    private FileConsoleService fileConsoleService;
    @Autowired
    private DiskService diskService;
    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    @Autowired
    private JdbcTemplate jdbcTemplate;
    @Autowired
    private FileMapper fileMapper;
    @Autowired
    private IConsts consts;
    @Autowired
    private OkHttpClient okHttpClient;
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;


    @Value("${huawei.obs.access-key}")
    private String ak;
    @Value("${huawei.obs.secret-key}")
    private String sk;
    @Value("${huawei.obs.end-point}")
    private String endPoint;
    @Value("${huawei.obs.bucket}")
    private String bucketName;

    /**
     * 上传文件
     *
     * @param file
     * @return
     */
    @Override
    public FileDTO uploadFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw AppException.ofInternal("文件不能为空");
        }
        try {
            return upload(file);
        } catch (IOException e) {
            throw AppException.ofInternal("文件上传异常", e);
        }
    }

    /**
     * 上传文件 (base64 方式)
     *
     * @param base64File
     * @return
     */
    @Override
    public FileDTO uploadFileBase64(String base64File) {
        if (StringUtils.isBlank(base64File)) {
            throw AppException.ofInternal("文件不能为空");
        }
        try {
            Base64ToMultipartFile file = Base64ToMultipartFile.transfer(base64File);
            return upload(file);
        } catch (IOException e) {
            throw AppException.ofInternal("文件上传异常", e);
        }
    }

    /**
     * 上传文件 (网络文件 url)
     *
     * @param fileUrl
     * @return
     */
    @Override
    public FileDTO uploadFileUrl(String fileUrl) {
        if (StringUtils.isBlank(fileUrl)) {
            throw AppException.ofInternal("文件不能为空");
        }
        try {
            return upload(fileUrl);
        } catch (IOException e) {
            throw AppException.ofInternal("网络文件上传异常", e);
        }
    }

    /**
     * 上传文件 (网络文件 url)
     *
     * @param fileUrl 文件url
     * @param suffix  自定义后缀名
     * @return
     */
    @Override
    public FileDTO uploadFileUrl(String fileUrl, String suffix) {
        if (StringUtils.isBlank(fileUrl)) {
            throw AppException.ofInternal("文件不能为空");
        }
        try {
            return upload(fileUrl, suffix);
        } catch (IOException e) {
            throw AppException.ofInternal("网络文件上传异常", e);
        }
    }

    /**
     * 上传文件 (流)
     *
     * @param in               输入流
     * @param originalFilename 原始文件名 带后缀
     * @return
     */
    @Override
    public FileDTO uploadFileStream(InputStream in, String originalFilename) {
        if (ObjectUtils.isEmpty(in)) {
            throw AppException.ofInternal("文件流不能为空");
        }
        if (StringUtils.isBlank(originalFilename)) {
            throw AppException.ofInternal("原始文件名不能为空");
        }
        try {
            return upload(in, originalFilename);
        } catch (IOException e) {
            throw AppException.ofInternal("流文件上传异常", e);
        }
    }

//    @Override
//    public FileDTO getFile(Long id) {
//        if (ObjectUtils.isEmpty(id)) {
//            return null;
//        }
//        return fileConsoleService.wrapFileTable(id, (fileId) -> {
//            File f = getById(id);
//            if (ObjectUtils.isNotEmpty(f)) {
//                return convertToDto(f);
//            }
//            return null;
//        });
//    }

    @Override
    public SimpleFileDTO getSimpleFile(Long fileId) {
        if (ObjectUtils.isEmpty(fileId)) {
            return null;
        }
        // 先从redis中取, 没有再从数据库中取
        String fileTableName = fileConsoleService.getFileTableName(fileId);
        Object obj = redisTemplate.opsForHash().get(RedisConsts.FileEnum.file_hash.getKey() + ":" + fileTableName,
                fileId + "");
        if (ObjectUtils.isNotEmpty(obj)) {
            return (SimpleFileDTO) obj;
        } else {
            File f = fileMapper.selectFile(fileId, fileTableName);
            if (ObjectUtils.isNotEmpty(f)) {
                SimpleFileDTO dto = convertToSimpleFile(f);
                redisTemplate.opsForHash().put(RedisConsts.FileEnum.file_hash.getKey() + ":" + fileTableName,
                        fileId + "", dto);
                return dto;
            }
            return null;
        }
    }

    @Override
    public SimpleFileDTO convertToSimpleFile(File f) {
        if (ObjectUtils.isEmpty(f)) {
            return null;
        }
//        Disk disk = diskService.getById(f.getDiskId());
        SimpleFileDTO dto = new SimpleFileDTO();
        dto.setFileId(f.getId());
        dto.setServerPath(f.getServerPath());
        dto.setFtype(f.getFtype());
        dto.setSize(f.getSize());
//        dto.setUrlPath(ObjectUtils.isEmpty(disk) ? null : disk.getUrlPath());
        dto.setMtime(f.getMtime());
//        dto.setAddUserId(f.getAddUserId());
//        dto.setAddUserName(userService.getUserName(f.getAddUserId()));
        dto.setAddTime(f.getAddTime());
        return dto;
    }


    /**
     * 删除文件（单个） ，软删除
     *
     * @param fileId 文件id
     * @return
     */
    @Override
    public boolean deleteFile(Long fileId) {
        return fileConsoleService.wrapFileTable(fileId, (id) -> {
            String tableName = ThreadLocalDataHelper.getData(IConsts.FILE_TABLE_NAME_KEY);
            lambdaUpdate().set(File::getState, StateEnum.DELETE.getState()).set(File::getDelTime, LocalDateTime.now()).eq(File::getId, fileId).update();
            log.info("标记文件表:{}, fileId:{} 为删除状态", tableName, fileId);
            redisTemplate.opsForHash().delete(RedisConsts.FileEnum.file_hash.getKey() + ":" + tableName, fileId + "");
            log.info("删除文件表:{}, fileId:{} redis 缓存完成", tableName, fileId);
            return true;
        });
    }

    /**
     * 删除文件（批量）
     *
     * @param fileIds 文件id集合
     * @return
     */
    @Override
    public boolean batchDeleteFile(Collection<Long> fileIds) {
        for (Long fileId : fileIds) {
            deleteFile(fileId);
        }
        return true;
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<BatchSaveFileVO> batchSave(List<BatchSaveParam> param) {
        if (CollectionUtils.isEmpty(param)) {
            return Collections.emptyList();
        }
        List<BatchSaveFileVO> voList = Lists.newArrayList();
        for (BatchSaveParam p : param) {
            File f = new File();
            BeanUtils.copyProperties(p, f);
            Long fileId = getFileId();
            f.setId(fileId);
            f.setAddTime(LocalDateTime.now());
            f.setAddUserId(StpUtil.getLoginIdAsLong());
            fileConsoleService.wrapFileTable(fileId, (id) -> save(f));
            voList.add(new BatchSaveFileVO(fileId, p.getServerPath()));
        }
        return voList;
    }

    @Override
    public FileDTO convertToDto(File f) {
        if (ObjectUtils.isEmpty(f)) {
            return null;
        }
        Disk disk = diskService.getById(f.getDiskId());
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
        dto.setDiskInfo(ObjectUtils.isEmpty(disk) ? null : new FileDTO.DiskInfo(disk.getId(), disk.getUrlPath()));
        return dto;
    }

    /**
     * 批量获取文件
     *
     * @param fileIds 文件id集合
     * @return
     */
    @Override
    public List<SimpleFileDTO> getFiles(Long[] fileIds) {
        if (ArrayUtil.isEmpty(fileIds)) {
            return null;
        }
        List<SimpleFileDTO> dtoList = Lists.newArrayList();
        for (Long fileId : fileIds) {
            dtoList.add(getSimpleFile(fileId));
        }
        return dtoList;
    }

    /**
     * 批量获取文件
     *
     * @param fileIds 文件id集合
     * @return
     */
    @Override
    public List<SimpleFileDTO> getFiles(List<Long> fileIds) {
        if (CollUtil.isEmpty(fileIds)) {
            return Collections.emptyList();
        }
        List<SimpleFileDTO> dtoList = Lists.newArrayList();
        for (Long fileId : fileIds) {
            dtoList.add(getSimpleFile(fileId));
        }
        return dtoList;
    }

    /**
     * 清理已删除文件
     * 1. 删除磁盘文件
     * 2. 删除 File 表记录 （state = 1 && del_time > 7天前）
     *
     * @param targetTime 指定日期
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean cleanup(LocalDateTime targetTime) {
        //获取 file 表中 state = 1 && del_time > 7天前 的文件
        List<FileConsole> consoles = fileConsoleService.lambdaQuery().list();
        targetTime = ObjectUtils.isEmpty(targetTime) ? LocalDateTime.now().minusDays(7) : targetTime;
        for (FileConsole console : consoles) {
            String tableName = console.getFileTableName();
            log.info("==> 开始清理表：{} ，删除时间 {} 前的文件", tableName, targetTime);
            List<File> delFiles = fileMapper.getDelFiles(tableName, targetTime);
//            if (CollectionUtil.isNotEmpty(delFiles)) {
//                Set<Long> diskIds = delFiles.stream().map(File::getDiskId).collect(Collectors.toSet());
//                List<Disk> diskList = diskService.lambdaQuery().in(Disk::getId, diskIds).list();
//                Map<Long, Disk> diskMap = diskList.stream().collect(Collectors.toMap(Disk::getId, Function.identity()));
//                for (File delFile : delFiles) {
//                    String dataPath = diskMap.get(delFile.getDiskId()).getDataPath();
//                    String serverPath = delFile.getServerPath();
//                    try {
//                        //服务器磁盘文件删除
//                        boolean b = Files.deleteIfExists(Paths.get(dataPath, serverPath));
//                        log.info("服务器磁盘文件删除完成：{} ，result:{}", dataPath + serverPath, b);
//                        //file 表文件删除
//                        fileMapper.deleteFile(tableName, delFile.getId());
//                        log.info("file 表文件删除成功：{}", tableName + " - " + delFile.getId());
//                        redisTemplate.opsForHash().delete(RedisConsts.FileEnum.file_hash.getKey() + ":" + tableName,
//                                delFile.getId() + "");
//                        log.info("redis 文件缓存删除成功：{}", tableName + " - " + delFile.getId());
//                    } catch (IOException e) {
//                        throw AppException.ofInternal("文件删除异常", e);
//                    }
//                }
//            }
            cleanFile(delFiles, tableName);
            log.info("✓✓✓ 文件表：{} ，删除时间 {} 前的文件清理完成", tableName, targetTime);
        }
        return true;
    }

    @Override
    public void cleanFile(List<File> delFiles, @Nullable String tableName) {
        if (CollectionUtil.isNotEmpty(delFiles)) {
            Set<Long> diskIds = delFiles.stream().map(File::getDiskId).collect(Collectors.toSet());
            List<Disk> diskList = diskService.lambdaQuery().in(Disk::getId, diskIds).list();
            Map<Long, Disk> diskMap = diskList.stream().collect(Collectors.toMap(Disk::getId, Function.identity()));
            for (File delFile : delFiles) {
                Long fileId = delFile.getId();
                String dataPath = diskMap.get(delFile.getDiskId()).getDataPath();
                String serverPath = delFile.getServerPath();
                if (ObjectUtils.isEmpty(delFile)) {
                    log.info("文件 {} 不存在，不进行清理操作", fileId);
                    continue;
                }
                if (StringUtils.isBlank(dataPath)) {
                    log.info("文件 {} 磁盘路径为空，不进行清理操作", fileId);
                    continue;
                }
                if (StringUtils.isBlank(serverPath)) {
                    log.info("文件 {} 服务端文件路径为空，不进行清理操作", fileId);
                    continue;
                }
                String tName = StringUtils.isNotBlank(tableName) ? tableName :
                        (fileConsoleService.getFileTableName(delFile.getId()));
                //执行清理
                clean(dataPath, serverPath, tName, delFile.getId());
            }
        }
    }

    @Override
    public void cleanFile(Long fileId) {
        File delFile = fileConsoleService.wrapFileTable(fileId, this::getById);
        if (ObjectUtils.isEmpty(delFile)) {
            log.info("文件 {} 不存在，不进行清理操作", fileId);
            return;
        }
        String dataPath = diskService.getById(delFile.getDiskId()).getDataPath();
        if (StringUtils.isBlank(dataPath)) {
            log.info("文件 {} 磁盘路径为空，不进行清理操作", fileId);
            return;
        }
        String serverPath = delFile.getServerPath();
        if (StringUtils.isBlank(serverPath)) {
            log.info("文件 {} 服务端文件路径为空，不进行清理操作", fileId);
            return;
        }
        String tableName = fileConsoleService.getFileTableName(fileId);
        //执行清理
        clean(dataPath, serverPath, tableName, delFile.getId());
    }

    /**
     * 文件清理
     *
     * @param dataPath   磁盘路径
     * @param serverPath 文件路径
     * @param tableName  文件表名
     * @param fileId     文件id
     */
    private void clean(String dataPath, String serverPath, String tableName, Long fileId) {
        try {
            //服务器磁盘文件删除
            boolean b = Files.deleteIfExists(Paths.get(dataPath, serverPath));
            log.info("服务器磁盘文件删除完成：{} ，result:{}", dataPath + serverPath, b);
            //file 表文件删除
            fileMapper.deleteFile(tableName, fileId);
            log.info("file 表文件删除成功：{}", tableName + " - " + fileId);
            redisTemplate.opsForHash().delete(RedisConsts.FileEnum.file_hash.getKey() + ":" + tableName,
                    fileId + "");
            log.info("redis 文件缓存删除成功：{}", tableName + " - " + fileId);
        } catch (IOException e) {
            throw AppException.ofInternal("文件删除异常", e);
        }
    }


    @Override
    public Boolean cache(String fileTableName) {
        if (StringUtils.isNotBlank(fileTableName)) {
            doCache(fileTableName);
        } else {
            List<FileConsole> consoles = fileConsoleService.lambdaQuery().list();
            if (CollectionUtil.isNotEmpty(consoles)) {
                for (FileConsole console : consoles) {
                    doCache(console.getFileTableName());
                }
            }
        }
        return Boolean.TRUE;
    }

    private void doCache(String fileTableName) {
        List<Long> ids = fileMapper.selectTargetCacheFileIds(fileTableName);
        for (Long id : ids) {
            redisTemplate.opsForHash().putIfAbsent(RedisConsts.FileEnum.file_hash.getKey() + ":" + fileTableName,
                    id + "", getSimpleFile(id));
        }
        log.info("✓✓✓ 文件表：{} ，缓存文件完成", fileTableName);
    }


    private FileDTO upload(MultipartFile file) throws IOException {
        /*
            1.查询可用磁盘路径，随机选取
            2.redis 自增生成文件ID
            3.将文件写入磁盘 路径规则： disk获取到的路径 / zynntask / 模块code / 年 / 月 / 日 / 文件id_文件名.后缀
            4.根据 zynn_file_console 确定文件ID 对应的文件表名
            5.将文件信息写入文件表
         */
        Long fileId = getFileId();
        String originalFilename = file.getOriginalFilename();
        String fileSuffix = FileUtil.getSuffix(originalFilename);
        String fileName = UUID.fastUUID().toString(true) + "A" + fileId + (StringUtils.isBlank(fileSuffix) ? "" :
                StrPool.DOT + fileSuffix);
        LocalDateTime now = LocalDateTime.now();
        Disk disk = randomDisk();
        Path path = getFilePath(disk, now);
        if (!Files.exists(path)) {
            Files.createDirectories(path);
        }
        Path filePath = path.resolve(fileName);
        file.transferTo(filePath);
        log.info("==> 文件保存路径：{}", filePath);
        return saveFile(fileId, fileName, file.getSize(), filePath, disk, now);
    }

    private FileDTO upload(String fileUrl) throws IOException {
        return upload(fileUrl, null);
    }

    private FileDTO upload(String fileUrl, String suffix) throws IOException {
        if (StringUtils.isBlank(fileUrl)) {
            throw AppException.ofInternal("fileUrl 不能为空");
        }
        if (!fileUrl.startsWith("http://") && !fileUrl.startsWith("https://")) {
            throw AppException.ofInternal("fileUrl 必须以 http:// 或 https:// 开头");
        }
        // 发起GET请求获取文件
        Request request = new Request.Builder().url(fileUrl).build();
//        Response response = okHttpClient.newCall(request).execute();
        //使用跳过 https 证书校验 OkHttp 客户端，避免证书校验失败的异常
        Response response = OkHttpConfig.unsafeOkHttpClient().newCall(request).execute();
        if (!response.isSuccessful()) {
            throw AppException.ofInternal("请求文件链接失败: " + response);
        }
        InputStream in = response.body().byteStream();
        UriComponents uriComponents = UriComponentsBuilder.fromUriString(fileUrl).build();
        //获取url中的文件名
        List<String> pathSegments = uriComponents.getPathSegments();
        Assert.notEmpty(pathSegments, "解析到 pathSegments 为空");
        String originalFilename = pathSegments.get(pathSegments.size() - 1);
        return upload(in, originalFilename, suffix);
    }

    /**
     * 上传文件
     *
     * @param in               文件流
     * @param originalFilename 原始文件名 包含后缀
     * @return
     * @throws IOException
     */
    private FileDTO upload(InputStream in, String originalFilename) throws IOException {
        return upload(in, originalFilename, null);
    }

    /**
     * 上传文件
     *
     * @param in               文件流
     * @param originalFilename 原始文件名 包含后缀
     * @param suffix           自定义后缀名
     * @return
     * @throws IOException
     */
    private FileDTO upload(InputStream in, String originalFilename, String suffix) throws IOException {
        Long fileId = getFileId();
        String fileSuffix = StringUtils.isNotBlank(suffix) ? suffix : FileUtil.getSuffix(originalFilename);
        String fileName = UUID.fastUUID().toString(true) + "A" + fileId + (StringUtils.isBlank(fileSuffix) ? "" :
                StrPool.DOT + fileSuffix);
        LocalDateTime now = LocalDateTime.now();
        Disk disk = randomDisk();
        Path path = getFilePath(disk, now);
        if (!Files.exists(path)) {
            Files.createDirectories(path);
        }
        Path filePath = path.resolve(fileName);
        Long fileSize = Files.copy(in, filePath, StandardCopyOption.REPLACE_EXISTING);
        log.info("==> 文件流保存路径：{}", filePath);
        return saveFile(fileId, fileName, fileSize, filePath, disk, now);
    }

    /**
     * 保存文件
     *
     * @param fileId   文件id
     * @param fileName 文件名
     * @param fileSize 文件大小
     * @param filePath 文件路径
     * @param disk     磁盘信息
     * @param now      当前时间
     * @return
     */
    private FileDTO saveFile(Long fileId, String fileName, Long fileSize, Path filePath, Disk disk, LocalDateTime now) {
        File f = new File();
        f.setId(fileId);
        f.setFtype(FileUtil.getSuffix(fileName));
        f.setSize(fileSize);
        f.setServerPath(filePath.toString().substring(disk.getDataPath().length()));
        f.setDiskId(disk.getId());
        f.setMtime(System.currentTimeMillis() / 1000);
        f.setAddTime(now);
        f.setMark("0");
        //非web请求，如定时任务等没有用户id时默认给 0
        //todo-dpk 待优化
//        f.setAddUserId(SpringMVCUtil.isWeb() ? StpUtil.getLoginIdAsLong() : 0L);
        fileConsoleService.wrapFileTable(fileId, (id) -> save(f));
        FileDTO dto = convertToDto(f, disk);
        dto.setFileName(fileName);

        //文件数据写入缓存
        String fileTableName = fileConsoleService.getFileTableName(fileId);
        redisTemplate.opsForHash().put(RedisConsts.FileEnum.file_hash.getKey() + ":" + fileTableName, fileId + "",
                convertToSimpleFile(dto));
        return dto;
    }

    /**
     * 生成文件ID
     *
     * @return fileId
     */
    private Long getFileId() {
        return stringRedisTemplate.opsForValue().increment(RedisConsts.FileEnum.globle_file_id.getKey());
    }

    /**
     * 随机获取可用磁盘
     *
     * @return
     */
    private Disk randomDisk() {
        List<Disk> list = diskService.lambdaQuery().eq(Disk::getActiveState, 0).list();
        if (CollectionUtils.isEmpty(list)) {
            throw AppException.ofInternal("无可用磁盘");
        }
        return RandomUtil.randomEle(list);
    }

    /**
     * 获取文件路径
     *
     * @param disk
     * @param now
     * @return
     */
    private Path getFilePath(Disk disk, LocalDateTime now) {
        String dateStr = LocalDateTimeUtil.format(now, DatePattern.NORM_DATE_PATTERN);
        String[] split = dateStr.split("-");
        String year = split[0];
        String mouth = split[1];
        String day = split[2];
        return Paths.get(disk.getDataPath(), consts.project().getName(), year, mouth, day);
    }

    @Override
    public FileDTO uploadFileOBS(MultipartFile file) {
        if (file.isEmpty()) {
            throw AppException.ofInternal("文件不能为空");
        }
        try {
            return uploadHOBS(file);
        } catch (Exception e) {
            throw AppException.ofInternal("文件上传异常", e);
        }
    }

    private FileDTO uploadHOBS(MultipartFile file) {
            Long fileId = getFileId();
            String originalFilename = file.getOriginalFilename();
            String fileSuffix = FileUtil.getSuffix(originalFilename);
            String fileName = UUID.fastUUID().toString(true) + "A" + fileId +
                    (StringUtils.isBlank(fileSuffix) ? "" : StrPool.DOT + fileSuffix);
            LocalDateTime now = LocalDateTime.now();
            String objectKey = buildOBSPath(now, fileName);
            try (ObsClient obsClient = new ObsClient(ak, sk, endPoint)) {
                PutObjectRequest request = new PutObjectRequest(bucketName, objectKey, file.getInputStream());
                request.setMetadata(buildObjectMetadata(file)); // 设置元数据
                obsClient.putObject(request);


            } catch (Exception e) {
                log.error("OBS上传失败:{}",e.getMessage());
                throw AppException.ofInternal("OBS上传失败", e);

            }
            return saveFileOBS(fileId, fileName,file.getSize(), objectKey, now);
    }
    /**
     * 构造OBS存储路径（示例：zynnmrpanda/2024/04/08/filename）
     */
    private String buildOBSPath(LocalDateTime dateTime, String fileName) {
        return String.format("zynn-mrpanda/%s/%02d/%02d/%s",
                dateTime.getYear(),
                dateTime.getMonthValue(),
                dateTime.getDayOfMonth(),
                fileName);
    }
    private ObjectMetadata buildObjectMetadata(MultipartFile file) {
        ObjectMetadata metadata = new ObjectMetadata();
        metadata.setContentType(file.getContentType());
        metadata.setContentLength(file.getSize());
        metadata.setContentDisposition("attachment; filename=\"" + file.getOriginalFilename() + "\"");
        // 可以添加自定义元数据
        metadata.addUserMetadata("upload-time", LocalDateTime.now().toString());
        metadata.addUserMetadata("original-filename", file.getOriginalFilename());
        return metadata;
    }
    /**
     * obs文件数据入表
     * @param fileId
     * @param fileName
     * @param size
     * @param fileUrl
     * @param now
     * @return
     */
    private FileDTO saveFileOBS(Long fileId, String fileName, long size, String fileUrl, LocalDateTime now) {
        File f = new File();
        f.setId(fileId);
        f.setFtype(FileUtil.getSuffix(fileName));
        f.setSize(size);
        f.setServerPath(fileUrl);
        f.setDiskId(0L);  // OBS存储，磁盘ID设为0
        f.setMtime(System.currentTimeMillis() / 1000);
        f.setAddTime(now);
        f.setMark("0");

        // 保存文件记录到数据库
        fileConsoleService.wrapFileTable(fileId, (id) -> save(f));

        // 转换为DTO对象，此处需要一个空的Disk对象，因为是OBS存储不需要磁盘信息
        Disk disk = new Disk();
        disk.setId(0L);

        FileDTO dto = convertToDto(f, disk);
        dto.setFileName(fileName);

        // 文件数据写入缓存
        String fileTableName = fileConsoleService.getFileTableName(fileId);
        redisTemplate.opsForHash().put(RedisConsts.FileEnum.file_hash.getKey() + ":" + fileTableName,
                fileId.toString(), convertToSimpleFile(dto));

        return dto;
    }
}
