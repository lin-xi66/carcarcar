package com.carrental.backend.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class BranchCreateRequest {

    @NotNull(message = "网点位置不能为空")
    @Size(max = 30, message = "网点位置最多30个字符")
    private String location;

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }
}