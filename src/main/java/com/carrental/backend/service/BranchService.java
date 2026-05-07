package com.carrental.backend.service;

import com.carrental.backend.dto.BranchCreateRequest;
import com.carrental.backend.dto.BranchUpdateRequest;
import com.carrental.backend.entity.Branch;
import com.carrental.backend.vo.BranchVO;

import java.util.List;

public interface BranchService {

    List<BranchVO> getAllBranches();

    Branch getBranchById(Integer id);

    Branch createBranch(BranchCreateRequest request);

    Branch updateBranch(Integer id, BranchUpdateRequest request);

    void deleteBranch(Integer id);
}
