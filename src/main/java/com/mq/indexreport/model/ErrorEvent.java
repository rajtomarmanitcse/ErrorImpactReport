package com.mq.indexreport.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "error_event")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ErrorEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Instant timestamp;
    private String productId;
    private Integer indexId;
    private String cronStep;
    private String errorType;
    private String message;

}
