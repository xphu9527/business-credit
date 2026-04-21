package com.lesheng.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lesheng.auth.domain.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;

/**
 * 系统用户Mapper
 *
 * @author xphu
 */
@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {
}
