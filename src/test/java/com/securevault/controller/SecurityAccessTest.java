package com.securevault.controller;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:testdb;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.jpa.hibernate.ddl-auto=validate"
})
class SecurityAccessTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void publicVerificationPageShouldBeAccessible() throws Exception {
        mockMvc.perform(get("/verify"))
            .andExpect(status().isOk());
    }

    @Test
    void walletShouldRedirectWhenAnonymous() throws Exception {
        mockMvc.perform(get("/wallet"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    void walletShouldBeAccessibleForStudentRole() throws Exception {
        mockMvc.perform(get("/wallet").with(user("alice@student.edu").roles("STUDENT")))
            .andExpect(status().isOk());
    }
}
