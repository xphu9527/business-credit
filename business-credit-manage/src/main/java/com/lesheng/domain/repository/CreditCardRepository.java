package com.lesheng.domain.repository;

import com.lesheng.domain.entity.CreditInfo;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 礼品卡仓储接口
 *
 * @author xphu
 * @version 1.0
 * @date 2026/03/01
 */
public interface CreditCardRepository {
    /**
     * 保存
     *
     * @param creditInfo 信息
     */
    void saveCreditInfo(CreditInfo creditInfo);

    /**
     * 根据ID查询
     */
    Optional<CreditInfo> findById(Long id);


    /**
     * 查询列表（不分页）
     */
    List<CreditInfo> findList(String creditNo, String cardName);

    /**
     * 查询列表（分页）
     */
    Map<String, Object> findList(String creditNo, String cardName, Integer page, Integer size);

    /**
     * 查询列表（分页）- 按用户ID过滤
     */
    Map<String, Object> findList(String creditNo, String cardName, Integer page, Integer size, Long userId);

    /**
     * 更新
     */
    void updateCreditInfo(CreditInfo creditInfo);

    /**
     * 删除
     */
    void deleteById(Long id);

    /**
     * 批量删除
     */
    void batchDelete(List<Long> ids);
}
