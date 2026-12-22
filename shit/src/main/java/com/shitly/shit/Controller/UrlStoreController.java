package com.shitly.shit.Controller;
import java.net.URI;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;

import com.shitly.shit.Dto.UrlRequest;
import com.shitly.shit.Dto.UrlStatusRequest;
import com.shitly.shit.Dto.UrlAnalyticsResponse;
import com.shitly.shit.Model.Urlstore;
import com.shitly.shit.Model.User;
import com.shitly.shit.Security.UserPrincipal;
import com.shitly.shit.Service.ActivityService;
import com.shitly.shit.Service.MessageProducer;
import com.shitly.shit.Service.UrlstoreService;
import com.shitly.shit.Service.UserService;

@RestController
@RequestMapping ("/api/url")
public class UrlStoreController {
    private final UrlstoreService urlstoreService;
    private final UserService userService;
    private final ActivityService activityService;
    private final MessageProducer messageProducer;

    public UrlStoreController(
            UrlstoreService urlstoreService,
            UserService userService,
            ActivityService activityService,MessageProducer messageProducer) {
        this.urlstoreService = urlstoreService;
        this.userService = userService;
        this.activityService = activityService;
        this.messageProducer=messageProducer;
    }

    @GetMapping("/search")
    public ResponseEntity<List<Urlstore>> getUrlById(
            @RequestParam String url,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(
                urlstoreService.getEncodeByOriginal(url, principal.getId()));
    }

    @GetMapping
    public ResponseEntity<List<Urlstore>> getAllByUserId(
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(urlstoreService.getAllByUserId(principal.getId()));
    }

    @GetMapping("/{urlId}")
    public ResponseEntity<Urlstore> getUrlById(
            @PathVariable Long urlId,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(
                urlstoreService.getById(urlId, principal.getId()));
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Urlstore> createUrlShortcode(
            @RequestBody UrlRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        return createUrl(
                principal.getId(),
                request == null ? null : request.url(),
                request == null ? null : request.expiresAt());
    }

    @PostMapping(consumes = MediaType.TEXT_PLAIN_VALUE)
    public ResponseEntity<Urlstore> createUrlShortcodeFromText(
            @RequestBody String url,
            @AuthenticationPrincipal UserPrincipal principal) {
        return createUrl(principal.getId(), url, null);
    }

    private ResponseEntity<Urlstore> createUrl(
            Long userid,
            String url,
            java.time.LocalDateTime expiresAt) {
        User user = userService.getUserById(userid);
        return ResponseEntity.ok(urlstoreService.createUrl(user, url, expiresAt));
    }

    @PutMapping("/{urlId}")
    public ResponseEntity<Urlstore> updateUrl(
            @PathVariable Long urlId,
            @RequestBody UrlRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(urlstoreService.updateUrl(
                urlId,
                principal.getId(),
                request == null ? null : request.url(),
                request == null ? null : request.expiresAt()));
    }

    @PatchMapping("/{urlId}/active")
    public ResponseEntity<Urlstore> setActive(
            @PathVariable Long urlId,
            @RequestBody UrlStatusRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        if (request == null || request.active() == null) {
            throw new org.springframework.web.server.ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Active status is required");
        }

        return ResponseEntity.ok(urlstoreService.setActive(
                urlId, principal.getId(), request.active()));
    }

    @DeleteMapping("/{urlId}")
    public ResponseEntity<Void> deleteUrl(
            @PathVariable Long urlId,
            @AuthenticationPrincipal UserPrincipal principal) {
        urlstoreService.deleteUrl(urlId, principal.getId());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{urlId}/analytics")
    public ResponseEntity<UrlAnalyticsResponse> getAnalytics(
            @PathVariable Long urlId,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(
                activityService.getAnalytics(urlId, principal.getId()));
    }

    @GetMapping("/redirect/{shortCode}")
    public ResponseEntity<Void> redirectUrl(@PathVariable String shortCode) {
        Urlstore urlstore = urlstoreService.resolveShortCode(shortCode);
        // activityService.onclickUpdate();
        messageProducer.sendMessage(urlstore.getId());

        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create(urlstore.getOriginalUrl()))
                .build();
    }
    
}
