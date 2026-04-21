package com.lesheng.application.service;

import com.lesheng.domain.entity.CreditInfo;
import com.lesheng.interfaces.command.CreateCreditCardRequest;
import com.lesheng.interfaces.command.UpdateCreditCardRequest;

import java.util.List;
import java.util.Map;

/**
 * 礼品卡应用服务接口
 *
 * @author xphu
 * @version 1.0
 * @date 2026/03/01
 */
public interface CreditCardAppService {
    /**
     * 创建
     *
     * @param request 参数
     */
    void createCreditCard(CreateCreditCardRequest request);

    /**
     * 查询
     *
     * @param id 参数
     * @return 对象
     */
    CreditInfo findCreditCard(Long id);


/**
     * 查询列表（不分页）
     *
     * @param creditNo 礼品卡编号
     * @param cardName 礼品卡名称
     * @return 列表
     */
    List<CreditInfo> findList(String creditNo, String cardName);

    /**
     * 查询列表（分页）
     *
     * @param creditNo 礼品卡编号
     * @param cardName 礼品卡名称
     * @param page 页码
     * @param size 每页条数
     * @return 列表
     */
    Map<String, Object> findList(String creditNo, String cardName, Integer page, Integer size);

    /**
     * 查询列表（分页）- 按用户ID过滤
     *
     * @param creditNo 礼品卡编号
     * @param cardName 礼品卡名称
     * @param page 页码
     * @param size 每页条数
     * @param userId 用户ID（为null时查询所有）
     * @return 列表
     */
    Map<String, Object> findList(String creditNo, String cardName, Integer page, Integer size, Long userId);

    /**
     * 更新
     */
    void updateCreditCard(UpdateCreditCardRequest request);

    /**
     * 删除
     *
     * @param id 参数
     */
    void deleteCreditCard(Long id);

    /**
     * 批量删除
     *
     * @param ids 参数
     */
    void batchDeleteCreditCard(List<Long> ids);
}
