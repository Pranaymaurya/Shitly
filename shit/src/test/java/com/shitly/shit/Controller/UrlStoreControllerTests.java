package com.shitly.shit.Controller;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.method.annotation.AuthenticationPrincipalArgumentResolver;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.shitly.shit.Model.Urlstore;
import com.shitly.shit.Model.User;
import com.shitly.shit.Dto.UrlAnalyticsResponse;
import com.shitly.shit.Security.UserPrincipal;
import com.shitly.shit.Service.ActivityService;
import com.shitly.shit.Service.UrlstoreService;
import com.shitly.shit.Service.UserService;

class UrlStoreControllerTests {

    private final UrlstoreService urlstoreService = mock(UrlstoreService.class);
    private final UserService userService = mock(UserService.class);
    private final ActivityService activityService = mock(ActivityService.class);
    private MockMvc mockMvc;
    private User user;
    private UserPrincipal principal;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(
                new UrlStoreController(urlstoreService, userService, activityService))
                .setCustomArgumentResolvers(new AuthenticationPrincipalArgumentResolver())
                .build();

        user = new User();
        user.setId(1L);
        user.setEmail("test@example.com");
        user.setPassword("password");
        principal = new UserPrincipal(user);
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(new UsernamePasswordAuthenticationToken(
                principal, null, principal.getAuthorities()));
        SecurityContextHolder.setContext(context);

        Urlstore urlstore = new Urlstore();
        urlstore.setId(1L);
        urlstore.setOriginalUrl("https://example.com");
        urlstore.setShortCode("abc");

        when(userService.getUserById(1L)).thenReturn(user);
        when(urlstoreService.createUrl(user, "https://example.com", null))
                .thenReturn(urlstore);
        when(urlstoreService.resolveShortCode("abc")).thenReturn(urlstore);
        when(urlstoreService.getById(1L, 1L)).thenReturn(urlstore);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void createsUrlFromJsonObject() throws Exception {
        mockMvc.perform(post("/api/url")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"url\":\"https://example.com\"}"))
                .andExpect(status().isOk());

        verify(urlstoreService).createUrl(
                userService.getUserById(1L), "https://example.com", null);
    }

    @Test
    void createsUrlFromText() throws Exception {
        mockMvc.perform(post("/api/url")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("https://example.com"))
                .andExpect(status().isOk());

        verify(urlstoreService).createUrl(
                userService.getUserById(1L), "https://example.com", null);
    }

    @Test
    void createsUrlFromOriginalUrlJsonField() throws Exception {
        mockMvc.perform(post("/api/url")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"originalUrl\":\"https://example.com\"}"))
                .andExpect(status().isOk());

        verify(urlstoreService).createUrl(
                userService.getUserById(1L), "https://example.com", null);
    }

    @Test
    void createsUrlWithExpirationFromJson() throws Exception {
        LocalDateTime expiresAt = LocalDateTime.of(2030, 1, 1, 12, 0);
        mockMvc.perform(post("/api/url")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"url\":\"https://example.com\","
                                + "\"expiresAt\":\"2030-01-01T12:00:00\"}"))
                .andExpect(status().isOk());

        verify(urlstoreService).createUrl(
                userService.getUserById(1L),
                "https://example.com",
                expiresAt);
    }

    @Test
    void redirectsAndTracksClick() throws Exception {
        mockMvc.perform(get("/api/url/redirect/abc"))
                .andExpect(status().isFound())
                .andExpect(header().string("Location", "https://example.com"));

        verify(activityService).onclickUpdate(1L);
    }

    @Test
    void getsUrlByIdForAuthenticatedUser() throws Exception {
        mockMvc.perform(get("/api/url/1"))
                .andExpect(status().isOk());

        verify(urlstoreService).getById(1L, 1L);
    }

    @Test
    void updatesUrlForAuthenticatedUser() throws Exception {
        mockMvc.perform(put("/api/url/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"url\":\"https://updated.example\"}"))
                .andExpect(status().isOk());

        verify(urlstoreService).updateUrl(
                1L, 1L, "https://updated.example", null);
    }

    @Test
    void deactivatesUrlForAuthenticatedUser() throws Exception {
        mockMvc.perform(patch("/api/url/1/active")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"active\":false}"))
                .andExpect(status().isOk());

        verify(urlstoreService).setActive(1L, 1L, false);
    }

    @Test
    void deletesUrlForAuthenticatedUser() throws Exception {
        mockMvc.perform(delete("/api/url/1"))
                .andExpect(status().isNoContent());

        verify(urlstoreService).deleteUrl(1L, 1L);
    }

    @Test
    void retrievesAnalyticsForAuthenticatedUser() throws Exception {
        when(activityService.getAnalytics(1L, 1L))
                .thenReturn(new UrlAnalyticsResponse(1L, 0L, java.util.List.of()));

        mockMvc.perform(get("/api/url/1/analytics"))
                .andExpect(status().isOk());

        verify(activityService).getAnalytics(1L, 1L);
    }
}
