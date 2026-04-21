package com.lesheng.infrastructure.persistence.converter;

import com.lesheng.domain.entity.CreditInfo;
import com.lesheng.infrastructure.persistence.po.CreditInfoPO;
import com.lesheng.interfaces.command.CreateCreditCardRequest;
import com.lesheng.interfaces.command.UpdateCreditCardRequest;
import javax.annotation.processing.Generated;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-04-13T22:19:39+0800",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 21.0.9 (Oracle Corporation)"
)
public class CreditInfoConverterImpl implements CreditInfoConverter {

    @Override
    public CreditInfo toEntity(CreateCreditCardRequest request) {
        if ( request == null ) {
            return null;
        }

        CreditInfo creditInfo = new CreditInfo();

        creditInfo.setCreditNo( request.getCreditNo() );
        creditInfo.setTypeCode( request.getTypeCode() );
        creditInfo.setCardName( request.getCardName() );
        creditInfo.setUserId( request.getUserId() );
        creditInfo.setRemark( request.getRemark() );
        creditInfo.setStatus( request.getStatus() );

        return creditInfo;
    }

    @Override
    public CreditInfo toEntity(UpdateCreditCardRequest request) {
        if ( request == null ) {
            return null;
        }

        CreditInfo creditInfo = new CreditInfo();

        creditInfo.setId( request.getId() );
        creditInfo.setCreditNo( request.getCreditNo() );
        creditInfo.setTypeCode( request.getTypeCode() );
        creditInfo.setCardName( request.getCardName() );
        creditInfo.setRemark( request.getRemark() );
        creditInfo.setStatus( request.getStatus() );

        return creditInfo;
    }

    @Override
    public CreditInfo toEntity(CreditInfoPO creditInfoPO) {
        if ( creditInfoPO == null ) {
            return null;
        }

        CreditInfo creditInfo = new CreditInfo();

        creditInfo.setId( creditInfoPO.getId() );
        creditInfo.setCreditNo( creditInfoPO.getCreditNo() );
        creditInfo.setTypeCode( creditInfoPO.getTypeCode() );
        creditInfo.setCardName( creditInfoPO.getCardName() );
        creditInfo.setUserId( creditInfoPO.getUserId() );
        creditInfo.setRemark( creditInfoPO.getRemark() );
        creditInfo.setStatus( creditInfoPO.getStatus() );
        creditInfo.setCreateTime( creditInfoPO.getCreateTime() );
        creditInfo.setUpdateTime( creditInfoPO.getUpdateTime() );

        return creditInfo;
    }

    @Override
    public CreditInfoPO toPO(CreditInfo creditInfo) {
        if ( creditInfo == null ) {
            return null;
        }

        CreditInfoPO creditInfoPO = new CreditInfoPO();

        creditInfoPO.setId( creditInfo.getId() );
        creditInfoPO.setCreditNo( creditInfo.getCreditNo() );
        creditInfoPO.setTypeCode( creditInfo.getTypeCode() );
        creditInfoPO.setCardName( creditInfo.getCardName() );
        creditInfoPO.setUserId( creditInfo.getUserId() );
        creditInfoPO.setStatus( creditInfo.getStatus() );
        creditInfoPO.setRemark( creditInfo.getRemark() );
        creditInfoPO.setCreateTime( creditInfo.getCreateTime() );
        creditInfoPO.setUpdateTime( creditInfo.getUpdateTime() );

        return creditInfoPO;
    }
}
