ALTER TABLE ovc_contests_ballots DROP CONSTRAINT fk_cb_contest_id;
ALTER TABLE ovc_contests_ballots ADD CONSTRAINT fk_cb_contest_id FOREIGN KEY (contest_id)
REFERENCES ovc_contest (id) ON DELETE CASCADE;