/* WordBank למחשב — חלון אפליקציה סביב אותה אפליקציה של הטלפון */
const {app, BrowserWindow, shell, Menu, nativeTheme} = require('electron');
const path = require('path'), fs = require('fs');

app.setAppUserModelId('com.wordbank.app');
if(!app.requestSingleInstanceLock()){ app.quit(); }

let win = null;
const statePath = ()=>path.join(app.getPath('userData'), 'window.json');
function loadState(){ try{ return JSON.parse(fs.readFileSync(statePath(), 'utf8')); }catch(e){ return {}; } }
function saveState(){ try{ if(!win) return; const b = win.getNormalBounds(); fs.writeFileSync(statePath(), JSON.stringify({x:b.x, y:b.y, width:b.width, height:b.height, max:win.isMaximized()})); }catch(e){} }

function create(){
  const st = loadState();
  nativeTheme.themeSource = 'dark';
  win = new BrowserWindow({
    width: st.width || 1100, height: st.height || 820, x: st.x, y: st.y,
    minWidth: 380, minHeight: 560,
    title: 'WordBank', backgroundColor: '#120d1f', show: false,
    icon: path.join(__dirname, 'build', 'icon.png'),
    autoHideMenuBar: true,
    webPreferences: {contextIsolation: true, sandbox: true, spellcheck: false}
  });
  Menu.setApplicationMenu(null);
  if(st.max) win.maximize();
  win.once('ready-to-show', ()=>win.show());
  win.loadFile(path.join(__dirname, 'index.html'));
  /* קישורים חיצוניים נפתחים בדפדפן */
  win.webContents.setWindowOpenHandler(({url})=>{ if(/^https?:/i.test(url)) shell.openExternal(url); return {action:'deny'}; });
  win.webContents.on('will-navigate', (e, url)=>{ if(!url.startsWith('file:')){ e.preventDefault(); if(/^https?:/i.test(url)) shell.openExternal(url); } });
  /* F11 מסך מלא, Ctrl +/- זום, F5 רענון */
  win.webContents.on('before-input-event', (e, i)=>{
    if(i.type !== 'keyDown') return;
    if(i.key === 'F11'){ win.setFullScreen(!win.isFullScreen()); e.preventDefault(); }
    else if(i.key === 'F5'){ win.reload(); e.preventDefault(); }
    else if(i.control && (i.key === '=' || i.key === '+')){ win.webContents.setZoomLevel(win.webContents.getZoomLevel() + .5); e.preventDefault(); }
    else if(i.control && i.key === '-'){ win.webContents.setZoomLevel(win.webContents.getZoomLevel() - .5); e.preventDefault(); }
    else if(i.control && i.key === '0'){ win.webContents.setZoomLevel(0); e.preventDefault(); }
  });
  win.on('close', saveState);
  win.on('closed', ()=>{ win = null; });
}
app.on('second-instance', ()=>{ if(win){ if(win.isMinimized()) win.restore(); win.focus(); } });
app.whenReady().then(create);
app.on('window-all-closed', ()=>app.quit());
