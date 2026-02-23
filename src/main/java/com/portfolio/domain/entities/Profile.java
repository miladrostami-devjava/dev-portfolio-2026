package com.portfolio.domain.entities;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.time.LocalDateTime;


@Entity
@Data
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(name = "profiles")
public class Profile extends BaseAuditEntity{



    @Column(length = 100)
    private String firstName;

    @Column(length = 100)
    private String lastName;

    @Column(length = 20)
    private String phone;

    private String avatarUrl;

    @Column(length = 500)
    private String bio;

    private LocalDateTime birthDate;

    @OneToOne(mappedBy = "profile")
    private User user;

}
