package com.user.mapper;

import com.transport.shared.dto.response.UserResponse;
import com.transport.shared.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

/**
 * @author bikalpa.chaudharii
 * @project TransPortPro
 * @created 26/7/21
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface UserMapper {
    @Mapping(target = "fullName", expression = "java(user.getFullName())")
    UserResponse toUserResponse(User user);
}
