package com.lesheng.domain.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 礼品卡领域实体类
 * 该类用于存储礼品卡相关的信息，包括ID、卡号、类型代码、卡名以及创建和更新时间

 *
 * @author xphu    // 作者
 * @version 1.0    // 版本号
 * @date 2023/11/27    // 创建日期
 * @company lesheng.com    // 公司
 **/
@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CreditInfo {
    private Long id;

    private String creditNo;

    private String typeCode;

    private String cardName;

    private Long userId;

    private String remark;

    private Integer status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
}
