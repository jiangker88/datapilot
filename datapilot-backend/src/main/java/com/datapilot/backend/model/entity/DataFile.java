package com.datapilot.backend.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("data_file")
public class DataFile {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 原始文件名 */
    private String fileName;

    /** MinIO 存储路径（objectName） */
    private String storagePath;

    /** 文件大小（字节） */
    private Long fileSize;

    /** 字段 schema JSON（格式：{"columns":[{"name":"xxx","example":"xxx"}]}） */
    private String tableName;

    /** 解析状态：0-解析中，1-解析成功，2-解析失败 */
    private Integer status;

    /** 所属用户 ID */
    private Long userId;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableField("is_deleted")
    @TableLogic
    private Integer deleted;
}