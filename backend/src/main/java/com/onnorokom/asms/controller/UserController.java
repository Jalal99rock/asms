package com.onnorokom.asms.controller;

import com.onnorokom.asms.constant.APIRouteList;
import com.onnorokom.asms.dto.user.CreateUserRequest;
import com.onnorokom.asms.dto.user.UpdateUserRequest;
import com.onnorokom.asms.dto.user.UserResponse;
import com.onnorokom.asms.entity.Role;
import com.onnorokom.asms.helper.APIResponse;
import com.onnorokom.asms.service.UserService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(APIRouteList.USER_BASE)
@RequiredArgsConstructor
@Tag(name = "Users", description = "Admin-managed user accounts")
public class UserController {

    private final UserService userService;

    @RequestMapping(value = APIRouteList.USER_SAVE, method = RequestMethod.POST)
    public ResponseEntity<APIResponse<UserResponse>> createUser(@Valid @RequestBody CreateUserRequest request) {
        return userService.createUser(request);
    }

    @RequestMapping(value = APIRouteList.USER_UPDATE, method = RequestMethod.PUT)
    public ResponseEntity<APIResponse<UserResponse>> updateUser(@PathVariable Long id, @Valid @RequestBody UpdateUserRequest request) {
        return userService.updateUser(id, request);
    }

    @RequestMapping(value = APIRouteList.USER_DELETE, method = RequestMethod.DELETE)
    public ResponseEntity<APIResponse<String>> deleteUser(@PathVariable Long id) {
        return userService.deleteUser(id);
    }

    @RequestMapping(value = APIRouteList.USER_BY_ID, method = RequestMethod.GET)
    public ResponseEntity<APIResponse<UserResponse>> getUser(@PathVariable Long id) {
        return userService.getUser(id);
    }

    @RequestMapping(value = APIRouteList.USER_LIST, method = RequestMethod.GET)
    public ResponseEntity<APIResponse<List<UserResponse>>> listUsers(@RequestParam(required = false) Role role) {
        return userService.listUsers(role);
    }
}
