
package com.shitly.shit.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.annotation.KafkaListener;

import com.shitly.shit.Dto.ActivityResponse;
import com.shitly.shit.Dto.UrlAnalyticsResponse;
import com.shitly.shit.Model.Activity;
import com.shitly.shit.Model.Urlstore;
import com.shitly.shit.Repository.ActivityRepo;
import com.shitly.shit.Repository.UrlstoreRepo;

@Service
public class ActivityService {

    private final UrlstoreRepo urlstoreRepo;
    private final ActivityRepo activityRepo;

    public ActivityService(
            ActivityRepo activityRepo,
            UrlstoreRepo urlstoreRepo) {
        this.activityRepo = activityRepo;
        this.urlstoreRepo = urlstoreRepo;
    }

    @Transactional
    @KafkaListener (topics = "my-topic", groupId = "sample-consumer-group")
    public Activity onclickUpdate(long urlId) {

        Urlstore urlstore = urlstoreRepo.findById(urlId)
            .orElseThrow(() ->
                new IllegalArgumentException("Wrong URL ID"));

        LocalDateTime clickDate = LocalDate.now().atStartOfDay();
        activityRepo.incrementClickCount(urlId, clickDate);

        return activityRepo.findByUrlAndClickDate(urlstore, clickDate);
    }

    public UrlAnalyticsResponse getAnalytics(Long urlId, Long userId) {
        Urlstore urlstore = urlstoreRepo.findByIdAndUser_Id(urlId, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "URL not found"));

        List<Activity> activities = activityRepo.findByUrlOrderByClickDateAsc(urlstore);
        long totalClicks = activities.stream()
                .mapToLong(activity -> activity.getClickCount() == null
                        ? 0L
                        : activity.getClickCount())
                .sum();

        List<ActivityResponse> dailyClicks = activities.stream()
                .map(activity -> new ActivityResponse(
                        activity.getClickDate(), activity.getClickCount()))
                .toList();

        return new UrlAnalyticsResponse(urlstore.getId(), totalClicks, dailyClicks);
    }
}
