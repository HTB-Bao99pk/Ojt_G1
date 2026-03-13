package com.group1.app.metadata.service.impl;

import com.group1.app.common.exception.ApiException;
import com.group1.app.common.exception.ErrorCode;
import com.group1.app.metadata.dto.contract.response.*;
import com.group1.app.metadata.entity.franchise.Franchise;
import com.group1.app.metadata.event.contract.ContractActivatedEvent;
import com.group1.app.metadata.event.contract.ContractCreatedEvent;
import com.group1.app.metadata.event.contract.ContractRenewedEvent;
import com.group1.app.metadata.event.contract.ContractTerminatedEvent;
import com.group1.app.metadata.mapper.contract.ContractMapper;
import com.group1.app.metadata.dto.contract.request.CreateContractRequest;
import com.group1.app.metadata.dto.contract.request.RenewContractRequest;
import com.group1.app.metadata.dto.contract.request.TerminateContractRequest;
import com.group1.app.metadata.entity.contract.Contract;
import com.group1.app.metadata.entity.contract.ContractAudit;
import com.group1.app.metadata.entity.contract.ContractStatus;
import com.group1.app.metadata.repository.contract.ContractAuditRepository;
import com.group1.app.metadata.repository.contract.ContractRepository;
import com.group1.app.metadata.repository.franchise.FranchiseRepository;
import com.group1.app.metadata.service.ContractService;
import com.group1.app.metadata.service.EffectiveConfigService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Transactional
public class ContractServiceImpl implements ContractService {

    ContractRepository contractRepository;
    ContractAuditRepository auditRepository;
    ApplicationEventPublisher eventPublisher;
    ContractMapper contractMapper;
    EffectiveConfigService effectiveConfigService;
    FranchiseRepository franchiseRepository;

    @Override
    public CreateContractResponse create(CreateContractRequest request, String createdBy) {

        if (!request.startDate().isBefore(request.endDate())) {
            throw new ApiException(ErrorCode.CT_003_INVALID_CONTRACT_DATE);
        }

        BigDecimal maxRoyalty = getMaxRoyaltyRateFromMetadata();

        if (request.royaltyRate().compareTo(BigDecimal.ZERO) <= 0
                || request.royaltyRate().compareTo(maxRoyalty) > 0) {
            throw new ApiException(ErrorCode.CT_005_INVALID_ROYALTY_RATE,
                    "Royalty rate must be between 0 and " + maxRoyalty);
        }

        if (contractRepository.existsByContractNumber(request.contractNumber())) {
            throw new ApiException(ErrorCode.CT_004_DUPLICATE_CONTRACT_NUMBER);
        }

        if (contractRepository.existsOverlappingActiveContract(
                request.franchiseId(), request.startDate(), request.endDate())) {
            throw new ApiException(ErrorCode.CT_007_CONTRACT_DATE_OVERLAP);
        }

        Franchise franchise = franchiseRepository.findById(request.franchiseId())
                .orElseThrow(() -> new ApiException(ErrorCode.FR_404_FRANCHISE_NOT_FOUND));

        Contract contract = contractMapper.toEntity(request);

        contract.setFranchise(franchise);
        contract.setCreatedBy(createdBy);

        contract = contractRepository.save(contract);

        eventPublisher.publishEvent(
                new ContractCreatedEvent(
                        contract.getId(),
                        contract.getContractNumber()
                )
        );

        return contractMapper.toCreateResponse(contract);
    }

    @Override
    public ActivateContractResponse activate(UUID id, String activatedBy) {

        Contract contract = contractRepository.findById(id)
                .orElseThrow(() -> new ApiException(ErrorCode.CT_001_CONTRACT_NOT_FOUND));

        if (contract.getStatus() != ContractStatus.DRAFT) {
            throw new ApiException(ErrorCode.CT_006_INVALID_CONTRACT_STATUS);
        }

        if (contractRepository.existsByFranchiseIdAndStatus(
                contract.getFranchise().getId(), ContractStatus.ACTIVE)) {
            throw new ApiException(ErrorCode.CT_002_ACTIVE_CONTRACT_EXISTS);
        }

        contract.setStatus(ContractStatus.ACTIVE);
        contract.setActivatedAt(LocalDateTime.now());
        contract.setActivatedBy(activatedBy);

        saveAuditLog(contract.getId(), ContractStatus.DRAFT,
                ContractStatus.ACTIVE, "ACTIVATED", activatedBy);

        eventPublisher.publishEvent(new ContractActivatedEvent(
                contract.getId(),
                contract.getFranchise().getId(),
                activatedBy,
                contract.getActivatedAt()
        ));

        return new ActivateContractResponse(
                contract.getId(),
                contract.getFranchise().getId(),
                ContractStatus.ACTIVE.name(),
                contract.getActivatedAt(),
                activatedBy
        );
    }

    @Override
    public RenewContractResponse renew(UUID id, RenewContractRequest request, String renewedBy) {

        Contract contract = contractRepository.findById(id)
                .orElseThrow(() -> new ApiException(ErrorCode.CT_001_CONTRACT_NOT_FOUND));

        if (contract.getStatus() != ContractStatus.ACTIVE) {
            throw new ApiException(ErrorCode.CT_006_INVALID_CONTRACT_STATUS);
        }

        if (!request.newEndDate().isAfter(contract.getEndDate())) {
            throw new ApiException(ErrorCode.CT_003_INVALID_CONTRACT_DATE);
        }

        contract.setEndDate(request.newEndDate());

        saveAuditLog(contract.getId(), ContractStatus.ACTIVE,
                ContractStatus.ACTIVE, "RENEW", renewedBy);

        eventPublisher.publishEvent(new ContractRenewedEvent(
                contract.getId(),
                contract.getFranchise().getId(),
                contract.getEndDate(),
                renewedBy,
                LocalDateTime.now()
        ));

        return contractMapper.toRenewResponse(contract);
    }

    @Override
    public TerminateContractResponse terminate(UUID id,
                                               TerminateContractRequest request,
                                               String terminatedBy) {

        Contract contract = contractRepository.findById(id)
                .orElseThrow(() -> new ApiException(ErrorCode.CT_001_CONTRACT_NOT_FOUND));

        ContractStatus oldStatus = contract.getStatus();

        if (contract.getStatus() != ContractStatus.ACTIVE) {
            throw new ApiException(ErrorCode.CT_006_INVALID_CONTRACT_STATUS);
        }

        contract.setStatus(ContractStatus.TERMINATED);
        contract.setAutoOrderEnabled(false);

        saveAuditLog(contract.getId(), oldStatus,
                ContractStatus.TERMINATED, request.terminationReason(), terminatedBy);

        eventPublisher.publishEvent(new ContractTerminatedEvent(
                contract.getId(),
                contract.getFranchise().getId(),
                request.terminationReason(),
                terminatedBy,
                LocalDateTime.now()
        ));

        return contractMapper.toTerminateResponse(contract);
    }

    private BigDecimal getMaxRoyaltyRateFromMetadata() {
        try {
            var config = effectiveConfigService.getEffectiveConfig("contract.royalty.max", null);
            return new BigDecimal(config.getConfigValue());
        } catch (Exception e) {
            return new BigDecimal("100");
        }
    }

    private void saveAuditLog(UUID contractId,
                              ContractStatus oldStatus,
                              ContractStatus newStatus,
                              String reason,
                              String changedBy) {

        auditRepository.save(ContractAudit.builder()
                .contractId(contractId)
                .oldStatus(oldStatus)
                .newStatus(newStatus)
                .reason(reason)
                .changedBy(changedBy)
                .timestamp(LocalDateTime.now())
                .build());
    }

    private void validateFranchiseExists(UUID franchiseId) {
        if (!franchiseRepository.existsById(franchiseId)) {
            throw new ApiException(ErrorCode.FR_404_FRANCHISE_NOT_FOUND);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public ContractResponse getById(UUID id) {

        Contract contract = contractRepository.findById(id)
                .orElseThrow(() -> new ApiException(ErrorCode.CT_001_CONTRACT_NOT_FOUND));

        return new ContractResponse(
                contract.getContractNumber(),
                contract.getFranchise().getId(),
                contract.getStartDate(),
                contract.getEndDate(),
                contract.getRoyaltyRate(),
                contract.getStatus().name()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ContractListResponse> getAll(Pageable pageable) {

        return contractRepository.findAll(pageable)
                .map(c -> new ContractListResponse(
                        c.getId(),
                        c.getFranchise().getId(),
                        c.getFranchise().getFranchiseCode(),
                        c.getStatus().name(),
                        c.getStartDate(),
                        c.getEndDate(),
                        c.getCreatedAt(),
                        c.getCreatedBy()
                ));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ContractListResponse> searchContracts(
            UUID franchiseId, ContractStatus status,
            LocalDate startDateFrom, LocalDate startDateTo, Pageable pageable) {

        if (franchiseId != null) {
            validateFranchiseExists(franchiseId);
        }

        if (startDateFrom != null && startDateTo != null && startDateFrom.isAfter(startDateTo)) {
            throw new ApiException(ErrorCode.CT_003_INVALID_CONTRACT_DATE, "startDateFrom cannot be after startDateTo");
        }

        Page<Contract> contracts = contractRepository.searchContracts(
                franchiseId, status, startDateFrom, startDateTo, pageable);

        return contracts.map(this::mapToContractListResponse);
    }

    // Hàm phụ trợ map entity sang DTO và tính toán dynamic status
    private ContractListResponse mapToContractListResponse(Contract contract) {

        // Tính toán dynamic status
        String dynamicStatus = contract.getStatus().name();

        if (contract.getStatus() == ContractStatus.ACTIVE &&
                contract.getEndDate() != null &&
                contract.getEndDate().isBefore(LocalDate.now())) {

            dynamicStatus = "EXPIRED";
        }

        // Fetch franchiseCode từ db
        String franchiseCode = contract.getFranchise().getFranchiseCode();

        return new ContractListResponse(
                contract.getId(),
                contract.getFranchise().getId(),
                franchiseCode,
                dynamicStatus,
                contract.getStartDate(),
                contract.getEndDate(),
                contract.getCreatedAt(),
                contract.getCreatedBy()
        );
    }

}
