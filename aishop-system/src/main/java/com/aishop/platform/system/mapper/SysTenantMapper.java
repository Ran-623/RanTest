package com.aishop.platform.system.mapper;

import com.aishop.platform.system.entity.SysTenant;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 租户 Mapper
 */
@Mapper
public interface SysTenantMapper extends BaseMapper<SysTenant> {
}
