package com.clouddocs.user;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {
  @Mapping(target = "id", expression = "java(entity.getId().toString())")
  UserProfileResponse toResponse(UserEntity entity);
}
