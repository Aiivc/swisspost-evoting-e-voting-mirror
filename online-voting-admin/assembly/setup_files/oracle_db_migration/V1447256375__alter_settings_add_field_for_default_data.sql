ALTER TABLE ovc_general_settings ADD use_default_data INT;
UPDATE OVC_GENERAL_SETTINGS SET use_default_data=1 WHERE id='0';
