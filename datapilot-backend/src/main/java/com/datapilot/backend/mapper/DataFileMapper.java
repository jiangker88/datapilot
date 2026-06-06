package com.datapilot.backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.datapilot.backend.model.entity.DataFile;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface DataFileMapper extends BaseMapper<DataFile> {
}