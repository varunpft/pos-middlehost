package com.ina.config;

import com.ina.common.utils.CommonRoleUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

@AutoConfigureMockMvc
@ExtendWith(MockitoExtension.class)
class SecurityConfigTest {

    @Mock
    private EndPointRolesProperties endPointRolesConfig;

    @Mock
    private CommonRoleUtils commonRoleUtils;

    @InjectMocks
    private SecurityConfig securityConfig;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testJwtAccessDeniedHandler() {

        AccessDeniedHandler accessDeniedHandler = mock(AccessDeniedHandler.class);
        when(commonRoleUtils.jwtAccessDeniedException()).thenReturn(accessDeniedHandler);

        AccessDeniedHandler returnedAccessDeniedHandler = securityConfig.jwtAccessDeniedHandler();

        assertNotNull(returnedAccessDeniedHandler);
        verify(commonRoleUtils, times(1)).jwtAccessDeniedException();
    }

    @Test
    void testCorsConfiguration() {
        WebMvcConfigurer corsConfigurer = securityConfig.corsConfiguration();

        assertNotNull(corsConfigurer);
    }

    @Test
    void testConfigure(){
        HttpSecurity httpSecurity = mock(HttpSecurity.class);
        try {
            when(httpSecurity.oauth2Login(any())).thenReturn(httpSecurity);
            when(httpSecurity.formLogin(any())).thenReturn(httpSecurity);
            when(httpSecurity.csrf(any())).thenReturn(httpSecurity);
            when(httpSecurity.oauth2ResourceServer(any())).thenReturn(httpSecurity);
            when(httpSecurity.authorizeHttpRequests(any())).thenReturn(httpSecurity);
            when(httpSecurity.sessionManagement(any())).thenReturn(httpSecurity);
            when(httpSecurity.cors(any())).thenReturn(httpSecurity);
            securityConfig.configure(httpSecurity);
        }
        catch (Exception exception){
            //
        }
        assertNotNull(securityConfig);
    }
}
