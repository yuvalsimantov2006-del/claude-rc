package com.wordbank.app;

import android.Manifest;
import android.app.Activity;
import android.content.ContentValues;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.util.Base64;
import android.view.View;
import android.view.Window;
import android.webkit.JavascriptInterface;
import android.webkit.PermissionRequest;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;
import org.json.JSONObject;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final int REQ_FILE = 11, REQ_MIC = 12, REQ_MEDIA = 13;
    private WebView web;
    private TextToSpeech tts;
    private boolean ttsReady = false;
    private SpeechRecognizer recognizer;
    private ValueCallback<Uri[]> fileCallback;
    private PermissionRequest pendingWebPermission;
    private String pendingListenLang = null;
    private boolean pendingListenInterim = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        /* הצבעים של הערכה האחרונה, כדי שהחלון ייפתח ישר בצבע הנכון */
        SharedPreferences sp = getSharedPreferences("wb", MODE_PRIVATE);
        int bg = sp.getInt("bg", Color.parseColor("#F4F3EF"));
        boolean dark = sp.getBoolean("dark", false);
        setTheme(dark ? android.R.style.Theme_Material_NoActionBar : android.R.style.Theme_Material_Light_NoActionBar);
        super.onCreate(savedInstanceState);
        web = new WebView(this);
        applyColors(bg, dark);
        setContentView(web);

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setAllowFileAccess(true);
        s.setAllowContentAccess(true);
        s.setAllowFileAccessFromFileURLs(true);
        s.setAllowUniversalAccessFromFileURLs(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setTextZoom(100);
        s.setLoadWithOverviewMode(true);
        s.setUseWideViewPort(true);
        if (Build.VERSION.SDK_INT >= 21) s.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);

        web.addJavascriptInterface(new Bridge(), "WBAndroid");

        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                return openExternal(url);
            }
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest req) {
                return openExternal(req.getUrl().toString());
            }
        });

        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> cb, FileChooserParams params) {
                if (fileCallback != null) fileCallback.onReceiveValue(null);
                fileCallback = cb;
                Intent i;
                try {
                    i = params.createIntent();
                } catch (Exception e) {
                    i = new Intent(Intent.ACTION_GET_CONTENT);
                    i.addCategory(Intent.CATEGORY_OPENABLE);
                    i.setType("*/*");
                }
                try {
                    startActivityForResult(Intent.createChooser(i, "בחירת קובץ"), REQ_FILE);
                } catch (Exception e) {
                    fileCallback = null;
                    return false;
                }
                return true;
            }

            @Override
            public void onPermissionRequest(final PermissionRequest request) {
                runOnUiThread(new Runnable() { public void run() {
                    ArrayList<String> need = new ArrayList<String>();
                    for (String r : request.getResources()) {
                        if (PermissionRequest.RESOURCE_AUDIO_CAPTURE.equals(r) && !has(Manifest.permission.RECORD_AUDIO)) need.add(Manifest.permission.RECORD_AUDIO);
                        if (PermissionRequest.RESOURCE_VIDEO_CAPTURE.equals(r) && !has(Manifest.permission.CAMERA)) need.add(Manifest.permission.CAMERA);
                    }
                    if (need.isEmpty()) { request.grant(request.getResources()); return; }
                    pendingWebPermission = request;
                    if (Build.VERSION.SDK_INT >= 23) requestPermissions(need.toArray(new String[0]), REQ_MEDIA);
                }});
            }
        });

        tts = new TextToSpeech(this, new TextToSpeech.OnInitListener() {
            @Override public void onInit(int status) {
                if (status == TextToSpeech.SUCCESS) {
                    tts.setLanguage(Locale.US);
                    ttsReady = true;
                }
            }
        });
        tts.setOnUtteranceProgressListener(new UtteranceProgressListener() {
            @Override public void onStart(String id) { js("window.WBTTS&&WBTTS._start(" + JSONObject.quote(id) + ")"); }
            @Override public void onDone(String id) { js("window.WBTTS&&WBTTS._end(" + JSONObject.quote(id) + ",false)"); }
            @Override public void onError(String id) { js("window.WBTTS&&WBTTS._end(" + JSONObject.quote(id) + ",true)"); }
        });

        /* תמיד טוענים מחדש: הנתונים נשמרים באפליקציה, ושחזור מצב הדף עלול להשאיר מסך ריק */
        web.loadUrl("file:///android_asset/index.html");
    }

    private void applyColors(int bg, boolean dark) {
        Window w = getWindow();
        w.setBackgroundDrawable(new ColorDrawable(bg));
        if (web != null) web.setBackgroundColor(bg);
        int flags = w.getDecorView().getSystemUiVisibility();
        flags &= ~(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        /* אייקונים כהים על רקע בהיר נתמכים מאנדרואיד 6 (שורת מצב) ו־8 (סרגל ניווט) */
        if (!dark && Build.VERSION.SDK_INT >= 23) flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
        if (!dark && Build.VERSION.SDK_INT >= 26) flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
        w.getDecorView().setSystemUiVisibility(flags);
        int old = Color.parseColor("#100c19");
        w.setStatusBarColor(dark || Build.VERSION.SDK_INT >= 23 ? bg : old);
        w.setNavigationBarColor(dark || Build.VERSION.SDK_INT >= 26 ? bg : old);
    }

    /* מסך הפתיחה של המערכת (אנדרואיד 12 ומעלה): בהיר או כהה לפי הערכה, מהפתיחה הבאה */
    private void systemSplash(boolean dark) {
        if (Build.VERSION.SDK_INT < 31) return;
        try {
            Object splash = Activity.class.getMethod("getSplashScreen").invoke(this);
            Class.forName("android.window.SplashScreen").getMethod("setSplashScreenTheme", int.class)
                .invoke(splash, dark ? android.R.style.Theme_Material_NoActionBar : android.R.style.Theme_Material_Light_NoActionBar);
        } catch (Throwable t) { }
    }

    private boolean openExternal(String url) {
        if (url == null) return false;
        if (url.startsWith("file:") || url.startsWith("blob:") || url.startsWith("data:") || url.startsWith("about:")) return false;
        try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url))); } catch (Exception e) { }
        return true;
    }

    private boolean has(String perm) {
        return Build.VERSION.SDK_INT < 23 || checkSelfPermission(perm) == PackageManager.PERMISSION_GRANTED;
    }

    private void js(final String code) {
        runOnUiThread(new Runnable() { public void run() {
            if (web != null) web.evaluateJavascript(code, null);
        }});
    }

    private void startListening(String lang, boolean interim) {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            js("window.WBSR&&WBSR._error('service-not-allowed')");
            return;
        }
        if (recognizer == null) {
            recognizer = SpeechRecognizer.createSpeechRecognizer(this);
            recognizer.setRecognitionListener(new RecognitionListener() {
                public void onReadyForSpeech(Bundle b) { js("window.WBSR&&WBSR._start()"); }
                public void onBeginningOfSpeech() { }
                public void onRmsChanged(float v) { }
                public void onBufferReceived(byte[] b) { }
                public void onEndOfSpeech() { }
                public void onError(int code) {
                    String e = "aborted";
                    if (code == SpeechRecognizer.ERROR_NO_MATCH || code == SpeechRecognizer.ERROR_SPEECH_TIMEOUT) e = "no-speech";
                    else if (code == SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS) e = "not-allowed";
                    else if (code == SpeechRecognizer.ERROR_NETWORK || code == SpeechRecognizer.ERROR_NETWORK_TIMEOUT || code == SpeechRecognizer.ERROR_SERVER) e = "network";
                    else if (code == SpeechRecognizer.ERROR_AUDIO) e = "audio-capture";
                    js("window.WBSR&&WBSR._error(" + JSONObject.quote(e) + ")");
                }
                public void onResults(Bundle b) {
                    ArrayList<String> r = b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                    String t = (r != null && !r.isEmpty()) ? r.get(0) : "";
                    js("window.WBSR&&WBSR._result(" + JSONObject.quote(t) + ",true);window.WBSR&&WBSR._end()");
                }
                public void onPartialResults(Bundle b) {
                    ArrayList<String> r = b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                    if (r != null && !r.isEmpty() && r.get(0).length() > 0) js("window.WBSR&&WBSR._result(" + JSONObject.quote(r.get(0)) + ",false)");
                }
                public void onEvent(int t, Bundle b) { }
            });
        }
        Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, lang);
        i.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, interim);
        i.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1);
        i.putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 2500L);
        recognizer.startListening(i);
    }

    private class Bridge {
        @JavascriptInterface public void setTheme(final String color, final boolean dark) {
            runOnUiThread(new Runnable() { public void run() {
                try {
                    int bg = Color.parseColor(color);
                    SharedPreferences sp = getSharedPreferences("wb", MODE_PRIVATE);
                    if (sp.contains("bg") && sp.getInt("bg", 0) == bg && sp.getBoolean("dark", false) == dark) return;
                    sp.edit().putInt("bg", bg).putBoolean("dark", dark).apply();
                    applyColors(bg, dark);
                    systemSplash(dark);
                } catch (Exception e) { }
            }});
        }

        @JavascriptInterface public boolean ttsReady() { return ttsReady; }

        @JavascriptInterface public void speak(final String text, final float rate, final String lang, final String id) {
            if (!ttsReady) { js("window.WBTTS&&WBTTS._end(" + JSONObject.quote(id) + ",true)"); return; }
            Locale loc = Locale.US;
            if (lang != null && lang.toLowerCase(Locale.ROOT).startsWith("en-gb")) loc = Locale.UK;
            tts.setLanguage(loc);
            tts.setSpeechRate(rate > 0 ? rate : 1f);
            if (Build.VERSION.SDK_INT >= 21) {
                Bundle p = new Bundle();
                tts.speak(text, TextToSpeech.QUEUE_ADD, p, id);
            } else {
                HashMap<String, String> p = new HashMap<String, String>();
                p.put(TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID, id);
                tts.speak(text, TextToSpeech.QUEUE_ADD, p);
            }
        }

        @JavascriptInterface public void stopSpeak() { if (tts != null) tts.stop(); }

        @JavascriptInterface public void startListen(final String lang, final boolean interim) {
            runOnUiThread(new Runnable() { public void run() {
                if (!has(Manifest.permission.RECORD_AUDIO)) {
                    pendingListenLang = lang; pendingListenInterim = interim;
                    if (Build.VERSION.SDK_INT >= 23) requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, REQ_MIC);
                    return;
                }
                startListening(lang, interim);
            }});
        }

        @JavascriptInterface public void stopListen() {
            runOnUiThread(new Runnable() { public void run() { if (recognizer != null) recognizer.stopListening(); }});
        }

        @JavascriptInterface public void cancelListen() {
            runOnUiThread(new Runnable() { public void run() {
                if (recognizer != null) recognizer.cancel();
                js("window.WBSR&&WBSR._end()");
            }});
        }

        @JavascriptInterface public void saveFile(final String name, final String mime, final String b64) {
            runOnUiThread(new Runnable() { public void run() {
                try {
                    byte[] data = Base64.decode(b64, Base64.DEFAULT);
                    String where;
                    if (Build.VERSION.SDK_INT >= 29) {
                        ContentValues v = new ContentValues();
                        v.put(MediaStore.MediaColumns.DISPLAY_NAME, name);
                        v.put(MediaStore.MediaColumns.MIME_TYPE, mime);
                        v.put("relative_path", Environment.DIRECTORY_DOWNLOADS);
                        Uri uri = getContentResolver().insert(Uri.parse("content://media/external/downloads"), v);
                        OutputStream os = getContentResolver().openOutputStream(uri);
                        os.write(data); os.close();
                        where = "בתיקיית ההורדות";
                    } else {
                        File dir = getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
                        if (dir == null) dir = getFilesDir();
                        File f = new File(dir, name);
                        FileOutputStream os = new FileOutputStream(f);
                        os.write(data); os.close();
                        where = f.getAbsolutePath();
                        try {
                            Intent share = new Intent(Intent.ACTION_SEND);
                            share.setType(mime);
                            share.putExtra(Intent.EXTRA_TEXT, new String(data, "UTF-8"));
                            startActivity(Intent.createChooser(share, name));
                        } catch (Exception e) { }
                    }
                    Toast.makeText(MainActivity.this, "נשמר: " + name + " " + where, Toast.LENGTH_LONG).show();
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this, "השמירה נכשלה", Toast.LENGTH_LONG).show();
                }
            }});
        }
    }

    @Override
    public void onRequestPermissionsResult(int code, String[] perms, int[] results) {
        boolean ok = results.length > 0;
        for (int r : results) if (r != PackageManager.PERMISSION_GRANTED) ok = false;
        if (code == REQ_MIC) {
            if (ok && pendingListenLang != null) startListening(pendingListenLang, pendingListenInterim);
            else js("window.WBSR&&WBSR._error('not-allowed')");
            pendingListenLang = null;
        } else if (code == REQ_MEDIA && pendingWebPermission != null) {
            if (ok) pendingWebPermission.grant(pendingWebPermission.getResources());
            else pendingWebPermission.deny();
            pendingWebPermission = null;
        }
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        if (req == REQ_FILE && fileCallback != null) {
            Uri[] out = null;
            if (res == RESULT_OK && data != null) {
                if (data.getClipData() != null) {
                    int n = data.getClipData().getItemCount();
                    out = new Uri[n];
                    for (int i = 0; i < n; i++) out[i] = data.getClipData().getItemAt(i).getUri();
                } else if (data.getData() != null) {
                    out = new Uri[]{data.getData()};
                }
            }
            fileCallback.onReceiveValue(out);
            fileCallback = null;
            return;
        }
        super.onActivityResult(req, res, data);
    }

    @Override
    public void onBackPressed() {
        web.evaluateJavascript("(function(){try{return (window.WordBankHome&&WordBankHome.back())?'1':'0'}catch(e){return '0'}})()",
            new ValueCallback<String>() { public void onReceiveValue(String v) {
                /* מדף הבית: לרקע במקום סגירה, כדי שהחזרה לאפליקציה תהיה מיידית */
                if ((v == null || !v.contains("1")) && !moveTaskToBack(true)) MainActivity.super.onBackPressed();
            }});
    }

    @Override protected void onPause() {
        super.onPause();
        if (web != null) web.evaluateJavascript("try{saveNow()}catch(e){}", null);
    }

    @Override protected void onDestroy() {
        if (tts != null) { tts.stop(); tts.shutdown(); }
        if (recognizer != null) recognizer.destroy();
        if (web != null) web.destroy();
        super.onDestroy();
    }
}
