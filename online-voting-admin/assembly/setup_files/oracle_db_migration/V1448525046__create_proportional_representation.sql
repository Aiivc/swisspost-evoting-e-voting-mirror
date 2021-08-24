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
