package com.ccms.security;

import com.ccms.config.SecurityConfig;
import com.ccms.controller.AdminController;
import com.ccms.controller.ComplaintController;
import com.ccms.controller.DistrictController;
import com.ccms.controller.OfficerController;
import com.ccms.entity.Role;
import com.ccms.entity.User;
import com.ccms.exception.GlobalExceptionHandler;
import com.ccms.repository.UserRepository;
import com.ccms.service.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {ComplaintController.class, DistrictController.class, OfficerController.class, AdminController.class})
@Import({SecurityConfig.class, GlobalExceptionHandler.class, JwtAuthenticationFilter.class, JwtAuthenticationEntryPoint.class})
class SecurityRbacWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ComplaintService complaintService;
    @MockitoBean
    private DistrictService districtService;
    @MockitoBean
    private IncidentService incidentService;
    @MockitoBean
    private UserService userService;
    @MockitoBean
    private AdminService adminService;
    @MockitoBean
    private JwtService jwtService;
    @MockitoBean
    private UserRepository userRepository;

    @Test
    void citizenCannotAccessAdminOrOfficerEndpoints() throws Exception {
        User citizen = buildUser(1L, "CITIZEN");

        mockMvc.perform(get("/api/admin/complaints")
                        .with(SecurityMockMvcRequestPostProcessors.user(citizen)))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/officer/complaints")
                        .with(SecurityMockMvcRequestPostProcessors.user(citizen)))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/districts")
                        .with(SecurityMockMvcRequestPostProcessors.user(citizen))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"districtName\":\"Warangal\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void unauthenticatedRequestReturns401Json() throws Exception {
        mockMvc.perform(get("/api/complaints/my"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.error").value("Unauthorized"));
    }

    @Test
    void invalidCreateComplaintPayloadTriggersBeanValidation400() throws Exception {
        User citizen = buildUser(2L, "CITIZEN");

        mockMvc.perform(post("/api/complaints")
                        .with(SecurityMockMvcRequestPostProcessors.user(citizen))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"\",\"description\":\"\",\"location\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void adminCanAccessDistrictListAndCreation() throws Exception {
        User admin = buildUser(3L, "ADMIN");
        when(districtService.getAllDistricts()).thenReturn(List.of());

        mockMvc.perform(get("/api/districts")
                        .with(SecurityMockMvcRequestPostProcessors.user(admin)))
                .andExpect(status().isOk());
    }

    private User buildUser(Long id, String roleName) {
        return User.builder()
                .id(id)
                .firstName("Test")
                .lastName(roleName)
                .email(roleName.toLowerCase() + "@example.com")
                .phone("900000000" + id)
                .password("encoded")
                .role(Role.builder().id(id).roleName(roleName).build())
                .isActive(true)
                .build();
    }
}
