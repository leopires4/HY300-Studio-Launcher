package br.studio.hy300;
import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.provider.Settings;
import android.view.View;
import android.widget.*;
import java.util.*;
public class MainActivity extends Activity {
 LinearLayout body; int theme=0; String mode="Cinema";
 int[] backgrounds={0xff101722,0xff171717,0xff161129,0xff10231d};
 int[] accents={0xff254d78,0xff414141,0xff51377c,0xff285b47};
 @Override public void onCreate(Bundle b){super.onCreate(b); theme=getPreferences(0).getInt("theme",0); mode=getPreferences(0).getString("mode","Cinema"); render();}
 int dp(int n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
 GradientDrawable bg(int c){GradientDrawable d=new GradientDrawable();d.setColor(c);d.setCornerRadius(dp(8));return d;}
 Button button(String s,Runnable r){Button b=new Button(this);b.setText(s);b.setAllCaps(false);b.setTextColor(Color.WHITE);b.setTextSize(16);b.setFocusable(true);StateListDrawable d=new StateListDrawable();d.addState(new int[]{android.R.attr.state_focused},bg(0xff426da5));d.addState(new int[]{},bg(accents[theme]));b.setBackground(d);b.setOnClickListener(v->r.run());return b;}
 void text(String s,int size){TextView t=new TextView(this);t.setText(s);t.setTextColor(Color.WHITE);t.setTextSize(size);t.setPadding(0,dp(6),0,dp(6));body.addView(t);}
 void row(String[] names,Runnable[] actions){LinearLayout l=new LinearLayout(this);l.setOrientation(0);for(int i=0;i<names.length;i++){Button b=button(names[i],actions[i]);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(48),1);p.setMargins(dp(3),dp(3),dp(3),dp(3));l.addView(b,p);}body.addView(l);}
 void setMode(String m){mode=m;getPreferences(0).edit().putString("mode",m).apply();render();}
 void launch(Intent i){try{startActivity(i);}catch(Exception e){Toast.makeText(this,"Função indisponível neste firmware",Toast.LENGTH_SHORT).show();}}
 Set<String> favorites(){return new HashSet<>(getPreferences(0).getStringSet("favorites",new HashSet<String>()));}
 void toggleFavorite(String pkg){Set<String> f=favorites();if(!f.add(pkg))f.remove(pkg);getPreferences(0).edit().putStringSet("favorites",f).apply();render();}
 void appRow(List<ResolveInfo> entries){LinearLayout l=new LinearLayout(this);l.setOrientation(0);for(ResolveInfo ri:entries){String pkg=ri.activityInfo.packageName;Button b=button((favorites().contains(pkg)?"★ ":"")+ri.loadLabel(getPackageManager()),()->launch(new Intent(Intent.ACTION_MAIN).setClassName(pkg,ri.activityInfo.name)));b.setOnLongClickListener(v->{toggleFavorite(pkg);return true;});LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(62),1);p.setMargins(dp(3),dp(3),dp(3),dp(3));l.addView(b,p);}body.addView(l);}
 void render(){ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);body=new LinearLayout(this);body.setOrientation(1);body.setPadding(dp(24),dp(12),dp(24),dp(12));body.setBackgroundColor(backgrounds[theme]);scroll.addView(body);setContentView(scroll);
 text("HY300 STUDIO 0.2  /  "+mode,26);row(new String[]{"Cinema","Desempenho","Apresentação"},new Runnable[]{()->setMode("Cinema"),()->setMode("Desempenho"),()->setMode("Apresentação")});
 row(new String[]{"Configurações","Tema","Voltar ao sistema"},new Runnable[]{()->launch(new Intent(Settings.ACTION_SETTINGS)),()->{theme=(theme+1)%backgrounds.length;getPreferences(0).edit().putInt("theme",theme).apply();render();},()->finish()});
 text("Aplicativos instalados",20);Map<String,ResolveInfo> apps=new TreeMap<>();for(String category:new String[]{Intent.CATEGORY_LEANBACK_LAUNCHER,Intent.CATEGORY_LAUNCHER}){Intent q=new Intent(Intent.ACTION_MAIN).addCategory(category);for(ResolveInfo ri:getPackageManager().queryIntentActivities(q,0)){if(!ri.activityInfo.packageName.equals(getPackageName()))apps.put(ri.loadLabel(getPackageManager()).toString()+" — "+ri.activityInfo.packageName,ri);}}
 List<ResolveInfo> sorted=new ArrayList<>(apps.values());Set<String> f=favorites();sorted.sort((x,y)->Boolean.compare(f.contains(y.activityInfo.packageName),f.contains(x.activityInfo.packageName)));text("Mantenha OK pressionado para marcar ou remover favoritos.",12);for(int i=0;i<sorted.size();i+=3)appRow(sorted.subList(i,Math.min(i+3,sorted.size())));
 text("Protótipo: modos alteram a apresentação, não o desempenho físico.",12);
 }
}
