package com.shitly.shit.Service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.shitly.shit.Model.Urlstore;
import com.shitly.shit.Model.User;
import com.shitly.shit.Repository.ActivityRepo;
import com.shitly.shit.Repository.UrlstoreRepo;

class UrlstoreServiceTests {

    private final UrlstoreRepo urlstoreRepo = mock(UrlstoreRepo.class);
    private final ActivityRepo activityRepo = mock(ActivityRepo.class);
    private final UrlstoreService service = new UrlstoreService(urlstoreRepo, activityRepo);

    @Test
    void createUrlRejectsNonHttpUrl() {
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.createUrl(new User(), "javascript:alert(1)"));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
    }

    @Test
    void createUrlTrimsAndGeneratesShortCode() {
        User user = new User();
        when(urlstoreRepo.save(any())).thenAnswer(invocation -> {
            Urlstore urlstore = invocation.getArgument(0);
            if (urlstore.getId() == null) {
                urlstore.setId(1L);
            }
            return urlstore;
        });

        Urlstore result = service.createUrl(user, "  https://example.com/path  ");

        assertEquals("https://example.com/path", result.getOriginalUrl());
        assertEquals("W", result.getShortCode());
        assertEquals(user, result.getUser());
        assertEquals(true, result.isActive());
        verify(urlstoreRepo, times(2)).save(any());
    }

    @Test
    void createUrlStoresFutureExpiration() {
        User user = new User();
        LocalDateTime expiresAt = LocalDateTime.now().plusDays(1);
        when(urlstoreRepo.save(any())).thenAnswer(invocation -> {
            Urlstore urlstore = invocation.getArgument(0);
            if (urlstore.getId() == null) {
                urlstore.setId(1L);
            }
            return urlstore;
        });

        Urlstore result = service.createUrl(
                user, "https://example.com", expiresAt);

        assertEquals(expiresAt, result.getExpiresAt());
    }

    @Test
    void createUrlRejectsPastExpiration() {
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.createUrl(
                        new User(),
                        "https://example.com",
                        LocalDateTime.now().minusMinutes(1)));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
    }

    @Test
    void searchNormalizesOriginalUrl() {
        when(urlstoreRepo.findByOriginalUrlAndUser_id(
                "https://example.com", 7L)).thenReturn(List.of());

        service.getEncodeByOriginal("  https://example.com  ", 7L);

        verify(urlstoreRepo).findByOriginalUrlAndUser_id("https://example.com", 7L);
    }

    @Test
    void resolveShortCodeReturnsActiveUrl() {
        Urlstore urlstore = new Urlstore();
        urlstore.setShortCode("abc");
        urlstore.setOriginalUrl("https://example.com");
        urlstore.setActive(true);

        when(urlstoreRepo.findByShortCode("abc")).thenReturn(Optional.of(urlstore));

        assertEquals(urlstore, service.resolveShortCode("abc"));
    }

    @Test
    void resolveShortCodeTrimsInput() {
        Urlstore urlstore = new Urlstore();
        urlstore.setActive(true);

        when(urlstoreRepo.findByShortCode("abc")).thenReturn(Optional.of(urlstore));

        assertEquals(urlstore, service.resolveShortCode("  abc  "));
    }

    @Test
    void getByIdUsesUrlAndUserOwnership() {
        Urlstore urlstore = new Urlstore();
        when(urlstoreRepo.findByIdAndUser_Id(5L, 7L))
                .thenReturn(Optional.of(urlstore));

        assertEquals(urlstore, service.getById(5L, 7L));
    }

    @Test
    void updateUrlChangesDestinationAndExpiration() {
        Urlstore urlstore = new Urlstore();
        LocalDateTime expiresAt = LocalDateTime.now().plusDays(1);
        when(urlstoreRepo.findByIdAndUser_Id(5L, 7L))
                .thenReturn(Optional.of(urlstore));
        when(urlstoreRepo.save(urlstore)).thenReturn(urlstore);

        service.updateUrl(
                5L, 7L, "  https://updated.example/path  ", expiresAt);

        assertEquals("https://updated.example/path", urlstore.getOriginalUrl());
        assertEquals(expiresAt, urlstore.getExpiresAt());
    }

    @Test
    void setActiveChangesUrlStatus() {
        Urlstore urlstore = new Urlstore();
        urlstore.setActive(true);
        when(urlstoreRepo.findByIdAndUser_Id(5L, 7L))
                .thenReturn(Optional.of(urlstore));
        when(urlstoreRepo.save(urlstore)).thenReturn(urlstore);

        service.setActive(5L, 7L, false);

        assertEquals(false, urlstore.isActive());
    }

    @Test
    void deleteUrlRemovesAnalyticsThenUrl() {
        Urlstore urlstore = new Urlstore();
        when(urlstoreRepo.findByIdAndUser_Id(5L, 7L))
                .thenReturn(Optional.of(urlstore));

        service.deleteUrl(5L, 7L);

        verify(activityRepo).deleteByUrl(urlstore);
        verify(urlstoreRepo).delete(urlstore);
    }

    @Test
    void resolveShortCodeRejectsExpiredUrl() {
        Urlstore urlstore = new Urlstore();
        urlstore.setActive(true);
        urlstore.setExpiresAt(LocalDateTime.now().minusMinutes(1));

        when(urlstoreRepo.findByShortCode("old")).thenReturn(Optional.of(urlstore));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.resolveShortCode("old"));

        assertEquals(HttpStatus.GONE, exception.getStatusCode());
    }
}
