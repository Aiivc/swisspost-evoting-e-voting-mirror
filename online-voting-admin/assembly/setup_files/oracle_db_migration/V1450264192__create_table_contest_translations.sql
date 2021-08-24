CREATE TABLE ovc_contest_translation (
  id                 VARCHAR2(32)         PRIMARY KEY,
  contest_id    	 VARCHAR2(32),
  object_id   		 VARCHAR2(32)         NOT NULL,
  translation_key    VARCHAR2(100 CHAR)   NOT NULL,
  translation_value  CLOB			      NOT NULL,
  locale_tag         VARCHAR2(20 CHAR)	  NOT NULL,
  CONSTRAINT fk_ct_contest_id FOREIGN KEY (contest_id) 
             REFERENCES ovc_contest (id)
);
