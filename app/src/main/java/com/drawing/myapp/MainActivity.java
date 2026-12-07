package com.drawing.myapp;

import android.os.Bundle;
import android.webkit.WebSettings;
import android.webkit.WebView;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // إنشاء WebView برمجياً (بدون الحاجة لملف XML)
        WebView webView = new WebView(this);
        setContentView(webView);
        
        // إعدادات WebView
        WebSettings webSettings = webView.getSettings();
        webSettings.setJavaScriptEnabled(true); // ضروري جداً لكي يعمل كود الرسم
        webSettings.setDomStorageEnabled(true); // لتفعيل الحفظ المحلي
        
        // تحميل ملف الـ HTML من مجلد assets
        webView.loadUrl("file:///android_asset/index.html");
    }
}