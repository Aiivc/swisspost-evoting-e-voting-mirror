ALTER TABLE ovc_general_settings ADD export_only_locked INT;
UPDATE OVC_GENERAL_SETTINGS SET export_only_locked=1 WHERE id='0';
