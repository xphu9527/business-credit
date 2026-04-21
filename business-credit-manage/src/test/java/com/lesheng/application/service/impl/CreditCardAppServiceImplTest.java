package com.lesheng.application.service.impl;

import com.lesheng.domain.entity.CreditInfo;
import com.lesheng.domain.repository.CreditCardRepository;
import com.lesheng.interfaces.command.CreateCreditCardRequest;
import com.lesheng.interfaces.command.UpdateCreditCardRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 礼品卡应用服务行为：委托仓储并处理空查询结果。
 */
@ExtendWith(MockitoExtension.class)
class CreditCardAppServiceImplTest {

    @Mock
    private CreditCardRepository creditCardRepository;

    private CreditCardAppServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new CreditCardAppServiceImpl();
        ReflectionTestUtils.setField(service, "creditCardRepository", creditCardRepository);
    }

    @Test
    void createCreditCard_mapsRequestAndSavesViaRepository() {
        CreateCreditCardRequest request = new CreateCreditCardRequest();
        request.setCreditNo("CN-001");
        request.setTypeCode("T1");
        request.setCardName("Gift A");
        request.setUserId(10L);
        request.setRemark("r");
        request.setStatus(1);

        service.createCreditCard(request);

        ArgumentCaptor<CreditInfo> captor = ArgumentCaptor.forClass(CreditInfo.class);
        verify(creditCardRepository).saveCreditInfo(captor.capture());
        CreditInfo saved = captor.getValue();
        assertThat(saved.getCreditNo()).isEqualTo("CN-001");
        assertThat(saved.getTypeCode()).isEqualTo("T1");
        assertThat(saved.getCardName()).isEqualTo("Gift A");
        assertThat(saved.getUserId()).isEqualTo(10L);
        assertThat(saved.getRemark()).isEqualTo("r");
        assertThat(saved.getStatus()).isEqualTo(1);
    }

    @Test
    void findCreditCard_returnsEntityWhenRepositoryFindsIt() {
        CreditInfo expected = new CreditInfo();
        expected.setId(1L);
        expected.setCreditNo("X");
        when(creditCardRepository.findById(1L)).thenReturn(Optional.of(expected));

        assertThat(service.findCreditCard(1L)).isSameAs(expected);
    }

    @Test
    void findCreditCard_returnsNullWhenRepositoryReturnsEmpty() {
        when(creditCardRepository.findById(99L)).thenReturn(Optional.empty());

        assertThat(service.findCreditCard(99L)).isNull();
    }

    @Test
    void findList_withoutPagination_delegatesToRepository() {
        List<CreditInfo> rows = List.of(new CreditInfo());
        when(creditCardRepository.findList("n", "c")).thenReturn(rows);

        assertThat(service.findList("n", "c")).isSameAs(rows);
    }

    @Test
    void findList_withPagination_delegatesToRepository() {
        Map<String, Object> page = Map.of("rows", List.of(), "total", 0L);
        when(creditCardRepository.findList("a", "b", 2, 20)).thenReturn(page);

        assertThat(service.findList("a", "b", 2, 20)).isSameAs(page);
    }

    @Test
    void findList_withUserFilter_delegatesToRepository() {
        Map<String, Object> page = Map.of("rows", List.of(), "total", 0L);
        when(creditCardRepository.findList(null, null, 1, 10, 7L)).thenReturn(page);

        assertThat(service.findList(null, null, 1, 10, 7L)).isSameAs(page);
    }

    @Test
    void updateCreditCard_mapsRequestAndUpdatesViaRepository() {
        UpdateCreditCardRequest request = new UpdateCreditCardRequest();
        request.setId(5L);
        request.setCreditNo("U1");
        request.setTypeCode("T");
        request.setCardName("Name");
        request.setRemark("m");
        request.setStatus(0);

        service.updateCreditCard(request);

        ArgumentCaptor<CreditInfo> captor = ArgumentCaptor.forClass(CreditInfo.class);
        verify(creditCardRepository).updateCreditInfo(captor.capture());
        CreditInfo updated = captor.getValue();
        assertThat(updated.getId()).isEqualTo(5L);
        assertThat(updated.getCreditNo()).isEqualTo("U1");
    }

    @Test
    void deleteCreditCard_delegatesToRepository() {
        service.deleteCreditCard(3L);
        verify(creditCardRepository).deleteById(eq(3L));
    }

    @Test
    void batchDeleteCreditCard_delegatesToRepository() {
        List<Long> ids = List.of(1L, 2L);
        service.batchDeleteCreditCard(ids);
        verify(creditCardRepository).batchDelete(ids);
    }
}
