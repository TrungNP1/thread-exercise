package com.trung.thread.exercise.payment.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private long balance;

    @Version
    private Long version;
}
