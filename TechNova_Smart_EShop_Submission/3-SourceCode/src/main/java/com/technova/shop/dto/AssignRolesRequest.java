package com.technova.shop.dto;

import com.technova.shop.entity.RoleName;
import jakarta.validation.constraints.NotEmpty;
import java.util.Set;

public record AssignRolesRequest(@NotEmpty Set<RoleName> roles) {
}
