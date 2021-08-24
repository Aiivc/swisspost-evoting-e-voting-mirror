ALTER TABLE OVC_ADMINISTRATION_AUTHORITY MODIFY TITLE VARCHAR2(100);
ALTER TABLE OVC_BALLOT MODIFY TITLE VARCHAR2(100);
ALTER TABLE OVC_BALLOT_BOX MODIFY TITLE VARCHAR2(100);
ALTER TABLE OVC_CONTEST MODIFY TITLE VARCHAR2(100);
ALTER TABLE OVC_ELECTION_EVENT MODIFY TITLE VARCHAR2(100);
ALTER TABLE OVC_ELECTORAL_AUTHORITY MODIFY TITLE VARCHAR2(100);
ALTER TABLE OVC_VOTING_CARD_SET MODIFY TITLE VARCHAR2(100);

ALTER TABLE ovc_general_settings ADD use_default_data INT;
ALTER TABLE ovc_general_settings ADD export_only_locked INT;

ALTER TABLE ovc_contest ADD explanation_text VARCHAR(500 CHAR);

CREATE TABLE ovc_contest_rule (
  id              VARCHAR2(32)          PRIMARY KEY,
  contest_id	  VARCHAR2(32)          NOT NULL,
  data_key        VARCHAR2(100 CHAR)    NOT NULL,
  data_value      VARCHAR2(500 CHAR)    NOT NULL,
  data_type       VARCHAR2(50 CHAR)     NOT NULL,
  position_order SMALLINT,
  CONSTRAINT fk_cr_contest_id FOREIGN KEY (contest_id) 
             REFERENCES ovc_contest (id)
);

CREATE TABLE ovc_prop_represenation (
  id                VARCHAR2(32)          PRIMARY KEY,
  position_order     SMALLINT,
  contest_id	  VARCHAR2(32)          NOT NULL,
  CONSTRAINT fk_pr_contest_id FOREIGN KEY (contest_id) 
             REFERENCES ovc_contest (id)
);

CREATE TABLE ovc_prop_repres_data (
  id            VARCHAR2(32)          PRIMARY KEY,
  prop_represenation_id		VARCHAR2(32)          NOT NULL,
  data_key      VARCHAR2(100 CHAR)    NOT NULL,
  data_value    VARCHAR2(500 CHAR)    NOT NULL,
  data_type     VARCHAR2(50 CHAR)     NOT NULL,
  position_order     SMALLINT,
  CONSTRAINT fk_rd_prop_rep_id FOREIGN KEY (prop_represenation_id) 
             REFERENCES ovc_prop_represenation (id)
);

CREATE TABLE ovc_prop_rep_candidate (
  id                VARCHAR2(32)          PRIMARY KEY,
  prop_represenation_id		VARCHAR2(32)          NOT NULL,
  position_order     SMALLINT,
  CONSTRAINT fk_rc_prop_rep_id FOREIGN KEY (prop_represenation_id) 
             REFERENCES ovc_prop_represenation (id)
);

CREATE TABLE ovc_prop_rep_cand_data (
  id            VARCHAR2(32)          PRIMARY KEY,
  prop_rep_candidate_id		VARCHAR2(32)          NOT NULL,
  data_key      VARCHAR2(100 CHAR)    NOT NULL,
  data_value    VARCHAR2(500 CHAR)    NOT NULL,
  data_type     VARCHAR2(50 CHAR)     NOT NULL,
  position_order     SMALLINT,
  CONSTRAINT fk_rd_prop_rep_can_id FOREIGN KEY (prop_rep_candidate_id) 
             REFERENCES ovc_prop_rep_candidate (id)
);

ALTER TABLE ovc_contest ADD number_of_seats INT;
ALTER TABLE ovc_general_settings ADD vm_context_url VARCHAR2(500 CHAR);
ALTER TABLE ovc_general_settings ADD vm_credentials_path VARCHAR2(500 CHAR);
ALTER TABLE ovc_general_settings ADD vw_context_url VARCHAR2(500 CHAR);
ALTER TABLE ovc_general_settings ADD vw_informations_path VARCHAR2(500 CHAR);

ALTER TABLE ovc_contest ADD implicit_blank SMALLINT;
ALTER TABLE ovc_contest ADD implicit_blank_text VARCHAR2(100 CHAR);

ALTER TABLE ovc_contest ADD implicit_blank_id VARCHAR2(32);

CREATE TABLE ovc_contest_translation (
  id                 VARCHAR2(32)         PRIMARY KEY,
  contest_id    	 VARCHAR2(32),
  object_id   		 VARCHAR2(32)         NOT NULL,
  translation_key    VARCHAR2(100 CHAR)   NOT NULL,
  translation_value  CLOB				  NOT NULL,
  locale_tag         VARCHAR2(20 CHAR)	  NOT NULL,
  CONSTRAINT fk_ct_contest_id FOREIGN KEY (contest_id) 
             REFERENCES ovc_contest (id)
);

ALTER TABLE ovc_general_settings ADD def_supported_transl_locales VARCHAR2(500 CHAR);
ALTER TABLE ovc_election_event_settings ADD supported_transl_locales VARCHAR2(500 CHAR);
UPDATE OVC_GENERAL_SETTINGS SET def_supported_transl_locales='en-GB,fr-CH,de-CH' WHERE id='0';
ALTER TABLE ovc_contest_translation ALTER COLUMN translation_value SET NULL;

CREATE TABLE ovc_import (
  id                 VARCHAR2(32)       PRIMARY KEY,
  election_event_ids  CLOB,
  name           VARCHAR2(257 CHAR)  NOT NULL,
  content            CLOB,
  created_date       timestamp          NOT NULL,
  last_modified_date timestamp          NOT NULL,
  status             SMALLINT           NOT NULL,
  import_type        VARCHAR2(20 CHAR)   NOT NULL,
  log                CLOB,
);

ALTER TABLE ovc_attribute ADD alias VARCHAR2(50 CHAR);
ALTER TABLE ovc_option ADD alias VARCHAR2(50 CHAR);

ALTER TABLE ovc_prop_repres_data ALTER COLUMN data_key SET NULL;
ALTER TABLE ovc_prop_repres_data ALTER COLUMN data_value SET NULL;
ALTER TABLE ovc_prop_repres_data ALTER COLUMN data_type SET NULL;

ALTER TABLE ovc_prop_rep_cand_data ALTER COLUMN data_key SET NULL;
ALTER TABLE ovc_prop_rep_cand_data ALTER COLUMN data_value SET NULL;
ALTER TABLE ovc_prop_rep_cand_data ALTER COLUMN data_type SET NULL;

ALTER TABLE ovc_election_event ADD time_zone VARCHAR2(50 CHAR) NOT NULL;
ALTER TABLE ovc_ballot_box ADD time_zone VARCHAR2(50 CHAR) NOT NULL;

ALTER TABLE ovc_contests_ballots ADD contest_order SMALLINT;

ALTER TABLE ovc_prop_represenation ADD is_blank SMALLINT;
ALTER TABLE ovc_prop_rep_candidate ADD is_blank SMALLINT;

ALTER TABLE ovc_user ADD salt VARCHAR2(100 CHAR) DEFAULT '5h7WODAL7rjRvlKcWWbijiXqnmT7oO6WVIf1BDjLncU=' NOT NULL;
UPDATE ovc_user SET PASSWORD='N2VZmlKxpfSroR6AwK4X5g==' WHERE USERNAME='admin';

ALTER TABLE OVC_OPTION ALTER COLUMN alias VARCHAR2(100 CHAR);
ALTER TABLE OVC_ATTRIBUTE ALTER COLUMN alias VARCHAR2(100 CHAR);

CREATE TABLE ovc_contest_default_rule (
  id              VARCHAR2(32)          PRIMARY KEY,
  data_key        VARCHAR2(100 CHAR)    NOT NULL,
  data_value      VARCHAR2(500 CHAR)    NOT NULL,
  data_type       VARCHAR2(50 CHAR)     NOT NULL,
  contest_type       SMALLINT         NOT NULL,
  parent_rule_id	  VARCHAR2(32)
);

ALTER TABLE ovc_ballot_box ADD is_test SMALLINT DEFAULT 0 NOT NULL;

UPDATE OVC_GENERAL_SETTINGS SET default_auth_token_exp_time=3600;
UPDATE OVC_ELECTION_EVENT_SETTINGS SET auth_token_expiration_time=3600;
