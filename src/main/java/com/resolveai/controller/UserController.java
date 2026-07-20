package com.resolveai.controller;

import com.resolveai.dto.LoginReq;
import com.resolveai.dto.LoginRes;
import com.resolveai.dto.RegisterReq;
import com.resolveai.model.Role;
import com.resolveai.model.User;
import com.resolveai.model.UserSession;
import com.resolveai.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/users/register")
    public ResponseEntity<Map<String, Object>> register(@Valid @RequestBody RegisterReq req) {
        User user = userService.register(req.name(), req.email(), req.password(), Role.USER);
        Map<String, Object> body = new HashMap<>();
        body.put("id", user.getId());
        body.put("name", user.getName());
        body.put("email", user.getEmail());
        body.put("role", user.getRole().name());
        return new ResponseEntity<>(body, HttpStatus.CREATED);
    }

    @PostMapping("/auth/login")
    public ResponseEntity<LoginRes> login(@Valid @RequestBody LoginReq req) {
        UserSession session = userService.login(req.email(), req.password());
        LoginRes res = new LoginRes(
            session.getToken(),
            session.getUserId(),
            session.getName(),
            session.getEmail(),
            session.getRole()
        );
        return ResponseEntity.ok(res);
    }

    @PostMapping("/auth/logout")
    public ResponseEntity<Map<String, String>> logout(@RequestHeader(value = "X-Auth", required = false) String token) {
        userService.logout(token);
        Map<String, String> body = new HashMap<>();
        body.put("message", "Logged out successfully");
        return ResponseEntity.ok(body);
    }

    @GetMapping("/users/admins")
    public ResponseEntity<List<Map<String, Object>>> getAdmins(@RequestHeader(value = "X-Auth", required = false) String token) {
        // Simple authentication check
        UserSession session = userService.resolveSession(token)
                .orElseThrow(() -> new IllegalArgumentException("Unauthorized. Active session not found."));

        List<Map<String, Object>> admins = userService.getAllAdmins().stream()
                .map(admin -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("id", admin.getId());
                    map.put("name", admin.getName());
                    map.put("email", admin.getEmail());
                    return map;
                })
                .collect(Collectors.toList());
        return ResponseEntity.ok(admins);
    }
}
