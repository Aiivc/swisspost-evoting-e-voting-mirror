/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
const {app, BrowserWindow, session, Menu, dialog} = require('electron')
const {createLogger, format, transports} = require('winston');
const fs = require('fs');
const path = require('path');
const dateFormat = require('date-format');

// Logger config
const logDir = 'logs';
if (!fs.existsSync(logDir)) {
	fs.mkdirSync(logDir);
}
const filename = path.join(logDir, 'sdm_' + dateFormat("yyyy-MM-dd-hhmmss", new Date()) + '.log');
const logger = createLogger({
	format: format.combine(
		format.timestamp({
			format: 'YYYY-MM-DD HH:mm:ss'
		}),
		format.json()
	),
	transports: [new transports.File({filename})]
});

const frontendOnly = process.argv.length > 1 && process.argv[1] === "--fe";
const appPath = path.dirname(process.execPath);
let serverProcess;

if (!frontendOnly) {
	// Backend server process
	let platform = process.platform;

	if (platform === 'win32') {
		console.log(app.getAppPath());
		logger.log('info', "appPath:" + appPath);

		serverProcess = require('child_process').spawn('cmd.exe', ['/c', 'backend-server.bat startup'],
			{
				cwd: appPath
			});
	} else {
		console.error('Non windows OS is currently not implemented');
		logger.log('error', 'Non windows OS is currently not implemented');
	}

	if (!serverProcess) {
		console.error('Unable to start server from ' + app.getAppPath());
		logger.log('error', 'Unable to start server from ' + app.getAppPath());
		app.quit();
		return;
	}

	serverProcess.stdout.on('data', function (data) {
		console.log('Server: ' + data);
		logger.log('info', 'Server: ' + data);
	});

	console.log('Server PID: ' + serverProcess.pid);
	logger.log('info', 'Server PID: ' + serverProcess.pid);
}

let win;
const prepareWindow = function () {

	// Create the browser window.
	win = new BrowserWindow({
		show: false,
		width: 1200,
		height: 800,
		webPreferences: {
			plugins: true
		},
	});
	win.webContents.on('did-finish-load', () => win.setTitle(`Secure Data Manager (${app.getVersion()})`));
	const menu = Menu.buildFromTemplate([
		{
			label: 'File',
			submenu: [
				{
					label: 'Toggle developer tools', click() {
						win.webContents.toggleDevTools();
					},
					accelerator: process.platform === 'darwin' ? 'F12' : 'F12'
				},
				{
					label: 'Exit', click() {
						app.quit();
					}
				}
			]
		}
	]);
	Menu.setApplicationMenu(menu);

	// Event when the window is closed.
	win.on('closed', function () {
		win = null
		app.quit();
	});

	win.on('close', function (e) {
		if (serverProcess) {
			e.preventDefault();
			require('child_process').spawn('cmd.exe', ['/c', 'backend-server.bat shutdown'],
				{
					cwd: appPath
				});
			serverProcess = null;
			win.close();
		}
	});
};

app.on('ready', function () {
	prepareWindow();
	win.loadURL(`file://${__dirname}/index.html`);
	win.show();
});
