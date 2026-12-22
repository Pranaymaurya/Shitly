package com.shitly.shit.Service;

import java.util.List;
import java.time.Duration;
import java.time.LocalDateTime;
import java.net.URI;
import java.net.URISyntaxException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;

import com.shitly.shit.Model.Urlstore;
import com.shitly.shit.Model.User;
import com.shitly.shit.Repository.ActivityRepo;
import com.shitly.shit.Repository.UrlstoreRepo;
import com.shitly.shit.Utility.Base62Encoder;

@Service
public class UrlstoreService {

    private final RedisTemplate<String, Urlstore> redisTemplate;
    private final UrlstoreRepo urlstoreRepo;
    private final ActivityRepo activityRepo;

    public UrlstoreService(
            UrlstoreRepo urlstoreRepo,
            ActivityRepo activityRepo,
            RedisTemplate<String, Urlstore> redisTemplate) {

        this.urlstoreRepo = urlstoreRepo;
        this.activityRepo = activityRepo;
        this.redisTemplate = redisTemplate;
    }

    @Transactional
    public Urlstore createUrl(User user, String originalUrl) {
        return createUrl(user, originalUrl, null);
    }

    @Transactional
    public Urlstore createUrl(
            User user,
            String originalUrl,
            LocalDateTime expiresAt) {
        if (user == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "User is required");
        }

        String normalizedUrl = normalizeOriginalUrl(originalUrl);
        validateExpiresAt(expiresAt);

        Urlstore urlstore = new Urlstore();

        urlstore.setUser(user);
        urlstore.setOriginalUrl(normalizedUrl);
        urlstore.setActive(true);
        urlstore.setExpiresAt(expiresAt);

        // First save to generate ID
        Urlstore savedUrl = urlstoreRepo.save(urlstore);

        // Generate Base62 shortcode
        String shortCode = Base62Encoder.encode(savedUrl.getId());

        savedUrl.setShortCode(shortCode);

        // Second save to update shortcode
        return urlstoreRepo.save(savedUrl);
    }

    public List<Urlstore> getEncodeByOriginal(String originalUrl, Long userId) {
        if (userId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "User ID is required");
        }

        return urlstoreRepo.findByOriginalUrlAndUser_id(
                normalizeOriginalUrl(originalUrl), userId);
    }

    public List<Urlstore> getAllByUserId(Long userId) {
        if (userId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "User ID is required");
        }

        return urlstoreRepo.findAllByUser_id(userId);
    }

    public Urlstore getById(Long urlId, Long userId) {
        if (urlId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "URL ID is required");
        }
        if (userId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "User ID is required");
        }

        return urlstoreRepo.findByIdAndUser_Id(urlId, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "URL not found"));
    }

    @Transactional
    public Urlstore updateUrl(
            Long urlId,
            Long userId,
            String originalUrl,
            LocalDateTime expiresAt) {
        Urlstore urlstore = getById(urlId, userId);
        urlstore.setOriginalUrl(normalizeOriginalUrl(originalUrl));
        validateExpiresAt(expiresAt);
        urlstore.setExpiresAt(expiresAt);
        return urlstoreRepo.save(urlstore);
    }

    @Transactional
    public Urlstore setActive(Long urlId, Long userId, boolean active) {
        Urlstore urlstore = getById(urlId, userId);
        urlstore.setActive(active);
        return urlstoreRepo.save(urlstore);
    }

    @Transactional
    public void deleteUrl(Long urlId, Long userId) {
        Urlstore urlstore = getById(urlId, userId);
        redisTemplate.opsForValue().getAndDelete("url:"+ urlstore.getShortCode());
        activityRepo.deleteByUrl(urlstore);
        urlstoreRepo.delete(urlstore);
    }

    public Urlstore resolveShortCode(String shortCode) {

        if (shortCode == null || shortCode.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Short code is required");
        }

        shortCode = shortCode.trim();

        // 1. Check Redis first
        String redisKey = "url:" + shortCode;

        Urlstore cachedUrl = redisTemplate
                .opsForValue()
                .get(redisKey);

        // 2. Cache HIT
        if (cachedUrl != null) {

            if (!cachedUrl.isActive()) {
                throw new ResponseStatusException(
                        HttpStatus.GONE,
                        "Short URL is inactive");
            }

            if (cachedUrl.getExpiresAt() != null &&
                    !cachedUrl.getExpiresAt().isAfter(LocalDateTime.now())) {

                throw new ResponseStatusException(
                        HttpStatus.GONE,
                        "Short URL has expired");
            }

            return cachedUrl;
        }

        // 3. Cache MISS - Fetch from database
        Urlstore urlstore = urlstoreRepo.findByShortCode(shortCode)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Short URL not found"));

        // 4. Validate URL
        if (!urlstore.isActive()) {
            throw new ResponseStatusException(
                    HttpStatus.GONE,
                    "Short URL is inactive");
        }

        if (urlstore.getExpiresAt() != null &&
                !urlstore.getExpiresAt().isAfter(LocalDateTime.now())) {

            throw new ResponseStatusException(
                    HttpStatus.GONE,
                    "Short URL has expired");
        }

        // 5. Store in Redis for 10 minutes
        redisTemplate.opsForValue().set(
                redisKey,
                urlstore,
                Duration.ofMinutes(10));

        return urlstore;
    }

    private String normalizeOriginalUrl(String originalUrl) {
        if (originalUrl == null || originalUrl.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "URL is required");
        }

        String trimmedUrl = originalUrl.trim();
        try {
            URI uri = new URI(trimmedUrl);
            if (!("http".equalsIgnoreCase(uri.getScheme())
                    || "https".equalsIgnoreCase(uri.getScheme()))
                    || uri.getHost() == null
                    || uri.getPort() > 65535) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Only valid HTTP or HTTPS URLs are allowed");
            }
        } catch (URISyntaxException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Only valid HTTP or HTTPS URLs are allowed");
        }

        return trimmedUrl;
    }

    private void validateExpiresAt(LocalDateTime expiresAt) {
        if (expiresAt != null && !expiresAt.isAfter(LocalDateTime.now())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Expiration must be in the future");
        }
    }
}