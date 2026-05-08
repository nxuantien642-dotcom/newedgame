const { contextBridge, ipcRenderer } = require('electron');

contextBridge.exposeInMainWorld('electron', {
    launchGame: () => ipcRenderer.send('launch-game'),
    onGameExited: (callback) => ipcRenderer.on('game-exited', (event, code) => callback(code))
});
