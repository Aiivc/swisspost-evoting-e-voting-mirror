/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
module.exports = function (translationService) {
	'use strict';

	return {
		MODE_LIST_ONLY: 1,
		MODE_CANDIDATE_ONLY: 2,
		MODE_LC: 3,
		TEXT_LIST_ONLY: 'lists',
		TEXT_CANDIDATE_ONLY: 'candidates',
		OPTIONS: 'options',
		LC: 'listsAndCandidates',

		options: {
			parent: {
				TYPE: 'questionType',
				COLUMNS: [
					{
						name: translationService.gettext('Text'),
						key: 'text',
					},
				],
			},
			children: {
				TYPE: 'answerType',
				COLUMNS: [
					{
						name: translationService.gettext('Text'),
						key: 'text',
					},
				],
			},
		},

		listsAndCandidates: {
			parent: {
				TYPE: 'listType',
				COLUMNS: [
					{
						name: translationService.gettext('Attribute 1'),
						key: 'attribute1',
					},
					{
						name: translationService.gettext('Attribute 2'),
						key: 'attribute2',
					},
					{
						name: translationService.gettext('Attribute 3'),
						key: 'attribute3',
					},
				],
			},
			children: {
				TYPE: 'candidateType',
				COLUMNS: [
					{
						name: translationService.gettext('Attribute 1'),
						key: 'attribute1',
					},
					{
						name: translationService.gettext('Attribute 2'),
						key: 'attribute2',
					},
					{
						name: translationService.gettext('Attribute 3'),
						key: 'attribute3',
					},
				],
			},
		},

		LISTS_AND_CANDIATES_MODES: [
			{type: 1, name: translationService.gettext('Vote for lists only')},
			{type: 2, name: translationService.gettext('Vote for candidates only')},
			{
				type: 3,
				name: translationService.gettext('Vote for lists and for candidates'),
			},
		],

		EMPTY_ATTRIBUTE_EXTRA_DATA_VALUE: {
			id: '',
			text: '',
		},
	};
};
