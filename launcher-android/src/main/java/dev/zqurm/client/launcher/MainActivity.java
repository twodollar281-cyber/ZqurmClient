package dev.zqurm.client.launcher;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.animation.ValueAnimator;
import android.widget.*;
import android.content.SharedPreferences;
import java.util.*;

public class MainActivity extends Activity {
    private static final String PREFS = "zqurm_launcher";
    private static final String KEY_PROFILE = "profile";
    private static final String KEY_VERSION = "version";
    private LinearLayout root, profileRow;
    private TextView profileName, status;
    private Spinner versionSpinner;
    private String selectedProfile = "Player";
    private String selectedVersion = "1.20.1";
    private SharedPreferences prefs;
    private int glow = 0;

    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }
    private GradientDrawable shape(int color, int stroke, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color); d.setCornerRadius(dp(radius));
        if (stroke != 0) d.setStroke(dp(1), stroke);
        return d;
    }
    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(value); t.setTextSize(size);
        t.setTextColor(color); if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }
    private LinearLayout vertical() {
        LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); return l;
    }
    private void pad(View v, int h, int top, int bottom) { v.setPadding(dp(h), dp(top), dp(h), dp(bottom)); }
    private LinearLayout.LayoutParams lp(int w, int h) { return new LinearLayout.LayoutParams(w < 0 ? w : dp(w), h < 0 ? h : dp(h)); }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        selectedProfile = prefs.getString(KEY_PROFILE, "Player");
        selectedVersion = prefs.getString(KEY_VERSION, "1.20.1");
        buildUi();
    }

    private void buildUi() {
        root = vertical();
        root.setPadding(dp(20), dp(22), dp(20), dp(22));
        root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{0xFF071326, 0xFF0B1D3B, 0xFF10152D}));
        ScrollView scroll = new ScrollView(this); scroll.setFillViewport(true);
        scroll.addView(root); setContentView(scroll);

        LinearLayout top = new LinearLayout(this); top.setGravity(Gravity.CENTER_VERTICAL);
        BrandMark mark = new BrandMark(this); top.addView(mark, lp(58,58));
        LinearLayout brand = vertical(); brand.setPadding(dp(12),0,0,0);
        brand.addView(text("ZQURM", 23, 0xFFF4F8FF, true));
        TextView sub = text("CLIENT  •  JAVA EDITION", 10, 0xFF6FA9FF, true);
        brand.addView(sub); top.addView(brand, new LinearLayout.LayoutParams(0, -2, 1));
        TextView versionTag = text("BETA  01", 10, 0xFF9FC4FF, true);
        versionTag.setBackground(shape(0x223E8BFF,0x554D8FFF,18)); pad(versionTag,12,8,8);
        top.addView(versionTag); root.addView(top); 

        TextView headline = text("Your world.\nYour client.", 31, 0xFFF5F8FF, true);
        headline.setPadding(0,dp(34),0,dp(8)); root.addView(headline);
        root.addView(text("A cleaner way to launch Minecraft.", 14, 0xFF9BAFCB, false));

        LinearLayout hero = vertical(); hero.setBackground(shape(0xFF122747,0xFF244C7D,22));
        pad(hero,20,20,20); LinearLayout.LayoutParams heroLp=lp(-1,-2); heroLp.topMargin=dp(26); root.addView(hero,heroLp);
        LinearLayout heroTop = new LinearLayout(this); heroTop.setGravity(Gravity.CENTER_VERTICAL);
        TextView game = text("MINECRAFT JAVA",12,0xFF79B5FF,true);
        heroTop.addView(game,new LinearLayout.LayoutParams(0,-2,1));
        TextView ready = text("CLIENT PROFILE",10,0xFF7DE0C3,true);
        heroTop.addView(ready); hero.addView(heroTop);
        TextView selected = text("Ready for your next session",20,0xFFF3F7FF,true);
        selected.setPadding(0,dp(18),0,dp(4)); hero.addView(selected);
        hero.addView(text("Choose a profile and game version below.",12,0xFF9DB3D1,false));

        TextView profileLabel = text("PLAYER PROFILE",11,0xFF8EACD2,true);
        profileLabel.setPadding(0,dp(26),0,dp(9)); root.addView(profileLabel);
        profileRow = new LinearLayout(this); profileRow.setGravity(Gravity.CENTER_VERTICAL);
        profileRow.setBackground(shape(0xFF101F38,0xFF263E61,14)); pad(profileRow,14,13,13);
        profileName = text(selectedProfile,15,0xFFEAF2FF,true);
        profileRow.addView(profileName,new LinearLayout.LayoutParams(0,-2,1));
        TextView change = text("CHANGE  ›",11,0xFF76B4FF,true); profileRow.addView(change);
        profileRow.setOnClickListener(v -> chooseProfile()); root.addView(profileRow,lp(-1,-2));

        TextView versionLabel=text("MINECRAFT VERSION",11,0xFF8EACD2,true);
        versionLabel.setPadding(0,dp(22),0,dp(9)); root.addView(versionLabel);
        versionSpinner = new Spinner(this);
        String[] versions={"1.20.1","1.21.1","1.20.4","1.19.4"};
        ArrayAdapter<String> adapter=new ArrayAdapter<String>(this,android.R.layout.simple_spinner_item,versions) {
            @Override public View getView(int p, View c, android.view.ViewGroup parent) {
                TextView t=(TextView)super.getView(p,c,parent); t.setTextColor(0xFFEAF2FF); t.setTextSize(15); return t;
            }
            @Override public View getDropDownView(int p, View c, android.view.ViewGroup parent) {
                TextView t=(TextView)super.getDropDownView(p,c,parent); t.setTextColor(0xFFEAF2FF); t.setBackgroundColor(0xFF142744); t.setPadding(dp(14),dp(12),dp(14),dp(12)); return t;
            }
        };
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        versionSpinner.setAdapter(adapter);
        int idx=Arrays.asList(versions).indexOf(selectedVersion); versionSpinner.setSelection(Math.max(0,idx));
        versionSpinner.setBackground(shape(0xFF101F38,0xFF263E61,14));
        versionSpinner.setPadding(dp(10),dp(5),dp(10),dp(5));
        versionSpinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){
            public void onNothingSelected(android.widget.AdapterView<?> p){}
            public void onItemSelected(android.widget.AdapterView<?> p,View v,int pos,long id){
                selectedVersion=versions[pos]; prefs.edit().putString(KEY_VERSION,selectedVersion).apply();
            }
        });
        root.addView(versionSpinner,lp(-1,52));

        TextView play=text("▶    PLAY",17,0xFF06152A,true);
        play.setGravity(Gravity.CENTER); play.setBackground(shape(0xFF69B7FF,0,16));
        LinearLayout.LayoutParams playLp=lp(-1,58); playLp.topMargin=dp(25); root.addView(play,playLp);
        play.setOnClickListener(v -> new AlertDialog.Builder(this)
            .setTitle("Runtime not connected yet")
            .setMessage("The launcher interface is ready, but the Minecraft Java runtime and account sign-in are not integrated yet. PLAY will be enabled after that integration is complete.")
            .setPositiveButton("Got it",null).show());

        status=text("LAUNCHER PREVIEW  •  GAME RUNTIME NOT INSTALLED",10,0xFF7894B8,false);
        status.setGravity(Gravity.CENTER); status.setPadding(0,dp(18),0,0); root.addView(status);
        TextView footer=text("ZQURMCLIENT  /  BUILT FOR YOUR NEXT ADVENTURE",9,0xFF526D91,true);
        footer.setGravity(Gravity.CENTER); footer.setPadding(0,dp(28),0,0); root.addView(footer);
        animateBrand();
    }

    private void chooseProfile() {
        Set<String> stored = new HashSet<>(prefs.getStringSet("local_accounts", new HashSet<String>(Arrays.asList("Player"))));
        stored.add(selectedProfile);
        List<String> accounts = new ArrayList<>(stored);
        Collections.sort(accounts, String.CASE_INSENSITIVE_ORDER);
        String[] choices = new String[accounts.size() + 1];
        for (int i = 0; i < accounts.size(); i++) choices[i] = accounts.get(i) + (accounts.get(i).equals(selectedProfile) ? "  ✓" : "");
        choices[accounts.size()] = "+  Create local account";
        new AlertDialog.Builder(this).setTitle("Local accounts").setItems(choices, (d, which) -> {
            if (which == accounts.size()) {
                createLocalAccount();
            } else {
                selectedProfile = accounts.get(which);
                saveProfile();
            }
        }).setNeutralButton("Manage", (dialog, which) -> manageLocalAccounts()).show();
    }

    private void createLocalAccount() {
        EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setHint("Username (3–16 characters)");
        input.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_PERSON_NAME);
        new AlertDialog.Builder(this).setTitle("Create local account").setMessage("This account is stored only on this device. No Microsoft sign-in is required.")
            .setView(input).setNegativeButton("Cancel", null).setPositiveButton("Create", (dialog, which) -> {
                String name = input.getText().toString().trim();
                if (!name.matches("[A-Za-z0-9_]{3,16}")) {
                    new AlertDialog.Builder(this).setTitle("Invalid username").setMessage("Use 3–16 letters, numbers or underscores.").setPositiveButton("OK", null).show();
                    return;
                }
                Set<String> accounts = new HashSet<>(prefs.getStringSet("local_accounts", new HashSet<String>()));
                accounts.add(name);
                prefs.edit().putStringSet("local_accounts", accounts).apply();
                selectedProfile = name;
                saveProfile();
            }).show();
    }

    private void manageLocalAccounts() {
        Set<String> stored = new HashSet<>(prefs.getStringSet("local_accounts", new HashSet<String>(Arrays.asList("Player"))));
        stored.add(selectedProfile);
        List<String> accounts = new ArrayList<>(stored);
        Collections.sort(accounts, String.CASE_INSENSITIVE_ORDER);
        String[] choices = accounts.toArray(new String[0]);
        new AlertDialog.Builder(this).setTitle("Remove local account")
            .setItems(choices, (dialog, which) -> {
                String name = accounts.get(which);
                if (name.equals(selectedProfile)) {
                    new AlertDialog.Builder(this).setMessage("You cannot remove the account currently selected. Select another account first.")
                        .setPositiveButton("OK", null).show();
                    return;
                }
                Set<String> updated = new HashSet<>(prefs.getStringSet("local_accounts", new HashSet<String>()));
                updated.remove(name);
                prefs.edit().putStringSet("local_accounts", updated).apply();
            }).setNegativeButton("Close", null).show();
    }
    private void saveProfile(){
        Set<String> accounts = new HashSet<>(prefs.getStringSet("local_accounts", new HashSet<String>()));
        accounts.add(selectedProfile);
        prefs.edit().putString(KEY_PROFILE,selectedProfile).putStringSet("local_accounts",accounts).apply();
        profileName.setText(selectedProfile);
    }

    private void animateBrand() {
        ValueAnimator animator=ValueAnimator.ofInt(0,1000); animator.setDuration(3200);
        animator.setRepeatCount(ValueAnimator.INFINITE); animator.setRepeatMode(ValueAnimator.REVERSE);
        animator.setInterpolator(new AccelerateDecelerateInterpolator());
        animator.addUpdateListener(a->{glow=(Integer)a.getAnimatedValue(); root.invalidate();});
        animator.start();
    }

    private class BrandMark extends View {
        private final Paint p=new Paint(3);
        BrandMark(android.content.Context c){super(c);}
        @Override protected void onDraw(Canvas c){
            super.onDraw(c); float w=getWidth(),h=getHeight();
            p.setShader(new LinearGradient(0,0,w,h,new int[]{0xFF287CEB,0xFF44D5D0},null,Shader.TileMode.CLAMP));
            c.drawRoundRect(0,0,w,h,dp(17),dp(17),p); p.setShader(null);
            p.setColor(0xFF07172E); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(dp(5)); p.setStrokeJoin(Paint.Join.ROUND);
            Path z=new Path(); z.moveTo(w*.25f,h*.30f); z.lineTo(w*.75f,h*.30f); z.lineTo(w*.30f,h*.70f); z.lineTo(w*.75f,h*.70f);
            c.drawPath(z,p); p.setStyle(Paint.Style.FILL);
            p.setColor(0x55FFFFFF); c.drawCircle(w*.78f,h*.20f,dp(3)+(glow/1000f)*dp(2),p);
        }
    }
}
