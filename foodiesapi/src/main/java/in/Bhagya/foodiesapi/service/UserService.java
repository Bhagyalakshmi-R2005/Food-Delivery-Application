package in.Bhagya.foodiesapi.service;

import in.Bhagya.foodiesapi.io.UserRequest;
import in.Bhagya.foodiesapi.io.UserResponse;

public interface UserService {
    UserResponse registerUser(UserRequest request);
    String findByUserId();

}
