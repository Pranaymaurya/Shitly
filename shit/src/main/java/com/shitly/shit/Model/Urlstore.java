
package com.shitly.shit.Model;

import java.time.LocalDateTime;

import com.shitly.shit.Utility.Base62Encoder;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "urlstore")
@Getter
@Setter
@NoArgsConstructor
public class Urlstore {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "url_store_seq")
    @SequenceGenerator(
        name = "url_store_seq",
        sequenceName = "url_store_sequence",
        allocationSize = 1
    )
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    private String originalUrl;

    @Column(unique = true)
    private String shortCode;

    private boolean active;

    private LocalDateTime expiresAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @PrePersist
    public void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        createdAt = now;
        updatedAt = now;
    }

    // @PostPersist
    // public void generateShortCode() {
    //     if (this.shortCode == null) {
    //         this.shortCode = Base62Encoder.encode(this.id);
    //     }
    // }

    @PreUpdate
    public void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
