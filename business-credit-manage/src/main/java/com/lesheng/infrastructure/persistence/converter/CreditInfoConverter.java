package com.lesheng.infrastructure.persistence.converter;

import com.lesheng.domain.entity.CreditInfo;
import com.lesheng.infrastructure.persistence.po.CreditInfoPO;
import com.lesheng.interfaces.command.CreateCreditCardRequest;
import com.lesheng.interfaces.command.UpdateCreditCardRequest;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface CreditInfoConverter {

    CreditInfoConverter INSTANCE = Mappers.getMapper(CreditInfoConverter.class);

    CreditInfo toEntity(CreateCreditCardRequest request);

    CreditInfo toEntity(UpdateCreditCardRequest request);

    CreditInfo toEntity(CreditInfoPO creditInfoPO);

    CreditInfoPO toPO(CreditInfo creditInfo);
}