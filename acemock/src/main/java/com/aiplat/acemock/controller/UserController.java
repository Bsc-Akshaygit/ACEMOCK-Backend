package com.aiplat.acemock.controller;

import com.aiplat.acemock.config.ModelConfig;
import com.aiplat.acemock.dto.DashboardResponse;
import com.aiplat.acemock.dto.LoginDTO;
import com.aiplat.acemock.dto.LoginResponse;
import com.aiplat.acemock.dto.RefreshToken;
import com.aiplat.acemock.dto.RefreshTokenResponse;
import com.aiplat.acemock.dto.UserProfileResponse;
import com.aiplat.acemock.entity.History;
import com.aiplat.acemock.entity.UserEntity;
import com.aiplat.acemock.service.RefreshTokenService;
import com.aiplat.acemock.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/aiplat")
@CrossOrigin(origins = "http://localhost:5173")
public class UserController {

    private UserService userService;
    private RefreshTokenService refreshTokenService;
    private ModelConfig modelConfig;

    public UserController(UserService userService, RefreshTokenService refreshTokenService, ModelConfig modelConfig) {
        this.userService = userService;
        this.refreshTokenService = refreshTokenService;
        this.modelConfig = modelConfig;
    }

    @GetMapping("/dashboard")
    public DashboardResponse getDashboard() {
        return userService.getDashboard();
    }

    @PutMapping("/model")
    public ResponseEntity<String> updateModel(@RequestBody String modelName) {
        modelConfig.setModel(modelName.trim());
        return ResponseEntity.ok("Model updated to: " + modelConfig.getModel());
    }

    @GetMapping("/me")
    public UserProfileResponse getMe() {
        return userService.getMe();
    }

    @PostMapping("/signup")
    public String signUp(@RequestBody UserEntity user) {
        userService.signUp(user);
        return "User Registration Successful";
    }

    @PostMapping("/login")
    public LoginResponse login(@RequestBody LoginDTO login) {
        return userService.login(login);
    }

    @PostMapping("/ask")
    public String ask(@RequestBody String message) {
        return userService.ask(message);
    }

    @GetMapping("/history")
    public List<History> getHistory() {
        return userService.getHistory();
    }

    @PostMapping("/refresh")
    public RefreshTokenResponse refreshToken(
            @RequestBody RefreshToken request) {

        String accessToken =
                userService.refreshAccessToken(
                        request.getRefreshToken()
                );

        return new RefreshTokenResponse(accessToken);
    }

    @PostMapping("/logout")
    public ResponseEntity<String> logout(Authentication authentication) {
        String email = authentication.getName();
        userService.logout(email);
        return ResponseEntity.ok("Logged out successfully");
    }

    @DeleteMapping("/history/{id}")
    public ResponseEntity<String> deleteHistory(@PathVariable int id) {

        userService.deleteHistory(id);

        return ResponseEntity.ok("History deleted successfully");
    }

}
