package com.lesheng.infrastructure.repository.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lesheng.domain.entity.CreditInfo;
import com.lesheng.domain.repository.CreditCardRepository;
import com.lesheng.infrastructure.persistence.converter.CreditInfoConverter;
import com.lesheng.infrastructure.persistence.mapper.CreditInfoMapper;
import com.lesheng.infrastructure.persistence.po.CreditInfoPO;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CreditCardRepositoryImpl extends ServiceImpl<CreditInfoMapper, CreditInfoPO> implements CreditCardRepository {

    private final CreditInfoConverter converter = CreditInfoConverter.INSTANCE;

    @Override
    public void saveCreditInfo(CreditInfo creditInfo) {
        CreditInfoPO creditInfoPO = converter.toPO(creditInfo);
        this.save(creditInfoPO);
    }

    @Override
    public Optional<CreditInfo> findById(Long id) {
        CreditInfoPO creditInfoPO = this.getById(id);
        if (creditInfoPO == null) {
            return Optional.empty();
        }
        return Optional.of(converter.toEntity(creditInfoPO));
    }

    @Override
    public List<CreditInfo> findList(String creditNo, String cardName) {
        LambdaQueryWrapper<CreditInfoPO> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(creditNo)) {
            wrapper.like(CreditInfoPO::getCreditNo, creditNo);
        }
        if (StringUtils.hasText(cardName)) {
            wrapper.like(CreditInfoPO::getCardName, cardName);
        }
        List<CreditInfoPO> list = this.list(wrapper);
        return list.stream()
                .map(converter::toEntity)
                .collect(Collectors.toList());
    }

    @Override
    public Map<String, Object> findList(String creditNo, String cardName, Integer page, Integer size) {
        return findList(creditNo, cardName, page, size, null);
    }

    @Override
    public Map<String, Object> findList(String creditNo, String cardName, Integer page, Integer size, Long userId) {
        LambdaQueryWrapper<CreditInfoPO> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(creditNo)) {
            wrapper.eq(CreditInfoPO::getCreditNo, creditNo);
        }
        if (StringUtils.hasText(cardName)) {
            wrapper.eq(CreditInfoPO::getCardName, cardName);
        }
        if (userId != null) {
            wrapper.eq(CreditInfoPO::getUserId, userId);
        }
        Page<CreditInfoPO> pageObj = new Page<>(page, size);
        Page<CreditInfoPO> result = this.page(pageObj, wrapper);
        
        Map<String, Object> map = new HashMap<>();
        List<CreditInfo> list = result.getRecords().stream()
                .map(converter::toEntity)
                .collect(Collectors.toList());
        
        map.put("rows", list);
        map.put("total", result.getTotal());
        return map;
    }

    @Override
    public void updateCreditInfo(CreditInfo creditInfo) {
        CreditInfoPO creditInfoPO = converter.toPO(creditInfo);
        this.updateById(creditInfoPO);
    }

    @Override
    public void deleteById(Long id) {
        this.removeById(id);
    }

    @Override
    public void batchDelete(List<Long> ids) {
        this.removeByIds(ids);
    }
}