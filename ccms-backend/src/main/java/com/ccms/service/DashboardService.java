package com.ccms.service;

import com.ccms.dto.response.AdminDashboardResponse;
import com.ccms.dto.response.CitizenDashboardResponse;
import com.ccms.dto.response.DashboardAnalyticsResponse;
import com.ccms.dto.response.OfficerDashboardResponse;

public interface DashboardService {

    AdminDashboardResponse getAdminDashboard();

    OfficerDashboardResponse getOfficerDashboard();

    CitizenDashboardResponse getCitizenDashboard();

    DashboardAnalyticsResponse getAdminAnalytics();
}
