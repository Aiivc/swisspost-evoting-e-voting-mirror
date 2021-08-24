ALTER TABLE ovc_general_settings ADD vm_context_url VARCHAR2(500 CHAR);
ALTER TABLE ovc_general_settings ADD vm_credentials_path VARCHAR2(500 CHAR);
ALTER TABLE ovc_general_settings ADD vw_context_url VARCHAR2(500 CHAR);
ALTER TABLE ovc_general_settings ADD vw_informations_path VARCHAR2(500 CHAR);
UPDATE OVC_GENERAL_SETTINGS SET vm_context_url='http://127.0.0.1:8080/vm-ws-rest' WHERE id='0';
UPDATE OVC_GENERAL_SETTINGS SET vm_credentials_path='/informations' WHERE id='0';
UPDATE OVC_GENERAL_SETTINGS SET vw_context_url='http://127.0.0.1:8080/vw-ws-rest' WHERE id='0';
UPDATE OVC_GENERAL_SETTINGS SET vw_informations_path='/informations' WHERE id='0';
