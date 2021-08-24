-- Sets admin user properties as per requirements in SV-5102
UPDATE OVC_USER SET FIRST_NAME='System', LAST_NAME='Administrator', ROLE_ID = '1' WHERE ID = '0000000001';

-- Removes Blocker user
DELETE FROM OVC_USER_ROLES WHERE USER_ID = '0000000002';
DELETE FROM OVC_USER WHERE ID = '0000000002';