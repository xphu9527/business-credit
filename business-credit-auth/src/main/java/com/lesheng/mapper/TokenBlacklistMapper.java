package com.lesheng.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lesheng.auth.domain.entity.TokenBlacklist;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 令牌黑名单Mapper
 *
 * @author xphu
 */
@Mapper
public interface TokenBlacklistMapper extends BaseMapper<TokenBlacklist> {

    /**
     * 检查token是否在黑名单中
     */
    @Select("SELECT COUNT(*) FROM token_blacklist WHERE token_hash = #{tokenHash} AND expire_time > NOW()")
    int countByTokenHash(@Param("tokenHash") String tokenHash);

    /**
     * 清理已过期的黑名单记录
     */
    @Delete("DELETE FROM token_blacklist WHERE expire_time < NOW()")
    int deleteExpired();
}
