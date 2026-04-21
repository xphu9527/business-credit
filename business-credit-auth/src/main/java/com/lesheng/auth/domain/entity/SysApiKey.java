package com.lesheng.auth.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * API Key实体
 *
 * @author xphu
 */
@Data
@TableName("sys_api_key")
public class SysApiKey {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String apiKey;

    private String keyName;

    private Long userId;

    /** 状态：0正常 1禁用 */
    private Integer status;

    /** 过期时间(NULL=永不过期) */
    private LocalDateTime expireTime;

    private LocalDateTime lastUsedTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
