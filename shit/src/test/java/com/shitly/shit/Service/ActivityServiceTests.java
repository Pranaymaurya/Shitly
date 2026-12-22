package com.shitly.shit.Service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.shitly.shit.Dto.UrlAnalyticsResponse;
import com.shitly.shit.Model.Activity;
import com.shitly.shit.Model.Urlstore;
import com.shitly.shit.Repository.ActivityRepo;
import com.shitly.shit.Repository.UrlstoreRepo;

class ActivityServiceTests {

    private final ActivityRepo activityRepo = mock(ActivityRepo.class);
    private final UrlstoreRepo urlstoreRepo = mock(UrlstoreRepo.class);
    private final ActivityService service =
            new ActivityService(activityRepo, urlstoreRepo);

    @Test
    void onclickUpdateUsesAtomicDailyAggregation() {
        Urlstore urlstore = new Urlstore();
        urlstore.setId(5L);
        Activity activity = new Activity();
        activity.setClickCount(3L);
        when(urlstoreRepo.findById(5L)).thenReturn(Optional.of(urlstore));
        when(activityRepo.incrementClickCount(eq(5L), any(LocalDateTime.class)))
                .thenReturn(1);
        when(activityRepo.findByUrlAndClickDate(
                eq(urlstore), any(LocalDateTime.class))).thenReturn(activity);

        assertEquals(activity, service.onclickUpdate(5L));

        verify(activityRepo).incrementClickCount(eq(5L), any(LocalDateTime.class));
    }

    @Test
    void getAnalyticsReturnsOwnedUrlTotals() {
        Urlstore urlstore = new Urlstore();
        urlstore.setId(5L);
        Activity first = new Activity();
        first.setClickDate(LocalDateTime.now().minusDays(1));
        first.setClickCount(2L);
        Activity second = new Activity();
        second.setClickDate(LocalDateTime.now());
        second.setClickCount(3L);

        when(urlstoreRepo.findByIdAndUser_Id(5L, 7L))
                .thenReturn(Optional.of(urlstore));
        when(activityRepo.findByUrlOrderByClickDateAsc(urlstore))
                .thenReturn(List.of(first, second));

        UrlAnalyticsResponse response = service.getAnalytics(5L, 7L);

        assertEquals(5L, response.urlId());
        assertEquals(5L, response.totalClicks());
        assertEquals(2, response.dailyClicks().size());
    }
}
