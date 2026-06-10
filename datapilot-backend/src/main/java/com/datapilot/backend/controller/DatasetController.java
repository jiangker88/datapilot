package com.datapilot.backend.controller;

import com.datapilot.backend.common.context.UserContext;
import com.datapilot.backend.common.result.Result;
import com.datapilot.backend.mapper.DataFileMapper;
import com.datapilot.backend.model.entity.DataFile;
import com.datapilot.backend.service.FileUploadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import java.util.List;

@RestController
@RequestMapping("/api/dataset")
public class DatasetController {

    @Autowired
    private FileUploadService fileUploadService;

    @Autowired
    private DataFileMapper dataFileMapper;

    /**
     * 上传数据集文件（CSV / Excel），自动解析字段 Schema
     */
    @PostMapping("/upload")
    public Result<DataFile> upload(@RequestPart("file") MultipartFile file) {
        Long userId = UserContext.getCurrentUser();
        DataFile dataFile = fileUploadService.uploadAndParse(file, userId);
        return Result.success(dataFile);
    }

    /**
     * 获取当前用户所有未删除的数据集（按创建时间倒序）
     */
    @GetMapping("/list")
    public Result<List<DataFile>> list() {
        Long userId = UserContext.getCurrentUser();
        List<DataFile> list = dataFileMapper.selectList(
                new LambdaQueryWrapper<DataFile>()
                        .eq(DataFile::getUserId, userId)
                        .orderByDesc(DataFile::getCreateTime)
        );
        return Result.success(list);
    }

    /**
     * 逻辑删除指定数据集
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        Long userId = UserContext.getCurrentUser();

        DataFile dataFile = dataFileMapper.selectById(id);
        if (dataFile == null) {
            return Result.error("数据集不存在");
        }
        if (!userId.equals(dataFile.getUserId())) {
            return Result.error("无权操作");
        }

        dataFileMapper.deleteById(id); // MyBatis-Plus @TableLogic 自动转逻辑删除
        return Result.success();
    }
}