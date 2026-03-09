package com.group1.franchiseservice.mapper.contract;

import com.group1.franchiseservice.model.dto.contract.request.CreateContractRequest;
import com.group1.franchiseservice.model.dto.contract.response.CreateContractResponse;
import com.group1.franchiseservice.model.dto.contract.response.RenewContractResponse;
import com.group1.franchiseservice.model.dto.contract.response.TerminateContractResponse;
import com.group1.franchiseservice.model.entity.contract.Contract;
import com.group1.franchiseservice.model.entity.contract.ContractStatus;
import java.time.LocalDate;
import java.util.UUID;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-03-05T08:48:09+0700",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 21.0.6 (Oracle Corporation)"
)
@Component
public class ContractMapperImpl implements ContractMapper {

    @Override
    public Contract toEntity(CreateContractRequest request) {
        if ( request == null ) {
            return null;
        }

        Contract.ContractBuilder<?, ?> contract = Contract.builder();

        contract.contractNumber( request.contractNumber() );
        contract.franchiseId( request.franchiseId() );
        contract.startDate( request.startDate() );
        contract.endDate( request.endDate() );
        contract.royaltyRate( request.royaltyRate() );

        contract.status( ContractStatus.DRAFT );
        contract.autoOrderEnabled( true );

        return contract.build();
    }

    @Override
    public CreateContractResponse toCreateResponse(Contract contract) {
        if ( contract == null ) {
            return null;
        }

        UUID contractId = null;
        String contractNumber = null;
        String status = null;

        contractId = contract.getId();
        contractNumber = contract.getContractNumber();
        if ( contract.getStatus() != null ) {
            status = contract.getStatus().name();
        }

        CreateContractResponse createContractResponse = new CreateContractResponse( contractId, contractNumber, status );

        return createContractResponse;
    }

    @Override
    public RenewContractResponse toRenewResponse(Contract contract) {
        if ( contract == null ) {
            return null;
        }

        UUID contractId = null;
        LocalDate newEndDate = null;

        contractId = contract.getId();
        newEndDate = contract.getEndDate();

        RenewContractResponse renewContractResponse = new RenewContractResponse( contractId, newEndDate );

        return renewContractResponse;
    }

    @Override
    public TerminateContractResponse toTerminateResponse(Contract contract) {
        if ( contract == null ) {
            return null;
        }

        UUID contractId = null;
        String status = null;

        contractId = contract.getId();
        if ( contract.getStatus() != null ) {
            status = contract.getStatus().name();
        }

        TerminateContractResponse terminateContractResponse = new TerminateContractResponse( contractId, status );

        return terminateContractResponse;
    }
}
