package com.lesheng.auth.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 令牌黑名单实体
 *
 * @author xphu
 */
@Data
@TableName("token_blacklist")
public class TokenBlacklist {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** Token的SHA-256哈希 */
    private String tokenHash;

    private Long userId;

    /** Token原始过期时间 */
    private LocalDateTime expireTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
