package com.example.gameboost;
import android.content.Context;
import android.provider.Settings;
final class GroupState {
    static final String KEY = "net_mutual_aid_state";
    static int read(Context c) {
        try { return Settings.Global.getInt(c.getContentResolver(), KEY, -1); }
        catch (RuntimeException ex) { return -1; }
    }
    private GroupState() {}
}
