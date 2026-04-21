package com.lesheng.interfaces.command;

import lombok.Data;

/**
 * 创建礼品卡命令
 *
 * @author xphu
 * @version 1.0
 * @date 2026/03/01
 */
@Data
public class CreateCreditCardRequest {
    private String creditNo;

    private String typeCode;

    private String cardName;

    private Long userId;

    private String remark;

    private Integer status;
}