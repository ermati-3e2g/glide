package dev.glide.edge;

import android.app.AlertDialog;
import android.content.*;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputFilter;
import android.view.*;
import android.widget.*;
import androidx.core.content.FileProvider;
import org.json.*;
import java.io.*;
import java.util.*;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public final class PresetActivity extends SettingsPage {
    private SharedPreferences library;
    private static final String STORE="presets";
    private static final int IMPORT = 1, EXPORT = 2;
    private static final Executor IO = Executors.newSingleThreadExecutor();
    private String exporting;
    private Uri importing;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        library=getSharedPreferences(STORE,MODE_PRIVATE);
        render();
        if (state != null) {
            exporting = state.getString("exporting");
            importing = state.getParcelable("importing", Uri.class);
            if (importing != null) readFile(importing);
        }
    }

    @Override protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putString("exporting", exporting);
        out.putParcelable("importing", importing);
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
        add(label("Save your look, controls, gestures and positions together.",15,SOFT,false),12);
        TextView create=action("＋  Save current setup");
        create.setBackground(dev.glide.edge.Art.round(this,MINT,26));
        create.setTextColor(INK);
        create.setOnClickListener(v->name(null));
        add(create,18);
        ArrayList<String> names=new ArrayList<>(library.getAll().keySet());
        LinearLayout files = stack(true);
        TextView open = action("Import");
        open.setOnClickListener(v -> pickFile());
        files.addView(open, weight());
        TextView backup = action("Export all");
        backup.setEnabled(!names.isEmpty());
        backup.setAlpha(names.isEmpty() ? .45f : 1f);
        backup.setOnClickListener(v -> export(null));
        var slot = weight();
        slot.setMarginStart(d(10));
        files.addView(backup, slot);
        add(files, 10);
        add(label("Export a backup before reinstalling. Shared files include preset names and settings.",13,SOFT,false),10);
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
                boolean custom=record.has(Look.VOLUME_INK)||record.has(Look.LIGHT_INK);
                String theme=record.optBoolean(Look.FOLLOW_SYSTEM)?"System":record.optBoolean(Look.DAY)?"Light":"Dark";
                String note=Look.STYLES[style]+"  ·  "+(custom?"Custom":Look.COLORS[palette])+"  ·  "+theme;
                card.addView(label(note,14,SOFT,false));
                card.addView(label("Upper "+Look.SWIPES[record.optInt(Look.TOP,0)]+"   /   Lower "+Look.SWIPES[record.optInt(Look.BOTTOM,1)],14,SOFT,false));
                LinearLayout commands=stack(true);
                TextView use=action("Apply");
                use.setOnClickListener(v->apply(record,key));
                commands.addView(use,weight());
                TextView share = action("Share");
                share.setOnClickListener(v -> transfer(key, null));
                commands.addView(share, weight());
                TextView more=action("Manage");
                more.setOnClickListener(v->new AlertDialog.Builder(this).setTitle(key)
                        .setItems(new String[]{"Update from current setup","Rename","Export to file","Delete"},(dialog,which)->{
                            if(which==1) name(key);
                            else if(which==2) export(key);
                            else confirm(which==0?"Replace this preset with your current setup?":"Delete this preset?",()->{
                                if(which==0) library.edit().putString(key,new JSONObject(prefs.getAll()).toString()).apply();
                                else library.edit().remove(key).apply();
                                render();
                            });
                        }).show());
                commands.addView(more,weight());
                for (TextView button : new TextView[]{use, share, more}) button.setPadding(d(4),0,d(4),0);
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
        field.setFilters(new InputFilter[]{new InputFilter.LengthFilter(PresetFile.NAME_LIMIT)});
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
            if(!PresetFile.validName(key) || library.contains(key)&&!key.equals(old)) {
                field.setError(!PresetFile.validName(key)?"Enter a valid name":"Choose another name");
                return;
            }
            var edit=library.edit();
            String data=old==null?new JSONObject(prefs.getAll()).toString():library.getString(old,"{}");
            if(old!=null) edit.remove(old);
            edit.putString(key,data).apply(); dialog.dismiss(); render();
        }));
        dialog.show();
    }
    private void pickFile() {
        Intent open = new Intent(Intent.ACTION_OPEN_DOCUMENT)
                .addCategory(Intent.CATEGORY_OPENABLE)
                .setType("*/*");
        launchPicker(open, IMPORT);
    }

    private void export(String key) {
        exporting = key;
        Intent save = new Intent(Intent.ACTION_CREATE_DOCUMENT)
                .addCategory(Intent.CATEGORY_OPENABLE)
                .setType(PresetFile.MIME)
                .putExtra(Intent.EXTRA_TITLE, fileName(key));
        launchPicker(save, EXPORT);
    }

    private String fileName(String key) {
        if (key == null) return "Glide-backup.json";
        String safe = key.replaceAll("[^\\p{L}\\p{N} _-]+", "-");
        return "Glide-" + safe + ".json";
    }

    private void launchPicker(Intent intent, int request) {
        try {
            startActivityForResult(intent, request);
        } catch (ActivityNotFoundException e) {
            notice("Android’s file picker is unavailable.");
        }
    }

    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (result != RESULT_OK || data == null || data.getData() == null) return;
        Uri uri = data.getData();
        if (!ContentResolver.SCHEME_CONTENT.equals(uri.getScheme())) {
            notice("Choose a file using Android’s file picker.");
            return;
        }
        if (request == IMPORT) readFile(uri);
        if (request == EXPORT) transfer(exporting, uri);
    }

    private void notice(String message) {
        runOnUiThread(() -> Toast.makeText(getApplicationContext(), message, Toast.LENGTH_LONG).show());
    }

    // A null destination requests a temporary share. Only saved presets can be sent.
    private void transfer(String key, Uri destination) {
        Map<String, ?> selected = key == null ? library.getAll()
                : Collections.singletonMap(key, library.getString(key, null));
        IO.execute(() -> {
            try {
                byte[] bytes = PresetFile.encode(selected);
                if (destination == null) {
                    Uri uri = shareFile(bytes, fileName(key));
                    runOnUiThread(() -> share(uri));
                    return;
                }
                try (OutputStream out = getContentResolver().openOutputStream(destination, "wt")) {
                    if (out == null) throw new IOException("No output stream");
                    out.write(bytes);
                }
                notice(selected.size() == 1 ? "Preset exported" : selected.size() + " presets exported");
            } catch (IOException | JSONException | RuntimeException e) {
                notice("Couldn’t export presets. Check the destination and try again.");
            }
        });
    }

    private Uri shareFile(byte[] bytes, String name) throws IOException {
        File folder = new File(getCacheDir(), "shared-presets");
        if (!folder.isDirectory() && !folder.mkdirs()) throw new IOException("No cache directory");
        File[] old = folder.listFiles();
        long cutoff = System.currentTimeMillis() - 86_400_000L;
        if (old != null) {
            for (File file : old) if (file.lastModified() < cutoff) file.delete();
        }
        File file = File.createTempFile("design-", ".json", folder);
        try (FileOutputStream out = new FileOutputStream(file)) {
            out.write(bytes);
        }
        return FileProvider.getUriForFile(this, getPackageName() + ".presets", file, name);
    }

    private void share(Uri uri) {
        if (isFinishing() || isDestroyed()) return;
        Intent send = new Intent(Intent.ACTION_SEND).setType(PresetFile.MIME)
                .putExtra(Intent.EXTRA_STREAM, uri)
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        send.setClipData(ClipData.newRawUri("Glide preset", uri));
        try {
            startActivity(Intent.createChooser(send, "Share preset"));
        } catch (ActivityNotFoundException e) {
            notice("Use Manage → Export to file to save this preset.");
        }
    }

    private void readFile(Uri uri) {
        importing = uri;
        IO.execute(() -> {
            try (InputStream in = getContentResolver().openInputStream(uri)) {
                if (in == null) throw new IOException("No input stream");
                Map<String, String> records = PresetFile.decode(in);
                runOnUiThread(() -> {
                    if (uri.equals(importing) && !isFinishing() && !isDestroyed()) review(records);
                });
            } catch (IOException | RuntimeException e) {
                runOnUiThread(() -> {
                    if (isDestroyed() || !uri.equals(importing)) return;
                    importing = null;
                    notice("Couldn’t read this file. Choose a Glide preset or backup in JSON format.");
                });
            }
        });
    }

    private void review(Map<String, String> records) {
        Map<String, ?> before = library.getAll();
        PresetFile.ImportPlan plan;
        try {
            plan = PresetFile.plan(before, records);
        } catch (JSONException e) {
            importing = null;
            notice("Couldn’t compare the saved presets.");
            return;
        }
        int count = plan.additions().size();
        if (count == 0) {
            importing = null;
            notice("These presets are already saved.");
            return;
        }
        StringBuilder summary = new StringBuilder();
        int shown = 0;
        for (String name : plan.additions().keySet()) {
            if (shown == 8) break;
            summary.append("•  ").append(name).append('\n');
            shown++;
        }
        if (shown < count) summary.append("and ").append(count-shown).append(" more\n");
        if (plan.renamed() > 0) summary.append("\nRenamed to keep both copies · ").append(plan.renamed());
        if (plan.duplicates() > 0) summary.append("\nAlready saved · ").append(plan.duplicates());
        summary.append("\n\nYour current setup stays active until you tap Apply.");
        new AlertDialog.Builder(this)
                .setTitle(count == 1 ? "Import this preset?" : "Import " + count + " presets?")
                .setMessage(summary)
                .setNegativeButton("Cancel", (dialog, which) -> importing = null)
                .setOnCancelListener(dialog -> importing = null)
                .setPositiveButton("Import", (dialog, which) -> {
                    if (!library.getAll().equals(before)) {
                        review(records);
                        return;
                    }
                    importing = null;
                    var edit = library.edit();
                    plan.additions().forEach(edit::putString);
                    edit.apply();
                    render();
                    notice(count == 1 ? "Preset imported" : count + " presets imported");
                }).show();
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
