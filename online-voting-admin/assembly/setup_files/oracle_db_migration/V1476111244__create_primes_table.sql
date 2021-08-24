CREATE TABLE ovc_representation (
  id                 NUMBER    PRIMARY KEY
);

CREATE TABLE ovc_election_representation (
  election_event_id  VARCHAR2(32)    NOT NULL,
  representation_id  NUMBER          NOT NULL,
  option_id          VARCHAR2(32)    NOT NULL,
  PRIMARY KEY (election_event_id, representation_id),
  CONSTRAINT fk_er_election_event_id FOREIGN KEY (election_event_id) 
             REFERENCES ovc_election_event (id),
  CONSTRAINT fk_er_representation_id FOREIGN KEY (representation_id) 
             REFERENCES ovc_representation (id)
);
