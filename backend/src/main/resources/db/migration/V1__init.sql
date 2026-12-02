CREATE TABLE users (
                       id            BIGINT       NOT NULL AUTO_INCREMENT,
                       email         VARCHAR(120) NOT NULL,
                       password_hash VARCHAR(100) NOT NULL,
                       role          VARCHAR(20)  NOT NULL,
                       enabled       BOOLEAN      NOT NULL DEFAULT TRUE,
                       created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
                       PRIMARY KEY (id),
                       UNIQUE KEY uk_users_email (email),
                       CONSTRAINT ck_users_role CHECK (role IN ('PACIENTE','RECEPCIONISTA'))
) ENGINE=InnoDB;

CREATE TABLE refresh_tokens (
                                id         BIGINT       NOT NULL AUTO_INCREMENT,
                                user_id    BIGINT       NOT NULL,
                                token_hash VARCHAR(100) NOT NULL,
                                expires_at DATETIME     NOT NULL,
                                revoked    BOOLEAN      NOT NULL DEFAULT FALSE,
                                created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                PRIMARY KEY (id),
                                UNIQUE KEY uk_refresh_token_hash (token_hash),
                                KEY ix_refresh_user (user_id),
                                CONSTRAINT fk_refresh_user FOREIGN KEY (user_id) REFERENCES users (id)
) ENGINE=InnoDB;

CREATE TABLE patients (
                          id         BIGINT      NOT NULL AUTO_INCREMENT,
                          user_id    BIGINT      NOT NULL,
                          dni        VARCHAR(15) NOT NULL,
                          first_name VARCHAR(80) NOT NULL,
                          last_name  VARCHAR(80) NOT NULL,
                          phone      VARCHAR(20) NULL,
                          created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                          PRIMARY KEY (id),
                          UNIQUE KEY uk_patients_user (user_id),
                          UNIQUE KEY uk_patients_dni (dni),
                          CONSTRAINT fk_patients_user FOREIGN KEY (user_id) REFERENCES users (id),
                          CONSTRAINT ck_patients_dni CHECK (dni REGEXP '^[0-9]{8}$')
    ) ENGINE=InnoDB;

CREATE TABLE doctors (
                         id         BIGINT      NOT NULL AUTO_INCREMENT,
                         first_name VARCHAR(80) NOT NULL,
                         last_name  VARCHAR(80) NOT NULL,
                         specialty  VARCHAR(80) NOT NULL,
                         active     BOOLEAN     NOT NULL DEFAULT TRUE,
                         created_at DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
                         PRIMARY KEY (id)
) ENGINE=InnoDB;

CREATE TABLE doctor_schedules (
                                  id                    BIGINT      NOT NULL AUTO_INCREMENT,
                                  doctor_id             BIGINT      NOT NULL,
                                  day_of_week           VARCHAR(10) NOT NULL,
                                  start_time            TIME        NOT NULL,
                                  end_time              TIME        NOT NULL,
                                  consultation_duration INT         NOT NULL DEFAULT 45,
                                  slot_interval         INT         NOT NULL DEFAULT 60,
                                  active                BOOLEAN     NOT NULL DEFAULT TRUE,
                                  PRIMARY KEY (id),
                                  UNIQUE KEY uk_schedule_doctor_day (doctor_id, day_of_week),
                                  CONSTRAINT fk_schedule_doctor FOREIGN KEY (doctor_id) REFERENCES doctors (id),
                                  CONSTRAINT ck_schedule_day CHECK (day_of_week IN
                                                                    ('MONDAY','TUESDAY','WEDNESDAY','THURSDAY','FRIDAY','SATURDAY','SUNDAY')),
                                  CONSTRAINT ck_schedule_hours CHECK
                                      (start_time >= '08:00:00' AND end_time <= '18:00:00' AND end_time > start_time),
                                  CONSTRAINT ck_schedule_durations CHECK
                                      (consultation_duration > 0 AND slot_interval >= consultation_duration)
) ENGINE=InnoDB;

CREATE TABLE appointments (
                              id             BIGINT      NOT NULL AUTO_INCREMENT,
                              patient_id     BIGINT      NOT NULL,
                              doctor_id      BIGINT      NOT NULL,
                              start_at       DATETIME    NOT NULL,
                              end_at         DATETIME    NOT NULL,
                              status         VARCHAR(12) NOT NULL,
                              expires_at     DATETIME    NULL,
                              created_at     DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
                              confirmed_at   DATETIME    NULL,
                              cancelled_at   DATETIME    NULL,
                              cancelled_by   BIGINT      NULL,
                              cancellation_reason VARCHAR(255) NULL,
    -- 1 solo si la cita ocupa el horario; NULL si está CANCELADA o EXPIRADA
                              is_active_slot TINYINT GENERATED ALWAYS AS
                                  (IF(status IN ('RESERVADA','CONFIRMADA'), 1, NULL)) STORED,
                              PRIMARY KEY (id),
                              UNIQUE KEY uk_appt_doctor_slot  (doctor_id,  start_at, is_active_slot),
                              UNIQUE KEY uk_appt_patient_slot (patient_id, start_at, is_active_slot),
                              KEY ix_appt_status_expires (status, expires_at),
                              CONSTRAINT fk_appt_patient FOREIGN KEY (patient_id)   REFERENCES patients (id),
                              CONSTRAINT fk_appt_doctor  FOREIGN KEY (doctor_id)    REFERENCES doctors (id),
                              CONSTRAINT fk_appt_cancel  FOREIGN KEY (cancelled_by) REFERENCES users (id),
                              CONSTRAINT ck_appt_status CHECK
                                  (status IN ('RESERVADA','CONFIRMADA','CANCELADA','EXPIRADA')),
                              CONSTRAINT ck_appt_range CHECK (end_at > start_at)
) ENGINE=InnoDB;

CREATE TABLE appointment_status_history (
                                            id             BIGINT      NOT NULL AUTO_INCREMENT,
                                            appointment_id BIGINT      NOT NULL,
                                            from_status    VARCHAR(12) NULL,
                                            to_status      VARCHAR(12) NOT NULL,
                                            changed_by     BIGINT      NULL,   -- NULL = lo hizo el sistema
                                            changed_at     DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                            PRIMARY KEY (id),
                                            KEY ix_history_appt (appointment_id, changed_at),
                                            CONSTRAINT fk_history_appt FOREIGN KEY (appointment_id) REFERENCES appointments (id),
                                            CONSTRAINT fk_history_user FOREIGN KEY (changed_by)     REFERENCES users (id)
) ENGINE=InnoDB;