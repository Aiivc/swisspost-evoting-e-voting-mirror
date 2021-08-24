CREATE TABLE ovc_user (
  id              VARCHAR2(32)      PRIMARY KEY,
  username        VARCHAR2(254)     NOT NULL,
  password        VARCHAR2(32)      NOT NULL,
  first_name      VARCHAR2(100)		NOT NULL,
  last_name       VARCHAR2(100)		NOT NULL,
  email           VARCHAR2(254)     NOT NULL,
  created_date    timestamp         NOT NULL,
  modified_date   timestamp         NOT NULL,
  enabled         boolean           NOT NULL
);

CREATE TABLE ovc_role (
  id              VARCHAR2(32)      PRIMARY KEY,
  name            VARCHAR2(20)      NOT NULL
);

CREATE TABLE ovc_permission (
  id              VARCHAR2(32)      PRIMARY KEY,
  name            VARCHAR2(20)      NOT NULL
);

CREATE TABLE ovc_user_roles (
  user_id              VARCHAR2(32),
  role_id              VARCHAR2(32),
  PRIMARY KEY (user_id, role_id),
  CONSTRAINT fk_ur_user_id FOREIGN KEY (user_id) 
             REFERENCES ovc_user (id),
  CONSTRAINT fk_ur_role_id FOREIGN KEY (role_id) 
             REFERENCES ovc_role (id)
);

CREATE TABLE ovc_role_permissions (
  role_id              VARCHAR2(32),
  permission_id        VARCHAR2(32),
  PRIMARY KEY (role_id, permission_id),
  CONSTRAINT fk_rp_role_id FOREIGN KEY (role_id) 
             REFERENCES ovc_role (id),
   CONSTRAINT fk_rp_permission_id FOREIGN KEY (permission_id) 
 		 	 REFERENCES ovc_permission (id)
);

CREATE TABLE ovc_test (
  id              VARCHAR2(32)      PRIMARY KEY,
  name            VARCHAR2(20)      NOT NULL
);