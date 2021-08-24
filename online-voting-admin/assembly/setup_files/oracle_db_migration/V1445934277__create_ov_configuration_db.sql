CREATE TABLE ovc_user (
  id              VARCHAR2(32)      PRIMARY KEY,
  username        VARCHAR2(254 CHAR)     NOT NULL,
  password        VARCHAR2(32 CHAR)      NOT NULL,
  first_name      VARCHAR2(100 CHAR)		NOT NULL,
  last_name       VARCHAR2(100 CHAR)		NOT NULL,
  email           VARCHAR2(254 CHAR)     NOT NULL,
  created_date    timestamp         NOT NULL,
  modified_date   timestamp         NOT NULL,
  enabled         int           NOT NULL
);
 
CREATE TABLE ovc_role (
  id              VARCHAR2(32)      PRIMARY KEY,
  name            VARCHAR2(20 CHAR)      NOT NULL
);

CREATE TABLE ovc_permission (
  id              VARCHAR2(32)      PRIMARY KEY,
  name            VARCHAR2(20 CHAR)      NOT NULL
);

CREATE TABLE ovc_user_roles (
  user_id         VARCHAR2(32)      NOT NULL,
  role_id         VARCHAR2(32)		NOT NULL,
  PRIMARY KEY (user_id, role_id),
  CONSTRAINT fk_ur_user_id FOREIGN KEY (user_id) 
             REFERENCES ovc_user (id),
  CONSTRAINT fk_ur_role_id FOREIGN KEY (role_id) 
             REFERENCES ovc_role (id)
);

CREATE TABLE ovc_role_permissions (
  role_id         VARCHAR2(32)      NOT NULL,
  permission_id   VARCHAR2(32)      NOT NULL,
  PRIMARY KEY (role_id, permission_id),
  CONSTRAINT fk_rp_role_id FOREIGN KEY (role_id) 
             REFERENCES ovc_role (id),
   CONSTRAINT fk_rp_permission_id FOREIGN KEY (permission_id) 
 		 	 REFERENCES ovc_permission (id)
);

CREATE TABLE ovc_tenant (
  id        VARCHAR2(32)      PRIMARY KEY,
  name		VARCHAR2(100)	  NOT NULL
);

CREATE TABLE ovc_administration_authority (
  id                 VARCHAR2(32)       PRIMARY KEY,
  tenant_id			 VARCHAR2(32)	    NOT NULL,
  title              VARCHAR2(32 CHAR)  NOT NULL,
  alias              VARCHAR2(50 CHAR),
  description        VARCHAR2(200 CHAR),
  created_date       timestamp          NOT NULL,
  last_modified_date timestamp          NOT NULL,
  status             SMALLINT           NOT NULL,
  minimum_threshold  SMALLINT           NOT NULL,
  CONSTRAINT fk_ab_tenant_id FOREIGN KEY (tenant_id) 
             REFERENCES ovc_tenant (id)
);

CREATE TABLE ovc_admin_board_member (
  id                      VARCHAR2(32)        PRIMARY KEY,
  administration_authority_id  VARCHAR2(32),
  name                    VARCHAR2(100 CHAR)  NOT NULL,
  position_order          SMALLINT            NOT NULL,
  CONSTRAINT fk_abm_admin_auth_id FOREIGN KEY (administration_authority_id) 
             REFERENCES ovc_administration_authority (id)
);

CREATE TABLE ovc_election_event_settings (
  id                 					VARCHAR2(32)    PRIMARY KEY,
  encryption_parameter_p				CLOB,
  encryption_parameter_q				CLOB,
  encryption_parameter_g				CLOB,
  certificates_validity_period 			INT,
  challenge_length 						INT,
  challenge_resp_expiration_time 	    INT,
  auth_token_expiration_time 			INT,
  number_votes_per_voting_card 			INT,
  number_votes_per_auth_token 			INT,
  maximum_number_of_attempts 			SMALLINT,
  prime_numbers				            CLOB
);

CREATE TABLE ovc_general_settings (
  id                 					VARCHAR2(32)    PRIMARY KEY,
  default_enc_parameter_p				CLOB,
  default_enc_param_q				    CLOB,
  default_enc_param_g				    CLOB,
  default_crt_validity_period 			INT,
  default_challenge_length 				INT,
  default_challenge_res_exp_time 	    INT,
  default_auth_token_exp_time 			INT,
  default_num_votes_per_vot_card 	    INT,
  default_num_vot_per_auth_token 		INT,
  default_max_num_of_attempts 			SMALLINT,
  default_translation_locale            VARCHAR2(15 CHAR),
  default_prime_numbers				    CLOB
);

/* ------------- These should be moved in the BackOfice Election Module ----------- */
CREATE TABLE ovc_election_event (
  id                 VARCHAR2(32)     		PRIMARY KEY,
  tenant_id			 VARCHAR2(32)			NOT NULL,
  settings_id		 VARCHAR2(32),
  title              VARCHAR2(32 CHAR)     	NOT NULL,
  alias              VARCHAR2(50 CHAR),
  description        VARCHAR2(200 CHAR),
  date_from          timestamp        		NOT NULL,
  date_to            timestamp        		NOT NULL,
  created_date       timestamp       		NOT NULL,
  last_modified_date timestamp        		NOT NULL, 
  status             SMALLINT         		NOT NULL,
  administration_authority_id		 VARCHAR2(32),
  CONSTRAINT fk_ee_tenant_id FOREIGN KEY (tenant_id) 
             REFERENCES ovc_tenant (id),
  CONSTRAINT fk_ee_settings_id FOREIGN KEY (settings_id) 
             REFERENCES ovc_election_event_settings (id),
  CONSTRAINT fk_ee_admin_auth_id FOREIGN KEY (administration_authority_id) 
             REFERENCES ovc_administration_authority (id)
);

CREATE TABLE ovc_election_event_translation (
  id                 VARCHAR2(32)     PRIMARY KEY,
  business_object_id VARCHAR2(32),
  data_key           VARCHAR2(100 CHAR)    NOT NULL,
  locale             VARCHAR2(15 CHAR)     NOT NULL,
  text               CLOB             NOT NULL,
  CONSTRAINT fk_et_election_event_id FOREIGN KEY (business_object_id) 
             REFERENCES ovc_election_event (id)
);

CREATE TABLE ovc_election_event_counters (
  id                     	  VARCHAR2(32)      PRIMARY KEY,
  election_event_id      	  VARCHAR2(32)		NOT NULL,
  ballots_count          	  INT,
  ballot_boxes_count     	  INT,
  votations_count        	  INT,
  voting_card_sets_count 	  INT,
  voting_cards_count	 	  INT,
  election_authorities_count  INT,
  reports_count				  INT,
  CONSTRAINT fk_boc_election_event_id FOREIGN KEY (election_event_id) 
             REFERENCES ovc_election_event (id)
);

CREATE TABLE ovc_contest (
  id                 VARCHAR2(32)     PRIMARY KEY,
  election_event_id  VARCHAR2(32)     NOT NULL,
  title              VARCHAR2(32 CHAR)     NOT NULL,
  alias              VARCHAR2(50 CHAR),
  description        VARCHAR2(200 CHAR),
  created_date       timestamp        NOT NULL,
  last_modified_date timestamp,
  contest_type       SMALLINT         NOT NULL,
  status             SMALLINT         NOT NULL,
  CONSTRAINT fk_con_election_event_id FOREIGN KEY (election_event_id) 
             REFERENCES ovc_election_event (id)
);

CREATE TABLE ovc_ballot (
  id                 VARCHAR2(32)     PRIMARY KEY,
  election_event_id  VARCHAR2(32)     NOT NULL,
  title              VARCHAR2(32 CHAR)     NOT NULL,
  alias              VARCHAR2(50 CHAR),
  description        VARCHAR2(200 CHAR),
  created_date       timestamp        NOT NULL,
  last_modified_date timestamp        NOT NULL,
  status             SMALLINT         NOT NULL,
  CONSTRAINT fk_bal_election_event_id FOREIGN KEY (election_event_id) 
             REFERENCES ovc_election_event (id)
);


CREATE TABLE ovc_ballot_box (
  id                 		VARCHAR2(32)     PRIMARY KEY,
  election_event_id  		VARCHAR2(32)     NOT NULL,
  ballot_id		     		VARCHAR2(32),
  electoral_authority_id	VARCHAR2(32),
  title              		VARCHAR2(32 CHAR)     NOT NULL,
  alias              		VARCHAR2(50 CHAR),
  description        		VARCHAR2(200 CHAR),
  date_from          		timestamp        NOT NULL,
  date_to            		timestamp        NOT NULL,
  created_date       		timestamp        NOT NULL,
  last_modified_date 		timestamp        NOT NULL,
  status             		SMALLINT         NOT NULL,
  CONSTRAINT fk_bb_election_event_id FOREIGN KEY (election_event_id) 
             REFERENCES ovc_election_event (id),
  CONSTRAINT fk_bb_ballot_id FOREIGN KEY (ballot_id) 
             REFERENCES ovc_ballot (id)
);

CREATE TABLE ovc_attribute (
  id                 VARCHAR2(32)    PRIMARY KEY,
  attribute_type     SMALLINT        NOT NULL,
  text               VARCHAR2(2000 CHAR) NOT NULL,
  correctness        int,
  created_date       timestamp       NOT NULL,
  last_modified_date timestamp       NOT NULL,
  position_order     SMALLINT        NOT NULL
);

CREATE TABLE ovc_option (
  id                 VARCHAR2(32)     PRIMARY KEY,
  text               VARCHAR2(500 CHAR) NOT NULL,
  representation     VARCHAR2(32 CHAR),
  created_date       timestamp       NOT NULL,
  last_modified_date timestamp       NOT NULL,
  position_order     SMALLINT        NOT NULL,
  implicit           int
);

CREATE TABLE ovc_options_attributes (
  option_id          VARCHAR2(32)    NOT NULL,
  attribute_id       VARCHAR2(32)    NOT NULL,
  contest_id         VARCHAR2(32)    NOT NULL,
  option_set         SMALLINT        NOT NULL,
  PRIMARY KEY (option_id, attribute_id),
  CONSTRAINT fk_oa_option_id FOREIGN KEY (option_id) 
             REFERENCES ovc_option (id),
  CONSTRAINT fk_oa_contest_id FOREIGN KEY (contest_id) 
 		 	 REFERENCES ovc_contest (id)
);

CREATE TABLE ovc_contests_ballots (
  contest_id         VARCHAR2(32)    NOT NULL,
  ballot_id          VARCHAR2(32)    NOT NULL,
  PRIMARY KEY (contest_id, ballot_id),
  CONSTRAINT fk_cb_contest_id FOREIGN KEY (contest_id) 
 		 	 REFERENCES ovc_contest (id),
  CONSTRAINT fk_cb_ballot_id FOREIGN KEY (ballot_id) 
             REFERENCES ovc_ballot (id)
);

CREATE TABLE ovc_voting_card_set (
  id                 			VARCHAR2(32)     PRIMARY KEY,
  election_event_id  			VARCHAR2(32)     NOT NULL,
  ballot_box_id		 			VARCHAR2(32),
  title              			VARCHAR2(32 CHAR)     NOT NULL,
  alias              			VARCHAR2(50 CHAR),
  description        			VARCHAR2(200 CHAR),
  requested_voting_cards_number INTEGER			 NOT NULL,
  created_date       			timestamp        NOT NULL,
  last_modified_date 			timestamp        NOT NULL,
  status             			SMALLINT         NOT NULL,
  CONSTRAINT fk_vcs_election_event_id FOREIGN KEY (election_event_id) 
             REFERENCES ovc_election_event (id),
  CONSTRAINT fk_vcs_ballot_box_id FOREIGN KEY (ballot_box_id) 
             REFERENCES ovc_ballot_box (id)
);

CREATE TABLE ovc_electoral_authority (
  id                 VARCHAR2(32)     PRIMARY KEY,
  election_event_id  VARCHAR2(32)     NOT NULL,
  title              VARCHAR2(32 CHAR)     NOT NULL,
  alias              VARCHAR2(50 CHAR),
  description        VARCHAR2(200 CHAR),
  created_date       timestamp        NOT NULL,
  last_modified_date timestamp        NOT NULL,
  status             SMALLINT         NOT NULL,
  minimum_threshold  SMALLINT         NOT NULL,
  CONSTRAINT fk_eau_election_event_id FOREIGN KEY (election_event_id) 
             REFERENCES ovc_election_event (id)
);

CREATE TABLE ovc_electoral_board_member (
  id                      VARCHAR2(32)     PRIMARY KEY,
  electoral_authority_id  VARCHAR2(32),
  name                    VARCHAR2(100 CHAR)     NOT NULL,
  position_order          SMALLINT        NOT NULL,
  CONSTRAINT fk_abm_electoral_authority_id FOREIGN KEY (electoral_authority_id) 
             REFERENCES ovc_electoral_authority (id)
);
