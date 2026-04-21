package com.lesheng.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lesheng.auth.domain.entity.SysApiKey;
import org.apache.ibatis.annotations.Mapper;

/**
 * API Key Mapper
 *
 * @author xphu
 */
@Mapper
public interface SysApiKeyMapper extends BaseMapper<SysApiKey> {
}
