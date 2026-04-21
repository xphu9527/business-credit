package com.lesheng.interfaces.command;

import lombok.Data;

/**
 * 更新礼品卡命令
 *
 * @author xphu
 * @version 1.0
 * @date 2026/03/01
 */
@Data
public class UpdateCreditCardRequest {
    private Long id;

    private String creditNo;

    private String typeCode;

    private String cardName;

    private String remark;

    private Integer status;
}