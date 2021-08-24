CREATE SEQUENCE seq
	START WITH     1
	INCREMENT BY   1
	NOCACHE
	NOCYCLE; 
 
UPDATE ovc_contests_ballots c3
SET c3.contest_order =  seq.nextval - 1 +
	(SELECT (SELECT max(c2.contest_order) 
			 FROM ovc_contests_ballots c2 
			 WHERE c2.ballot_id=c1.ballot_id) + rownum 
	 FROM ovc_contests_ballots c1 
	 WHERE c1.ballot_id=c3.ballot_id AND c1.contest_id=c3.contest_id) 
WHERE c3.contest_order is NULL;

DROP sequence seq;