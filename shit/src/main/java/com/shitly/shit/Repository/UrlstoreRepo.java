package com.shitly.shit.Repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.shitly.shit.Model.Urlstore;
import com.shitly.shit.Model.User;



public interface  UrlstoreRepo extends JpaRepository<Urlstore,Long> {
    List<Urlstore> findByOriginalUrlAndUser_id(String originalUrl, Long user_id);

    List<Urlstore> findAllByUser_id(Long userId);

    Optional<Urlstore> findByIdAndUser_Id(Long id, Long userId);

    Optional<Urlstore> findByShortCode(String shortCode);
}
