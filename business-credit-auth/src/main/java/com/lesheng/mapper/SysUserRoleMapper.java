package com.lesheng.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lesheng.auth.domain.entity.SysUserRole;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户角色关联Mapper
 *
 * @author xphu
 */
@Mapper
public interface SysUserRoleMapper extends BaseMapper<SysUserRole> {
}
