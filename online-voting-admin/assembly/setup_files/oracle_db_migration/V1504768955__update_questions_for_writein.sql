/** OVC_QUESTION WITH WRITE INS*/
ALTER TABLE OVC_QUESTION ADD write_in_attribute_id VARCHAR2(32) NOT NULL;
ALTER TABLE OVC_QUESTION ADD CONSTRAINT fk_question_write_in_attr FOREIGN KEY(write_in_attribute_id)
REFERENCES OVC_ATTRIBUTE (id);
ALTER TABLE OVC_QUESTION ADD CONSTRAINT ovc_question_write_in_attr_uk1 UNIQUE (write_in_attribute_id);