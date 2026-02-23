package com.portfolio.domain.mapper;


import com.portfolio.domain.dto.auth.responses.JwtResponse;
import com.portfolio.domain.entities.Role;
import com.portfolio.domain.entities.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.Set;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "accessToken", ignore = true)
    @Mapping(target = "refreshToken", ignore = true)
    @Mapping(target = "expiresIn", ignore = true)
    @Mapping(source = "id", target = "userId")
    @Mapping(target = "roles", expression = "java(mapRoles(user.getRoles()))")
    JwtResponse toJwtResponse(User user);

    default Set<String> mapRoles(Set<Role> roles) {
        if (roles == null) return null;
        return roles.stream()
                .map(role -> role.getName().name())
                .collect(Collectors.toSet());
    }
}
