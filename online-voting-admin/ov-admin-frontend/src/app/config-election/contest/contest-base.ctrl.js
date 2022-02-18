/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
/* jshint maxstatements:70 */

module.exports = function (
	$scope,
	$timeout,
	$q,
	$stateParams,
	Contest,
	ElectionEvent,
	contestService,
	helpers,
	translationService,
	i18nService,
	contestConstants,
) {
	'use strict';

	var _ = require('lodash');

	//Constants
	$scope.contestConstants = contestConstants;

	//Contest related data
	$scope.contestTypes = contestService.getContestTypes();
	$scope.contestType = $stateParams.contestType;
	$scope.contestStrings = $scope.contestTypes[$stateParams.contestType].strings;
	$scope.creating = !$stateParams.contest || $stateParams.contest === 'new';
	$scope.newContestPlaceholder =
		$scope.contestTypes[$stateParams.contestType].strings[
			'contest.new.placeholder.title'
			];
	$scope.data = [];
	$scope.form = {};

	//UI vars
	$scope.isLoading = false;
	$scope.updatedBadge = 0;
	$scope.addFromListButtonEnabled = false;
	$scope.tabs = {
		selectedIndex: 0,
	};
	$scope.localData = {
		alliances: [],
		parentColumns: [],
		childrenColumns: [],
	};
	$scope.currentLocale = 0;
	$scope.currentNavTab = 'nav_tab_' + 0;

	/**
	 * The information used in scope data[0] represents the information
	 * about the contest itself.
	 *
	 * The indexes greater than zero handles the information of the contest
	 * regarding the translations for each available locale.
	 *
	 * It is necessary later on in the backend for updating the contest
	 * properly
	 *
	 */

	/**
	 * Get locales by election event id
	 * @return {object} ElectionEvent locales object.
	 */
	var getLocales = function () {
		return ElectionEvent.getLocales({
			electionEventId: $stateParams.electionEventId,
		});
	};

	initialize();

	/**
	 * Initialize controller
	 * Creation or edition of a contest
	 */
	function initialize() {
		if ($scope.creating) {
			var emptyEntity = {
				status: translationService.gettext('New'),
				template: $scope.contestTypes[$stateParams.contestType].resourceParam,
				typeText:
					$scope.contestTypes[$stateParams.contestType].strings[
						'contest.type.title'
						],
			};

			$scope.data.push(emptyEntity);

			$scope.data[0].attributes = [];
			$scope.data[0].questions = [];

			if ($stateParams.contestType === contestConstants.LC) {
				$scope.data[0].fullBlank = true;
			} else if ($stateParams.contestType === contestConstants.OPTIONS) {
				$scope.data[0].fullBlank = false;
			}

			$scope.localData.parentColumns[0] =
				contestConstants[$stateParams.contestType].parent.COLUMNS;
			$scope.localData.childrenColumns[0] =
				contestConstants[$stateParams.contestType].children.COLUMNS;

			if ($stateParams.contestType === contestConstants.LC) {
				$scope.localData.modeContest =
					contestConstants.LISTS_AND_CANDIATES_MODES;
			}
		} else {
			getLocales().$promise.then(function (data) {
				$scope.defaultContentLocale = data.defaultContentLocale;
				$scope.supportedContentLocales = data.supportedContentLocales;
				getContest();
			});
		}
	}

	function getSelectedMode() {
		if ($scope.data[0].questions.length === 2) {
			return contestConstants.MODE_LC;
		} else {
			if (
				_.find($scope.data[0].questions, {
					alias: contestConstants.TEXT_LIST_ONLY,
				})
			) {
				return contestConstants.MODE_LIST_ONLY;
			} else if (
				_.find($scope.data[0].questions, {
					alias: contestConstants.TEXT_CANDIDATE_ONLY,
				})
			) {
				return contestConstants.MODE_CANDIDATE_ONLY;
			}
		}
	}

	$scope.updateQuestionsRefs = function (data, localData) {
		var refs;
		var result = _.reduce(
			data,
			function (accum, entity, index) {
				refs = _.reduce(
					entity.questions,
					function (acc, question) {
						acc[question.alias] = question;
						return acc;
					},
					{},
				);
				accum.push(refs);

				return accum;
			},
			[],
		);

		localData.questionsRefs = result;
	};

	function createExtraDataTypes() {
		var parentAttribute =
			contestConstants[$stateParams.contestType].parent.TYPE;
		var childAttribute =
			contestConstants[$stateParams.contestType].children.TYPE;

		$scope.data[0].extraDataTypes = {};
		$scope.data[0].extraDataTypes[parentAttribute] =
			$scope.localData.parentColumns[0];
		$scope.data[0].extraDataTypes[childAttribute] =
			$scope.localData.childrenColumns[0];
	}

	function parseEntityExtraDataTypes(entity, parentAttribute, childAttribute) {
		_.each(entity.extraDataTypes[parentAttribute], function (
			extraDataType,
			index,
		) {
			if (extraDataType.name === '') {
				extraDataType.name =
					contestConstants[$stateParams.contestType].parent.COLUMNS[index].name;
			}
		});

		_.each(entity.extraDataTypes[childAttribute], function (
			extraDataType,
			index,
		) {
			if (extraDataType.name === '') {
				extraDataType.name =
					contestConstants[$stateParams.contestType].children.COLUMNS[
						index
						].name;
			}
		});

		$scope.localData.parentColumns.push(entity.extraDataTypes[parentAttribute]);
		$scope.localData.childrenColumns.push(
			entity.extraDataTypes[childAttribute],
		);
	}

	function parseExtraDataValues() {
		var emptyExtraDataValue = contestConstants.EMPTY_ATTRIBUTE_EXTRA_DATA_VALUE;

		$scope.localData.parentColumns.length = 0;
		$scope.localData.childrenColumns.length = 0;
		var parentAttribute =
			contestConstants[$stateParams.contestType].parent.TYPE;
		var childAttribute =
			contestConstants[$stateParams.contestType].children.TYPE;

		_.each($scope.data, function (entity) {
			parseEntityExtraDataTypes(entity, parentAttribute, childAttribute);

			_.each(entity.attributes, function (attribute) {
				attribute.attributeExtraDataValues = _.reduce(
					$scope.localData.parentColumns[0],
					function (accum, col, i) {
						if (attribute.attributeExtraDataValues[i]) {
							accum.push(attribute.attributeExtraDataValues[i]);
						} else {
							accum.push(angular.copy(emptyExtraDataValue));
						}
						return accum;
					},
					[],
				);

				_.each(attribute.children, function (child) {
					child.attributeExtraDataValues = _.reduce(
						$scope.localData.childrenColumns[0],
						function (accum, col, i) {
							if (child.attributeExtraDataValues[i]) {
								accum.push(child.attributeExtraDataValues[i]);
							} else {
								accum.push(angular.copy(emptyExtraDataValue));
							}
							return accum;
						},
						[],
					);
				});
			});
		});
	}

	/**
	 * Process Entity
	 * @action button
	 */
	function processEntity(entity) {
		$scope.data.length = 0;

		//TODO: Quito esto para poder hacer edit luego hay que descomentarlo NACHO/ALBERT!!
		/*if (entity.template !== contestTypes[$stateParams.contestType].resourceType) {
					helpers.navigation.goBack('contest-list', {
							electionEventId: $stateParams.electionEventId
					});
					helpers.toast.show(translationService.getString('Incorrect contest type.'));
					return false;
			}*/

		// Backend needs the contest base data dublicated in translations
		$scope.data.push(entity);
		$scope.data[0].locale = $scope.defaultContentLocale;
		$scope.data[0].status = entity.status;

		if ($stateParams.contestType === contestConstants.LC) {
			$scope.localData.modeContest = contestConstants.LISTS_AND_CANDIATES_MODES;
			$scope.localData.selectedMode = getSelectedMode();
		}

		if (typeof $scope.data[0].fullBlank === 'string') {
			$scope.data[0].fullBlank = $scope.data[0].fullBlank === 'true';
		}

		_.each($scope.data[0].attributes, function (attribute) {
			attribute.oldAlias = attribute.alias;

			_.each(attribute.children, function (child) {
				child.oldAlias = child.alias;
			});
		});

		parseAlliances();

		_.each($scope.data[0].questions, function (question) {
			if (typeof question.writeIn === 'string') {
				question.writeIn = question.writeIn === 'true';
			}

			if (entity.template === contestConstants.OPTIONS) {
				question.allowImplicit = question.min === '0';
			}
		});

		//Process all translations for having better printing
		_.each(entity.translations, function (translation) {
			translation.alias = angular.copy($scope.data[0].alias);
			translation.template = angular.copy($scope.data[0].template);
			$scope.data.push(translation);
		});

		delete $scope.data[0].translations;

		$scope.updateQuestionsRefs($scope.data, $scope.localData);

		parseExtraDataValues();

		return true;
	}

	/**
	 * Get contest from REST
	 * @return {object} data - The contest information
	 */
	var getContest = function () {
		$scope.isLoadingContestData = true;
		Contest.get(
			{
				electionEventId: $stateParams.electionEventId,
				contestType:
				$scope.contestTypes[$stateParams.contestType].resourceParam,
				key: 'id',
				value: $stateParams.contest,
			},
			function (data) {
				$scope.isLoadingContestData = false;
				if (data.entities && processEntity(data.entities[0])) {
					helpers.navigation.saveStateData({
						contest: data.entities[0].resourceId,
					});
					checkBallotListButton();
					// Set form to pristine, cause angular-material sucks
					$timeout(function () {
						if ($scope.aform) {
							$scope.aform.$setPristine();
							if ($scope.candidatesForm) {
								$scope.candidatesForm.setPristine();
							}
						}
					}, 0);
				}
			},
		);
	};

	/**
	 * Get ballots from REST
	 * @return {object} data - The ballots information
	 */
	var checkBallotListButton = function () {
		Contest.getBallots(
			{
				electionEventId: $stateParams.electionEventId,
				excludedBallotIds: _.map($scope.data[0].boundBallots, 'resourceId'),
			},
			function (data) {
				$scope.addFromListButtonEnabled = data.entities.length > 0;
			},
		);
	};

	/*NOT USING (candidate dialog controller)*/
	$scope.getPlaceholder = function (
		columnName,
		isTranslation,
		translatedValue,
		itemIndex,
	) {
		if (isTranslation) {
			return translatedValue
				? translatedValue + (itemIndex > 0 ? '...' : '')
				: '';
		} else {
			return translationService.gettext('Add') + ' ' + columnName;
		}
	};

	/**
	 * Add ballots from list
	 * @action button
	 */
	$scope.addBallotsFromList = function (ev) {
		helpers.modal
			.show({
				templateUrl: 'app/templates/bindingsDialog.html',
				scope: $scope,
				clickOutsideToClose: true,
				escapeToClose: true,
				preserveScope: true,
				targetEvent: ev,
				controller: ballotListController,
			})
			.then(function (boundBallots) {
				if (boundBallots.length > 0) {
					$scope.aform.$setDirty();
					$scope.data[0].boundBallots = _.union(
						$scope.data[0].boundBallots,
						boundBallots,
					);
					checkBallotListButton();
				}
			});
	};

	/**
	 * Ballot list controller for bindingsDialog
	 * @controller
	 */
	function ballotListController($scope) {
		$scope.entity = {
			parentTitle:
				$scope.contestTypes[$stateParams.contestType].strings[
					'contest.type.title.plural'
					],
			bindingTitle: translationService.gettext('Ballot'),
		};
		$scope.cancel = function () {
			helpers.modal.cancel();
		};
		$scope.add = function (boundBallots) {
			helpers.modal.hide(boundBallots);
		};
		$scope.listView = {
			resource: Contest.getBallots,
			filters: {
				electionEventId: $stateParams.electionEventId,
				excludedBallotIds: _.map($scope.data[0].boundBallots, 'resourceId'),
			},
			columns: [
				{
					name: 'title',
					header: translationService.gettext('Title'),
				},
				{
					name: 'alias',
					header: translationService.gettext('Alias'),
				},
				{
					name: 'status',
					header: translationService.gettext('Status'),
					template: '<span>{{item.status | translate}}</span>',
				},
			],
			skipNavigation: true,
		};
	}

	/**
	 * Remove/unbind ballot from a list for the contest
	 * @action button
	 */
	$scope.unbind = function (item, collection) {
		_.remove(collection, item);
		checkBallotListButton();
		$scope.aform.$setDirty();
	};

	/* NOT USING*/
	$scope.getMaxCandidatesLength = function () {
		var maxLength = 0;
		_.each($scope.data[0].attributes, function (list) {
			maxLength =
				list.children.length > maxLength ? list.candidates.length : maxLength;
		});
		return maxLength;
	};

	/* NOT USING*/
	$scope.getTitle = function () {
		var title = $scope.data[0].title.trim();
		return title.length > 0 ? title : translationService.gettext('(No title)');
	};

	/**
	 * Lock the contest via update REST
	 *
	 */
	function lockContest(idsToLock) {
		Contest.update(
			{
				electionEventId: $stateParams.electionEventId,
				key: 'lock',
			},
			{
				idsToLock: idsToLock,
			},
			function () {
				getContest();
				helpers.toast.show(
					$scope.contestTypes[$stateParams.contestType].strings[
						'contest.locked'
						],
				);
			},
			function (err) {
				if (err.data.errors) {
					if (err.data.numberOfEntitiesNotFound > 0) {
						helpers.navigation.goBack('contest-list', {
							electionEventId: $stateParams.electionEventId,
						});
						helpers.toast.simple(
							$scope.contestTypes[$stateParams.contestType].strings[
								'contest.no.longer.exists'
								],
							translationService.gettext('OK'),
						);
					} else if (err.data.numberOfEntitiesNotReady > 0) {
						helpers.toast.simple(
							$scope.contestTypes[$stateParams.contestType].strings[
								'contest.lock.failed'
								],
							translationService.gettext('OK'),
						);
					} else {
						helpers.toast.show(
							$scope.contestTypes[$stateParams.contestType].strings[
								'contest.lock.error'
								],
						);
					}
				}
			},
		);
	}

	function updateOptionsChoices() {
		var choices = _.reduce(
			$scope.data[0].attributes,
			function (acc, attr) {
				if (attr.children) {
					if (!acc[attr.alias]) {
						acc[attr.alias] = [];
					}
					_.each(attr.children, function (child) {
						acc[attr.alias].push(child.alias);
					});
				}
				return acc;
			},
			{},
		);

		var question;
		_.each(choices, function (values, key) {
			question = _.find($scope.data[0].questions, {alias: key});
			if (question) {
				question.choices = values;
			}
		});
	}

	function updateLCChoices() {
		var choices = _.reduce(
			$scope.data[0].attributes,
			function (acc, attr) {
				acc.parent.push(attr.alias);
				if (attr.children) {
					_.each(attr.children, function (child) {
						acc.child.push(child.alias);
					});
				}
				return acc;
			},
			{parent: [], child: []},
		);

		var listsQuestion = _.find($scope.data[0].questions, {
			alias: contestConstants.TEXT_LIST_ONLY,
		});

		if (listsQuestion) {
			listsQuestion.choices = choices.parent;
		}

		var candidatesQuestion = _.find($scope.data[0].questions, {
			alias: contestConstants.TEXT_CANDIDATE_ONLY,
		});

		if (candidatesQuestion) {
			candidatesQuestion.choices = choices.child;
		}
	}

	function updateChoices() {
		switch ($stateParams.contestType) {
			case contestConstants.OPTIONS:
				updateOptionsChoices();
				break;
			case contestConstants.LC:
				updateLCChoices();
				break;
		}
	}

	function updateQuestions() {
		if ($stateParams.contestType === contestConstants.OPTIONS) {
			var relatedQuestion;
			var emptyQuestion = {
				max: 1,
				min: 0,
				accumulation: 1,
				writeIn: false,
				choices: [],
				blankText: '',
				fusions: [],
			};

			_.each($scope.data[0].attributes, function (attr) {
				relatedQuestion = _.find($scope.data[0].questions, {
					alias: attr.alias,
				});
				if (!relatedQuestion) {
					emptyQuestion.alias = attr.alias;
					$scope.data[0].questions.push(angular.copy(emptyQuestion));
				}
			});

			_.each($scope.data[0].questions, function (question, key) {
				question.min = 1;
				if (typeof question.allowImplicit === 'boolean') {
					question.min = question.allowImplicit ? 0 : 1;
					delete question.allowImplicit;
				}

				if (question.min === 1 && question.blankText === '') {
					question.blankText = 'Blank';
				}
			});
		} else if ($stateParams.contestType === contestConstants.LC) {
			if ($scope.localData.selectedMode === contestConstants.MODE_LIST_ONLY) {
				_.each($scope.data, function (entity) {
					_.remove(entity.questions, {
						alias: contestConstants.TEXT_CANDIDATE_ONLY,
					});
				});
			}

			if (
				$scope.localData.selectedMode === contestConstants.MODE_CANDIDATE_ONLY
			) {
				_.each($scope.data, function (entity) {
					_.remove(entity.questions, {
						alias: contestConstants.TEXT_LIST_ONLY,
					});
				});
			}

			if (
				$scope.localData.selectedMode ===
				contestConstants.MODE_CANDIDATE_ONLY ||
				$scope.localData.selectedMode === contestConstants.MODE_LC
			) {
				var candidateQuestion = _.find($scope.data[0].questions, {
					alias: contestConstants.TEXT_CANDIDATE_ONLY,
				});
				candidateQuestion.fusions = getAlliances();
			}
		}
	}

	function clearHelperData() {
		_.each($scope.data, function (entity) {
			_.each(entity.attributes, function (attr) {
				delete attr.oldAlias;
				delete attr.expanded;
				if (attr.id && attr.id.indexOf('local_') > -1) {
					delete attr.id;
				}

				_.each(attr.children, function (child) {
					delete child.oldAlias;
					if (child.id && child.id.indexOf('local_') > -1) {
						delete child.id;
					}
				});
			});
		});
	}

	function getAliasByAttrId(attrId) {
		var child, alias;
		_.each($scope.data[0].attributes, function (attr) {
			child = _.find(attr.children, {id: attrId});
			if (child) {
				alias = child.alias;

			}
		});
		return alias;
	}

	function getAttrIdByAlias(alias) {
		var child, attrId;
		_.each($scope.data[0].attributes, function (attr) {
			child = _.find(attr.children, {alias: alias});
			if (child) {
				attrId = child.id;

			}
		});
		return attrId;
	}

	function parseAlliances() {
		var candidateQuestion = _.find($scope.data[0].questions, {
			alias: contestConstants.TEXT_CANDIDATE_ONLY,
		});

		if (candidateQuestion) {
			$scope.localData.alliances = _.map(candidateQuestion.fusions, function (
				group,
			) {
				return _.map(group, function (alias) {
					return getAttrIdByAlias(alias);
				});
			});
		}
	}

	function getAlliances() {
		return _.map($scope.localData.alliances, function (group) {
			return _.map(group, function (attrId) {
				return getAliasByAttrId(attrId);
			});
		});
	}

	/**
	 * Check if the config is correct according of the rules min < max && accumulation < max
	 * @return true/false {boolean}
	 */
	var isMinGreaterThanMax = function (config, cumul) {
		if (!config || parseInt(config.min) > parseInt(config.max)) {
			helpers.toast.simple(
				translationService.gettext(
					'This Contest can not be saved. Please input the Minimum choices required for this contest.',
				),
				translationService.gettext('OK'),
			);
			return true;
		}

		return false;
	};

	var isAccumGreaterThanMax = function (config, cumul) {
		if (!config || parseInt(config.accumulation) > parseInt(config.max)) {
			helpers.toast.simple(
				translationService.gettext(
					'This Contest can not be saved. Please input the Maximum number of times that the same candidate can be chosen for this contest.',
				),
				translationService.gettext('OK'),
			);
			return true;
		}

		return false;
	};

	/**
	 * Check switch the mode if the min < max
	 * @return isInvalid {boolean}
	 */
	function isInvalidConfig() {
		var isInvalid = false,
			candidatesConfig,
			listsConfig;

		if ($stateParams.contestType === contestConstants.LC) {
			candidatesConfig =
				$scope.localData.questionsRefs[0][contestConstants.TEXT_CANDIDATE_ONLY];
			listsConfig =
				$scope.localData.questionsRefs[0][contestConstants.TEXT_LIST_ONLY];

			if (
				$scope.localData.selectedMode === contestConstants.MODE_CANDIDATE_ONLY
			) {
				isInvalid =
					isMinGreaterThanMax(candidatesConfig) ||
					isAccumGreaterThanMax(candidatesConfig);
			} else if (
				$scope.localData.selectedMode === contestConstants.MODE_LIST_ONLY
			) {
				isInvalid = isMinGreaterThanMax(listsConfig);
			} else if ($scope.localData.selectedMode === contestConstants.MODE_LC) {
				isInvalid =
					isMinGreaterThanMax(listsConfig) ||
					isMinGreaterThanMax(candidatesConfig) ||
					isAccumGreaterThanMax(candidatesConfig);
			}
		}
		// For Options contest type
		// no need to validate config, as it is set by default

		return isInvalid;
	}

	/**
	 * Update the contest via REST
	 *
	 */
	function updateContest(lock) {
		if (isInvalidConfig()) {
			$scope.isLoading = false;
			return;
		}

		updateQuestions();

		updateChoices();

		clearHelperData();

		var updateRequest = angular.copy($scope.data[0]);
		updateRequest.boundBallotIds = _.map(
			$scope.data[0].boundBallots,
			'resourceId',
		);
		delete updateRequest.boundBallots;
		delete updateRequest.locale;
		updateRequest.translations = [];

		//Put translations inside object translations in the json
		_.each($scope.data, function (entity, key) {
			updateRequest.translations.push(entity);
		});

		Contest.update(
			{
				electionEventId: $stateParams.electionEventId,
				contestType:
				$scope.contestTypes[$stateParams.contestType].resourceParam,
				key: 'id',
				value: $stateParams.contest,
			},
			updateRequest,
			function (data) {
				$scope.isLoading = false;

				if (lock) {
					if (checkAttributesAndChildrenRules()) {
						processEntity(data.entities[0]);
						checkBallotListButton();
						//$scope.tabs.selectedIndex = 0;
						helpers.toast.simple(
							$scope.contestTypes[$stateParams.contestType].strings[
								'contest.cannot.lock.validation.error'
								],
							translationService.gettext('OK'),
						);
					} else {
						lockContest(lock);
					}
				} else {
					processEntity(data.entities[0]);
					checkBallotListButton();
					helpers.toast.show(
						$scope.contestTypes[$stateParams.contestType].strings[
							'contest.update.success'
							],
					);
				}
				$timeout(function () {
					$scope.aform.$setPristine();
					if ($scope.candidatesForm) {
						$scope.candidatesForm.setPristine();
					}
				}, 0);
			},
			function (err) {
				$scope.isLoading = false;
				if (err.data.errors) {
					angular.forEach(err.data.errors, function (value) {
						if (value.code === 'entity.not.found') {
							$scope.aform.$setPristine();
							if ($scope.candidatesForm) {
								$scope.candidatesForm.setPristine();
							}
							helpers.toast.simple(
								$scope.contestTypes[$stateParams.contestType].strings[
									'contest.no.longer.exists'
									],
								translationService.gettext('OK'),
							);
							helpers.navigation.goBack('contest-list', {
								electionEventId: $stateParams.electionEventId,
							});
						} else if (
							value.code === 'contest.question.or.choice.has.invalid.id'
						) {
							getContest();
						} else if (
							$scope.contestTypes[$stateParams.contestType].strings[
								err.data.errors[0].code
								]
						) {
							helpers.toast.show(
								$scope.contestTypes[$stateParams.contestType].strings[
									err.data.errors[0].code
									],
							);
							getContest();
						} else {
							if (htmlTagsError(err.data.errors) >= 0) {
								helpers.toast.show(
									translationService.gettext('No HTML tags allowed.'),
								);
							} else {
								helpers.toast.show(
									$scope.contestTypes[$stateParams.contestType].strings[
										'contest.save.failed'
										],
								);
							}
							$scope.$broadcast('errorFound');
						}
					});
				}
			},
		);
	}

	/**
	 * Check if the minimum is correct according of the attributes
	 * @return true/false {boolean}
	 */
	var isAttributesMinRule = function () {
		if (!$scope.localData.questionsRefs[0][contestConstants.TEXT_LIST_ONLY]) {
			return true;
		}

		var configLists =
			$scope.localData.questionsRefs[0][contestConstants.TEXT_LIST_ONLY];

		return $scope.data[0].attributes.length < parseInt(configLists.min);
	};

	/**
	 * Check if the minimum is correct according of the children
	 * @return true/false {boolean}
	 */
	var isChildrenMinRule = function () {
		if (
			!$scope.localData.questionsRefs[0][contestConstants.TEXT_CANDIDATE_ONLY]
		) {
			return true;
		}

		//If write-in are selected then don't need the check function (user story SV-3620)
		if (
			$scope.localData.questionsRefs[0][contestConstants.TEXT_CANDIDATE_ONLY]
				.writeIn === true
		) {
			return false;
		} else {
			var configCanidates =
				$scope.localData.questionsRefs[0][contestConstants.TEXT_CANDIDATE_ONLY];

			var totalCandidates = _.reduce(
				$scope.data[0].attributes,
				function (result, value, key) {
					return (
						value.children.length * parseInt(configCanidates.accumulation) +
						result
					);
				},
				0,
			);

			return totalCandidates < parseInt(configCanidates.min);
		}
	};

	/**
	 * Check if the number of questions and childs are correct in options before lock
	 * @return timesFound {boolean}
	 */
	var areOptionRulesCorrect = function () {
		if ($scope.data[0].attributes.length === 0) {
			return true;
		}
		var isInvalid = _.reduce(
			$scope.localData.questionsRefs[0],
			function (found, question) {
				var childrenLength = _.find($scope.data[0].attributes, {
					alias: question.alias,
				}).children.length;
				if (childrenLength < parseInt(question.min)) {
					return true;
				}
				return found;
			},
			false,
		);

		return isInvalid;
	};

	/**
	 * Check if the minimum is correct according of the attributes and children information before lock
	 * @return invalidCheck {boolean}
	 */
	var checkAttributesAndChildrenRules = function () {
		var invalidCheck = false;

		if ($stateParams.contestType === contestConstants.LC) {
			if ($scope.data[0].attributes.length !== 0) {
				if (
					$scope.localData.selectedMode === contestConstants.MODE_CANDIDATE_ONLY
				) {
					invalidCheck = isChildrenMinRule();
				} else if (
					$scope.localData.selectedMode === contestConstants.MODE_LIST_ONLY
				) {
					invalidCheck = isAttributesMinRule();
				} else if ($scope.localData.selectedMode === contestConstants.MODE_LC) {
					invalidCheck = isAttributesMinRule() || isChildrenMinRule();
				}
			} else {
				invalidCheck = true;
			}
		} else if ($stateParams.contestType === contestConstants.OPTIONS) {
			invalidCheck = areOptionRulesCorrect();
		}

		return invalidCheck;
	};

	/**
	 * Save all the information a contest
	 * @action button
	 */
	$scope.save = function () {
		var tempQuestions;
		var resultForbid = null;

		$scope.start = new Date().getTime();

		$scope.isLoading = true;

		$scope.errors = {};

		if ($scope.aform.$valid) {
			if ($scope.creating) {
				if (isInvalidConfig()) {
					$scope.isLoading = false;
					helpers.toast.simple(
						translationService.gettext(
							'This Contest can not be saved. Please make sure the minimum required is smaller than the maximum permitted.',
						),
						translationService.gettext('OK'),
					);
					return;
				}

				updateQuestions();

				updateChoices();

				clearHelperData();

				createExtraDataTypes();

				parseExtraDataValues();

				$scope.newContest = new Contest($scope.data[0]);

				$scope.newContest
					.$save({
						electionEventId: $stateParams.electionEventId,
					})
					.then(
						function (data) {
							$scope.isLoading = false;

							helpers.toast.show(
								$scope.contestTypes[$stateParams.contestType].strings[
									'contest.save.success'
									],
							);
							$scope.aform.$dirty = false;
							helpers.navigation.goTo('contest-edit', {
								electionEventId: data.electionEventId,
								contestType: $stateParams.contestType,
								contest: data.id,
							});
						},
						function (err) {
							console.log(err);
							$scope.isLoading = false;
							if (htmlTagsError(err.data.errors) >= 0) {
								helpers.toast.show(
									translationService.gettext('No HTML tags allowed.'),
								);
							} else {
								helpers.toast.show(
									$scope.contestTypes[$stateParams.contestType].strings[
										'contest.save.failed'
										],
								);
							}
							$scope.$broadcast('errorFound');
						},
					);
			} else {
				updateContest();
			}
		} else {
			var delay = $scope.tabs.selectedIndex > 0 ? 300 : 0;
			$scope.isLoading = false;
			$scope.tabs.selectedIndex = 0;
			$timeout(function () {
				$scope.$broadcast('errorFound');

				$scope.expandParents();
			}, delay);
		}
	};

	$scope.expandParents = function () {
		_.each($scope.data[0].attributes, function (attr) {
			attr.expanded = true;
		});
	};

	/**
	 * Change all the values of the questions depending on the implicit checkbox
	 * @action button
	 */
	$scope.toggleImplicit = function (questionIndex, toggleValue) {
		_.each($scope.data, function (entity) {
			entity.questions[questionIndex].implicitOption.implicit = toggleValue;
		});
	};

	/**
	 * Delete the contest
	 * @action button
	 */
	$scope.delete = function (event) {
		var idsToRemove = [$scope.data[0].resourceId];
		Contest.hasBindings(
			{
				electionEventId: $stateParams.electionEventId,
				idsToRemove: idsToRemove,
			},
			function (data) {
				var warningMessage =
					$scope.contestTypes[$stateParams.contestType].strings[
						'contest.delete.warning'
						];
				if (data.hasBindings) {
					var bindingsWaring =
						$scope.contestTypes[$stateParams.contestType].strings[
							'contest.delete.binding.warning'
							];
					warningMessage =
						$scope.contestTypes[$stateParams.contestType].strings[
							'contest.delete.warning.confirm'
							];
					//warningMessage = [bindingsWaring, warningMessage].join(' ');
				}
				var confirm = helpers.modal.confirm(
					$scope.contestTypes[$stateParams.contestType].strings[
						'contest.delete.warning.title'
						],
					warningMessage,
					event,
				);
				helpers.modal.show(confirm).then(
					function () {
						var idsToRemove = [$scope.data[0].resourceId];
						contestService
							.remove($stateParams.electionEventId, idsToRemove)
							.then(
								function () {
									$scope.aform.$setPristine();
									helpers.toast.show(
										$scope.contestTypes[$stateParams.contestType].strings[
											'contest.delete.success'
											],
									);
									helpers.navigation.goBack('contest-list', {
										electionEventId: $stateParams.electionEventId,
									});
								},
								function (err) {
									if (err.data.errors) {
										if (
											$scope.contestTypes[$stateParams.contestType].strings[
												err.data.errors[0].code
												]
										) {
											helpers.toast.show(
												$scope.contestTypes[$stateParams.contestType].strings[
													err.data.errors[0].code
													],
											);
											getContest();
										} else {
											helpers.toast.show(
												$scope.contestTypes[$stateParams.contestType].strings[
													'contest.delete.error'
													],
											);
										}
									}
								},
							);
					},
					function () {
						// do nothing
					},
				);
			},
		);
	};

	/**
	 * Lock the contest
	 * @action button
	 */
	$scope.lock = function (event) {
		var idsToLock = [$scope.data[0].resourceId];
		var delay = $scope.tabs.selectedIndex > 0 ? 100 : 0;
		if ($scope.aform.$valid) {
			if ($scope.aform.$dirty) {
				var confirm = helpers.modal.custom(
					translationService.gettext('Unsaved Changes'),
					$scope.contestTypes[$stateParams.contestType].strings[
						'contest.lock.confirmation'
						],
					translationService.gettext('Save and lock'),
					event,
				);
				helpers.modal.show(confirm).then(
					function () {
						updateContest(idsToLock);
					},
					function () {
						// do nothing
					},
				);
			} else {
				updateContest(idsToLock);
			}
		} else {
			$scope.tabs.selectedIndex = 0;
			$timeout(function () {
				$scope.$broadcast('errorFound');
			}, delay);
		}
	};

	/**
	 * Bind information to ov-toolbar component
	 * @object
	 */
	$scope.bindingsList = {
		title:
			$scope.contestTypes[$stateParams.contestType].strings[
				'contest.type.title.plural'
				],
		href: helpers.breadcrumb.parentLink('contest-list'),
	};

	/**
	 * Find tags errors
	 * @return {object}
	 */
	function htmlTagsError(errorsArray) {
		return _.findIndex(errorsArray, function (item) {
			return _.includes(item.code, 'htmlTags');
		});
	}

	/**
	 * Returns the index of tab selected
	 * @return {scope}
	 */
	$scope.onTabSelected = function (selection, event) {
		$scope.currentLocale = selection;
	};
};
