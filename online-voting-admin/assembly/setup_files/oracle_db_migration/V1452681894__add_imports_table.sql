CREATE TABLE ovc_import (
  id                 VARCHAR2(32)       PRIMARY KEY,
  election_event_ids  CLOB,
  name           VARCHAR2(257 CHAR)  NOT NULL,
  content            CLOB,
  created_date       timestamp          NOT NULL,
  last_modified_date timestamp          NOT NULL,
  status             SMALLINT           NOT NULL,
  import_type        VARCHAR2(20 CHAR)   NOT NULL,
  log                CLOB
);
