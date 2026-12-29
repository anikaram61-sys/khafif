// Copies the site into the app with every library stored locally
const fs = require("fs"), path = require("path");
const out = path.join(__dirname, "app");
fs.mkdirSync(out, { recursive: true });
fs.mkdirSync(path.join(__dirname, "build"), { recursive: true });
fs.copyFileSync(path.join(__dirname, "../icon-512.png"), path.join(__dirname, "build/icon.png"));
let html = fs.readFileSync(path.join(__dirname, "../index.html"), "utf8");
const swap = (from, to) => {
  if (!html.includes(from)) throw new Error("not found: " + from);
  html = html.split(from).join(to);
};
swap("https://cdnjs.cloudflare.com/ajax/libs/pdf-lib/1.17.1/pdf-lib.min.js", "pdf-lib.js");
swap("https://cdnjs.cloudflare.com/ajax/libs/qrcode-generator/1.4.4/qrcode.min.js", "qrcode.js");
swap("https://cdnjs.cloudflare.com/ajax/libs/pdf.js/3.11.174/pdf.min.js", "pdf.js");
swap("https://cdnjs.cloudflare.com/ajax/libs/pdf.js/3.11.174/pdf.worker.min.js", "pdf.worker.js");
swap('"https://cdn.jsdelivr.net/npm/mediabunny@1.46.0/+esm"', '"./mediabunny.js"');
swap('base+"index.esm.js/+esm"', '"./unrar.js"');
swap('base+"js/unrar.wasm"', '"./unrar.wasm"');
fs.writeFileSync(path.join(out, "index.html"), html);
const libs = {
  "pdf-lib.js": "https://cdnjs.cloudflare.com/ajax/libs/pdf-lib/1.17.1/pdf-lib.min.js",
  "qrcode.js": "https://cdnjs.cloudflare.com/ajax/libs/qrcode-generator/1.4.4/qrcode.min.js",
  "pdf.js": "https://cdnjs.cloudflare.com/ajax/libs/pdf.js/3.11.174/pdf.min.js",
  "pdf.worker.js": "https://cdnjs.cloudflare.com/ajax/libs/pdf.js/3.11.174/pdf.worker.min.js",
  "mediabunny.js": "https://cdn.jsdelivr.net/npm/mediabunny@1.46.0/+esm",
  "unrar.js": "https://cdn.jsdelivr.net/npm/node-unrar-js@2.0.2/esm/index.esm.js/+esm",
  "unrar.wasm": "https://cdn.jsdelivr.net/npm/node-unrar-js@2.0.2/esm/js/unrar.wasm",
};
(async () => {
  for (const [name, url] of Object.entries(libs)) {
    const r = await fetch(url);
    if (!r.ok) throw new Error(url + " " + r.status);
    fs.writeFileSync(path.join(out, name), Buffer.from(await r.arrayBuffer()));
  }
})();
