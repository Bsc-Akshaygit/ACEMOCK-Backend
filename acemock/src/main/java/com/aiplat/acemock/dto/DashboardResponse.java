package com.aiplat.acemock.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class DashboardResponse {
    private String model;
    private long totalUsers;
}
