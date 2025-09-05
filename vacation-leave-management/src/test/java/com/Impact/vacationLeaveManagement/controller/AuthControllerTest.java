package com.Impact.vacationLeaveManagement.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;

import com.Impact.vacationLeaveManagement.dto.LoginRequest;
import com.Impact.vacationLeaveManagement.dto.RegisterRequest;
import com.Impact.vacationLeaveManagement.exception.EmployeeAlreadyExistsException;
import com.Impact.vacationLeaveManagement.model.Employee;
import com.Impact.vacationLeaveManagement.model.Roles;
import com.Impact.vacationLeaveManagement.security.CustomUserDetails;
import com.Impact.vacationLeaveManagement.security.CustomUserDetailsService;
import com.Impact.vacationLeaveManagement.security.JwtAuthenticationFilter;
import com.Impact.vacationLeaveManagement.service.EmployeeService;
import com.Impact.vacationLeaveManagement.service.JwtTokenService;
import com.fasterxml.jackson.databind.ObjectMapper;

@DisplayName("Authentication Controller Tests")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestPropertySource(locations = "classpath:application.properties")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
@SuppressWarnings({"null"})
class AuthControllerTest {

    // Used a mock AuthenticationManager to simulate authentication behavior
    @TestConfiguration
    static class TestConfig {

        @Bean
        @Primary
        public JwtAuthenticationFilter jwtAuthenticationFilter(
                JwtTokenService jwtTokenService, 
                CustomUserDetailsService userDetailsService) {
            return new JwtAuthenticationFilter(jwtTokenService, userDetailsService);
        }

        @Bean
        @Primary
        public AuthenticationManager mockAuthenticationManager() {
            return Mockito.mock(AuthenticationManager.class);
        }

        @Bean
        @Primary
        public JwtTokenService jwtTokenService() {
            return Mockito.mock(JwtTokenService.class);
        }

        @Bean
        @Primary
        public EmployeeService employeeService() {
            return Mockito.mock(EmployeeService.class);
        }

        @Bean
        @Primary
        public CustomUserDetailsService userDetailsService() {
            return Mockito.mock(CustomUserDetailsService.class);
        }
    }

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JwtTokenService jwtTokenService;

    @Autowired
    private EmployeeService employeeService;

    @Autowired
    private CustomUserDetailsService userDetailsService;

    @Autowired
    private AuthenticationManager authenticationManager;

    private LoginRequest validLoginRequest;
    private RegisterRequest validRegisterRequest;
    private Employee mockEmployee;
    private CustomUserDetails mockUserDetails;

    @BeforeEach
    void setUp() {
        // Reset mocks
        Mockito.reset(employeeService);
        Mockito.reset(jwtTokenService);
        Mockito.reset(authenticationManager);
        

        // Setup valid login request
        validLoginRequest = new LoginRequest();
        validLoginRequest.setEmplId("EMP001");
        validLoginRequest.setPassword("password123");

        // Setup valid register request
        validRegisterRequest = new RegisterRequest();
        validRegisterRequest.setEmplId("EMP002");
        validRegisterRequest.setPassword("password123");
        validRegisterRequest.setFirstName("John");
        validRegisterRequest.setLastName("Doe");
        validRegisterRequest.setRole(Roles.EMPLOYEE);

        // Setup mock employee
        mockEmployee = Employee.builder()
                .id(1L)
                .emplId("EMP001")
                .firstName("John")
                .lastName("Doe")
                .role(Roles.EMPLOYEE)
                .passwordHash("$2a$10$hashedPassword")
                .vacationDaysRemaining(30)
                .createdAt(Instant.now())
                .build();

        // Setup mock user details
        mockUserDetails = new CustomUserDetails(mockEmployee);
    }

    @Nested
    @DisplayName("Login Endpoint Tests")
    class LoginTests {

        @Test
        @DisplayName("Should authenticate successfully with valid credentials")
        void shouldAuthenticateSuccessfullyWithValidCredentials() throws Exception {
            Authentication mockAuthentication = mock(Authentication.class);
            when(mockAuthentication.getPrincipal()).thenReturn(mockUserDetails);
            when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                    .thenReturn(mockAuthentication);
            when(jwtTokenService.generateToken(mockUserDetails)).thenReturn("jwt-token-123");


            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<LoginRequest> request = new HttpEntity<>(validLoginRequest, headers);

            ResponseEntity<Map> response = restTemplate.postForEntity("/api/auth/login", request, Map.class);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody()).isNotNull();
            assertThat(response.getBody().get("message")).isEqualTo("Login successful");
            assertThat(response.getBody().get("employeeId")).isEqualTo("EMP001");
            assertThat(response.getBody().get("token")).isEqualTo("jwt-token-123");
            assertThat(response.getBody().get("roles")).isEqualTo("EMPLOYEE");

            verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
            verify(jwtTokenService).generateToken(mockUserDetails);
        }

        @Test
        @DisplayName("Should return 401 when credentials are invalid")
        void shouldReturn401WhenCredentialsAreInvalid() throws Exception {
            when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                    .thenThrow(new BadCredentialsException("Invalid credentials"));

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<LoginRequest> request = new HttpEntity<>(validLoginRequest, headers);
            
            ResponseEntity<Map> response = restTemplate.postForEntity("/api/auth/login", request, Map.class);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
            assertThat(response.getBody()).isNotNull();
            assertThat(response.getBody().get("error")).isEqualTo("Invalid login credentials");

            verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
            verifyNoInteractions(jwtTokenService);
        }

        @Test
        @DisplayName("Should return 401 when authentication fails")
        void shouldReturn401WhenAuthenticationFails() throws Exception {
            when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                    .thenThrow(new AuthenticationException("Authentication failed") {});

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<LoginRequest> request = new HttpEntity<>(validLoginRequest, headers);
            
            ResponseEntity<Map> response = restTemplate.postForEntity("/api/auth/login", request, Map.class);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
            assertThat(response.getBody()).isNotNull();
            assertThat(response.getBody().get("error")).isEqualTo("Authentication failed");

            verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
            verifyNoInteractions(jwtTokenService);
        }

        @Test
        @DisplayName("Should return 400 when login request is invalid")
        void shouldReturn400WhenLoginRequestIsInvalid() throws Exception {
            // invalid request with missing fields
            LoginRequest invalidRequest = new LoginRequest();

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<LoginRequest> request = new HttpEntity<>(invalidRequest, headers);
            
            ResponseEntity<Map> response = restTemplate.postForEntity("/api/auth/login", request, Map.class);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);

            verifyNoInteractions(authenticationManager);
            verifyNoInteractions(jwtTokenService);
        }

        @Test
        @DisplayName("Should handle malformed JSON")
        void shouldHandleMalformedJSON() throws Exception {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<String> request = new HttpEntity<>("{invalid json}", headers);
            
            ResponseEntity<Map> response = restTemplate.postForEntity("/api/auth/login", request, Map.class);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);

            verifyNoInteractions(authenticationManager);
            verifyNoInteractions(jwtTokenService);
        }
    }

    @Nested
    @DisplayName("Register Endpoint Tests")
    class RegisterTests {

        @Test
        @DisplayName("Should register employee successfully with valid request")
        void shouldRegisterEmployeeSuccessfullyWithValidRequest() throws Exception {
            Employee registeredEmployee = Employee.builder()
                    .id(2L)
                    .emplId("EMP002")
                    .firstName("John")
                    .lastName("Doe")
                    .role(Roles.EMPLOYEE)
                    .passwordHash("$2a$10$hashedPassword")
                    .vacationDaysRemaining(30)
                    .createdAt(Instant.now())
                    .build();
            
            when(employeeService.createEmployee(any(RegisterRequest.class))).thenReturn(registeredEmployee);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<RegisterRequest> request = new HttpEntity<>(validRegisterRequest, headers);
            ResponseEntity<Map> response = restTemplate.postForEntity("/api/auth/register", request, Map.class);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody()).isNotNull();
            assertThat(response.getBody().get("message")).isEqualTo("Employee registered successfully");
            assertThat(response.getBody().get("employeeId")).isEqualTo("EMP002");

            verify(employeeService).createEmployee(any(RegisterRequest.class));
        }

        @Test
        @DisplayName("Should return 409 when employee already exists")
        void shouldReturn409WhenEmployeeAlreadyExists() throws Exception {
            when(employeeService.createEmployee(any(RegisterRequest.class)))
                    .thenThrow(new EmployeeAlreadyExistsException("Employee ID already exists: EMP002"));

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<RegisterRequest> request = new HttpEntity<>(validRegisterRequest, headers);
            
            ResponseEntity<Map> response = restTemplate.postForEntity("/api/auth/register", request, Map.class);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
            assertThat(response.getBody()).isNotNull();
            assertThat(response.getBody().get("error")).isEqualTo("Employee ID already exists: EMP002");

            verify(employeeService).createEmployee(any(RegisterRequest.class));
        }

        @Test
        @DisplayName("Should return 500 when registration fails due to unexpected error")
        void shouldReturn500WhenRegistrationFailsDueToUnexpectedError() throws Exception {
            when(employeeService.createEmployee(any(RegisterRequest.class)))
                    .thenThrow(new RuntimeException("Database connection failed"));

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<RegisterRequest> request = new HttpEntity<>(validRegisterRequest, headers);
            
            ResponseEntity<Map> response = restTemplate.postForEntity("/api/auth/register", request, Map.class);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
            assertThat(response.getBody()).isNotNull();
            assertThat(response.getBody().get("error")).isEqualTo("Registration failed: An unexpected error occurred");

            verify(employeeService).createEmployee(any(RegisterRequest.class));
        }

        @Test
        @DisplayName("Should return 400 when register request is invalid")
        void shouldReturn400WhenRegisterRequestIsInvalid() throws Exception {
            // invalid request with missing fields
            RegisterRequest invalidRequest = new RegisterRequest();

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<RegisterRequest> request = new HttpEntity<>(invalidRequest, headers);
            
            ResponseEntity<Map> response = restTemplate.postForEntity("/api/auth/register", request, Map.class);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);

            verifyNoInteractions(employeeService);
        }

        @Test
        @DisplayName("Should handle malformed JSON for register")
        void shouldHandleMalformedJSONForRegister() throws Exception {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<String> request = new HttpEntity<>("{invalid json}", headers);
            
            ResponseEntity<Map> response = restTemplate.postForEntity("/api/auth/register", request, Map.class);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);

            verifyNoInteractions(employeeService);
        }
    }

    @Nested
    @DisplayName("Input Validation Tests")
    class InputValidationTests {

        @Test
        @DisplayName("Should validate employee ID format in login request")
        void shouldValidateEmployeeIdFormatInLoginRequest() throws Exception {
            LoginRequest invalidRequest = new LoginRequest();
            invalidRequest.setEmplId(""); // Empty employee ID
            invalidRequest.setPassword("password123");

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<LoginRequest> request = new HttpEntity<>(invalidRequest, headers);
            
            ResponseEntity<Map> response = restTemplate.postForEntity("/api/auth/login", request, Map.class);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        }

        @Test
        @DisplayName("Should validate password requirements in register request")
        void shouldValidatePasswordRequirementsInRegisterRequest() throws Exception {
            RegisterRequest invalidRequest = new RegisterRequest();
            invalidRequest.setEmplId("EMP001");
            invalidRequest.setPassword("");  // empty password
            invalidRequest.setFirstName("John");
            invalidRequest.setLastName("Doe");

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<RegisterRequest> request = new HttpEntity<>(invalidRequest, headers);
            
            ResponseEntity<Map> response = restTemplate.postForEntity("/api/auth/register", request, Map.class);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        }

        @Test
        @DisplayName("Should validate name requirements in register request")
        void shouldValidateNameRequirementsInRegisterRequest() throws Exception {
            RegisterRequest invalidRequest = new RegisterRequest();
            invalidRequest.setEmplId("EMP001");
            invalidRequest.setPassword("password123");
            invalidRequest.setFirstName(""); // Empty first name
            invalidRequest.setLastName(""); // Empty last name

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<RegisterRequest> request = new HttpEntity<>(invalidRequest, headers);
            
            ResponseEntity<Map> response = restTemplate.postForEntity("/api/auth/register", request, Map.class);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        }

        @Test
        @DisplayName("Should validate employee ID is not blank in register request")
        void shouldValidateEmployeeIdIsNotBlankInRegisterRequest() throws Exception {
            RegisterRequest invalidRequest = new RegisterRequest();
            invalidRequest.setEmplId(""); // Empty employee ID
            invalidRequest.setPassword("password123");
            invalidRequest.setFirstName("John");
            invalidRequest.setLastName("Doe");

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<RegisterRequest> request = new HttpEntity<>(invalidRequest, headers);
            
            ResponseEntity<Map> response = restTemplate.postForEntity("/api/auth/register", request, Map.class);
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        }
    }

    @Nested
    @DisplayName("UserDetails Integration Tests")  
    class UserDetailsIntegrationTests {

        @Test
        @DisplayName("Should verify CustomUserDetails properties")
        void shouldVerifyCustomUserDetailsProperties() {
            CustomUserDetails userDetails = new CustomUserDetails(mockEmployee);

            assertThat(userDetails.getUsername()).isEqualTo("EMP001");
            assertThat(userDetails.getPassword()).isEqualTo("$2a$10$hashedPassword");
            assertThat(userDetails.getAuthorities()).hasSize(1);
            assertThat(userDetails.getAuthorities().iterator().next().getAuthority())
                    .isEqualTo("EMPLOYEE");
            assertThat(userDetails.isEnabled()).isTrue();
            assertThat(userDetails.isAccountNonExpired()).isTrue();
            assertThat(userDetails.isAccountNonLocked()).isTrue();
            assertThat(userDetails.isCredentialsNonExpired()).isTrue();
        }
    }
}
