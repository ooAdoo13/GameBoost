package com.example.gameboost;
import android.app.PendingIntent;
import android.content.Intent;
import android.database.ContentObserver;
import android.os.Build;
import android.net.wifi.WifiManager;
import android.widget.Toast;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;
public final class BoostTileService extends TileService {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean listening, registered, stopping;
    private int stopAttempts;
    private final ContentObserver observer = new ContentObserver(handler) {
        @Override public void onChange(boolean selfChange) { refresh(); }
    };
    private final Runnable poll = new Runnable() {
        @Override public void run() { if (listening) { refresh(); handler.postDelayed(this, 800); } }
    };
    private void refresh() {
        Tile tile = getQsTile();
        if (tile == null) return;
        int state = GroupState.read(this);
        tile.setLabel("组网加速");
        tile.setState(state == 2 ? Tile.STATE_ACTIVE : state == 0 ? Tile.STATE_INACTIVE : Tile.STATE_UNAVAILABLE);
        if (Build.VERSION.SDK_INT >= 29) tile.setSubtitle(state == 2 ? "已组网" : state == 0 ? "未组网" : "状态待确认");
        tile.updateTile();
    }
    @Override public void onTileAdded() { super.onTileAdded(); refresh(); }
    @Override public void onStartListening() {
        super.onStartListening(); listening = true;
        if (!registered) try {
            getContentResolver().registerContentObserver(Settings.Global.getUriFor(GroupState.KEY), false, observer);
            registered = true;
        } catch (RuntimeException ignored) { /* polling remains available */ }
        handler.removeCallbacks(poll); poll.run();
    }
    private void stopWatching() {
        listening = false; handler.removeCallbacks(poll);
        if (registered) { getContentResolver().unregisterContentObserver(observer); registered = false; }
    }
    @Override public void onStopListening() { stopWatching(); super.onStopListening(); }
    @Override public void onDestroy() { stopWatching(); handler.removeCallbacksAndMessages(null); super.onDestroy(); }
    // Enable WLAN through its normal API; never write a fabricated group state.
    private void stopGroup() {
        if (stopping) return;
        stopping = true; stopAttempts = 0;
        try {
            WifiManager wifi = (WifiManager) getApplicationContext().getSystemService(WIFI_SERVICE);
            if (wifi == null || (!wifi.isWifiEnabled() && !wifi.setWifiEnabled(true))) {
                stopping = false;
                Toast.makeText(this, "无法开启 WLAN，请检查权限或手动退出组网", Toast.LENGTH_LONG).show();
                refresh(); return;
            }
        } catch (RuntimeException e) {
            stopping = false;
            Toast.makeText(this, "请允许开启/关闭 WLAN", Toast.LENGTH_LONG).show();
            refresh(); return;
        }
        handler.postDelayed(this::checkStop, 250);
    }
    private void checkStop() {
        refresh();
        if (GroupState.read(this) == 0) { stopping = false; return; }
        if (++stopAttempts >= 40) {
            stopping = false;
            Toast.makeText(this, "尚未确认组网退出，请检查 WLAN 和原生组网状态", Toast.LENGTH_LONG).show();
            return;
        }
        handler.postDelayed(this::checkStop, 250);
    }
    @Override public void onClick() {
        super.onClick(); refresh();
        if (stopping) return;
        int state = GroupState.read(this);
        if (state == 2) { stopGroup(); return; }
        if (state != 0) {
            Toast.makeText(this, "组网状态未确认，请稍后重试", Toast.LENGTH_SHORT).show();
            return;
        }
        Intent i = new Intent(this, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK).putExtra("requested_action", 1);
        if (Build.VERSION.SDK_INT >= 34) startActivityAndCollapse(PendingIntent.getActivity(this, 100, i, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT));
        else startActivityAndCollapse(i);
    }
}
