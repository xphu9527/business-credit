package com.lesheng.infrastructure.persistence.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 礼品卡持久化对象
 *
 * @author xphu
 * @version 1.0
 * @date 2023/11/27
 **/
@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@TableName("credit_info")
public class CreditInfoPO {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String creditNo;

    private String typeCode;

    private String cardName;

    private Long userId;

    private Integer status;

    private String remark;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}