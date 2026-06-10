CREATE TABLE IF NOT EXISTS txn_transactions (
    tid VARCHAR(20) NOT NULL,
    mid VARCHAR(20) NOT NULL,
    stan_no VARCHAR(50) NOT NUll,
    batch_no VARCHAR(255) NOT NUll,
    device_id VARCHAR(50) NOT NULL,
    trans_type VARCHAR NOT NULL,
    pos_entry_mode VARCHAR(10),
    pos_condition_code VARCHAR(10),
    txn_chip_data VARCHAR(600),
    txn_amount BIGINT NOT NULL,
    txn_other_amount BIGINT,
    txn_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    acc_last_4 VARCHAR(30),
    pp_txn_rrn VARCHAR(12),
    pp_id INT,
    pp_mid VARCHAR(20),
    pp_tid VARCHAR(20),
    pp_response_code VARCHAR(6),
    pp_response_msg VARCHAR(100),
    pp_auth_code VARCHAR(10),
    reversal_status VARCHAR(1) NOT NULL,
    reversal_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    reversal_txn_ref_id VARCHAR,
    txn_status VARCHAR(20),
    invoice_nr VARCHAR(30) NOT NULL,
    msg_type VARCHAR,
    batch_status VARCHAR,
    PRIMARY KEY (tid, mid, stan_no, batch_no)
);

ALTER TABLE txn_transactions
    ALTER COLUMN txn_amount TYPE DECIMAL(12, 2)
    USING txn_amount::DECIMAL(12, 2);

CREATE TABLE IF NOT EXISTS txn_device_activity (
    id SERIAL PRIMARY KEY NOT NULL,
    device_id VARCHAR(15) NOT NULL,
    request_id VARCHAR(40),
    request_type VARCHAR(30) NOT NULL,
    req_date_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    resp_date_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    response_code VARCHAR(10)
);


CREATE TABLE IF NOT EXISTS txn_payment_processor (
    id UUID NOT NULL,
    pp_id INTEGER,
    pp_name VARCHAR(50) NOT NULL,
    pp_base_url VARCHAR(200) NOT NULL,
    pp_mw_requester_id VARCHAR(50),
    service_data_protocol VARCHAR(20) NOT NULL,
    service_auth_type VARCHAR(20) NOT NULL,
    service_auth_enabled BOOLEAN,
    connectivity_type VARCHAR(20) NOT NULL,
    pin_trans_required INT NOT NULL,
    data_enc_required INT NOT NULL,
    mac_check_required INT NOT NULL,
    address VARCHAR(100),
    city VARCHAR(30),
    state VARCHAR(25),
    country VARCHAR(30),
    pin_code VARCHAR(10),
    status VARCHAR(1) NOT NULL,
    entered_by VARCHAR(50) NOT NULL,
    entry_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_by VARCHAR(50),
    updated_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id)
);


CREATE TABLE IF NOT EXISTS txn_pp_mid_id (
   id UUID NOT NULL,
   mh_mid VARCHAR(15) NOT NULL,
   device_id VARCHAR(16) NOT NULL,
   pp_mid VARCHAR(15) NOT NULL,
   pp_tid VARCHAR(16) NOT NULL,
   key_content oid,
   entered_by VARCHAR(50),
   entry_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
   update_by VARCHAR,
   updated_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
   status VARCHAR(1) NOT NULL,
   PRIMARY KEY (id, mh_mid, device_id, pp_mid, pp_tid)
);


CREATE TABLE IF NOT EXISTS txn_device_profile (
   id UUID PRIMARY KEY NOT NULL,
   mid VARCHAR(20) NOT NULL,
   tid VARCHAR(20) NOT NULL,
   serial_id VARCHAR(16) UNIQUE NOT NULL,
   store_id VARCHAR(30),
   batch_no INT,
   batch_start_txn_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
   batch_end_txn_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
   status VARCHAR(1),
   entered_by VARCHAR(50),
   entry_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
   update_by VARCHAR(50),
   updated_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
   batch_status VARCHAR
);


CREATE TABLE IF NOT EXISTS txn_mw_batch (
   mid VARCHAR(20) NOT NULL,
   tid VARCHAR(20) NOT NULL,
   batch_no INT NOT NULL,
   pos_batch_no INT NOT NULL,
   batch_start Timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
   batch_end Timestamp DEFAULT CURRENT_TIMESTAMP,
   batch_extracted Timestamp DEFAULT CURRENT_TIMESTAMP,
   status VARCHAR,
   sale_count INT,
   sale_total INT,
   void_count INT,
   void_total INT,
   refund_count INT,
   refund_total BIGINT,
   PRIMARY KEY (mid, tid, batch_no)
);


CREATE TABLE IF NOT EXISTS server_keys (
    id SERIAL PRIMARY KEY,
    cert_issuer VARCHAR(255) NOT NULL,
    cert_issuer_id VARCHAR(255) NOT NULL,
    key_type VARCHAR(255) NOT NULL,
    key_alias VARCHAR(255) NOT NULL,
    key_content oid NOT NULL,
    key_expiry TIMESTAMP NOT NULL,
    entered_by VARCHAR(255) NOT NULL,
    entry_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_by VARCHAR(255),
    updated_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);


CREATE TABLE IF NOT EXISTS device_keys (
    key_id SERIAL PRIMARY KEY,
    device_id VARCHAR(255) NOT NULL,
    key_type VARCHAR(255) NOT NULL,
    key_alias VARCHAR(255) NOT NULL,
    key_content oid NOT NULL,
    key_expiry TIMESTAMP NOT NULL,
    entered_by VARCHAR(255) NOT NULL,
    entry_date TIMESTAMP NOT NULL,
    update_by VARCHAR(255),
    updated_date TIMESTAMP
);


CREATE TABLE IF NOT EXISTS audit_details (
    id UUID PRIMARY KEY NOT NULL,
    event_type VARCHAR(255) NOT NULL,
    event_sub_type VARCHAR(255) NOT NULL,
    changeset JSON NOT NULL,
    audit_message TEXT NOT NULL,
    audit_given_id UUID NOT NULL,
    created_by VARCHAR(255) NOT NULL,
    created_ts TIMESTAMP NOT NULL
);


CREATE TABLE IF NOT EXISTS common_test (
    app_id INTEGER PRIMARY KEY
);

CREATE TABLE IF NOT EXISTS txn_upi_transactions (
    tid VARCHAR(20) NOT NULL,
    mid VARCHAR(20) NOT NULL,
    batch_no VARCHAR(25) NOT NUll,
    device_id VARCHAR(50) NOT NULL,
    merchant_transaction_id VARCHAR(20) NOT NULL,
    amount DECIMAL NOT NULL,
    payment_mode VARCHAR(10) NOT NULL,
    payer_vpa VARCHAR(100),
    payment_for VARCHAR(100),
    order_id VARCHAR(50),
    order_status VARCHAR(20),
    transaction_id VARCHAR(255),
    payment_currency VARCHAR(10),
    bank_reference VARCHAR(50),
    payment_message VARCHAR(300),
    payment_time TIMESTAMP
);

CREATE TABLE IF NOT EXISTS pos_certs_table_path (
    id UUID PRIMARY KEY NOT NULL,
    tid VARCHAR(20) NOT NULL,
    mid VARCHAR(20) NOT NULL,
    device_id VARCHAR(50) NOT NULL,
    pos_certificate_path VARCHAR(350) NOT NULL
);

CREATE TABLE IF NOT EXISTS transaction_ksn_counter (
   id UUID PRIMARY KEY NOT NULL,
   mid VARCHAR NOT NULL,
   tid VARCHAR NOT NULL,
   device_id VARCHAR NOT NULL,
   ksn_counter VARCHAR NOT NULL,
   entered_by VARCHAR  NOT NULL,
   entry_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
   update_by VARCHAR,
   updated_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
