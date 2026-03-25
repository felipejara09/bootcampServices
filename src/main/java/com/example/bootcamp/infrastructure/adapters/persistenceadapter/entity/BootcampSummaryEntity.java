package com.example.bootcamp.infrastructure.adapters.persistenceadapter.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table("bootcamp_summary")
public class BootcampSummaryEntity {

    @Id
    private UUID id;

    private String name;

    private String description;

    @Column("launch_date")
    private LocalDate launchDate;

    private Integer duration;

    @Column("capability_count")
    private Integer capabilityCount;
}
