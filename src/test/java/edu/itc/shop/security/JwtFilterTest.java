package edu.itc.shop.security;

import java.util.List;

import io.jsonwebtoken.JwtException;

import edu.itc.shop.service.ProductService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(edu.itc.shop.web.ProductController.class)
@Import({SecurityConfig.class, JwtFilter.class})
class JwtFilterTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    ProductService service;

    @MockitoBean
    JwtService jwt;

    @Test
    void missingBearerTokenIsUnauthorizedWithoutParsingJwt() throws Exception {
        mvc.perform(get("/api/products"))
                .andExpect(status().isUnauthorized());
        then(jwt).should(never()).parse(org.mockito.ArgumentMatchers.anyString());
    }

    @Test
    void validBearerTokenAuthenticatesPrincipal() throws Exception {
        given(jwt.parse("good")).willReturn(new JwtClaims("alice", List.of("ROLE_USER")));
        given(service.search(null)).willReturn(List.of());

        mvc.perform(get("/api/products").header(HttpHeaders.AUTHORIZATION, "Bearer good"))
                .andExpect(status().isOk())
                .andExpect(authenticated().withUsername("alice"));
    }

    @Test
    void expiredBearerTokenReturnsUnauthorizedProblem() throws Exception {
        given(jwt.parse("old")).willThrow(new JwtException("expired"));

        mvc.perform(get("/api/products")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer old")
                        .accept(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("expired"));
    }
}
