package com.example.Public.Issue.Portal.service;

import com.example.Public.Issue.Portal.dto.RegisterDTO;
import com.example.Public.Issue.Portal.model.User;

public interface UserService {
    User registerUser(RegisterDTO registerDTO);
    User findByEmail(String email);
}
