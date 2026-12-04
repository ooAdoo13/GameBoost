package com.example.gameboost;
import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;
public final class MenuActivity extends Activity {
    private Dialog panel;
    private int dp(float v){return Math.round(v*getResources().getDisplayMetrics().density);}
    private GradientDrawable glass(boolean blur){
        GradientDrawable d=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{blur?0x955D708B:0xF040526B,blur?0x60212F48:0xF0202C43,blur?0x904F627D:0xF034455D});
        d.setCornerRadius(dp(30));d.setStroke(dp(1),0x88FFFFFF);return d;
    }
    @Override public void onCreate(Bundle b){super.onCreate(b);
        panel=new Dialog(this);panel.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout body=new LinearLayout(this);body.setOrientation(LinearLayout.VERTICAL);body.setPadding(dp(22),dp(22),dp(22),dp(18));
        TextView title=text("游戏组网加速",22,0xFFFFFFFF);title.setTypeface(null,Typeface.BOLD);body.addView(title);
        TextView subtitle=text(GroupState.read(this)==2?"当前已组网 · 短按磁贴可退出":"选择你的组网方式",13,0xFFD0DEED);subtitle.setPadding(0,dp(7),0,dp(18));body.addView(subtitle);
        addRow(body,"＋","我要创建","创建新的加速群组",1);addRow(body,"↗","我要加入","输入四位数字口令",2);
        panel.setContentView(body);panel.setOnDismissListener(d->finish());panel.show();
        Window w=panel.getWindow();if(w!=null){
            w.setBackgroundDrawableResource(android.R.color.transparent);
            w.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            w.setGravity(Gravity.CENTER);
            w.setLayout(Math.min(dp(350),getResources().getDisplayMetrics().widthPixels-dp(40)),WindowManager.LayoutParams.WRAP_CONTENT);
            if(Build.VERSION.SDK_INT>=31){
                WindowManager wm=getSystemService(WindowManager.class);
                java.util.function.Consumer<Boolean> apply=enabled->{
                    body.setBackground(glass(enabled));
                    // The blur applies to the real window, not a blurred text layer.
                    w.setBackgroundDrawable(glass(enabled));body.setBackgroundColor(Color.TRANSPARENT);
                    w.setBackgroundBlurRadius(enabled?dp(34):0);
                    WindowManager.LayoutParams a=w.getAttributes();
                    if(enabled)a.flags|=WindowManager.LayoutParams.FLAG_BLUR_BEHIND;else a.flags&=~WindowManager.LayoutParams.FLAG_BLUR_BEHIND;
                    a.setBlurBehindRadius(enabled?dp(12):0);a.dimAmount=enabled?.16f:.28f;w.setAttributes(a);
                };
                apply.accept(wm!=null&&wm.isCrossWindowBlurEnabled());
                if(wm!=null){wm.addCrossWindowBlurEnabledListener(getMainExecutor(),apply);w.getDecorView().addOnAttachStateChangeListener(new View.OnAttachStateChangeListener(){public void onViewAttachedToWindow(View v){}public void onViewDetachedFromWindow(View v){wm.removeCrossWindowBlurEnabledListener(apply);}});}
            }else {w.setBackgroundDrawable(glass(false));w.setDimAmount(.28f);}
        }
    }
    private TextView text(String s,int sp,int color){TextView t=new TextView(this);t.setText(s);t.setTextSize(sp);t.setTextColor(color);return t;}
    private void addRow(LinearLayout body,String icon,String title,String sub,int action){
        LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);row.setPadding(dp(13),dp(13),dp(13),dp(13));
        GradientDrawable d=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0x3DFFFFFF,0x13FFFFFF});d.setCornerRadius(dp(20));d.setStroke(dp(1),0x35FFFFFF);row.setBackground(d);
        TextView ico=text(icon,26,0xFFDFEEFF);ico.setGravity(Gravity.CENTER);row.addView(ico,new LinearLayout.LayoutParams(dp(42),dp(42)));
        LinearLayout words=new LinearLayout(this);words.setOrientation(LinearLayout.VERTICAL);TextView t=text(title,17,Color.WHITE);t.setTypeface(null,Typeface.BOLD);words.addView(t);words.addView(text(sub,12,0xFFD0DEED));row.addView(words,new LinearLayout.LayoutParams(0,-2,1));row.addView(text("›",24,0xFFDFEEFF));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(10);body.addView(row,lp);row.setOnClickListener(v->{startActivity(new Intent(this,MainActivity.class).putExtra("requested_action",action));finish();});
    }
}
