package com.datapilot.backend.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.datapilot.backend.mapper.SysUserMapper;
import com.datapilot.backend.model.entity.SysUser;
import com.datapilot.backend.service.SysUserService;
import org.springframework.stereotype.Service;

@Service
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements SysUserService {
}