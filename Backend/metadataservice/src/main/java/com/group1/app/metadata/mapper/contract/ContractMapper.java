package com.group1.app.metadata.mapper.contract;


import com.group1.app.metadata.dto.contract.request.CreateContractRequest;
import com.group1.app.metadata.dto.contract.response.ContractListResponse;
import com.group1.app.metadata.dto.contract.response.CreateContractResponse;
import com.group1.app.metadata.dto.contract.response.RenewContractResponse;
import com.group1.app.metadata.dto.contract.response.TerminateContractResponse;
import com.group1.app.metadata.entity.contract.Contract;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ContractMapper {

    // REQUEST -> ENTITY (Gán mặc định Status là DRAFT và autoOrder là true)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", constant = "DRAFT")
    @Mapping(target = "autoOrderEnabled", constant = "true")
    Contract toEntity(CreateContractRequest request);

    // ENTITY -> CREATE RESPONSE
    @Mapping(source = "id", target = "contractId")
    @Mapping(source = "status", target = "status")
    CreateContractResponse toCreateResponse(Contract contract);

    // ENTITY -> RENEW RESPONSE
    @Mapping(source = "id", target = "contractId")
    @Mapping(source = "endDate", target = "newEndDate")
    @Mapping(source = "status", target = "status")
    RenewContractResponse toRenewResponse(Contract contract);

    // ENTITY -> TERMINATE RESPONSE
    @Mapping(source = "id", target = "contractId")
    TerminateContractResponse toTerminateResponse(Contract contract);

    // ENTITY -> LIST RESPONSE
    @Mapping(source = "id", target = "contractId")
    @Mapping(source = "contractNumber", target = "contractNumber")
    @Mapping(source = "franchise.id", target = "franchiseId")
    @Mapping(source = "franchise.franchiseCode", target = "franchiseCode")
//    @Mapping(source = "status", target = "status")
    @Mapping(target = "status", expression = "java(contract.getEffectiveStatus())")
    ContractListResponse toListResponse(Contract contract);
}