package com.datapilot.backend.common.utils;

import io.minio.GetPresignedObjectUrlArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.http.Method;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.concurrent.TimeUnit;

@Component
public class MinioUtils {

    @Autowired
    private MinioClient minioClient;

    @Autowired
    private com.datapilot.backend.config.MinioConfig minioConfig;

    /**
     * 上传文件到 MinIO
     *
     * @param objectName  存储路径（objectName）
     * @param inputStream 文件输入流
     * @param size        文件大小（字节）
     * @param contentType MIME 类型
     */
    public void uploadFile(String objectName, InputStream inputStream, long size, String contentType) {
        try {
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(minioConfig.getBucketName())
                            .object(objectName)
                            .stream(inputStream, size, -1)
                            .contentType(contentType)
                            .build()
            );
        } catch (Exception e) {
            throw new RuntimeException("文件上传到 MinIO 失败：" + e.getMessage(), e);
        }
    }

    /**
     * 生成预签名访问 URL（7 天有效期）
     *
     * @param objectName 存储路径（objectName）
     * @return 预签名 URL
     */
    public String getPresignedUrl(String objectName) {
        try {
            return minioClient.getPresignedObjectUrl(
                    GetPresignedObjectUrlArgs.builder()
                            .bucket(minioConfig.getBucketName())
                            .object(objectName)
                            .method(Method.GET)
                            .expiry(7, TimeUnit.DAYS)
                            .build()
            );
        } catch (Exception e) {
            throw new RuntimeException("生成预签名 URL 失败：" + e.getMessage(), e);
        }
    }
}