package dev.inary.finesteps;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.provider.Settings;
import android.widget.*;
import android.view.View;

public class Main extends Keys {
    TextView statusView;
    private final Runnable tick = new Runnable() {
        public void run() {
            statusView.setText(Main.this.status);
            statusView.postDelayed(this, 500);
        }
    };
    int dp(int v) { return Math.round(v*getResources().getDisplayMetrics().density); }
    TextView label(LinearLayout box, String text, int size) {
        TextView t=new TextView(this);
        t.setTextSize(size); t.setTextColor(0xff122e39); t.setText(text);
        t.setPadding(0,dp(12),0,dp(12)); box.addView(t); return t;
    }
    public void onCreate(Bundle b) {
        super.onCreate(b); startListening();
        ScrollView scroll=new ScrollView(this);
        LinearLayout box=new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(24),dp(46),dp(24),dp(40));
        scroll.setBackgroundColor(0xfff1f7f6); scroll.addView(box); setContentView(scroll);
        label(box,"FineSteps",34);
        label(box,"Spotify  /  Точная громкость",19);
        statusView=label(box,"",17); statusView.setTextColor(0xff006b60);
        label(box,"1. Оставь FineSteps в списке недавних приложений. Запусти музыку в Spotify на телефоне и вернись сюда. Если статус не меняется, перезапусти Spotify.",16);
        label(box,"2. Мелкий шаг работает только на этом экране. В фоне кнопками управляет Android. Специальные возможности не требуются.",16);
        label(box,"Нажатий на одно деление",18);
        RadioGroup rg=new RadioGroup(this); rg.setOrientation(RadioGroup.HORIZONTAL);
        int n=getSharedPreferences("fine",0).getInt("n",2);
        for(int i=1;i<=4;i++) {
            RadioButton rb=new RadioButton(this); rb.setId(i); rb.setText(i==1?"Выкл.":i+"×");
            rb.setMinimumWidth(dp(65)); rg.addView(rb);
        }
        rg.check(n); box.addView(rg);
        rg.setOnCheckedChangeListener((g,id)->{
            getSharedPreferences("fine",0).edit().putInt("n",id).apply();
            reset();
        });
        label(box,"3. Начни с тихого уровня. На промежуточном шаге меняется звук, а системный ползунок может остаться на месте. При отключении ослабление снимается.",16);
    }
    protected void onResume(){super.onResume();statusView.post(tick);}
    protected void onPause(){statusView.removeCallbacks(tick); up=down=false; reset();super.onPause();}
}
