package dev.zqurm.client.launcher;

import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.FrameLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import net.kdt.pojavlaunch.LauncherActivity;
import net.kdt.pojavlaunch.PojavProfile;
import net.kdt.pojavlaunch.Tools;
import net.kdt.pojavlaunch.tasks.AsyncMinecraftDownloader;
import net.kdt.pojavlaunch.extra.ExtraConstants;
import net.kdt.pojavlaunch.extra.ExtraCore;
import net.kdt.pojavlaunch.prefs.LauncherPreferences;
import net.kdt.pojavlaunch.value.MinecraftAccount;
import net.kdt.pojavlaunch.value.launcherprofiles.LauncherProfiles;
import net.kdt.pojavlaunch.value.launcherprofiles.MinecraftProfile;

import java.io.File;
import java.io.IOException;
import java.util.Map;

/**
 * ZqurmClient's own launcher screen, backed by the embedded Amethyst game runtime.
 * The parent activity retains the upstream download/auth/game-service lifecycle.
 */
public final class ZqurmHomeActivity extends LauncherActivity {
    private static final String PREFS = "zqurm_runtime_home";
    private static final String DEFAULT_PLAYER = "Player";
    private static final String DEFAULT_VERSION = "1.20.1";

    private String playerName;
    private String versionId;
    private TextView playerValue;
    private TextView versionValue;
    private TextView statusValue;
    private ProgressBar downloadProgress;
    private TextView progressDetails;
    private final Handler launchHandler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle state) {
        // The upstream LauncherActivity creates its account spinner during super.onCreate().
        // Seed a real local/offline profile first so that spinner selects it on first launch.
        try {
            prepareRuntimeProfile(getApplicationContext());
        } catch (Exception error) {
            Toast.makeText(getApplicationContext(),
                    "Could not prepare local profile: " + error.getMessage(),
                    Toast.LENGTH_LONG).show();
        }

        super.onCreate(state);
        playerName = getSharedPreferences(PREFS, MODE_PRIVATE)
                .getString("player", DEFAULT_PLAYER);
        versionId = getSharedPreferences(PREFS, MODE_PRIVATE)
                .getString("version", DEFAULT_VERSION);
        showZqurmHome();
    }

    private void prepareRuntimeProfile(android.content.Context context) throws IOException {
        android.content.SharedPreferences prefs = context.getSharedPreferences(PREFS, MODE_PRIVATE);
        playerName = prefs.getString("player", DEFAULT_PLAYER);
        versionId = prefs.getString("version", DEFAULT_VERSION);
        if (playerName == null || !playerName.matches("[A-Za-z0-9_]{3,16}")) {
            playerName = DEFAULT_PLAYER;
        }
        if (versionId == null || !versionId.matches("[0-9]+\\.[0-9]+(?:\\.[0-9]+)?")) {
            versionId = DEFAULT_VERSION;
        }

        File accountDirectory = new File(Tools.DIR_ACCOUNT_NEW);
        if (!accountDirectory.exists() && !accountDirectory.mkdirs()) {
            throw new IOException("Cannot create local account directory");
        }
        MinecraftAccount account = MinecraftAccount.load(playerName);
        if (account == null) {
            account = new MinecraftAccount();
            account.username = playerName;
            // accessToken=0 marks this as an offline/local identity in Amethyst.
            account.save();
        }
        PojavProfile.setCurrentProfile(context, playerName);

        LauncherProfiles.load();
        String key = prefs.getString("runtime_profile_" + playerName, null);
        MinecraftProfile profile = key == null ? null : LauncherProfiles.mainProfileJson.profiles.get(key);
        if (profile == null) {
            for (Map.Entry<String, MinecraftProfile> entry : LauncherProfiles.mainProfileJson.profiles.entrySet()) {
                if (entry.getValue() != null && playerName.equals(entry.getValue().name)) {
                    key = entry.getKey();
                    profile = entry.getValue();
                    break;
                }
            }
        }
        if (profile == null) {
            profile = MinecraftProfile.createTemplate();
            profile.name = "ZqurmClient - " + playerName;
            key = LauncherProfiles.getFreeProfileKey();
            LauncherProfiles.mainProfileJson.profiles.put(key, profile);
        }
        profile.lastVersionId = versionId;
        LauncherProfiles.mainProfileJson.profiles.put(key, profile);
        LauncherProfiles.write();
        prefs.edit().putString("runtime_profile_" + playerName, key).apply();
        LauncherPreferences.DEFAULT_PREF.edit()
                .putString(LauncherPreferences.PREF_KEY_CURRENT_PROFILE, key)
                .apply();
    }

    private void showZqurmHome() {
        int white = Color.rgb(242, 247, 255);
        int muted = Color.rgb(150, 174, 207);
        int blue = Color.rgb(105, 183, 255);

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(22), dp(26), dp(22), dp(26));
        page.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{0xFF071326, 0xFF0B1D3B, 0xFF10152D}));

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.addView(page);
        FrameLayout content = findViewById(android.R.id.content);
        View upstreamContent = content.getChildAt(0);
        if (upstreamContent != null) upstreamContent.setVisibility(View.GONE);
        content.addView(scroll, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        LinearLayout brand = new LinearLayout(this);
        brand.setGravity(Gravity.CENTER_VERTICAL);
        TextView mark = text("Z", 28, 0xFF07172E, true);
        mark.setGravity(Gravity.CENTER);
        mark.setBackground(round(0xFF55B9F4, 0, 18));
        brand.addView(mark, new LinearLayout.LayoutParams(dp(54), dp(54)));
        LinearLayout labels = new LinearLayout(this);
        labels.setOrientation(LinearLayout.VERTICAL);
        labels.setPadding(dp(13), 0, 0, 0);
        labels.addView(text("ZQURM CLIENT", 20, white, true));
        labels.addView(text("MINECRAFT JAVA • ANDROID RUNTIME", 9, blue, true));
        brand.addView(labels);
        page.addView(brand);

        TextView headline = text("Your world.\nYour rules.", 32, white, true);
        headline.setPadding(0, dp(36), 0, dp(8));
        page.addView(headline);
        page.addView(text("One client. One Play button. Your Minecraft session.",
                13, muted, false));

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(18), dp(18), dp(18), dp(18));
        card.setBackground(round(0xFF122747, 0xFF315B88, 20));
        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(-1, -2);
        cardLp.topMargin = dp(26);
        page.addView(card, cardLp);
        card.addView(text("LOCAL PLAYER PROFILE", 10, blue, true));
        playerValue = text(playerName, 20, white, true);
        playerValue.setPadding(0, dp(8), 0, dp(4));
        card.addView(playerValue);
        TextView changePlayer = text("CHANGE PLAYER  ›", 11, 0xFF8FC5FF, true);
        changePlayer.setPadding(0, dp(8), 0, 0);
        card.addView(changePlayer);
        changePlayer.setOnClickListener(v -> editPlayer());

        TextView versionLabel = text("MINECRAFT VERSION", 10, muted, true);
        versionLabel.setPadding(0, dp(26), 0, dp(9));
        page.addView(versionLabel);
        versionValue = text(versionId + "  ▾", 17, white, true);
        versionValue.setGravity(Gravity.CENTER_VERTICAL);
        versionValue.setPadding(dp(16), 0, dp(16), 0);
        versionValue.setBackground(round(0xFF101F38, 0xFF263E61, 14));
        page.addView(versionValue, new LinearLayout.LayoutParams(-1, dp(56)));
        versionValue.setOnClickListener(v -> chooseVersion());

        TextView play = text("▶    PLAY MINECRAFT", 17, 0xFF06152A, true);
        play.setGravity(Gravity.CENTER);
        play.setBackground(round(blue, 0, 16));
        LinearLayout.LayoutParams playLp = new LinearLayout.LayoutParams(-1, dp(60));
        playLp.topMargin = dp(24);
        page.addView(play, playLp);
        play.setOnClickListener(v -> launchMinecraft());

        statusValue = text("Ready • local profile", 10, muted, false);
        statusValue.setGravity(Gravity.CENTER);
        statusValue.setPadding(0, dp(16), 0, dp(8));
        page.addView(statusValue);
        downloadProgress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        downloadProgress.setMax(100);
        downloadProgress.setProgress(0);
        downloadProgress.setProgressTintList(android.content.res.ColorStateList.valueOf(blue));
        downloadProgress.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF263B5B));
        downloadProgress.setVisibility(View.GONE);
        page.addView(downloadProgress, new LinearLayout.LayoutParams(-1, dp(7)));
        progressDetails = text("", 10, muted, false);
        progressDetails.setGravity(Gravity.CENTER);
        progressDetails.setPadding(0, dp(8), 0, 0);
        progressDetails.setVisibility(View.GONE);
        page.addView(progressDetails);
        TextView footer = text("ZQURMCLIENT  /  JAVA EDITION", 9, 0xFF627FA6, true);
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(0, dp(34), 0, 0);
        page.addView(footer);
    }

    private void launchMinecraft() {
        try {
            prepareRuntimeProfile(getApplicationContext());
            setProgressUi("Checking Minecraft release information…", 0, "Preparing download list");
            net.kdt.pojavlaunch.tasks.MinecraftDownloader.setProgressListener(
                    new net.kdt.pojavlaunch.tasks.MinecraftDownloader.ProgressListener() {
                @Override public void onProgress(String stage, long downloaded, long total,
                        double speed, long filesDone, long filesTotal, int percent) {
                    runOnUiThread(() -> setProgressUi(stage, percent,
                            formatBytes(downloaded) + " downloaded"
                            + (total > 0 ? " • " + formatBytes(total) + " total" : "")
                            + (speed > 0 ? " • " + String.format(java.util.Locale.US, "%.1f MB/s", speed) : "")
                            + (filesTotal > 0 ? " • " + filesDone + "/" + filesTotal + " files" : "")));
                }
                @Override public void onFinished() {
                    runOnUiThread(() -> setProgressUi("All Minecraft files are ready", 100,
                            "Download and verification complete"));
                }
            });
            waitForReleaseMetadata(0);
        } catch (Exception error) {
            setProgressUi("Could not start Minecraft", 0, String.valueOf(error.getMessage()));
            new AlertDialog.Builder(this)
                    .setTitle("Minecraft could not start")
                    .setMessage(error.toString())
                    .setPositiveButton("OK", null)
                    .show();
        }
    }

    private void waitForReleaseMetadata(int attempt) {
        if (isFinishing()) return;
        if (AsyncMinecraftDownloader.getListedVersion(versionId) != null) {
            setProgressUi("Minecraft files ready • launching game…", 100, "All required files are installed");
            ExtraCore.setValue(ExtraConstants.LAUNCH_GAME, true);
            return;
        }
        File installedJson = new File(Tools.DIR_HOME_VERSION,
                versionId + File.separator + versionId + ".json");
        if (installedJson.isFile() && installedJson.length() > 0) {
            setProgressUi("Minecraft files ready • launching game…", 100, "Using installed files • no download needed");
            ExtraCore.setValue(ExtraConstants.LAUNCH_GAME, true);
            return;
        }
        if (attempt >= 40) {
            setProgressUi("Could not load release information", 0, "Check your internet connection and try again");
            Toast.makeText(this,
                    "Could not load Minecraft release metadata. Connect to the internet and retry.",
                    Toast.LENGTH_LONG).show();
            return;
        }
        launchHandler.postDelayed(() -> waitForReleaseMetadata(attempt + 1), 500);
    }

    private void setProgressUi(String stage, int percent, String details) {
        if (statusValue == null || isFinishing()) return;
        statusValue.setText(stage);
        if (downloadProgress != null) {
            downloadProgress.setVisibility(View.VISIBLE);
            downloadProgress.setProgress(Math.max(0, Math.min(100, percent)));
        }
        if (progressDetails != null) {
            progressDetails.setVisibility(View.VISIBLE);
            progressDetails.setText(details);
        }
    }

    private String formatBytes(long bytes) {
        return String.format(java.util.Locale.US, "%.1f MB", bytes / (1024d * 1024d));
    }

    private void editPlayer() {
        android.widget.EditText input = new android.widget.EditText(this);
        input.setSingleLine(true);
        input.setText(playerName);
        input.setHint("3–16 letters, numbers or underscores");
        new AlertDialog.Builder(this)
                .setTitle("Local player name")
                .setView(input)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save", (dialog, which) -> {
                    String candidate = input.getText().toString().trim();
                    if (!candidate.matches("[A-Za-z0-9_]{3,16}")) {
                        Toast.makeText(this, "Use 3–16 letters, numbers or underscores",
                                Toast.LENGTH_LONG).show();
                        return;
                    }
                    playerName = candidate;
                    getSharedPreferences(PREFS, MODE_PRIVATE).edit()
                            .putString("player", playerName).apply();
                    try {
                        prepareRuntimeProfile(getApplicationContext());
                        playerValue.setText(playerName);
                    } catch (Exception error) {
                        Toast.makeText(this, error.getMessage(), Toast.LENGTH_LONG).show();
                    }
                }).show();
    }

    private void chooseVersion() {
        String[] choices = {"1.20.1", "1.21.1", "1.21.4", "1.21.5", "1.21.8"};
        new AlertDialog.Builder(this)
                .setTitle("Minecraft release")
                .setSingleChoiceItems(choices, indexOf(choices, versionId), (dialog, which) -> {
                    versionId = choices[which];
                    getSharedPreferences(PREFS, MODE_PRIVATE).edit()
                            .putString("version", versionId).apply();
                    try {
                        prepareRuntimeProfile(getApplicationContext());
                        versionValue.setText(versionId + "  ▾");
                    } catch (Exception error) {
                        Toast.makeText(this, error.getMessage(), Toast.LENGTH_LONG).show();
                    }
                    dialog.dismiss();
                })
                .setNegativeButton("Close", null)
                .show();
    }

    private int indexOf(String[] values, String value) {
        for (int i = 0; i < values.length; i++) if (values[i].equals(value)) return i;
        return 0;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        if (bold) view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return view;
    }

    private GradientDrawable round(int color, int stroke, int radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));
        if (stroke != 0) drawable.setStroke(dp(1), stroke);
        return drawable;
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
