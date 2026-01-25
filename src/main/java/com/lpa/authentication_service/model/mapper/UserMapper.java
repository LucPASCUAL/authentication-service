package com.lpa.authentication_service.model.mapper;

import com.lpa.authentication_service.model.dto.UserDto;
import com.lpa.authentication_service.model.entity.User;
import org.mapstruct.*;

/**
  * MapStruct mapper for {@link User} entity
  *
  */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface UserMapper {

    /**
      * Convert a {@link User} entity to {@link UserDto}
      *
      * @param user {@link User} entity
      * @return {@link UserDto}
      */
    UserDto toDto(User user);

}
