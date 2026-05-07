package com.carrental.backend.controller;

import com.carrental.backend.common.ApiResponse;
import com.carrental.backend.dto.BranchCreateRequest;
import com.carrental.backend.dto.BranchUpdateRequest;
import com.carrental.backend.service.BranchService;
import com.carrental.backend.vo.BranchVO;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/branches")
public class BranchController {

    private final BranchService branchService;

    public BranchController(BranchService branchService) {
        this.branchService = branchService;
    }

    @GetMapping
    public ApiResponse<List<BranchVO>> getAllBranches() {
        return ApiResponse.success(branchService.getAllBranches());
    }

    @GetMapping("/{id}")
    public ApiResponse<com.carrental.backend.entity.Branch> getBranchById(@PathVariable Integer id) {
        return ApiResponse.success(branchService.getBranchById(id));
    }

    @PostMapping
    public ApiResponse<com.carrental.backend.entity.Branch> createBranch(@RequestBody BranchCreateRequest request) {
        return ApiResponse.success(branchService.createBranch(request));
    }

    @PutMapping("/{id}")
    public ApiResponse<com.carrental.backend.entity.Branch> updateBranch(
            @PathVariable Integer id,
            @RequestBody BranchUpdateRequest request) {
        return ApiResponse.success(branchService.updateBranch(id, request));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<String> deleteBranch(@PathVariable Integer id) {
        branchService.deleteBranch(id);
        return ApiResponse.success("网点删除成功");
    }
}
