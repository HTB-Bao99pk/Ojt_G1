package com.group1.app.metadata.service.impl;

import com.group1.app.common.exception.ApiException;
import com.group1.app.common.exception.ErrorCode;
import com.group1.app.metadata.dto.franchisestaff.FranchiseDTO;
import com.group1.app.metadata.dto.franchisestaff.StaffWithFranchisesResponse;
import com.group1.app.metadata.entity.franchise.Franchise;
import com.group1.app.metadata.entity.franchisestaff.FranchiseStaff;
import com.group1.app.metadata.entity.franchisestaff.FranchiseStaffStatus;
import com.group1.app.metadata.infrastructure.StaffClient;
import com.group1.app.metadata.repository.franchise.FranchiseRepository;
import com.group1.app.metadata.repository.franchisestaff.FranchiseStaffRepository;
import com.group1.app.metadata.service.FranchiseStaffService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class FranchiseStaffServiceImpl implements FranchiseStaffService {

    private final FranchiseStaffRepository franchiseStaffRepository;
    private final FranchiseRepository franchiseRepository;
    private final StaffClient staffClient;

    @Override
    public FranchiseStaff assignStaff(UUID franchiseId, String staffId) {

        Franchise franchise = franchiseRepository.findById(franchiseId)
                .orElseThrow(() -> new ApiException(ErrorCode.FR_404_FRANCHISE_NOT_FOUND));

        if (franchise.getStatus().name().equals("SUSPENDED")) {
            throw new ApiException(ErrorCode.FS_003_FRANCHISE_SUSPENDED);
        }

        var staff = staffClient.getStaffById(staffId);

        if (staff == null) {
            throw new ApiException(ErrorCode.FS_001_STAFF_NOT_FOUND);
        }

        franchiseStaffRepository
                .findByStaffIdAndStatus(staffId, FranchiseStaffStatus.ACTIVE)
                .ifPresent(fs -> {
                    throw new ApiException(ErrorCode.FS_002_STAFF_ALREADY_ASSIGNED);
                });

        FranchiseStaff entity = FranchiseStaff.builder()
                .staffId(staffId)
                .franchise(franchise)
                .status(FranchiseStaffStatus.ACTIVE)
                .assignedAt(Instant.now())
                .build();

        return franchiseStaffRepository.save(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public StaffWithFranchisesResponse getFranchiseByStaffId(String staffId) {

        List<FranchiseStaff> mappings =
                franchiseStaffRepository.findAllByStaffId(staffId);

        if (mappings.isEmpty()) {
            throw new ApiException(ErrorCode.FS_004_MAPPING_NOT_FOUND);
        }

        List<FranchiseDTO> franchises = mappings.stream()
                .map(FranchiseStaff::getFranchise)
                .map(FranchiseDTO::from)
                .toList();

        var staffDetail = staffClient.getStaffById(staffId);

        if (staffDetail == null) {
            throw new ApiException(ErrorCode.FS_001_STAFF_NOT_FOUND);
        }

        return new StaffWithFranchisesResponse(staffDetail, franchises);
    }

    @Override
    @Transactional(readOnly = true)
    public List<FranchiseStaff> getAllByFranchiseId(UUID franchiseId) {

        if (!franchiseRepository.existsById(franchiseId)) {
            throw new ApiException(ErrorCode.FR_404_FRANCHISE_NOT_FOUND);
        }

        return franchiseStaffRepository.findAllByFranchiseId(franchiseId);
    }
}