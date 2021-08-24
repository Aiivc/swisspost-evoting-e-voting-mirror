CREATE TABLE ovc_contest_default_rule (
  id              VARCHAR2(32)          PRIMARY KEY,
  data_key        VARCHAR2(100 CHAR)    NOT NULL,
  data_value      VARCHAR2(500 CHAR)    NOT NULL,
  data_type       VARCHAR2(50 CHAR)     NOT NULL,
  contest_type       SMALLINT         NOT NULL,
  parent_rule_id	  VARCHAR2(32)
);
