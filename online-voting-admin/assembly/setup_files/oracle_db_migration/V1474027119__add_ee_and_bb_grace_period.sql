ALTER TABLE ovc_election_event ADD grace_period NUMBER(38,0);
ALTER TABLE ovc_election_event MODIFY (grace_period NOT NULL);

ALTER TABLE ovc_ballot_box ADD grace_period NUMBER(38,0);
ALTER TABLE ovc_ballot_box MODIFY (grace_period NOT NULL);


