package com.lesheng.application.service.impl;

import com.lesheng.application.service.CreditCardAppService;
import com.lesheng.domain.entity.CreditInfo;
import com.lesheng.domain.repository.CreditCardRepository;
import com.lesheng.interfaces.command.CreateCreditCardRequest;
import com.lesheng.interfaces.command.UpdateCreditCardRequest;
import com.lesheng.infrastructure.persistence.converter.CreditInfoConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 礼品卡应用服务接口实现类
 * 实现了信用卡相关的业务逻辑，包括创建和查询信用卡信息
 *
 * @author xphu
 * @version 1.0
 * @date 2026/03/01
 */
@Service
public class CreditCardAppServiceImpl implements CreditCardAppService {
    @Autowired
    private CreditCardRepository creditCardRepository;
    private final CreditInfoConverter converter = CreditInfoConverter.INSTANCE;

    /**
     * 创建礼品卡
     * 该方法用于接收创建礼品卡的请求，并将请求信息保存到数据库中
     *
     * @param request 包含礼品卡创建所需信息的请求对象
     */
    public void createCreditCard(CreateCreditCardRequest request) {
        CreditInfo creditInfo = converter.toEntity(request);
        creditCardRepository.saveCreditInfo(creditInfo);
    }

    /**
     * 根据查询请求查找信用卡信息
     *
     * @param id ID
     * @return 返回找到的信用卡信息，如果未找到则返回null
     */
    @Override
    public CreditInfo findCreditCard(Long id) {
        Optional<CreditInfo> CreditInfoOptional = creditCardRepository.findById(id);
        return CreditInfoOptional.orElse(null);
    }

    @Override
    public List<CreditInfo> findList(String creditNo, String cardName) {
        return creditCardRepository.findList(creditNo, cardName);
    }

    @Override
    public Map<String, Object> findList(String creditNo, String cardName, Integer page, Integer size) {
        return creditCardRepository.findList(creditNo, cardName, page, size);
    }

    @Override
    public Map<String, Object> findList(String creditNo, String cardName, Integer page, Integer size, Long userId) {
        return creditCardRepository.findList(creditNo, cardName, page, size, userId);
    }

    @Override
    public void updateCreditCard(UpdateCreditCardRequest request) {
        CreditInfo creditInfo = converter.toEntity(request);
        creditCardRepository.updateCreditInfo(creditInfo);
    }

    @Override
    public void deleteCreditCard(Long id) {
        creditCardRepository.deleteById(id);
    }

    @Override
    public void batchDeleteCreditCard(List<Long> ids) {
        creditCardRepository.batchDelete(ids);
    }
}