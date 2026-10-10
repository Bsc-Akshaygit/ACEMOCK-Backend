package com.aiplat.acemock.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name="history")
public class History {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private String prompt;

    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String response;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private UserEntity user;
}
