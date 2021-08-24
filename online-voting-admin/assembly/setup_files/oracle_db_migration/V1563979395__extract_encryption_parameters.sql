-- create a new table with the encryption parameters
CREATE TABLE ovc_encryption_parameters (
  id                 					VARCHAR2(32)    PRIMARY KEY,
  encryption_parameter_p				CLOB,
  encryption_parameter_q				CLOB,
  encryption_parameter_g				CLOB
);

-- add reference to the encryption_parameters to the election event
ALTER TABLE ovc_election_event ADD encryption_parameters_id VARCHAR2(32);

ALTER TABLE ovc_election_event 
ADD CONSTRAINT FK_EE_ENCRYPTION_PARAMETERS_ID FOREIGN KEY (encryption_parameters_id)
REFERENCES ovc_encryption_parameters (id) ENABLE;

-- remove the old values
ALTER TABLE ovc_election_event_settings DROP COLUMN encryption_parameter_p;
ALTER TABLE ovc_election_event_settings DROP COLUMN encryption_parameter_q;
ALTER TABLE ovc_election_event_settings DROP COLUMN encryption_parameter_g;

ALTER TABLE ovc_general_settings DROP COLUMN default_enc_parameter_p;
ALTER TABLE ovc_general_settings DROP COLUMN default_enc_param_q;
ALTER TABLE ovc_general_settings DROP COLUMN default_enc_param_g;

-- add encryption_parameters_id into the current ovc_representation and ovc_election_representation tables
ALTER TABLE ovc_representation ADD encryption_parameters_id VARCHAR2(32) NOT NULL;
ALTER TABLE ovc_election_representation ADD encryption_parameters_id VARCHAR2(32) NOT NULL;

-- add foreign key to ovc_encryption_parameters table
ALTER TABLE ovc_representation 
ADD CONSTRAINT FK_RE_ENCRYPTION_PARAMETERS_ID FOREIGN KEY (encryption_parameters_id)
REFERENCES ovc_encryption_parameters (id) ENABLE;

-- remove the fk from ovc_election_representation previous to modify the primary key
ALTER TABLE ovc_election_representation DROP CONSTRAINT fk_er_representation_id;

-- remove the pk from ovc_representation and create a new composite pk
ALTER TABLE ovc_representation DROP primary key;
ALTER TABLE ovc_representation 
ADD CONSTRAINT pk_representation_id_enc primary key (id, encryption_parameters_id);


-- recreate the foreign key from ovc_election_representation
ALTER TABLE ovc_election_representation 
ADD CONSTRAINT fk_er_representation_id FOREIGN KEY (representation_id, encryption_parameters_id)
REFERENCES ovc_representation (id, encryption_parameters_id) ENABLE;
