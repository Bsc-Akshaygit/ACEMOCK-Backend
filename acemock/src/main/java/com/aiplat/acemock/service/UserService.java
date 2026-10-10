package com.aiplat.acemock.service;

import com.aiplat.acemock.config.ModelConfig;
import com.aiplat.acemock.dto.DashboardResponse;
import com.aiplat.acemock.dto.LoginDTO;
import com.aiplat.acemock.dto.LoginResponse;
import com.aiplat.acemock.dto.UserProfileResponse;
import com.aiplat.acemock.entity.History;
import com.aiplat.acemock.entity.RefreshToken;
import com.aiplat.acemock.entity.UserEntity;
import com.aiplat.acemock.jwt.JwtToken;
import com.aiplat.acemock.repository.HistoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import com.aiplat.acemock.repository.UserRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Map;

@Service
public class UserService {

    private UserRepository userRepository;
    private JwtToken jwtToken;
    private PasswordEncoder passwordEncoder;
    private AuthenticationManager authenticationManager;
    private RefreshTokenService refreshTokenService;
    private final WebClient webClient;
    private HistoryRepository historyRepository;
    private ModelConfig modelConfig;
    @Autowired
    private ObjectMapper objectMapper;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtToken jwtToken, AuthenticationManager authenticationManager, RefreshTokenService refreshTokenService, WebClient webClient, HistoryRepository historyRepository, ModelConfig modelConfig) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtToken = jwtToken;
        this.authenticationManager = authenticationManager;
        this.refreshTokenService = refreshTokenService;
        this.webClient = webClient;
        this.historyRepository = historyRepository;
        this.modelConfig = modelConfig;
    }

    @Value("${groq.api.key}")
    private String api_key;

    @Value("${groq.api.url}")
    private String api_url;

    public void signUp(UserEntity user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole("USER");
        userRepository.save(user);
    }

    public LoginResponse login(LoginDTO login) {
        Authentication authentication = //Authentication, an interface provided by Spring Security. This object will store the authentication result.
                /*
                Calls the authenticate() method of AuthenticationManager.
This method verifies whether the provided username/email and password are correct.
If authentication fails, it typically throws an exception (such as BadCredentialsException) instead of returning an unauthenticated object.
                 */
                authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken( //This is Spring Security's standard object for holding login credentials before authentication.
                                login.getEmail(),
                                login.getPassword()
                        )
                );
        if (authentication.isAuthenticated()) {
            String accessToken = jwtToken.generateToken(login.getEmail());
            RefreshToken refreshToken = refreshTokenService.createRefreshToken(login.getEmail());
            return new LoginResponse(accessToken,refreshToken.getToken());
        }else {
            return  null;
        }
    }

    public String ask(String message) {

        Map<String, Object> requestBody = Map.of(
                "model", modelConfig.getModel(),
                "messages", List.of(
                        Map.of("role", "user", "content", message)
                ),
                "temperature", 0.6,
                "max_completion_tokens", 2048
        );

        try {

            String response = webClient.post()
                    .uri(api_url)
                    .header("Authorization", "Bearer " + api_key)
                    .header("Content-Type", "application/json")
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            JsonNode root = objectMapper.readTree(response);

            String aiResponse = root.path("choices")
                    .get(0)
                    .path("message")
                    .path("content")
                    .asText();

            Authentication authentication =
                    SecurityContextHolder.getContext().getAuthentication();

            String email = authentication.getName();

            UserEntity user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            History history = new History();
            history.setPrompt(message);
            history.setResponse(aiResponse);
            history.setUser(user);

            historyRepository.save(history);

            return aiResponse;

        } catch (Exception e) {

            e.printStackTrace();
            return "Error: " + e.getMessage();

        }
    }

    public List<History> getHistory() {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String email = authentication.getName();

        UserEntity user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return historyRepository.findByUser(user);
    }

    public void deleteHistory(int historyId) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String email = authentication.getName();

        UserEntity user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        History history = historyRepository
                .findByIdAndUser(historyId, user)
                .orElseThrow(() -> new RuntimeException("History not found"));

        historyRepository.delete(history);
    }

    public String refreshAccessToken(String refreshToken) {
        RefreshToken token =
                refreshTokenService.verifyRefreshToken(refreshToken);

        String email =
                token.getUserEntity().getEmail();

        return jwtToken.generateToken(email);
    }

    public void logout(String email) {
        refreshTokenService.deleteByUser(email);
    }

    public DashboardResponse getDashboard() {
        long totalUsers = userRepository.count();
        return new DashboardResponse(modelConfig.getModel(), totalUsers);
    }

    public UserProfileResponse getMe() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();

        UserEntity user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return new UserProfileResponse(user.getId(), user.getName(), user.getEmail(), user.getRole());
    }
}

