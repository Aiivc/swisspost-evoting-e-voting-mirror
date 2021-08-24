/** OVC_ATTRIBUTE */
ALTER TABLE OVC_ATTRIBUTE ADD (contest_id VARCHAR2(32) NOT NULL);
ALTER TABLE OVC_ATTRIBUTE ADD extra_data_type VARCHAR2(32) DEFAULT 'NONE' NOT NULL;
ALTER TABLE OVC_ATTRIBUTE DROP COLUMN attribute_type;
ALTER TABLE OVC_ATTRIBUTE DROP COLUMN text;
ALTER TABLE OVC_ATTRIBUTE MODIFY (alias VARCHAR2(50 CHAR) NOT NULL);
ALTER TABLE OVC_ATTRIBUTE MODIFY (correctness SMALLINT DEFAULT 0);

ALTER TABLE OVC_ATTRIBUTE ADD CONSTRAINT fk_attribute_contest
FOREIGN KEY (contest_id) REFERENCES OVC_CONTEST(id);

CREATE UNIQUE INDEX OVC_ATTRIBUTE_UK1 ON OVC_ATTRIBUTE (CONTEST_ID ,ALIAS);

/** OVC_OPTION */
ALTER TABLE OVC_OPTION DROP COLUMN position_order;
ALTER TABLE OVC_OPTION DROP COLUMN implicit;
ALTER TABLE OVC_OPTION DROP COLUMN text;
ALTER TABLE OVC_OPTION DROP COLUMN alias;
ALTER TABLE OVC_OPTION ADD attribute_id VARCHAR2(32) NOT NULL;
ALTER TABLE OVC_OPTION DROP COLUMN representation;

ALTER TABLE OVC_OPTION ADD CONSTRAINT fk_option_attribute FOREIGN KEY
  (attribute_id) REFERENCES OVC_ATTRIBUTE(id);

/** OVC_ATTRIBUTE_RELATION */
CREATE TABLE OVC_STRUCTURE_RELATION(

  attribute_id               VARCHAR2(32)          NOT NULL,
  related_attribute_id       VARCHAR2(32)          NOT NULL,

  CONSTRAINT pk_attributes PRIMARY KEY (attribute_id, related_attribute_id),

  CONSTRAINT fk_attribute_relation_attr1 FOREIGN KEY (attribute_id)
  REFERENCES ovc_attribute (id),

  CONSTRAINT fk_attribute_relation_attr2 FOREIGN KEY (related_attribute_id)
  REFERENCES ovc_attribute (id)

);

/** OVC_CONTEST_RULE -> EXTRA_DATA_TYPE */
DROP TABLE OVC_CONTEST_RULE;
CREATE TABLE OVC_EXTRA_DATA_TYPE_VALUE(

  id                         VARCHAR2(32)          PRIMARY KEY NOT NULL,
  contest_id                 VARCHAR2(32)          NOT NULL,
  type                       VARCHAR2(100 CHAR)    NOT NULL,
  value                      VARCHAR2(500 CHAR)    NOT NULL,
  position_order             SMALLINT,

  CONSTRAINT fk_contest_id FOREIGN KEY (contest_id)
  REFERENCES OVC_CONTEST (id),

  CONSTRAINT ovc_extra_data_type_value_uk1 UNIQUE (contest_id,type,value)

);

/** OVC_ATTRIBUTE_DATA */
CREATE TABLE OVC_ATTRIBUTE_DATA(

  id                         VARCHAR2(32)          PRIMARY KEY NOT NULL,
  attribute_id               VARCHAR2(32)          NOT NULL,
  extraDataTypeValue_id      VARCHAR2(32),
  value                      VARCHAR2(500 CHAR),

  CONSTRAINT pk_attribute_extra_data_type UNIQUE (attribute_id, extraDataTypeValue_id),

  CONSTRAINT fk_attribute_data_attribute FOREIGN KEY (attribute_id)
  REFERENCES OVC_ATTRIBUTE (id),

  CONSTRAINT fk_attr_data_extra_data_type FOREIGN KEY (extraDataTypeValue_id)
  REFERENCES OVC_EXTRA_DATA_TYPE_VALUE(id)

);

/** OVC_QUESTION */
CREATE TABLE OVC_QUESTION(

  id                         VARCHAR2(32)          PRIMARY KEY NOT NULL,
  max                        SMALLINT              NOT NULL,
  min                        SMALLINT              NOT NULL,
  accumulation               SMALLINT              NOT NULL,
  write_in                   SMALLINT              NOT NULL,
  attribute_id               VARCHAR2(32)          NOT NULL,
  blank_attribute_id         VARCHAR2(32)          NOT NULL,
  contest_id                 VARCHAR2(32)          NOT NULL,

  CONSTRAINT fk_question_attribute FOREIGN KEY (attribute_id)
  REFERENCES OVC_ATTRIBUTE (id),

  CONSTRAINT fk_question_blank_attribute FOREIGN KEY (blank_attribute_id)
  REFERENCES OVC_ATTRIBUTE (id),

  CONSTRAINT fk_question_contest FOREIGN KEY (contest_id)
  REFERENCES OVC_CONTEST (id),

  CONSTRAINT ovc_question_uk1 UNIQUE (attribute_id),

  CONSTRAINT ovc_question_blank_attr_uk1 UNIQUE (blank_attribute_id)

);

/** OVC_QUESTION_RELATION */
CREATE TABLE OVC_VOTING_RELATION(

  question_attr_id           VARCHAR2(32)          NOT NULL,
  attribute_id               VARCHAR2(32)          NOT NULL,

  CONSTRAINT pk_question_relation PRIMARY KEY (question_attr_id, attribute_id),

  CONSTRAINT fk_question_relation FOREIGN KEY (question_attr_id)
  REFERENCES ovc_attribute(id),

  CONSTRAINT fk_attribute_relation FOREIGN KEY (attribute_id)
  REFERENCES ovc_attribute(id)

);

/** OVC_CONTEST */
ALTER TABLE OVC_CONTEST DROP COLUMN number_of_seats;
ALTER TABLE OVC_CONTEST DROP COLUMN implicit_blank_text;
ALTER TABLE OVC_CONTEST DROP COLUMN contest_type;
ALTER TABLE OVC_CONTEST ADD(full_blank NUMBER(38,0));
ALTER TABLE OVC_CONTEST DROP COLUMN implicit_blank;
ALTER TABLE OVC_CONTEST ADD(template VARCHAR2(32));
ALTER TABLE OVC_CONTEST DROP COLUMN IMPLICIT_BLANK_ID;

DROP INDEX ELECTION_REPRESENTATION_UK1;

/** OVC_ELECTION_REPRESENTATION */
ALTER TABLE OVC_ELECTION_REPRESENTATION ADD CONSTRAINT fk_er_option FOREIGN KEY(option_id)
REFERENCES OVC_OPTION(id);

CREATE UNIQUE INDEX OVC_ER_UK1 ON OVC_ELECTION_REPRESENTATION (option_id);

/** OVC_OPTIONS_ATTRIBUTES */
DROP TABLE OVC_OPTIONS_ATTRIBUTES;