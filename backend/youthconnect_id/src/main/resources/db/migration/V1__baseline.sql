-- The tables as Hibernate made them before Flyway. A database that already has them starts
-- at this version, so this file only runs on an empty one.
-- Never edit a migration that has run. Add the next one instead: V2__what_it_does.sql

CREATE TABLE tbl_administrator (
    administrator_id int NOT NULL AUTO_INCREMENT,
    created_at datetime(6) NOT NULL,
    email varchar(100) NOT NULL,
    is_active bit(1) NOT NULL,
    password_hash varchar(255) NOT NULL,
    username varchar(50) NOT NULL,
    PRIMARY KEY (administrator_id),
    CONSTRAINT UK2qdsrieclhrc1h03tivg43e3j UNIQUE (email),
    CONSTRAINT UKf3cf2ohod92lfxn1fnaucyol6 UNIQUE (username)
);

CREATE TABLE tbl_backup_operation_log (
    operation_id int NOT NULL AUTO_INCREMENT,
    action varchar(20) NOT NULL,
    executed_at datetime(6) NOT NULL,
    PRIMARY KEY (operation_id)
);

CREATE TABLE tbl_concern (
    concern_id int NOT NULL AUTO_INCREMENT,
    created_at datetime(6) NOT NULL,
    description text,
    status enum('CLOSED', 'IN_PROGRESS', 'OPEN', 'RESOLVED') NOT NULL,
    title varchar(200) NOT NULL,
    type_of_concern enum('COMMUNITY_CONCERN', 'PROJECT_CONCERN', 'SYSTEM_CONCERN') NOT NULL,
    updated_at datetime(6),
    youth_id int NOT NULL,
    PRIMARY KEY (concern_id)
);

CREATE TABLE tbl_concern_update (
    update_id int NOT NULL AUTO_INCREMENT,
    concern_id int NOT NULL,
    created_at datetime(6) NOT NULL,
    status enum('CLOSED', 'IN_PROGRESS', 'OPEN', 'RESOLVED') NOT NULL,
    update_text text NOT NULL,
    updated_by_admin_id int,
    updated_by_youth_id int,
    PRIMARY KEY (update_id)
);

CREATE TABLE tbl_event (
    event_id int NOT NULL AUTO_INCREMENT,
    attendee_limit int,
    created_at datetime(6) NOT NULL,
    created_by_admin_id int,
    description text,
    event_date datetime(6),
    location varchar(255),
    status varchar(50),
    title varchar(200) NOT NULL,
    updated_at datetime(6),
    PRIMARY KEY (event_id)
);

CREATE TABLE tbl_event_attendance (
    attendance_id int NOT NULL AUTO_INCREMENT,
    approval_status varchar(255) NOT NULL,
    attended_at datetime(6),
    event_id int NOT NULL,
    is_attended bit(1) NOT NULL,
    registered_at datetime(6) NOT NULL,
    rejection_reason text,
    user_id int NOT NULL,
    PRIMARY KEY (attendance_id)
);

CREATE TABLE tbl_notification (
    notification_id int NOT NULL AUTO_INCREMENT,
    created_at datetime(6) NOT NULL,
    is_read bit(1) NOT NULL,
    message text,
    read_at datetime(6),
    related_attendance_id int,
    related_concern_id int,
    related_event_id int,
    title varchar(200) NOT NULL,
    type varchar(50) NOT NULL,
    user_id int NOT NULL,
    youth_id int NOT NULL,
    PRIMARY KEY (notification_id)
);

CREATE TABLE tbl_role (
    role_id int NOT NULL AUTO_INCREMENT,
    role_description varchar(255),
    role_name varchar(50) NOT NULL,
    PRIMARY KEY (role_id),
    CONSTRAINT UKqvw73edihjmt5dyeajs846rs0 UNIQUE (role_name)
);

CREATE TABLE tbl_sk_official (
    admin_id int NOT NULL AUTO_INCREMENT,
    created_at datetime(6),
    email varchar(255),
    first_name varchar(255),
    is_active bit(1),
    last_name varchar(255),
    password_hash varchar(255),
    reset_token varchar(255),
    reset_token_expiry datetime(6),
    suffix enum('I', 'II', 'III', 'JR', 'OTHER', 'SR'),
    role_id int,
    PRIMARY KEY (admin_id),
    CONSTRAINT FKfdtakmmady00hscwm7ng5uc78 FOREIGN KEY (role_id) REFERENCES tbl_role (role_id)
);

CREATE TABLE tbl_task (
    task_id int NOT NULL AUTO_INCREMENT,
    admin_id int NOT NULL,
    created_at datetime(6) NOT NULL,
    due_date datetime(6),
    hyperlink varchar(50),
    sk_incharge varchar(255),
    status varchar(100) NOT NULL,
    task_description text,
    tasking varchar(255) NOT NULL,
    PRIMARY KEY (task_id)
);

CREATE TABLE tbl_user (
    user_id int NOT NULL AUTO_INCREMENT,
    approved_at datetime(6),
    approved_by int,
    created_at datetime(6) NOT NULL,
    email varchar(100) NOT NULL,
    is_active bit(1) NOT NULL,
    password_hash varchar(255) NOT NULL,
    rejection_reason text,
    reset_token varchar(255),
    reset_token_expiry datetime(6),
    role_id int NOT NULL,
    status varchar(20) NOT NULL,
    youth_id int NOT NULL,
    PRIMARY KEY (user_id),
    CONSTRAINT UKnpn1wf1yu1g5rjohbek375pp1 UNIQUE (email),
    CONSTRAINT UK47us5ec30jekbnd51wjup9sol UNIQUE (youth_id)
);

CREATE TABLE tbl_youth_classification (
    youth_id int NOT NULL,
    education_background enum('COLLEGE_GRADUATE', 'COLLEGE_LEVEL', 'DOCTOR_GRADUATE', 'DOCTOR_LEVEL', 'ELEMENTARY_GRADUATE', 'ELEMENTARY_LEVEL', 'HIGH_SCHOOL_GRADUATE', 'HIGH_SCHOOL_LEVEL', 'MASTERS_GRADUATE', 'MASTERS_LEVEL', 'VOCATIONAL_GRAD'),
    national_voter bit(1),
    non_attendance_reason varchar(255),
    num_attended_assemblies int,
    past_voter bit(1),
    sk_voter bit(1),
    work_status enum('CURRENTLY_LOOKING', 'EMPLOYED', 'NOT_INTERESTED', 'SELF_EMPLOYED', 'UNEMPLOYED'),
    youth_classification enum('CHILDREN_IN_CONFLICT_LAW', 'INDIGENOUS_PEOPLE', 'IN_SCHOOL_YOUTH', 'OUT_OF_SCHOOL_YOUTH', 'PERSON_WITH_DISABILITY', 'WORKING_YOUTH'),
    PRIMARY KEY (youth_id)
);

CREATE TABLE tbl_youth_profile (
    youth_id int NOT NULL AUTO_INCREMENT,
    age int,
    birthday date,
    civil_status enum('ANNULLED', 'DIVORCED', 'LIVE_IN', 'MARRIED', 'SINGLE', 'UNKNOWN', 'WIDOWED'),
    complete_address varchar(255),
    contact_number varchar(255),
    created_at datetime(6),
    first_name varchar(255),
    gender enum('FEMALE', 'MALE'),
    last_name varchar(255),
    middle_name varchar(255),
    suffix enum('I', 'II', 'III', 'JR', 'OTHER', 'SR'),
    updated_at datetime(6),
    PRIMARY KEY (youth_id)
);
