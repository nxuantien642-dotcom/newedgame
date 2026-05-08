const { app, BrowserWindow, ipcMain } = require('electron');
const path = require('path');
const { spawn } = require('child_process');

function createWindow() {
    const win = new BrowserWindow({
        width: 800,
        height: 600,
        title: "Grass Feeling Launcher",
        webPreferences: {
            preload: path.join(__dirname, 'preload.js'),
            nodeIntegration: false,
            contextIsolation: true
        }
    });

    win.loadFile('index.html');
}

app.whenReady().then(() => {
    createWindow();

    app.on('activate', () => {
        if (BrowserWindow.getAllWindows().length === 0) createWindow();
    });
});

app.on('window-all-closed', () => {
    if (process.platform !== 'darwin') app.quit();
});

ipcMain.on('launch-game', (event) => {
    console.log("Launching game...");
    
    // Find the JAR file
    const jarPath = path.join(__dirname, 'build', 'libs', 'GrassFeeling.jar');
    
    const gameProcess = spawn('java', ['-jar', jarPath], {
        cwd: __dirname
    });

    gameProcess.stdout.on('data', (data) => {
        console.log(`STDOUT: ${data}`);
    });

    gameProcess.stderr.on('data', (data) => {
        console.error(`STDERR: ${data}`);
    });

    gameProcess.on('close', (code) => {
        console.log(`Game exited with code ${code}`);
        event.reply('game-exited', code);
    });
});
