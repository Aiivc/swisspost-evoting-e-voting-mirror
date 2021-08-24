CREATE TABLE ovc_contest_rule (
  id              VARCHAR2(32)          PRIMARY KEY,
  contest_id	  VARCHAR2(32)          NOT NULL,
  data_key        VARCHAR2(100 CHAR)    NOT NULL,
  data_value      VARCHAR2(500 CHAR)    NOT NULL,
  data_type       VARCHAR2(50 CHAR)     NOT NULL,
  position_order     SMALLINT,
  CONSTRAINT fk_cr_contest_id FOREIGN KEY (contest_id) 
             REFERENCES ovc_contest (id)
);
