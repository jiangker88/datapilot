package com.datapilot.backend.service;

import com.datapilot.backend.model.entity.DataFile;
import org.springframework.web.multipart.MultipartFile;

public interface FileUploadService {

    /**
     * 上传文件并解析 Schema
     *
     * @param file   上传的 MultipartFile
     * @param userId 当前用户 ID
     * @return 包含解析结果的 DataFile 实体
     */
    DataFile uploadAndParse(MultipartFile file, Long userId);
}