package in.lalitenterprises.sales;

import android.os.Bundle;
import android.webkit.WebView;
import android.widget.Toast;
import androidx.activity.OnBackPressedCallback;
import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {
    private long lastExitPromptAt = 0;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        registerPlugin(LENativePlugin.class);
        super.onCreate(savedInstanceState);
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                handleBack();
            }
        });
        Reminders.schedule(this);
    }

    private void handleBack() {
        WebView web = getBridge() != null ? getBridge().getWebView() : null;
        if (web == null) {
            finish();
            return;
        }
        web.evaluateJavascript(
            "(function(){try{if(window.__leHandleBack)return window.__leHandleBack();}catch(e){}return 'fallback';})()",
            value -> runOnUiThread(() -> afterJs(web, parseJs(value)))
        );
    }

    private static String parseJs(String value) {
        if (value == null || "null".equals(value)) return "fallback";
        if (value.length() >= 2 && value.charAt(0) == '"') {
            return value.substring(1, value.length() - 1);
        }
        return value;
    }

    private void afterJs(WebView web, String result) {
        if ("stay".equals(result) || "handled".equals(result)) return;
        if ("exit".equals(result)) {
            finish();
            return;
        }
        if (web.canGoBack()) {
            web.goBack();
            return;
        }
        long now = System.currentTimeMillis();
        if (now - lastExitPromptAt < 2000) {
            finish();
            return;
        }
        lastExitPromptAt = now;
        Toast.makeText(this, "Press back again to exit", Toast.LENGTH_SHORT).show();
    }
}
