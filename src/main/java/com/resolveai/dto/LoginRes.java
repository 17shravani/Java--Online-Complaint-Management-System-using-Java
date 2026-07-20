package com.resolveai.dto;

import com.resolveai.model.Role;

public record LoginRes(
    String token,
    Long userId,
    String name,
    String email,
    Role role
) {}
