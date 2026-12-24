package dev.glide.edge;

import android.app.AlertDialog;
import android.content.*;
import android.os.Bundle;
import android.text.InputFilter;
import android.view.*;
import android.widget.*;
import org.json.*;
import java.util.*;

public final class PresetActivity extends SettingsPage {
    private SharedPreferences library;
    private static final String STORE="presets";
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        library=getSharedPreferences(STORE,MODE_PRIVATE);
        render();
    }

    static void backupUpgrade(Context context,SharedPreferences prefs) {
        SharedPreferences lib=context.getSharedPreferences(STORE,MODE_PRIVATE);
        SharedPreferences device=context.getSharedPreferences(Startup.STORE,MODE_PRIVATE);
        if(device.getBoolean("migrated14",false)) return;
        if(!prefs.getAll().isEmpty() && !lib.contains("Before 1.4"))
            lib.edit().putString("Before 1.4",new JSONObject(prefs.getAll()).toString()).apply();
        device.edit().putBoolean("migrated14",true).apply();
    }

    private void render() {
        body.removeAllViews();
        LinearLayout header=stack(true);
        header.addView(label("Presets",26,WHITE,true),weight());
        TextView done=action("Done");
        done.setOnClickListener(v->finish());
        header.addView(done); add(header,0);
        add(label("Save the current look, controls, gestures and positions together. Phone levels and startup stay independent.",15,SOFT,false),12);
        TextView create=action("＋  Save current setup");
        create.setBackground(dev.glide.edge.Art.round(this,MINT,26));
        create.setTextColor(INK);
        create.setOnClickListener(v->name(null));
        add(create,18);
        ArrayList<String> names=new ArrayList<>(library.getAll().keySet());
        names.sort(String.CASE_INSENSITIVE_ORDER);
        for(String key:names) {
            LinearLayout card=stack(false);
            card.setPadding(d(16),d(14),d(16),d(8));
            card.setBackground(dev.glide.edge.Art.round(this,SURFACE,22));
            String raw=library.getString(key,"{}");
            try {
                JSONObject record=new JSONObject(raw);
                card.addView(label(key,19,WHITE,true));
                int style=record.optInt(Look.STYLE,Look.RIPPLE);
                int palette=record.optInt(Look.PALETTE,0);
                String note=Look.STYLES[style]+"  ·  "+Look.COLORS[palette]+"  ·  "+(record.optBoolean(Look.DAY)?"Light":"Dark");
                card.addView(label(note,14,SOFT,false));
                card.addView(label("Upper "+Look.SWIPES[record.optInt(Look.TOP,0)]+"   /   Lower "+Look.SWIPES[record.optInt(Look.BOTTOM,1)],14,SOFT,false));
                LinearLayout commands=stack(true);
                TextView use=action("Apply");
                use.setOnClickListener(v->apply(record,key));
                commands.addView(use,weight());
                TextView more=action("Manage");
                more.setOnClickListener(v->new AlertDialog.Builder(this).setTitle(key)
                        .setItems(new String[]{"Update from current setup","Rename","Delete"},(dialog,which)->{
                            if(which==1) name(key);
                            else confirm(which==0?"Replace this preset with your current setup?":"Delete this preset?",()->{
                                if(which==0) library.edit().putString(key,new JSONObject(prefs.getAll()).toString()).apply();
                                else library.edit().remove(key).apply();
                                render();
                            });
                        }).show());
                commands.addView(more,weight());
                card.addView(commands);
            } catch(JSONException | IndexOutOfBoundsException error) {
                card.addView(label("Preset unavailable",14,PEACH,false));
            }
            add(card,14);
        }
    }
    private void name(String old) {
        EditText field=new EditText(this);
        field.setSingleLine(true);
        field.setFilters(new InputFilter[]{new InputFilter.LengthFilter(48)});
        field.setText(old==null?"":old);
        field.selectAll();
        LinearLayout input=stack(false);
        input.setPadding(d(20),d(10),d(20),0);
        input.addView(field);
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle(old==null?"Save preset":"Rename preset")
                .setView(input).setPositiveButton("Save",null)
                .setNegativeButton("Cancel",null).create();
        dialog.setOnShowListener(x->dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{
            String key=field.getText().toString().trim();
            if(key.isEmpty() || library.contains(key)&&!key.equals(old)) {
                field.setError(key.isEmpty()?"Enter a name":"Choose another name");
                return;
            }
            var edit=library.edit();
            String data=old==null?new JSONObject(prefs.getAll()).toString():library.getString(old,"{}");
            if(old!=null) edit.remove(old);
            edit.putString(key,data).apply(); dialog.dismiss(); render();
        }));
        dialog.show();
    }
    private void confirm(String message,Runnable onYes) {
        new AlertDialog.Builder(this).setMessage(message).setPositiveButton("Confirm",(d,w)->onYes.run())
                .setNegativeButton("Cancel",null).show();
    }
    private void apply(JSONObject data,String name) {
        var editor=prefs.edit().clear();
        for(Iterator<String> it=data.keys();it.hasNext();) {
            String key=it.next();
            Object v=data.opt(key);
            if(v instanceof Boolean flag) editor.putBoolean(key,flag);
            else if(v instanceof Number n) editor.putInt(key,n.intValue());
            else if(v instanceof String text) editor.putString(key,text);
        }
        editor.apply();
        Toast.makeText(this,"Applied "+name,Toast.LENGTH_SHORT).show();
        setResult(RESULT_OK);
        finish();
    }
}
