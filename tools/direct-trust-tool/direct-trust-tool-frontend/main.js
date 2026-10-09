/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
const { app, BrowserWindow, Menu, dialog } = require('electron');
const { spawn } = require('child_process');
const net = require('net');
const url = require('url');
const path = require('path');

let child = null;
let mainWindow = null;
let backendPort = null;

const gotTheLock = app.requestSingleInstanceLock();
if (!gotTheLock) {
    app.quit();
} else {
    app.on('second-instance', () => {
        if (mainWindow) {
            if (mainWindow.isMinimized()) {
                mainWindow.restore();
            }
            mainWindow.focus();
        }
    });

    app.on('ready', async () => {
        try {
            await startBackend();
            prepareWindow();
            loadRenderer();
        } catch (err) {
            console.error('Failed to start backend', err);
            dialog.showErrorBox('Startup failure', 'Unable to start the backend process.');
            app.exit(1);
        }
    });

    app.on('before-quit', () => {
        if (child) {
            child.kill();
        }
    });
}

function pickFreePort() {
    return new Promise((resolve, reject) => {
        const srv = net.createServer();
        srv.unref();
        srv.on('error', reject);
        srv.listen(0, 'localhost', () => {
            const port = srv.address().port;
            srv.close(() => resolve(port));
        });
    });
}

async function startBackend() {
    backendPort = await pickFreePort();
    console.log('info', `Starting backend on port ${backendPort}`);
    child = spawn('resources\\embedded-jre\\bin\\java.exe', [
        '-jar',
        'resources\\direct-trust-tool-backend-runnable.jar',
        `--server.port=${backendPort}`,
    ]);
    child.stderr.on('data', data => console.log('error', data.toString()));
    child.stdout.on('data', data => console.log('info', data.toString()));
}

function prepareWindow() {
    mainWindow = new BrowserWindow({
        show: false,
        width: 1350,
        height: 800,
        webPreferences: {
            plugins: true,
        },
    });
    mainWindow.maximize();
    mainWindow.webContents.on('did-finish-load', () => mainWindow.setTitle('Direct Trust Tool'));
    Menu.setApplicationMenu(
        Menu.buildFromTemplate([
            {
                label: 'File',
                submenu: [
                    {
                        label: 'Toggle developer tools',
                        click() {
                            mainWindow.webContents.toggleDevTools();
                        },
                        accelerator: 'F12',
                    },
                    {
                        label: 'Exit',
                        click() {
                            app.quit();
                        },
                    },
                ],
            },
        ]),
    );
}

function loadRenderer() {
    const rendererUrl = url.format({
        pathname: path.join(__dirname, 'index.html'),
        protocol: 'file:',
        slashes: true,
        search: `?apiPort=${backendPort}`,
    });
    mainWindow.loadURL(rendererUrl);
    mainWindow.show();
}
