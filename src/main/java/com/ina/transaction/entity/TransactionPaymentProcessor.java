package com.ina.transaction.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.sql.Timestamp;
import java.util.UUID;

@Getter
@Setter
@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PUBLIC)
@Table(name = "txn_payment_processor")
public class TransactionPaymentProcessor {
    @Id
    @GeneratedValue(generator = "UUID")
    @Column(name = "id", nullable = false)
    UUID id;

    @Column(name = "pp_id", length = 20)
    Integer ppId;

    @Column(name = "pp_name", length = 50, nullable = false)
    String ppName;

    @Column(name = "pp_base_url", length = 200, nullable = false)
    String ppBaseUrl;

    @Column(name = "pp_mw_requester_id", length = 50)
    String ppMwRequesterId;

    @Column(name = "service_data_protocol", length = 20, nullable = false)
    String serviceDataProtocol;

    @Column(name = "service_auth_type", length = 20, nullable = false)
    String serviceAuthType;

    @Column(name = "service_auth_enabled", nullable = false)
    Boolean serviceAuthEnabled = false;

    @Column(name = "connectivity_type", length = 20, nullable = false)
    String connectivityType;

    @Column(name = "pin_trans_required", length = 1 , nullable = false)
    int pinTransRequired;

    @Column(name = "data_enc_required", length = 1, nullable = false)
    int dataEncRequired;

    @Column(name = "mac_check_required", length = 1, nullable = false)
    int macCheckRequired;

    @Column(name = "address", length = 100)
    String address;

    @Column(name = "city", length = 30)
    String city;

    @Column(name = "state", length = 2)
    String state;

    @Column(name = "country", length = 30)
    String country;

    @Column(name = "pin_code", length = 10)
    String pinCode;

    @Column(name = "status", length = 1, nullable = false)
    String status;

    @Column(name = "entered_by", length = 50, nullable = false)
    String enteredBy;

    @Column(name = "entry_date", nullable = false)
    Timestamp entryDate;

    @Column(name = "update_by", length = 50)
    String updatedBy;

    @Column(name = "updated_date")
    Timestamp updatedDate;

}
