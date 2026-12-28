const { app, BrowserWindow, Menu, protocol } = require("electron");
const fs = require("fs"), path = require("path"), url = require("url");
const smoke = process.argv.includes("--smoke");
let win, incoming = null, loaded = false;

protocol.registerSchemesAsPrivileged([{ scheme: "khafif",
  privileges: { standard: true, secure: true, supportFetchAPI: true, stream: true } }]);

// The archive passed by "Open with" or the right-click menu
function fromArgs(args) {
  for (let a of args.slice(1)) {
    if (a.startsWith("file://")) a = url.fileURLToPath(a);
    if (/\.(zip|rar|gz|tar|tgz|zz)$/i.test(a) && fs.existsSync(a)) return path.resolve(a);
  }
  return null;
}
function deliver() {
  if (incoming && loaded) win.webContents.executeJavaScript("openIncoming(" + JSON.stringify(path.basename(incoming)) + ")");
}

async function selfTest() {
  const result = await win.webContents.executeJavaScript(`(async()=>{
    const text="hello".repeat(100), zipped=await zip(new File([text],"a.txt"),"pw");
    const out=await extract(new File([zipped],"a.zip"),"pw");
    if(await out[0].blob.text()!==text) return "zip failed";
    if(!window.PDFLib||!window.qrcode) return "library missing";
    await import("khafif://app/mediabunny.js");
    await import("khafif://app/unrar.js");
    await WebAssembly.compile(await (await fetch("unrar.wasm")).arrayBuffer());
    return "ok";
  })()`).catch(e => String(e));
  console.log("self test:", result);
  app.exit(result === "ok" ? 0 : 1);
}

if (!smoke && !app.requestSingleInstanceLock()) {
  app.quit();
} else {
  app.on("second-instance", (_e, argv) => {
    incoming = fromArgs(argv) || incoming;
    if (win) { win.restore(); win.focus(); deliver(); }
  });
  app.on("window-all-closed", () => app.quit());
  app.whenReady().then(() => {
    protocol.registerFileProtocol("khafif", (request, done) => {
      const name = path.basename(new URL(request.url).pathname) || "index.html";
      done({ path: name === "incoming" && incoming ? incoming : path.join(__dirname, "app", name) });
    });
    Menu.setApplicationMenu(null);
    win = new BrowserWindow({ width: 480, height: 800, show: !smoke, title: "خفيف" });
    win.webContents.setWindowOpenHandler(() => ({ action: "deny" }));
    win.webContents.on("will-navigate", e => e.preventDefault());
    incoming = fromArgs(process.argv);
    win.webContents.once("did-finish-load", () => { loaded = true; if (smoke) selfTest(); else deliver(); });
    win.loadURL("khafif://app/index.html");
  });
}
