package com.datapilot.backend.service.impl;

import com.datapilot.backend.common.utils.MinioUtils;
import com.datapilot.backend.mapper.DataFileMapper;
import com.datapilot.backend.model.entity.DataFile;
import com.datapilot.backend.service.FileUploadService;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Service
public class FileUploadServiceImpl implements FileUploadService {

    @Autowired
    private MinioUtils minioUtils;

    @Autowired
    private DataFileMapper dataFileMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DataFile uploadAndParse(MultipartFile file, Long userId) {
        // ========== 第一步：文件类型校验 ==========
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || originalFilename.isBlank()) {
            throw new RuntimeException("文件名不能为空");
        }

        String lowerName = originalFilename.toLowerCase();
        if (!lowerName.endsWith(".csv") && !lowerName.endsWith(".xlsx")) {
            throw new RuntimeException("仅支持 CSV 和 Excel 文件");
        }

        // ========== 第二步：上传到 MinIO ==========
        String uuid = UUID.randomUUID().toString();
        String objectName = "datasets/" + userId + "/" + uuid + "_" + originalFilename;

        byte[] fileBytes;
        try {
            fileBytes = file.getBytes();
        } catch (IOException e) {
            throw new RuntimeException("读取上传文件失败", e);
        }

        minioUtils.uploadFile(
                objectName,
                new ByteArrayInputStream(fileBytes),
                fileBytes.length,
                file.getContentType()
        );

        // ========== 第三步：写入 data_file 表 ==========
        DataFile dataFile = new DataFile();
        dataFile.setFileName(originalFilename);
        dataFile.setStoragePath(objectName);
        dataFile.setFileSize((long) fileBytes.length);
        dataFile.setUserId(userId);
        dataFile.setStatus(0); // 解析中
        dataFileMapper.insert(dataFile);

        // ========== 第四步：解析文件 Schema ==========
        try {
            String schemaJson = parseSchema(fileBytes, lowerName);
            dataFile.setTableName(schemaJson);
            dataFile.setStatus(1); // 解析成功
        } catch (Exception e) {
            dataFile.setStatus(2); // 解析失败
        }
        dataFileMapper.updateById(dataFile);

        return dataFileMapper.selectById(dataFile.getId());
    }

    /**
     * 解析文件 Schema，返回 JSON 字符串
     */
    private String parseSchema(byte[] fileBytes, String lowerFileName) {
        if (lowerFileName.endsWith(".csv")) {
            return parseCsvSchema(fileBytes);
        } else {
            return parseXlsxSchema(fileBytes);
        }
    }

    /**
     * 解析 CSV 文件头两行作为 Schema
     */
    private String parseCsvSchema(byte[] fileBytes) {
        String content = new String(fileBytes, StandardCharsets.UTF_8);
        try (BufferedReader reader = new BufferedReader(new StringReader(content))) {
            String headerLine = reader.readLine();
            String dataLine = reader.readLine();

            if (headerLine == null || headerLine.isBlank()) {
                throw new RuntimeException("CSV 文件为空或缺少表头");
            }

            String[] headers = splitCsvLine(headerLine);
            String[] exampleValues = (dataLine != null) ? splitCsvLine(dataLine) : new String[headers.length];

            List<Map<String, String>> columns = new ArrayList<>();
            for (int i = 0; i < headers.length; i++) {
                Map<String, String> col = new LinkedHashMap<>();
                col.put("name", headers[i].trim());
                col.put("example", i < exampleValues.length ? exampleValues[i].trim() : "");
                columns.add(col);
            }

            return buildSchemaJson(columns);
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("解析 CSV 文件失败", e);
        }
    }

    /**
     * 解析 XLSX 文件 Sheet1 头两行作为 Schema
     */
    private String parseXlsxSchema(byte[] fileBytes) {
        try (InputStream is = new ByteArrayInputStream(fileBytes);
             Workbook workbook = new XSSFWorkbook(is)) {

            Sheet sheet = workbook.getSheetAt(0);
            Row headerRow = sheet.getRow(0);
            Row dataRow = sheet.getRow(1);

            if (headerRow == null) {
                throw new RuntimeException("Excel 文件 Sheet1 为空或缺少表头");
            }

            int lastCellNum = headerRow.getLastCellNum();
            List<Map<String, String>> columns = new ArrayList<>();

            for (int i = 0; i < lastCellNum; i++) {
                String name = getCellValue(headerRow.getCell(i));
                String example = (dataRow != null) ? getCellValue(dataRow.getCell(i)) : "";
                Map<String, String> col = new LinkedHashMap<>();
                col.put("name", name);
                col.put("example", example);
                columns.add(col);
            }

            return buildSchemaJson(columns);
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("解析 Excel 文件失败", e);
        }
    }

    /**
     * 构建 Schema JSON 字符串
     */
    private String buildSchemaJson(List<Map<String, String>> columns) {
        StringBuilder sb = new StringBuilder();
        sb.append("{\"columns\":[");
        for (int i = 0; i < columns.size(); i++) {
            if (i > 0) sb.append(",");
            Map<String, String> col = columns.get(i);
            sb.append("{")
                    .append("\"name\":\"").append(escapeJson(col.get("name"))).append("\"")
                    .append(",")
                    .append("\"example\":\"").append(escapeJson(col.get("example"))).append("\"")
                    .append("}");
        }
        sb.append("]}");
        return sb.toString();
    }

    /**
     * CSV 行按逗号拆分（简易版，不处理引号内换行等复杂情况）
     */
    private String[] splitCsvLine(String line) {
        List<String> result = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                inQuotes = !inQuotes;
            } else if (c == ',' && !inQuotes) {
                result.add(current.toString());
                current = new StringBuilder();
            } else {
                current.append(c);
            }
        }
        result.add(current.toString());
        return result.toArray(new String[0]);
    }

    /**
     * 获取 Excel 单元格的字符串值
     */
    private String getCellValue(org.apache.poi.ss.usermodel.Cell cell) {
        if (cell == null) return "";
        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue();
            case NUMERIC -> {
                double val = cell.getNumericCellValue();
                if (val == Math.floor(val) && !Double.isInfinite(val)) {
                    yield String.valueOf((long) val);
                }
                yield String.valueOf(val);
            }
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            case FORMULA -> {
                try {
                    yield String.valueOf(cell.getNumericCellValue());
                } catch (Exception e) {
                    try {
                        yield cell.getStringCellValue();
                    } catch (Exception e2) {
                        yield cell.getCellFormula();
                    }
                }
            }
            default -> "";
        };
    }

    /**
     * 转义 JSON 字符串中的特殊字符
     */
    private String escapeJson(String value) {
        if (value == null) return "";
        return value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}