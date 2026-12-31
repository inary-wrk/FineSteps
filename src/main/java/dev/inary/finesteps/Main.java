package dev.inary.finesteps;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.provider.Settings;
import android.widget.*;
import android.view.View;

public class Main extends Activity {
    TextView status;
    String report() {
        String enabled="не удалось проверить";
        try {
            android.content.ComponentName own=new android.content.ComponentName(this, Keys.class);
            String raw=Settings.Secure.getString(getContentResolver(),Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
            if(raw!=null){
                enabled="нет";
                for(String name:raw.split(":")){
                    if(own.equals(android.content.ComponentName.unflattenFromString(name))){
                        enabled="да"; break;
                    }
                }
            }
        } catch(RuntimeException ignored){}
        Keys service=Keys.live;
        String keys=service==null?"—":(service.receivedVolume?"событие получено":"нажми + или −");
        return "Включено в Android · "+enabled+"\nСлужба · "+Keys.stage+
            "\nКнопки · "+keys+"\nАудио · "+(service==null?"жду службу":Keys.status);
    }
    private final Runnable tick = new Runnable() {
        public void run() {
            status.setText(report());
            status.postDelayed(this, 500);
        }
    };
    int dp(int v) { return Math.round(v*getResources().getDisplayMetrics().density); }
    TextView label(LinearLayout box, String text, int size) {
        TextView t=new TextView(this);
        t.setTextSize(size); t.setTextColor(0xff122e39); t.setText(text);
        t.setPadding(0,dp(12),0,dp(12)); box.addView(t); return t;
    }
    public void onCreate(Bundle b) {
        super.onCreate(b);
        ScrollView scroll=new ScrollView(this);
        LinearLayout box=new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(24),dp(46),dp(24),dp(40));
        scroll.setBackgroundColor(0xfff1f7f6); scroll.addView(box); setContentView(scroll);
        label(box,"FineSteps 0.3",32);
        label(box,"Spotify  /  Точная громкость",19);
        status=label(box,"",17); status.setTextColor(0xff006b60);
        label(box,"1. Включи службу FineSteps в специальных возможностях. Она получает события клавиш, обрабатывает только громкость и не читает экран. Доступа к сети нет.",16);
        Button open=new Button(this); open.setText("Специальные возможности");
        open.setOnClickListener(v->startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))); box.addView(open);
        label(box,"2. Дождись статуса «Подключена». Затем полностью закрой Spotify и снова запусти музыку на телефоне. Вернись сюда для проверки подключения.",16);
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
            if(Keys.live!=null) Keys.live.reset();
        });
        label(box,"3. Начни с тихого уровня. На промежуточном шаге меняется звук, а системный ползунок может остаться на месте. При отключении ослабление снимается.",16);
    }
    protected void onResume(){super.onResume();status.post(tick);}
    protected void onPause(){status.removeCallbacks(tick);super.onPause();}
}
