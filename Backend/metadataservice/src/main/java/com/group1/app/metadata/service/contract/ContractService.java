package com.group1.app.metadata.service.contract;

import com.group1.app.metadata.dto.contract.request.CreateContractRequest;
import com.group1.app.metadata.dto.contract.request.RenewContractRequest;
import com.group1.app.metadata.dto.contract.request.TerminateContractRequest;
import com.group1.app.metadata.dto.contract.response.ActivateContractResponse;
import com.group1.app.metadata.dto.contract.response.CreateContractResponse;
import com.group1.app.metadata.dto.contract.response.RenewContractResponse;
import com.group1.app.metadata.dto.contract.response.TerminateContractResponse;
import com.group1.app.metadata.entity.contract.Contract;

import java.util.List;
import java.util.UUID;

public interface ContractService {

    CreateContractResponse create(CreateContractRequest request, String createdBy);

    RenewContractResponse renew(UUID id, RenewContractRequest request, String renewedBy);

    TerminateContractResponse terminate(
            UUID id,
            TerminateContractRequest request,
            String terminatedBy);

    ActivateContractResponse activate(UUID id, String activatedBy);

    Contract getById(UUID id);

    List<Contract> getAll();
}
