package com.joakim.browser;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.webkit.*;
import android.widget.*;
import java.io.ByteArrayInputStream;

public class MainActivity extends Activity {
    WebView web;
    EditText bar;

    static final String[] BLOCKED = {
        "doubleclick.net", "googlesyndication.com", "googleadservices.com",
        "adservice.google.com", "taboola.com", "outbrain.com", "popads.net",
        "propellerads.com", "adsterra.com", "exoclick.com", "juicyads.com",
        "trafficjunky.com", "adnxs.com", "criteo.com", "pubmatic.com",
        "rubiconproject.com", "openx.net", "amazon-adsystem.com",
        "moatads.com", "scorecardresearch.com"
    };

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);

        LinearLayout top = new LinearLayout(this);
        top.setBackgroundColor(Color.parseColor("#0B1F3A"));
        top.setPadding(24, 24, 24, 24);

        bar = new EditText(this);
        bar.setSingleLine(true);
        bar.setHint("Search or enter address");
        bar.setTextColor(Color.WHITE);
        bar.setHintTextColor(Color.LTGRAY);
        bar.setImeOptions(EditorInfo.IME_ACTION_GO);
        bar.setInputType(InputType.TYPE_TEXT_VARIATION_URI);
        bar.setOnEditorActionListener((v, a, e) -> {
            go(bar.getText().toString());
            return true;
        });
        top.addView(bar, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        web = new WebView(this);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        // Block pop-ups
        s.setSupportMultipleWindows(false);
        s.setJavaScriptCanOpenWindowsAutomatically(false);

        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onCreateWindow(WebView v, boolean d, boolean u, android.os.Message m) {
                return false;
            }
        });

        web.setWebViewClient(new WebViewClient() {
            @Override
            public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest r) {
                String host = r.getUrl().getHost();
                if (host != null) {
                    for (String d : BLOCKED) {
                        if (host.equals(d) || host.endsWith("." + d)) {
                            return new WebResourceResponse("text/plain", "utf-8",
                                new ByteArrayInputStream(new byte[0]));
                        }
                    }
                }
                return super.shouldInterceptRequest(v, r);
            }

            @Override
            public void onPageStarted(WebView v, String url, Bitmap icon) {
                bar.setText(url);
            }
        });

        root.addView(top);
        root.addView(web, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        setContentView(root);

        web.loadUrl("https://duckduckgo.com");
    }

    void go(String s) {
        s = s.trim();
        if (s.isEmpty()) return;
        if (!(s.startsWith("http://") || s.startsWith("https://"))) {
            if (s.contains(".") && !s.contains(" ")) s = "https://" + s;
            else s = "https://duckduckgo.com/?q=" + Uri.encode(s);
        }
        web.loadUrl(s);
    }

    @Override
    public void onBackPressed() {
        if (web.canGoBack()) web.goBack();
        else super.onBackPressed();
    }
          }
