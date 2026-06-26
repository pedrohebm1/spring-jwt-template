package com.pedrohenrique.template.Controllers;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.AutoConfigureAfter;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import com.pedrohenrique.template.controller.AuthenticationController;
import com.pedrohenrique.template.repository.UserRepository;
import com.pedrohenrique.template.service.auth.AuthenticationService;
import com.pedrohenrique.template.service.auth.JwtService;

@WebMvcTest(controllers = AuthenticationController.class)
@AutoConfigureAfter
public class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthenticationService authenticationService;

    @MockitoBean
    private UserRepository userRepository;

    @MockitoBean
    private JwtService jwtTokenService;

    @Test
    void createUser() throws Exception {
        mockMvc.perform(post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON) // Set request header
                .content("""
                        {
                            "username": "robert",
                            "email": "robertbusiness@gmail.com",
                            "password": "password132"
                        }
                        """)) // Serialize & pass body
                .andExpect(status().isCreated());
    }
}