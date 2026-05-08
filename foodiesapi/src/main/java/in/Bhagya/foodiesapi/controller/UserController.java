package in.Bhagya.foodiesapi.controller;

import in.Bhagya.foodiesapi.io.UserRequest;
import in.Bhagya.foodiesapi.io.UserResponse;
import in.Bhagya.foodiesapi.service.UserService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@AllArgsConstructor
@RequestMapping("/api")
public class UserController {

    private final UserService userService;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@RequestBody UserRequest request){
        return  userService.registerUser(request);
    }

}
