package com.example.gameboost;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.graphics.drawable.Icon;
import android.net.Uri;
import android.net.wifi.WifiManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.widget.Toast;
import java.util.Arrays;
public final class MainActivity extends Activity {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private int attempts;
    private boolean started;
    @Override public void onCreate(Bundle b) {
        super.onCreate(b); registerShortcuts();
        int requested = getIntent().getIntExtra("requested_action", 1);
        if (requested < 0 || requested > 3) requested = 0;
        final int action = requested;
        if (!getPreferences(0).getBoolean("guide_seen", false)) {
            new AlertDialog.Builder(this).setTitle("首次使用 · WLAN 权限")
                .setMessage("创建或加入会关闭 WLAN 并使用移动数据。请在应用权限管理中允许开启/关闭 WLAN；永久授权必须由你在系统中选择。磁贴再次短按将开启 WLAN 并退出组网，无论组网前 WLAN 是否开启。")
                .setPositiveButton("前往应用权限", (d,w) -> {
                    try { startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:"+getPackageName()))); }
                    catch (RuntimeException e) { Toast.makeText(this,"请在系统设置中授权",Toast.LENGTH_SHORT).show(); }
                    finish();
                }).setNeutralButton("已授权，继续", (d,w) -> { getPreferences(0).edit().putBoolean("guide_seen",true).apply(); runAction(action); })
                .setNegativeButton("取消",(d,w)->finish()).setOnCancelListener(d->finish()).show();
        } else runAction(action);
    }
    private void registerShortcuts() {
        try {
            ShortcutManager m = getSystemService(ShortcutManager.class); if (m==null) return;
            m.setDynamicShortcuts(Arrays.asList(shortcut("create","我要创建",1), shortcut("join","我要加入",2), shortcut("manage","组网设置",0), shortcut("restore","恢复 WLAN",3)));
        } catch (RuntimeException ignored) {}
    }
    private ShortcutInfo shortcut(String id,String name,int action) {
        return new ShortcutInfo.Builder(this,id).setShortLabel(name).setIcon(Icon.createWithResource(this,R.drawable.ic_boost))
            .setIntent(new Intent(this,MainActivity.class).setAction(Intent.ACTION_VIEW).putExtra("requested_action",action)).build();
    }
    private void runAction(int action) {
        if (started) return; started=true;
        int state=GroupState.read(this);
        if (action==0) { openNative(0); return; }
        WifiManager wifi=(WifiManager)getApplicationContext().getSystemService(WIFI_SERVICE);
        if (action==3) {
            try { if(wifi==null || !wifi.setWifiEnabled(true)) Toast.makeText(this,"请手动打开 WLAN",Toast.LENGTH_SHORT).show(); }
            catch(RuntimeException e){Toast.makeText(this,"请手动打开 WLAN",Toast.LENGTH_SHORT).show();} finish(); return;
        }
        if (state==2) { Toast.makeText(this,"已有加速群组；短按磁贴可退出",Toast.LENGTH_SHORT).show(); finish(); return; }
        if (state!=0) { Toast.makeText(this,"组网状态未确认，请使用原生页面",Toast.LENGTH_SHORT).show(); openNative(0); return; }
        try {
            if(wifi!=null && wifi.getWifiState()!=WifiManager.WIFI_STATE_DISABLED) {
                if(wifi.setWifiEnabled(false)) { waitForWifi(wifi,action); return; }
            }
        } catch(RuntimeException ignored) {}
        openNative(action);
    }
    private void waitForWifi(WifiManager wifi,int action) {
        if(isFinishing() || isDestroyed()) return;
        try { if(wifi.getWifiState()==WifiManager.WIFI_STATE_DISABLED || ++attempts>=25) {openNative(action);return;} }
        catch(RuntimeException e){openNative(action);return;}
        handler.postDelayed(()->waitForWifi(wifi,action),200);
    }
    private void openNative(int action) {
        try { startActivity(new Intent().setClassName("com.android.phone","com.android.phone.vivo.netmutual.VivoNetMutualAidSettings").putExtra("vivo_net_mutual_action",action)); }
        catch(RuntimeException e){Toast.makeText(this,"无法调用 vivo 组网设置，请手动打开",Toast.LENGTH_LONG).show();}
        finish();
    }
    @Override public void onDestroy(){handler.removeCallbacksAndMessages(null);super.onDestroy();}
}
