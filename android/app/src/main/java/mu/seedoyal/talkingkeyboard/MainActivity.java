package mu.seedoyal.talkingkeyboard;

import android.app.Activity;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.view.View;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;
import java.util.Locale;

public class MainActivity extends Activity implements TextToSpeech.OnInitListener {
  private TextToSpeech tts;
  private volatile boolean ready = false;
  private WebView web;

  @Override
  protected void onCreate(Bundle b) {
    super.onCreate(b);
    getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    web = new WebView(this);
    setContentView(web);
    WebSettings s = web.getSettings();
    s.setJavaScriptEnabled(true);
    s.setDomStorageEnabled(true);
    web.setWebViewClient(new WebViewClient());
    web.addJavascriptInterface(new Bridge(), "AndroidTTS");
    web.loadUrl("file:///android_asset/index.html");
    tts = new TextToSpeech(this, this);
    hideBars();
  }

  @Override
  public void onInit(int status) {
    if (status == TextToSpeech.SUCCESS) {
      // English voice even if the phone is set to French or another language
      int r = tts.setLanguage(Locale.UK);
      if (r == TextToSpeech.LANG_MISSING_DATA || r == TextToSpeech.LANG_NOT_SUPPORTED) {
        tts.setLanguage(Locale.US);
      }
      ready = true;
    } else {
      runOnUiThread(new Runnable() { public void run() {
        Toast.makeText(MainActivity.this,
          "No voice found. Install 'Speech Services by Google' from the Play Store.",
          Toast.LENGTH_LONG).show();
      }});
    }
  }

  class Bridge {
    @JavascriptInterface
    public void speak(String text, float rate, float pitch) {
      if (!ready || tts == null || text == null) return;
      tts.setSpeechRate(rate);
      tts.setPitch(pitch);
      tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "talk");
    }
    @JavascriptInterface
    public void stop() { if (tts != null) tts.stop(); }
    @JavascriptInterface
    public boolean isReady() { return ready; }
  }

  private void hideBars() {
    getWindow().getDecorView().setSystemUiVisibility(
        View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_FULLSCREEN
      | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
      | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
  }

  @Override
  public void onWindowFocusChanged(boolean hasFocus) {
    super.onWindowFocusChanged(hasFocus);
    if (hasFocus) hideBars();
  }

  // Back button does nothing, so the app is not closed by accident
  @Override
  public void onBackPressed() { }

  @Override
  protected void onDestroy() {
    if (tts != null) { tts.stop(); tts.shutdown(); }
    super.onDestroy();
  }
}
