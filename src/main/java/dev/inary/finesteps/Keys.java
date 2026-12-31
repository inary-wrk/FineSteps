package dev.inary.finesteps;

import android.accessibilityservice.AccessibilityService;
import android.content.*;
import android.media.*;
import android.media.audiofx.*;
import android.view.KeyEvent;
import android.view.accessibility.AccessibilityEvent;
import java.util.List;
import static android.media.AudioManager.*;

public class Keys extends AccessibilityService {
    static Keys live;
    static String stage="Подключения пока нет";
    boolean receivedVolume;
    @Override public void onCreate(){
        super.onCreate();
        stage="Создана, жду подключения Android";
    }
    static String status="Служба выключена";
    static final int M=STREAM_MUSIC;
    AudioManager audio;
    DynamicsProcessing fx;
    int session, index, fraction, route=-1;
    boolean up, down, registered;
    final AudioAttributes media=new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA)
        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build();

    final BroadcastReceiver sessions=new BroadcastReceiver(){
        public void onReceive(Context c, Intent intent) {
            if(!"com.spotify.music".equals(intent.getStringExtra(AudioEffect.EXTRA_PACKAGE_NAME))) return;
            int id=intent.getIntExtra(AudioEffect.EXTRA_AUDIO_SESSION,0);
            if(id<=0) return;
            if(AudioEffect.ACTION_CLOSE_AUDIO_EFFECT_CONTROL_SESSION.equals(intent.getAction())){
                if(session==id) close("Spotify закрыл аудиосессию");
                return;
            }
            if(!AudioEffect.ACTION_OPEN_AUDIO_EFFECT_CONTROL_SESSION.equals(intent.getAction())) return;
            if(session==id && fx!=null) return;
            close("Подключение…");
            try {
                DynamicsProcessing.Config config=new DynamicsProcessing.Config.Builder(
                    0,2,false,0,false,0,false,0,false).build();
                fx=new DynamicsProcessing(0,id,config);
                session=id;
                reset();
            } catch(RuntimeException ex){ fail(ex); }
        }
    };
    protected void onServiceConnected(){
        super.onServiceConnected();
        live=this;
        stage="Подключена";
        try {
        audio=getSystemService(AudioManager.class);
        if(!registered){
            IntentFilter filter=new IntentFilter(AudioEffect.ACTION_OPEN_AUDIO_EFFECT_CONTROL_SESSION);
            filter.addAction(AudioEffect.ACTION_CLOSE_AUDIO_EFFECT_CONTROL_SESSION);
            registerReceiver(sessions,filter,Context.RECEIVER_EXPORTED);
            registered=true;
        }
        status="Ожидаю аудиосессию Spotify";
        } catch(RuntimeException ex) {
            status="Ошибка подключения аудио · "+ex.getClass().getSimpleName();
        }
    }
    int count(){ return getSharedPreferences("fine",0).getInt("n",2); }
    void reset(){
        fraction=0;
        if(fx==null) return;
        try {
            if(!fx.hasControl()) throw new IllegalStateException();
            fx.setInputGainAllChannelsTo(0f);
            if(fx.setEnabled(count()>1)!=AudioEffect.SUCCESS) throw new IllegalStateException();
            status=count()>1?"Spotify подключён · "+count()+"×":"Обычный шаг";
        } catch(RuntimeException ex){fail(ex);}
    }
    void fail(RuntimeException ex){close("Штатный шаг · "+ex.getClass().getSimpleName());}
    void close(String message){
        if(fx!=null){
            try { if(fx.hasControl()) fx.setEnabled(false); } catch(RuntimeException ignored){}
            try { fx.release(); } catch(RuntimeException ignored){}
        }
        fx=null; session=0; fraction=0; status=message;
    }
    public void onAccessibilityEvent(AccessibilityEvent e){}
    public void onInterrupt(){reset();}
    public void onDestroy(){
        stage="Остановлена системой или пользователем";
        if(registered) unregisterReceiver(sessions);
        close("Служба выключена"); live=null; super.onDestroy();
    }
    protected boolean onKeyEvent(KeyEvent e){
        int code=e.getKeyCode();
        boolean plus=code==KeyEvent.KEYCODE_VOLUME_UP;
        if(!plus && code!=KeyEvent.KEYCODE_VOLUME_DOWN) return false;
        receivedVolume=true;
        boolean captured=plus?up:down;
        if(e.getAction()==KeyEvent.ACTION_UP){
            if(plus) up=false; else down=false;
            return captured;
        }
        if(e.getAction()!=KeyEvent.ACTION_DOWN) return false;
        boolean repeat=e.getRepeatCount()>0;
        if(repeat && !captured) return false;
        boolean used=false;
        try { used=step(plus?1:-1); } catch(RuntimeException ex){fail(ex);}
        if(!repeat){ if(plus) up=used; else down=used; }
        return repeat?captured:used;
    }
    boolean step(int dir){
        int n=count();
        if(n<2 || fx==null || audio.getMode()!=MODE_NORMAL || !audio.isMusicActive()
                || audio.isVolumeFixed() || audio.isStreamMute(M)) return false;
        if(!fx.hasControl() || !fx.getEnabled()){close("Эффект недоступен");return false;}
        int current=audio.getStreamVolume(M), max=audio.getStreamMaxVolume(M);
        List<AudioDeviceInfo> outputs=audio.getAudioDevicesForAttributes(media);
        if(outputs.size()!=1 || current<1){reset();return false;}
        AudioDeviceInfo device=outputs.get(0);
        if(index!=current || route!=device.getId()) reset();
        if(fx==null) return false;
        route=device.getId();
        if((current==1 && dir<0) || (current==max && fraction==0 && dir>0)) return false;
        int p=Steps.next(current,fraction,n,max,dir);
        int target=Steps.ceiling(p,n);
        int part=target*n-p;
        float gain=part==0?0:Steps.gain(audio.getStreamVolumeDb(M,target,device.getType()),
                audio.getStreamVolumeDb(M,target-1,device.getType()),part,n);
        if(!Float.isFinite(gain)){reset();status="Неизвестная шкала · штатный шаг";return false;}
        // Attenuate before raising the index. Lower the index before releasing attenuation.
        boolean moved=false;
        try {
            if(target>=current) fx.setInputGainAllChannelsTo(gain);
            if(target!=current){
                audio.setStreamVolume(M,target,FLAG_SHOW_UI);
                moved=true;
                if(audio.getStreamVolume(M)!=target){reset();return true;}
            } else audio.adjustStreamVolume(M,ADJUST_SAME,FLAG_SHOW_UI);
            if(target<current) fx.setInputGainAllChannelsTo(gain);
            index=target; fraction=part;
            status=String.format(java.util.Locale.ROOT,"Spotify · %d/%d · %.2f дБ",index,max,gain);
            return true;
        } catch(RuntimeException ex){fail(ex);return moved;}
    }
}
