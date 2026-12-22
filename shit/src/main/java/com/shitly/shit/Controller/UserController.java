package com.shitly.shit.Controller;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.shitly.shit.Model.User;
import com.shitly.shit.Security.UserPrincipal;
import com.shitly.shit.Service.UserService;
import org.springframework.http.HttpStatus;

@RestController 
@RequestMapping  ("/api/user")
public class UserController {
    private UserService userService;
    public UserController(UserService userService){
        this.userService=userService;
    }
    @GetMapping("/me")
    public ResponseEntity<User> getCurrentUser(
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(userService.getUserByEmail(principal.getUsername()));
    }

    @GetMapping ("/{id}")
    public ResponseEntity<User> getUserBId(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal) {
        if (!id.equals(principal.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied");
        }
        return ResponseEntity.ok(userService.getUserById(id));
    }
}
