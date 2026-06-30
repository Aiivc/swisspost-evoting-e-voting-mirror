/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
const {app, BrowserWindow, Menu, dialog} = require('electron');
const {spawn} = require('child_process');
const net = require('net');
const http = require('http');
const url = require('url');
const path = require('path');

const READINESS_INTERVAL_MS = 3000;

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
      waitForBackend();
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
  child = spawn(
    'resources\\embedded-jre\\bin\\java.exe',
    ['-jar', 'resources\\direct-trust-tool-backend-runnable.jar', `--server.port=${backendPort}`]
  );
  child.stderr.on('data', data => console.log('error', data.toString()));
  child.stdout.on('data', data => console.log('info', data.toString()));
}

function prepareWindow() {
  mainWindow = new BrowserWindow({
    show: false,
    width: 1350,
    height: 800,
    webPreferences: {
      plugins: true
    }
  });
  mainWindow.maximize();
  mainWindow.webContents.on('did-finish-load', () => mainWindow.setTitle('Direct Trust Tool'));
  Menu.setApplicationMenu(Menu.buildFromTemplate([
    {
      label: 'File',
      submenu: [
        {
          label: 'Toggle developer tools', click() {
            mainWindow.webContents.toggleDevTools();
          },
          accelerator: 'F12'
        },
        {
          label: 'Exit', click() {
            app.quit();
          }
        }
      ]
    }
  ]));
}

function waitForBackend() {
  setTimeout(() => {
    const req = http.get(`http://localhost:${backendPort}/actuator/health`, res => {
      let data = '';
      res.on('data', chunk => (data += chunk));
      res.on('end', () => {
        try {
          if (res.statusCode === 200 && JSON.parse(data).status === 'UP') {
            console.log('info', 'Backend server is ready.');
            loadRenderer();
            return;
          }
        } catch (_) {
        }
        console.log('info', 'Waiting for the server start...');
        waitForBackend();
      });
    });
    req.on('error', () => {
      console.log('info', 'Waiting for the server start...');
      waitForBackend();
    });
  }, READINESS_INTERVAL_MS);
}

function loadRenderer() {
  const rendererUrl = url.format({
    pathname: path.join(__dirname, 'index.html'),
    protocol: 'file:',
    slashes: true,
    search: `?apiPort=${backendPort}`
  });
  mainWindow.loadURL(rendererUrl);
  mainWindow.show();
}
