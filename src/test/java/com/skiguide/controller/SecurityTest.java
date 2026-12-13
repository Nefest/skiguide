package com.skiguide.controller;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request
        .SecurityMockMvcRequestPostProcessors.csrf;

import static org.springframework.test.web.servlet.request
        .MockMvcRequestBuilders.*;

import static org.springframework.test.web.servlet.result
        .MockMvcResultMatchers.*;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.security.test.web.servlet.setup
        .SecurityMockMvcConfigurers.springSecurity;

import static org.springframework.security.test.web.servlet.request
        .SecurityMockMvcRequestPostProcessors.user;

@SpringBootTest
class SecurityTest {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(springSecurity())
                .build();
    }

    @Test
    void anonymousUserShouldBeRedirected() throws Exception {

        mockMvc.perform(get("/slopes"))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    void visitorCannotAccessAdmin() throws Exception {

        mockMvc.perform(get("/admin/users")
                        .with(user("visitor").roles("VISITOR")))
                .andExpect(status().isForbidden());
    }

    @Test
    void visitorCannotAccessStatistics() throws Exception {

        mockMvc.perform(get("/statistics")
                        .with(user("visitor").roles("VISITOR")))
                .andExpect(status().isForbidden());
    }

    @Test
    void visitorCannotCreateSlope() throws Exception {

        mockMvc.perform(post("/manage/slopes/new")
                        .with(user("visitor").roles("VISITOR"))
                        .with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    void requestWithoutCsrfShouldBeForbidden() throws Exception {

        mockMvc.perform(post("/favorites/1/toggle")
                        .with(user("visitor").roles("VISITOR")))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCanAccessUsers() throws Exception {

        mockMvc.perform(get("/admin/users")
                        .with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk());
    }
}