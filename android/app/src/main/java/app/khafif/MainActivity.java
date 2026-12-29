package app.khafif;

import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.util.Base64;
import android.content.ClipData;
import android.provider.MediaStore;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;
import java.io.*;
import java.util.Collections;
import java.util.Map;
import org.json.JSONObject;

public class MainActivity extends Activity {
    private static final String HOME = "https://khafif.app/";
    private static final int PICK = 1, SAVE = 2;
    private WebView web;
    private ValueCallback<Uri[]> picker;
    private Uri incoming;
    private boolean loaded;
    private OutputStream temp;
    private Uri shot;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        web = new WebView(this);
        setContentView(web);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(false);
        web.addJavascriptInterface(new Bridge(), "KhafifApp");
        web.setWebViewClient(new WebViewClient() {
            @Override
            public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest r) {
                return serve(r.getUrl().toString());
            }
            @Override
            public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                return !r.getUrl().toString().startsWith(HOME);
            }
            @Override
            public void onPageFinished(WebView v, String url) {
                loaded = true;
                deliver();
            }
        });
        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> callback, FileChooserParams params) {
                if (picker != null) picker.onReceiveValue(null);
                picker = callback;
                Intent i;
                shot = null;
                if (params.isCaptureEnabled()) {
                    // The camera app writes the photo into our own cache
                    shot = Files.uri("shot-" + System.currentTimeMillis() + ".jpg");
                    i = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                    i.putExtra(MediaStore.EXTRA_OUTPUT, shot);
                    i.setClipData(ClipData.newRawUri("", shot));
                    i.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION | Intent.FLAG_GRANT_READ_URI_PERMISSION);
                } else {
                    i = params.createIntent();
                    i.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, params.getMode() == FileChooserParams.MODE_OPEN_MULTIPLE);
                }
                try {
                    startActivityForResult(i, PICK);
                } catch (Exception e) {
                    picker = null;
                    return false;
                }
                return true;
            }
        });
        take(getIntent());
        web.loadUrl(HOME);
    }

    // Everything the page needs is inside the APK, so it works with no network
    private WebResourceResponse serve(String url) {
        String asset = null, type = "application/javascript";
        if (url.equals(HOME)) { asset = "index.html"; type = "text/html"; }
        else if (url.contains("/pdf-lib.min.js")) asset = "pdf-lib.js";
        else if (url.endsWith("/pdf.min.js")) asset = "pdf.js";
        else if (url.endsWith("/pdf.worker.min.js")) asset = "pdf.worker.js";
        else if (url.contains("/qrcode.min.js")) asset = "qrcode.js";
        else if (url.contains("/mediabunny@")) asset = "mediabunny.js";
        else if (url.endsWith("/unrar.wasm")) { asset = "unrar.wasm"; type = "application/wasm"; }
        else if (url.contains("/node-unrar-js@")) asset = "unrar.js";
        try {
            InputStream in;
            if (url.equals(HOME + "incoming") && incoming != null) {
                in = getContentResolver().openInputStream(incoming);
                type = "application/octet-stream";
            } else if (asset != null) {
                in = getAssets().open(asset);
            } else {
                return null;
            }
            Map<String, String> headers = Collections.singletonMap("Access-Control-Allow-Origin", "*");
            return new WebResourceResponse(type, "UTF-8", 200, "OK", headers, in);
        } catch (IOException e) {
            return null;
        }
    }

    private void take(Intent i) {
        if (i != null && Intent.ACTION_VIEW.equals(i.getAction())) incoming = i.getData();
    }

    @Override
    protected void onNewIntent(Intent i) {
        super.onNewIntent(i);
        take(i);
        if (loaded) deliver();
    }

    private void deliver() {
        if (incoming == null) return;
        String name = "file";
        try (Cursor c = getContentResolver().query(incoming, null, null, null, null)) {
            if (c != null && c.moveToFirst()) name = c.getString(c.getColumnIndexOrThrow(OpenableColumns.DISPLAY_NAME));
        } catch (Exception ignored) { }
        web.evaluateJavascript("openIncoming(" + JSONObject.quote(name) + ")", null);
    }

    private File tempFile() {
        return new File(getCacheDir(), "out.tmp");
    }

    // The page hands over a finished file in pieces, then Android asks where to save it
    private class Bridge {
        @JavascriptInterface
        public void begin() throws IOException {
            temp = new FileOutputStream(tempFile());
        }
        @JavascriptInterface
        public void chunk(String data) throws IOException {
            temp.write(Base64.decode(data, Base64.DEFAULT));
        }
        @JavascriptInterface
        public void share(String name) throws IOException {
            temp.close();
            String safe = new File(name).getName();
            try (InputStream in = new FileInputStream(tempFile());
                 OutputStream out = new FileOutputStream(new File(getCacheDir(), safe))) {
                byte[] buffer = new byte[65536];
                for (int n; (n = in.read(buffer)) > 0; ) out.write(buffer, 0, n);
            }
            runOnUiThread(() -> send(safe));
        }
        @JavascriptInterface
        public void end(String name) throws IOException {
            temp.close();
            runOnUiThread(() -> {
                Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT);
                i.addCategory(Intent.CATEGORY_OPENABLE);
                i.setType("application/octet-stream");
                i.putExtra(Intent.EXTRA_TITLE, name);
                startActivityForResult(i, SAVE);
            });
        }
    }

    // Hands the finished file to WhatsApp, Telegram and other apps
    private void send(String name) {
        String type = Files.mime(name);
        Uri uri = Files.uri(name);
        Intent i = new Intent(Intent.ACTION_SEND);
        i.setType(type);
        i.putExtra(Intent.EXTRA_STREAM, uri);
        i.setClipData(ClipData.newRawUri("", uri));
        i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        startActivity(Intent.createChooser(i, null));
    }

    @Override
    protected void onActivityResult(int request, int result, Intent data) {
        if (request == PICK && picker != null) {
            Uri[] uris = null;
            if (shot != null) {
                if (result == RESULT_OK) uris = new Uri[] { shot };
            } else if (result == RESULT_OK && data != null) {
                if (data.getClipData() != null) {
                    uris = new Uri[data.getClipData().getItemCount()];
                    for (int n = 0; n < uris.length; n++) uris[n] = data.getClipData().getItemAt(n).getUri();
                } else if (data.getData() != null) {
                    uris = new Uri[] { data.getData() };
                }
            }
            picker.onReceiveValue(uris);
            picker = null;
        } else if (request == SAVE && result == RESULT_OK && data != null) {
            Uri target = data.getData();
            new Thread(() -> {
                String message = "انحفظ ✓";
                try (InputStream in = new FileInputStream(tempFile());
                     OutputStream out = getContentResolver().openOutputStream(target)) {
                    byte[] buffer = new byte[65536];
                    for (int n; (n = in.read(buffer)) > 0; ) out.write(buffer, 0, n);
                } catch (Exception e) {
                    message = "ما قدرت أحفظ الملف";
                }
                String text = message;
                runOnUiThread(() -> Toast.makeText(this, text, Toast.LENGTH_LONG).show());
            }).start();
        }
    }
}
