package com.ina.transaction.entity;

import com.ina.transaction.model.audit.EventSubType;
import com.ina.transaction.model.audit.EventType;
import com.ina.transaction.model.audit.Changeset;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UuidGenerator;
import org.hibernate.type.SqlTypes;

import java.sql.Timestamp;
import java.util.UUID;

@Getter
@Setter
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "audit_details")
public class AuditDetails {

    @Id
    @GeneratedValue
    @UuidGenerator(style = UuidGenerator.Style.TIME)
    private UUID id;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false)
    private EventType eventType;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_sub_type", nullable = false)
    private EventSubType eventSubType;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "changeset", nullable = false)
    private Changeset changeset;

    @Column(name = "audit_message", nullable = false)
    private String auditMessage;

    @Column(name = "audit_given_id", nullable = false)
    private UUID auditGivenId;

    @Column(name = "created_by", nullable = false)
    private String createdBy;

    @Column(name = "created_ts", nullable = false)
    private Timestamp createdTs;

}
