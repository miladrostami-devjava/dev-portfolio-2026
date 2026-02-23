package com.portfolio.domain.mapper;


import com.portfolio.domain.dto.profile.requests.ProfileEditRequestDto;
import com.portfolio.domain.dto.profile.responses.ProfileEditResponseDto;
import com.portfolio.domain.entities.Profile;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface ProfileMapper {

    // ================= Entity → Response =================
    @Mapping(source = "id", target = "profileId")
    @Mapping(target = "updatedAt", ignore = true)
    ProfileEditResponseDto toResponse(Profile profile);

    // ================= Request → Entity =================
    Profile toEntity(ProfileEditRequestDto dto);

    // ================= Update Existing Entity =================
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateProfileFromDto(ProfileEditRequestDto dto, @MappingTarget Profile entity);

}

