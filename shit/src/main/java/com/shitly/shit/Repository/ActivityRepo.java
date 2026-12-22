package com.shitly.shit.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.shitly.shit.Model.Activity;
import com.shitly.shit.Model.Urlstore;

import java.time.LocalDateTime;
import java.util.List;


public interface  ActivityRepo extends JpaRepository<Activity,Long> {
    Activity findByUrlAndClickDateBetween(
            Urlstore url,
            LocalDateTime start,
            LocalDateTime end);

    Activity findByUrlAndClickDate(Urlstore url, LocalDateTime clickDate);

    List<Activity> findByUrlOrderByClickDateAsc(Urlstore url);

    void deleteByUrl(Urlstore url);

    @Modifying
    @Query(value = """
            INSERT INTO activity (url_id, click_date, click_count)
            VALUES (:urlId, :clickDate, 1)
            ON CONFLICT (url_id, click_date)
            DO UPDATE SET click_count = activity.click_count + 1
            """, nativeQuery = true)
    int incrementClickCount(
            @Param("urlId") Long urlId,
            @Param("clickDate") LocalDateTime clickDate);
}
