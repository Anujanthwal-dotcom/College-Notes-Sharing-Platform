package com.notesbuddy.controller;

import com.notesbuddy.dto.request.UserUpdateRequest;
import com.notesbuddy.dto.response.MessageResponse;
import com.notesbuddy.entity.User;
import com.notesbuddy.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.notesbuddy.security.CustomUserDetails;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/data")
    public ResponseEntity<User> getUserData(@AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.ok(userDetails.getUser());
    }

    @DeleteMapping("/delete")
    public ResponseEntity<MessageResponse> deleteUser(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        userService.deleteUser(userDetails.getId());
        return ResponseEntity.ok(new MessageResponse(
                "User with ID " + userDetails.getId() + " was successfully deleted."));
    }

    @PatchMapping("/update")
    public ResponseEntity<User> updateUser(
            @RequestBody UserUpdateRequest updateData,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        User updated = userService.updateUser(
                userDetails.getId(),
                updateData.getName(),
                updateData.getStartYear(),
                updateData.getEndYear());
        return ResponseEntity.ok(updated);
    }
}
