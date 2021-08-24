COMMENT ON TABLE OVC_ADMINISTRATION_AUTHORITY IS 'Holds the administration authority basic fields';
COMMENT ON COLUMN OVC_ADMINISTRATION_AUTHORITY.ID IS 'The primary key of the table';
COMMENT ON COLUMN OVC_ADMINISTRATION_AUTHORITY.TENANT_ID IS 'The tenant id';
COMMENT ON COLUMN OVC_ADMINISTRATION_AUTHORITY.TITLE IS 'The title of the administration authority board';
COMMENT ON COLUMN OVC_ADMINISTRATION_AUTHORITY.ALIAS IS 'The alias of the administration authority board';
COMMENT ON COLUMN OVC_ADMINISTRATION_AUTHORITY.DESCRIPTION IS 'The description of the administration authority board';
COMMENT ON COLUMN OVC_ADMINISTRATION_AUTHORITY.CREATED_DATE IS 'The creation date of administration authority board';
COMMENT ON COLUMN OVC_ADMINISTRATION_AUTHORITY.LAST_MODIFIED_DATE IS 'The modification date of administration authority board';
COMMENT ON COLUMN OVC_ADMINISTRATION_AUTHORITY.STATUS IS 'The status of the administration authority board';
COMMENT ON COLUMN OVC_ADMINISTRATION_AUTHORITY.MINIMUM_THRESHOLD IS 'The minimum number of members which are necessary to participate in the election process';

COMMENT ON TABLE OVC_ADMIN_BOARD_MEMBER IS 'Holds the administration board member names';
COMMENT ON COLUMN OVC_ADMIN_BOARD_MEMBER.ID IS 'The primary key of the table';
COMMENT ON COLUMN OVC_ADMIN_BOARD_MEMBER.ADMINISTRATION_AUTHORITY_ID IS 'The administration authority entity which is related';
COMMENT ON COLUMN OVC_ADMIN_BOARD_MEMBER.NAME IS 'The member full name';
COMMENT ON COLUMN OVC_ADMIN_BOARD_MEMBER.POSITION_ORDER IS 'The position in the list with the other names';

COMMENT ON TABLE OVC_ATTRIBUTE IS 'Holds the questions of referendums and also is acting as extra attribute holder';
COMMENT ON COLUMN OVC_ATTRIBUTE.ID IS 'The primary key of the table';
COMMENT ON COLUMN OVC_ATTRIBUTE.ATTRIBUTE_TYPE IS 'The type of attribute gives extra information about the question or answer';
COMMENT ON COLUMN OVC_ATTRIBUTE.TEXT IS 'The text of question or helpfull text for the attribute';
COMMENT ON COLUMN OVC_ATTRIBUTE.CORRECTNESS IS 'Indicates if this attribute is taken place to validation in voting process';
COMMENT ON COLUMN OVC_ATTRIBUTE.CREATED_DATE IS 'The creation date of the attribute';
COMMENT ON COLUMN OVC_ATTRIBUTE.LAST_MODIFIED_DATE IS 'Modification date of the attribute';
COMMENT ON COLUMN OVC_ATTRIBUTE.POSITION_ORDER IS 'The position of the question in relation to the other';
COMMENT ON COLUMN OVC_ATTRIBUTE.ALIAS IS 'The alias of the question';

COMMENT ON TABLE OVC_BALLOT IS 'Holds the basic fields of ballot';
COMMENT ON COLUMN OVC_BALLOT.ID IS 'The primary key of the table';
COMMENT ON COLUMN OVC_BALLOT.ELECTION_EVENT_ID IS 'The election event entity that it is related';
COMMENT ON COLUMN OVC_BALLOT.TITLE IS 'The title of the ballot';
COMMENT ON COLUMN OVC_BALLOT.ALIAS IS 'The alias of the ballot';
COMMENT ON COLUMN OVC_BALLOT.DESCRIPTION IS 'The description of the ballot';
COMMENT ON COLUMN OVC_BALLOT.CREATED_DATE IS 'The creation date of the ballot';
COMMENT ON COLUMN OVC_BALLOT.LAST_MODIFIED_DATE IS 'The modification date of the ballot';
COMMENT ON COLUMN OVC_BALLOT.STATUS IS 'The status of the ballot';

COMMENT ON TABLE OVC_BALLOT_BOX IS 'Holds the basic fields of ballot box';
COMMENT ON COLUMN OVC_BALLOT_BOX.ID IS 'The primary key of the table';
COMMENT ON COLUMN OVC_BALLOT_BOX.ELECTION_EVENT_ID IS 'The election event entity that it is related';
COMMENT ON COLUMN OVC_BALLOT_BOX.BALLOT_ID IS 'The ballot entity that it is related';
COMMENT ON COLUMN OVC_BALLOT_BOX.ELECTORAL_AUTHORITY_ID IS 'The electoral authority entity that it is related';
COMMENT ON COLUMN OVC_BALLOT_BOX.TITLE IS 'The title of the ballot box';
COMMENT ON COLUMN OVC_BALLOT_BOX.ALIAS IS 'The alias of the ballot box';
COMMENT ON COLUMN OVC_BALLOT_BOX.DESCRIPTION IS 'The description of the ballot box';
COMMENT ON COLUMN OVC_BALLOT_BOX.DATE_FROM IS 'The date that ballot box opens';
COMMENT ON COLUMN OVC_BALLOT_BOX.DATE_TO IS 'The date that ballot box close';
COMMENT ON COLUMN OVC_BALLOT_BOX.CREATED_DATE IS 'The creation date of the ballot box';
COMMENT ON COLUMN OVC_BALLOT_BOX.LAST_MODIFIED_DATE IS 'The modification date of the ballot box';
COMMENT ON COLUMN OVC_BALLOT_BOX.STATUS IS 'The status of the ballot box';
COMMENT ON COLUMN OVC_BALLOT_BOX.TIME_ZONE IS 'The timezone of the ballot box';

COMMENT ON TABLE OVC_CONTEST IS 'Holds the basic fields of any type of contest';
COMMENT ON COLUMN OVC_CONTEST.ID IS 'The primary key of the table';
COMMENT ON COLUMN OVC_CONTEST.ELECTION_EVENT_ID IS 'The election event entity that it is related';
COMMENT ON COLUMN OVC_CONTEST.TITLE IS 'The title of the contest';
COMMENT ON COLUMN OVC_CONTEST.ALIAS IS 'The alias of the contest';
COMMENT ON COLUMN OVC_CONTEST.DESCRIPTION IS 'The description of the contest';
COMMENT ON COLUMN OVC_CONTEST.CREATED_DATE IS 'The creation date of the contest';
COMMENT ON COLUMN OVC_CONTEST.LAST_MODIFIED_DATE IS 'The modification date of the contest';
COMMENT ON COLUMN OVC_CONTEST.CONTEST_TYPE IS 'The type of the contest';
COMMENT ON COLUMN OVC_CONTEST.STATUS IS 'The status of the contest';
COMMENT ON COLUMN OVC_CONTEST.EXPLANATION_TEXT IS 'The explanation text of the contest';
COMMENT ON COLUMN OVC_CONTEST.NUMBER_OF_SEATS IS 'The number of seats of the election results for this contest';
COMMENT ON COLUMN OVC_CONTEST.IMPLICIT_BLANK IS 'The flag that indicates if this contest has blank';
COMMENT ON COLUMN OVC_CONTEST.IMPLICIT_BLANK_TEXT IS 'The text which should appear in the blank choice';
COMMENT ON COLUMN OVC_CONTEST.IMPLICIT_BLANK_ID IS 'External Id to track imlicit blank choice';

COMMENT ON TABLE OVC_CONTESTS_BALLOTS IS 'Holds the relation between contests and ballots';
COMMENT ON COLUMN OVC_CONTESTS_BALLOTS.CONTEST_ID IS 'The contest id';
COMMENT ON COLUMN OVC_CONTESTS_BALLOTS.BALLOT_ID IS 'The ballot id';
COMMENT ON COLUMN OVC_CONTESTS_BALLOTS.CONTEST_ORDER IS 'The position that the contest appears in the ballot';

COMMENT ON TABLE OVC_CONTEST_DEFAULT_RULE IS 'Holds the default rules of a contest. It is design in a general way so it could hold any type key value pair';
COMMENT ON COLUMN OVC_CONTEST_DEFAULT_RULE.ID IS 'The primary key of the table';
COMMENT ON COLUMN OVC_CONTEST_DEFAULT_RULE.DATA_KEY IS 'The key of the rule';
COMMENT ON COLUMN OVC_CONTEST_DEFAULT_RULE.DATA_VALUE IS 'The value of the rule';
COMMENT ON COLUMN OVC_CONTEST_DEFAULT_RULE.DATA_TYPE IS 'The type of the rule';
COMMENT ON COLUMN OVC_CONTEST_DEFAULT_RULE.CONTEST_TYPE IS 'The contest type';
COMMENT ON COLUMN OVC_CONTEST_DEFAULT_RULE.PARENT_RULE_ID IS 'The contest type';

COMMENT ON TABLE OVC_CONTEST_RULE IS 'Holds the rules of a contest. It is design in a general way so it could hold any type key value pair';
COMMENT ON COLUMN OVC_CONTEST_RULE.ID IS 'The primary key of the table';
COMMENT ON COLUMN OVC_CONTEST_RULE.CONTEST_ID IS 'The contest entity that it is related';
COMMENT ON COLUMN OVC_CONTEST_RULE.DATA_KEY IS 'The identifier key of the rule';
COMMENT ON COLUMN OVC_CONTEST_RULE.DATA_VALUE IS 'The value of the rule';
COMMENT ON COLUMN OVC_CONTEST_RULE.POSITION_ORDER IS 'The position of the rule in relation to other';

COMMENT ON TABLE OVC_CONTEST_TRANSLATION IS 'Holds the translation of any kind of contest';
COMMENT ON COLUMN OVC_CONTEST_TRANSLATION.ID IS 'The primary key of the table';
COMMENT ON COLUMN OVC_CONTEST_TRANSLATION.CONTEST_ID IS 'The contest entity that it is related';
COMMENT ON COLUMN OVC_CONTEST_TRANSLATION.OBJECT_ID IS 'The entity id that the traslation is related';
COMMENT ON COLUMN OVC_CONTEST_TRANSLATION.TRANSLATION_KEY IS 'The identifier key of the translation';
COMMENT ON COLUMN OVC_CONTEST_TRANSLATION.TRANSLATION_VALUE IS 'The translated value';
COMMENT ON COLUMN OVC_CONTEST_TRANSLATION.LOCALE_TAG IS 'The locale for the translated text';

COMMENT ON TABLE OVC_ELECTION_EVENT IS 'Holds the basic fields of election event';
COMMENT ON COLUMN OVC_ELECTION_EVENT.ID IS 'The primary key of the table';
COMMENT ON COLUMN OVC_ELECTION_EVENT.TENANT_ID IS 'The tenant entity that this election event is related';
COMMENT ON COLUMN OVC_ELECTION_EVENT.SETTINGS_ID IS 'The settings entity that this election event is related';
COMMENT ON COLUMN OVC_ELECTION_EVENT.TITLE IS 'The title of the election event';
COMMENT ON COLUMN OVC_ELECTION_EVENT.ALIAS IS 'The alias of the election event';
COMMENT ON COLUMN OVC_ELECTION_EVENT.DESCRIPTION IS 'The description of the election event';
COMMENT ON COLUMN OVC_ELECTION_EVENT.DATE_FROM IS 'The date that election event starts';
COMMENT ON COLUMN OVC_ELECTION_EVENT.DATE_TO IS 'The date that election event ends';
COMMENT ON COLUMN OVC_ELECTION_EVENT.CREATED_DATE IS 'The creation date of the election event';
COMMENT ON COLUMN OVC_ELECTION_EVENT.LAST_MODIFIED_DATE IS 'The modification date of the election event';
COMMENT ON COLUMN OVC_ELECTION_EVENT.STATUS IS 'The modification date of the election event';
COMMENT ON COLUMN OVC_ELECTION_EVENT.ADMINISTRATION_AUTHORITY_ID IS 'The administration authority relate entity';
COMMENT ON COLUMN OVC_ELECTION_EVENT.TIME_ZONE IS 'The timezone of the election event time';

COMMENT ON TABLE OVC_ELECTION_EVENT_COUNTERS IS 'Holds record counters for every entity related to the election event and the election event itself';
COMMENT ON COLUMN OVC_ELECTION_EVENT_COUNTERS.ID IS 'The primary key of the table';
COMMENT ON COLUMN OVC_ELECTION_EVENT_COUNTERS.ELECTION_EVENT_ID IS 'The related election event entity';
COMMENT ON COLUMN OVC_ELECTION_EVENT_COUNTERS.BALLOTS_COUNT IS 'The count of the ballots for this election event';
COMMENT ON COLUMN OVC_ELECTION_EVENT_COUNTERS.BALLOT_BOXES_COUNT IS 'The count of the ballot boxes for this election event';
COMMENT ON COLUMN OVC_ELECTION_EVENT_COUNTERS.VOTATIONS_COUNT IS 'The count of the contests for this election event';
COMMENT ON COLUMN OVC_ELECTION_EVENT_COUNTERS.VOTING_CARD_SETS_COUNT IS 'The count of the voting card sets for this election event';
COMMENT ON COLUMN OVC_ELECTION_EVENT_COUNTERS.VOTING_CARDS_COUNT IS 'The count of the voting cards for this election event';
COMMENT ON COLUMN OVC_ELECTION_EVENT_COUNTERS.ELECTION_AUTHORITIES_COUNT IS 'The count of the electoral authorities for this election event';
COMMENT ON COLUMN OVC_ELECTION_EVENT_COUNTERS.REPORTS_COUNT IS 'The count of the reports for this election event';

COMMENT ON TABLE OVC_ELECTION_EVENT_SETTINGS IS 'Holds the settings of election events';
COMMENT ON COLUMN OVC_ELECTION_EVENT_SETTINGS.ID IS 'The primary key of the table';
COMMENT ON COLUMN OVC_ELECTION_EVENT_SETTINGS.ENCRYPTION_PARAMETER_P IS 'The encryption of parameter P';
COMMENT ON COLUMN OVC_ELECTION_EVENT_SETTINGS.ENCRYPTION_PARAMETER_Q IS 'The encryption of parameter Q';
COMMENT ON COLUMN OVC_ELECTION_EVENT_SETTINGS.ENCRYPTION_PARAMETER_G IS 'The encryption of parameter G';
COMMENT ON COLUMN OVC_ELECTION_EVENT_SETTINGS.CERTIFICATES_VALIDITY_PERIOD IS 'The time that the certificate is valid';
COMMENT ON COLUMN OVC_ELECTION_EVENT_SETTINGS.CHALLENGE_LENGTH IS 'The challenge length';
COMMENT ON COLUMN OVC_ELECTION_EVENT_SETTINGS.CHALLENGE_RESP_EXPIRATION_TIME IS 'The challenge length';
COMMENT ON COLUMN OVC_ELECTION_EVENT_SETTINGS.AUTH_TOKEN_EXPIRATION_TIME IS 'Authorization token expiration time';
COMMENT ON COLUMN OVC_ELECTION_EVENT_SETTINGS.NUMBER_VOTES_PER_VOTING_CARD IS 'Number of votes per voting card';
COMMENT ON COLUMN OVC_ELECTION_EVENT_SETTINGS.NUMBER_VOTES_PER_AUTH_TOKEN IS 'Number of votes per authorization token';
COMMENT ON COLUMN OVC_ELECTION_EVENT_SETTINGS.MAXIMUM_NUMBER_OF_ATTEMPTS IS 'Maximum number of attemts';
COMMENT ON COLUMN OVC_ELECTION_EVENT_SETTINGS.PRIME_NUMBERS IS 'The prime numbers to use in contests';
COMMENT ON COLUMN OVC_ELECTION_EVENT_SETTINGS.SUPPORTED_TRANSL_LOCALES IS 'The supported translation locales';

COMMENT ON TABLE OVC_ELECTION_EVENT_TRANSLATION IS 'Holds the translation of election events';
COMMENT ON COLUMN OVC_ELECTION_EVENT_TRANSLATION.ID IS 'The primary key of the table';
COMMENT ON COLUMN OVC_ELECTION_EVENT_TRANSLATION.BUSINESS_OBJECT_ID IS 'The entity id that the translation is related';
COMMENT ON COLUMN OVC_ELECTION_EVENT_TRANSLATION.DATA_KEY IS 'The identifier key of the election event translation';
COMMENT ON COLUMN OVC_ELECTION_EVENT_TRANSLATION.LOCALE IS 'The locale of the translated text';

COMMENT ON TABLE OVC_ELECTORAL_AUTHORITY IS 'Holds the electoral authority basic fields';
COMMENT ON COLUMN OVC_ELECTORAL_AUTHORITY.ID IS 'The primary key of the table';
COMMENT ON COLUMN OVC_ELECTORAL_AUTHORITY.ELECTION_EVENT_ID IS 'The election event entity that it is related';
COMMENT ON COLUMN OVC_ELECTORAL_AUTHORITY.TITLE IS 'The title of the electoral authority';
COMMENT ON COLUMN OVC_ELECTORAL_AUTHORITY.ALIAS IS 'The alias of the electoral authority';
COMMENT ON COLUMN OVC_ELECTORAL_AUTHORITY.DESCRIPTION IS 'The description of the electoral authority';
COMMENT ON COLUMN OVC_ELECTORAL_AUTHORITY.CREATED_DATE IS 'The cretion date of the electoral authority';
COMMENT ON COLUMN OVC_ELECTORAL_AUTHORITY.LAST_MODIFIED_DATE IS 'The modification date of the electoral authority';
COMMENT ON COLUMN OVC_ELECTORAL_AUTHORITY.STATUS IS 'The status of the electoral authority';
COMMENT ON COLUMN OVC_ELECTORAL_AUTHORITY.MINIMUM_THRESHOLD IS 'The status of the electoral authority';

COMMENT ON TABLE OVC_ELECTORAL_BOARD_MEMBER IS 'Holds the electoral board member names';
COMMENT ON COLUMN OVC_ELECTORAL_BOARD_MEMBER.ID IS 'The primary key of the table';
COMMENT ON COLUMN OVC_ELECTORAL_BOARD_MEMBER.ELECTORAL_AUTHORITY_ID IS 'The electoral authoriy entity that the member is related';
COMMENT ON COLUMN OVC_ELECTORAL_BOARD_MEMBER.NAME IS 'The name of the member of the electoral board';
COMMENT ON COLUMN OVC_ELECTORAL_BOARD_MEMBER.POSITION_ORDER IS 'The name of the member of the electoral board';

COMMENT ON TABLE OVC_GENERAL_SETTINGS IS 'Holds the settings of the system';
COMMENT ON COLUMN OVC_GENERAL_SETTINGS.ID IS 'The primary key of the table';
COMMENT ON COLUMN OVC_GENERAL_SETTINGS.DEFAULT_ENC_PARAMETER_P IS 'The default encryption parameter P';
COMMENT ON COLUMN OVC_GENERAL_SETTINGS.DEFAULT_ENC_PARAM_Q IS 'The default encryption parameter Q';
COMMENT ON COLUMN OVC_GENERAL_SETTINGS.DEFAULT_ENC_PARAM_G IS 'The default encryption parameter G';
COMMENT ON COLUMN OVC_GENERAL_SETTINGS.DEFAULT_CRT_VALIDITY_PERIOD IS 'The default time that certificate is valid';
COMMENT ON COLUMN OVC_GENERAL_SETTINGS.DEFAULT_CHALLENGE_LENGTH IS 'The default challenge legth';
COMMENT ON COLUMN OVC_GENERAL_SETTINGS.DEFAULT_CHALLENGE_RES_EXP_TIME IS 'The default challenge response expiration time';
COMMENT ON COLUMN OVC_GENERAL_SETTINGS.DEFAULT_AUTH_TOKEN_EXP_TIME IS 'The default authorization token expiration time';
COMMENT ON COLUMN OVC_GENERAL_SETTINGS.DEFAULT_NUM_VOTES_PER_VOT_CARD IS 'The default number of votes per voting card';
COMMENT ON COLUMN OVC_GENERAL_SETTINGS.DEFAULT_NUM_VOT_PER_AUTH_TOKEN IS 'The default number of votes per authentication token';
COMMENT ON COLUMN OVC_GENERAL_SETTINGS.DEFAULT_MAX_NUM_OF_ATTEMPTS IS 'The default maximum number of attempts';
COMMENT ON COLUMN OVC_GENERAL_SETTINGS.DEFAULT_TRANSLATION_LOCALE IS 'The default translation locale';
COMMENT ON COLUMN OVC_GENERAL_SETTINGS.DEFAULT_PRIME_NUMBERS IS 'The default prime numbers';
COMMENT ON COLUMN OVC_GENERAL_SETTINGS.USE_DEFAULT_DATA IS 'The flag to indicate if default data will be created on every new election event';
COMMENT ON COLUMN OVC_GENERAL_SETTINGS.EXPORT_ONLY_LOCKED IS 'The flag to indicate if in the export process only the locked entities will participate';
COMMENT ON COLUMN OVC_GENERAL_SETTINGS.VM_CONTEXT_URL IS 'The url for voting material context';
COMMENT ON COLUMN OVC_GENERAL_SETTINGS.VM_CREDENTIALS_PATH IS 'The url for voting material credentials';
COMMENT ON COLUMN OVC_GENERAL_SETTINGS.VW_CONTEXT_URL IS 'The url for voting workflow context';
COMMENT ON COLUMN OVC_GENERAL_SETTINGS.VW_INFORMATIONS_PATH IS 'The url for voting workflow informations';
COMMENT ON COLUMN OVC_GENERAL_SETTINGS.DEF_SUPPORTED_TRANSL_LOCALES IS 'The default supported locales for translations';

COMMENT ON TABLE OVC_IMPORT IS 'Holds records of attemts to import data into the system';
COMMENT ON COLUMN OVC_IMPORT.ID IS 'The primary key of the table';
COMMENT ON COLUMN OVC_IMPORT.ELECTION_EVENT_IDS IS 'The election events which were created with this import';
COMMENT ON COLUMN OVC_IMPORT.NAME IS 'The name of imported file';
COMMENT ON COLUMN OVC_IMPORT.CONTENT IS 'The payload of the file';
COMMENT ON COLUMN OVC_IMPORT.CREATED_DATE IS 'The date that import happened';
COMMENT ON COLUMN OVC_IMPORT.LAST_MODIFIED_DATE IS 'The last modified date that import happened';
COMMENT ON COLUMN OVC_IMPORT.STATUS IS 'The status of the attempt to import';
COMMENT ON COLUMN OVC_IMPORT.IMPORT_TYPE IS 'The type of import such as what type is the file and so';
COMMENT ON COLUMN OVC_IMPORT.LOG IS 'The log created with the attempt to log';

COMMENT ON TABLE OVC_OPTION IS 'Holds the anwsers of questions for the referendum';
COMMENT ON COLUMN OVC_OPTION.ID IS 'The primary key of the table';
COMMENT ON COLUMN OVC_OPTION.TEXT IS 'The answer text';
COMMENT ON COLUMN OVC_OPTION.REPRESENTATION IS 'Flag to indicate that this referendum answer will be used to validation to the voting process';
COMMENT ON COLUMN OVC_OPTION.CREATED_DATE IS 'The creation date of the referendum answer';
COMMENT ON COLUMN OVC_OPTION.LAST_MODIFIED_DATE IS 'The modification date of the referendum answer';
COMMENT ON COLUMN OVC_OPTION.POSITION_ORDER IS 'The position of the anwser in the answer list';
COMMENT ON COLUMN OVC_OPTION.IMPLICIT IS 'The flag that indicates of the answer is representation of the blank';
COMMENT ON COLUMN OVC_OPTION.ALIAS IS 'The alias of the answer';

COMMENT ON TABLE OVC_OPTIONS_ATTRIBUTES IS 'Holds the relation between questions an answers and other attributes which characterized questions';
COMMENT ON COLUMN OVC_OPTIONS_ATTRIBUTES.OPTION_ID IS 'The primary key of the table';
COMMENT ON COLUMN OVC_OPTIONS_ATTRIBUTES.ATTRIBUTE_ID IS 'The question id';
COMMENT ON COLUMN OVC_OPTIONS_ATTRIBUTES.CONTEST_ID IS 'The contest id';
COMMENT ON COLUMN OVC_OPTIONS_ATTRIBUTES.OPTION_SET IS 'Extra information of the prefilled type of question. E.g Yes/No';

COMMENT ON TABLE OVC_PERMISSION IS 'Holds the type of permission for the users';
COMMENT ON COLUMN OVC_PERMISSION.ID IS 'The primary key of the table';
COMMENT ON COLUMN OVC_PERMISSION.NAME IS 'The name of the system permission';

COMMENT ON TABLE OVC_PROP_REPRESENATION IS 'Holds the basic fields of proportional representation open list type of contest';
COMMENT ON COLUMN OVC_PROP_REPRESENATION.ID IS 'The primary key of the table';
COMMENT ON COLUMN OVC_PROP_REPRESENATION.POSITION_ORDER IS 'The position of the open list among other lists';
COMMENT ON COLUMN OVC_PROP_REPRESENATION.CONTEST_ID IS 'The related contest entity';
COMMENT ON COLUMN OVC_PROP_REPRESENATION.IS_BLANK IS 'Flag to indicate the open list';

COMMENT ON TABLE OVC_PROP_REPRES_DATA IS 'Holds other informations about proportional representation list type of contest';
COMMENT ON COLUMN OVC_PROP_REPRES_DATA.ID IS 'The primary key of the table';
COMMENT ON COLUMN OVC_PROP_REPRES_DATA.PROP_REPRESENATION_ID IS 'The open list id ';
COMMENT ON COLUMN OVC_PROP_REPRES_DATA.DATA_KEY IS 'The identifier key for the extra information';
COMMENT ON COLUMN OVC_PROP_REPRES_DATA.DATA_VALUE IS 'The value for the open list';
COMMENT ON COLUMN OVC_PROP_REPRES_DATA.DATA_TYPE IS 'The data type of the extra information';
COMMENT ON COLUMN OVC_PROP_REPRES_DATA.POSITION_ORDER IS 'The position of the data among other';

COMMENT ON TABLE OVC_PROP_REP_CANDIDATE IS 'Holds the basic fields of proportional representation candidates';
COMMENT ON COLUMN OVC_PROP_REP_CANDIDATE.ID IS 'The primary key of the table';
COMMENT ON COLUMN OVC_PROP_REP_CANDIDATE.PROP_REPRESENATION_ID IS 'The related open list this candidate belongs';
COMMENT ON COLUMN OVC_PROP_REP_CANDIDATE.POSITION_ORDER IS 'The position of the candidate in the candidate list';
COMMENT ON COLUMN OVC_PROP_REP_CANDIDATE.IS_BLANK IS 'Flag to indicate if this candidate represents the blank option';

COMMENT ON TABLE OVC_PROP_REP_CAND_DATA IS 'Holds other informations about proportional representation list candidate';
COMMENT ON COLUMN OVC_PROP_REP_CAND_DATA.ID IS 'The primary key of the table';
COMMENT ON COLUMN OVC_PROP_REP_CAND_DATA.PROP_REP_CANDIDATE_ID IS 'The candidate id related to this extra data';
COMMENT ON COLUMN OVC_PROP_REP_CAND_DATA.DATA_KEY IS 'The identifier key for this candidate';
COMMENT ON COLUMN OVC_PROP_REP_CAND_DATA.DATA_VALUE IS 'The value of candidate extra info';

COMMENT ON TABLE OVC_ROLE IS 'Holds the roles of users';
COMMENT ON COLUMN OVC_ROLE.ID IS 'The primary key of the table';
COMMENT ON COLUMN OVC_ROLE.NAME IS 'The name of the role';

COMMENT ON TABLE OVC_ROLE_PERMISSIONS IS 'Holds the permissions roles';
COMMENT ON COLUMN OVC_ROLE_PERMISSIONS.ROLE_ID IS 'The primary key of the table';
COMMENT ON COLUMN OVC_ROLE_PERMISSIONS.PERMISSION_ID IS 'The permission that it is related to the role';

COMMENT ON TABLE OVC_TENANT IS 'Holds the basic information about tenants';
COMMENT ON COLUMN OVC_TENANT.ID IS 'The primary key of the table';
COMMENT ON COLUMN OVC_TENANT.NAME IS 'The tenant name';

COMMENT ON TABLE OVC_USER IS 'Holds the basic information about user';
COMMENT ON COLUMN OVC_USER.ID IS 'The primary key of the table';
COMMENT ON COLUMN OVC_USER.USERNAME IS 'The username';
COMMENT ON COLUMN OVC_USER.PASSWORD IS 'The password';
COMMENT ON COLUMN OVC_USER.FIRST_NAME IS 'The first name';
COMMENT ON COLUMN OVC_USER.LAST_NAME IS 'The last name';
COMMENT ON COLUMN OVC_USER.EMAIL IS 'The email';
COMMENT ON COLUMN OVC_USER.CREATED_DATE IS 'The creation date of the user';
COMMENT ON COLUMN OVC_USER.MODIFIED_DATE IS 'The modification date of the user';
COMMENT ON COLUMN OVC_USER.ENABLED IS 'If the user is enabled';
COMMENT ON COLUMN OVC_USER.SALT IS 'Salt for the password';

COMMENT ON TABLE OVC_USER_ROLES IS 'Holds the relation of user roles';
COMMENT ON COLUMN OVC_USER_ROLES.USER_ID IS 'The related user id';
COMMENT ON COLUMN OVC_USER_ROLES.ROLE_ID IS 'The related role id';

COMMENT ON TABLE OVC_VOTING_CARD_SET IS 'Holds the basic information about voting card sets';
COMMENT ON COLUMN OVC_VOTING_CARD_SET.ID IS 'The primary key of the table';
COMMENT ON COLUMN OVC_VOTING_CARD_SET.ELECTION_EVENT_ID IS 'The related election event entity';
COMMENT ON COLUMN OVC_VOTING_CARD_SET.BALLOT_BOX_ID IS 'The related ballot box entity';
COMMENT ON COLUMN OVC_VOTING_CARD_SET.TITLE IS 'The voting card set title';
COMMENT ON COLUMN OVC_VOTING_CARD_SET.ALIAS IS 'The voting card set alias';
COMMENT ON COLUMN OVC_VOTING_CARD_SET.DESCRIPTION IS 'The voting card set description';
COMMENT ON COLUMN OVC_VOTING_CARD_SET.REQUESTED_VOTING_CARDS_NUMBER IS 'The voting cards number of this voting card set';
COMMENT ON COLUMN OVC_VOTING_CARD_SET.CREATED_DATE IS 'The creation date of the voting card set';
COMMENT ON COLUMN OVC_VOTING_CARD_SET.LAST_MODIFIED_DATE IS 'The modification date of the voting card set';
COMMENT ON COLUMN OVC_VOTING_CARD_SET.STATUS IS 'The status of the voting card set';
