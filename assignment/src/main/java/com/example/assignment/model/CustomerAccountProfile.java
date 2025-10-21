package com.example.assignment.model;



import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;

@Entity
@Table(name = "customer_account_profile")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CustomerAccountProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "customer_id", nullable = false)
    private String customerId;

    @Column(name = "account_id", nullable = false)
    private String accountId;

    @Column(name = "name", nullable = false)
    private String name;

    // 'Y' or 'N'
    @Column(name = "minor_flag", nullable = false, length = 1)
    private String minorFlag;

    // 'Y' or 'N'
    @Column(name = "employee_flag", nullable = false, length = 1)
    private String employeeFlag;

    @Column(name = "ingest_ts", nullable = false)
    private OffsetDateTime ingestTs;
}
