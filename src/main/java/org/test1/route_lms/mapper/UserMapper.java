package org.test1.route_lms.mapper;

import org.mapstruct.Mapper;
import org.test1.route_lms.dto.user.UserRequest;
import org.test1.route_lms.dto.user.UserResponse;
import org.test1.route_lms.model.User;

@Mapper(componentModel = "spring")
public interface UserMapper {
    User mapToUser(UserRequest userRequest);
    UserResponse mapToUserResponse(User user);
}
