/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
module.exports = function (
	$scope,
	$timeout,
	$http,
	modal,
	toast,
	translationService,
	importService,
	Import,
	Upload,
) {
	'use strict';

	var _ = require('lodash');
	var saveAs = require('filesaver');

	$scope.listView = {
		resource: Import.get,
		filters: {},
		columns: [
			{
				name: 'name',
				header: translationService.gettext('Name'),
			},
			{
				name: 'log',
				header: translationService.gettext('Log'),
				noSorting: true,
				template:
					'<span><a href="javascript:" download="item.log"><span translate>Download</span></a></span>',
			},
			{
				name: 'status',
				header: translationService.gettext('Status'),
				template: '<span>{{item.status | importStatus | translate}}</span>',
			},
			{
				name: 'modificationDate',
				header: translationService.gettext('Details'),
				template:
					'<span><translate>Uploaded at</translate> {{item.modificationDate}}</span>',
			},
		],
	};

	$scope.newImport = function (ev) {
		modal
			.show({
				templateUrl: 'app/templates/importDialog.html',
				controller: importDialogController,
				clickOutsideToClose: false,
				escapeToClose: false,
				targetEvent: ev,
			})
			.then(function () {
				$scope.listView.dt.data.reload();
			});
	};

	function importDialogController($scope, modal) {
		$scope.progress = 0;
		$scope.progressBarMode = 'determinate';
		$scope.close = function () {
			modal.cancel();
		};

		$scope.jsonFile = null;
		$scope.jsonFileSignature = null;
		$scope.encryptionParametersJWTFile = null;
		$scope.representationFile = null;
		$scope.representationFileSignature = null;

		$scope.setJsonFile = function (file, errFiles) {
			$scope.errFile = errFiles && errFiles[0];
			if (errFiles.length > 0) {
				toast.show(getFileSelectionError(errFiles[0].$error));
			}
			$scope.jsonFile = file;
		};

		$scope.setJsonSignatureFile = function (file, errFiles) {
			$scope.errFile = errFiles && errFiles[0];
			if (errFiles.length > 0) {
				toast.show(getFileSelectionError(errFiles[0].$error));
			}
			$scope.jsonFileSignature = file;
		};

		$scope.setEncryptionParametersFile = function (
			encryptionParametersJWTFile,
			errFiles,
		) {
			$scope.errFile = errFiles && errFiles[0];
			if (errFiles.length > 0) {
				toast.show(getFileSelectionError(errFiles[0].$error));
			}
			$scope.encryptionParametersJWTFile = encryptionParametersJWTFile;
		};

		$scope.setRepresentationParametersFile = function (
			representationFile,
			errFiles,
		) {
			$scope.errFile = errFiles && errFiles[0];
			if (errFiles.length > 0) {
				toast.show(getFileSelectionError(errFiles[0].$error));
			}
			$scope.representationFile = representationFile;
		};

		$scope.setRepresentationParametersFileSignature = function (
			representationFileSignature,
			errFiles,
		) {
			$scope.errFile = errFiles && errFiles[0];
			if (errFiles.length > 0) {
				toast.show(getFileSelectionError(errFiles[0].$error));
			}
			$scope.representationFileSignature = representationFileSignature;
		};

		$scope.uploadFiles = function () {
			if (
				!$scope.jsonFile ||
				!$scope.encryptionParametersJWTFile ||
				!$scope.representationFile ||
				!$scope.jsonFileSignature ||
				!$scope.representationFileSignature
			) {
				return;
			}

			$scope.progress = 0;
			var upload = Upload.upload({
				url: '/ov-configuration/api/data/imports/json/file/all_entities',
				data: {
					jsonFile: $scope.jsonFile,
					jsonFileSignature: $scope.jsonFileSignature,
					encryptionParametersJWTFile: $scope.encryptionParametersJWTFile,
					representationFile: $scope.representationFile,
					representationFileSignature: $scope.representationFileSignature,
				},
			});
			upload.then(
				function (response) {
					$timeout(function () {
						modal.hide();
						toast.simple(
							translationService.gettext('Import successful.'),
							translationService.gettext('OK'),
						);
						//file.result = response.data;
					}, 300);
				},
				function (response) {
					if (response.status > 0) {
						var errors = response.data.errors;
						var errorMessage =
							response.status < 500
								? translationService.gettext(
								'Import failed: Check log for details.',
								)
								: translationService.gettext('Import failed.');
						if (
							_.some(errors, {
								code: 'import.json.invalid.file.structure',
							})
						) {
							errorMessage = translationService.gettext(
								'Import failed: Invalid file structure.',
							);
						}
						$timeout(function () {
							modal.hide();
							toast.simple(errorMessage, translationService.gettext('OK'));
						}, 300);
					}
					$scope.jsonFile = null;
					$scope.encryptionParametersJWTFile = null;
					$scope.progress = 0;
				},
				function (evt) {
					$scope.progress = Math.min(
						100,
						parseInt((100.0 * evt.loaded) / evt.total),
					);
					if ($scope.progress === 100) {
						$scope.progressBarMode = 'indeterminate';
					}
				},
			);
		};

		$scope.uploadFileOld = function (file, errFiles) {
			$scope.progress = 0;
			$scope.errFile = errFiles && errFiles[0];
			if (errFiles.length > 0) {
				toast.show(getFileSelectionError(errFiles[0].$error));
			}
			if (file) {
				$scope.importing = true;
				file.upload = Upload.upload({
					url: '/ov-configuration/api/data/imports/json/file/all_entities',
					data: {
						file: file,
						encryptionParametersJWTFile: file,
					},
				});
				file.upload.then(
					function (response) {
						$timeout(function () {
							modal.hide();
							toast.simple(
								translationService.gettext('Import successful.'),
								translationService.gettext('OK'),
							);
							file.result = response.data;
						}, 300);
					},
					function (response) {
						if (response.status > 0) {
							var errors = response.data.errors;
							var errorMessage =
								response.status < 500
									? translationService.gettext(
									'Import failed: Check log for details.',
									)
									: translationService.gettext('Import failed.');
							if (
								_.some(errors, {
									code: 'import.json.invalid.file.structure',
								})
							) {
								errorMessage = translationService.gettext(
									'Import failed: Invalid file structure.',
								);
							}
							$timeout(function () {
								modal.hide();
								toast.simple(errorMessage, translationService.gettext('OK'));
							}, 300);
						}
						$scope.f = null;
						$scope.progress = 0;
					},
					function (evt) {
						$scope.progress = Math.min(
							100,
							parseInt((100.0 * evt.loaded) / evt.total),
						);
						if ($scope.progress === 100) {
							$scope.progressBarMode = 'indeterminate';
						}
					},
				);
			}
		};

		$scope.downloadTemplate = function () {
			$http
				.get('assets/files/import_template.json', {
					responseType: 'arraybuffer',
				})
				.then(
					function (response) {
						var templateJSON = new Blob([response.data], {
							type: 'application/json;charset=utf-8',
						});
						saveAs(templateJSON, 'import_template.json');
					},
					function () {
						toast.show(
							translationService.gettext('Unable to retrieve template file.'),
						);
					},
				);
		};

		$scope.abort = function () {
			toast.show(translationService.gettext('Upload aborted.'));
			$scope.f.upload.abort();
		};
	}

	function getFileSelectionError(error) {
		var returnMessage = translationService.gettext('Invalid file selected:');
		switch (error) {
			case 'maxSize':
				returnMessage =
					returnMessage + ' ' + translationService.gettext('File too large.');
				break;
			case 'pattern':
				returnMessage =
					returnMessage +
					' ' +
					translationService.gettext('Non-supported file type.');
				break;
			default:
				returnMessage = returnMessage;
				break;
		}
		return returnMessage;
	}

	$scope.delete = function (event) {
		var idsToRemove = _.map($scope.listView.selectedItems, 'resourceId');
		var warningMessage = translationService.getString(
			translationService.gettext(
				'Do you really want to delete the {{importsCount}} selected import(s)?',
			),
			{
				importsCount: idsToRemove.length,
			},
		);
		var confirm = modal.confirm(
			translationService.gettext('Delete import(s)'),
			warningMessage,
			event,
		);
		modal.show(confirm).then(
			function () {
				importService.remove(idsToRemove).then(function () {
					$scope.listView.selectedItems = [];
					toast.show(translationService.gettext('Imports(s) deleted'));
					$scope.listView.dt.data.reload();
				});
			},
			function () {
				// do nothing
			},
		);
	};
};
