package dev.zqurm.client.launcher;

import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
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
        final int white = 0xFFF1F6FF, muted = 0xFF9BAFD0, blue = 0xFF168BFF;
        final int panel = 0xE6091934, line = 0xFF174B83;
        FrameLayout root = new FrameLayout(this);
        root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{0xFF030B1A, 0xFF071B3A, 0xFF030918}));
        FrameLayout activityContent = findViewById(android.R.id.content);
        View upstreamRoot = activityContent.getChildAt(0);
        if (upstreamRoot != null) upstreamRoot.setVisibility(View.GONE);
        activityContent.addView(root, new FrameLayout.LayoutParams(-1, -1));

        LinearLayout shell = new LinearLayout(this);
        shell.setOrientation(LinearLayout.HORIZONTAL);
        root.addView(shell, new FrameLayout.LayoutParams(-1, -1));

        // Fixed navigation rail.
        LinearLayout nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.VERTICAL);
        nav.setPadding(dp(12), dp(14), dp(12), dp(12));
        nav.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{0xFF050F22, 0xFF07152D}));
        shell.addView(nav, new LinearLayout.LayoutParams(dp(142), -1));
        TextView logo = text("Z", 34, blue, true);
        logo.setGravity(Gravity.CENTER);
        logo.setBackground(round(0xFF102C58, blue, 20));
        LinearLayout.LayoutParams logoLp = new LinearLayout.LayoutParams(dp(70), dp(70));
        logoLp.gravity = Gravity.CENTER_HORIZONTAL;
        nav.addView(logo, logoLp);
        TextView brand = text("ZQURM CLIENT", 13, white, true);
        brand.setGravity(Gravity.CENTER);
        brand.setPadding(0, dp(10), 0, dp(2));
        nav.addView(brand);
        TextView tagline = text("PLAY. EXPLORE. ENJOY.", 8, muted, false);
        tagline.setGravity(Gravity.CENTER);
        nav.addView(tagline);
        addNavItem(nav, "⌂", "Home", true, null);
        addNavItem(nav, "▶", "Play", false, v -> launchMinecraft());
        addNavItem(nav, "⚙", "Settings", false, v -> showSettings());
        addNavItem(nav, "◈", "Themes", false, v -> showThemes());
        addNavItem(nav, "ⓘ", "About", false, v -> showAbout());
        View navSpacer = new View(this);
        nav.addView(navSpacer, new LinearLayout.LayoutParams(1, 0, 1));
        TextView premium = text("✦  ZQURM\nJAVA EDITION", 10, blue, true);
        premium.setGravity(Gravity.CENTER);
        premium.setPadding(dp(4), dp(14), dp(4), dp(14));
        premium.setBackground(round(0xFF0B1D3A, line, 14));
        nav.addView(premium);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setClipToPadding(false);
        shell.addView(scroll, new LinearLayout.LayoutParams(0, -1, 1));
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(18), dp(12), dp(18), dp(14));
        scroll.addView(content);

        // Account / top bar.
        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        TextView profileIcon = text("☺", 21, blue, true);
        profileIcon.setGravity(Gravity.CENTER);
        profileIcon.setBackground(round(0xFF102B50, blue, 40));
        top.addView(profileIcon, new LinearLayout.LayoutParams(dp(42), dp(42)));
        LinearLayout identity = new LinearLayout(this);
        identity.setOrientation(LinearLayout.VERTICAL);
        identity.setPadding(dp(9), 0, 0, 0);
        identity.addView(text(playerName, 14, white, true));
        identity.addView(text("● LOCAL PLAYER", 8, 0xFF55D99A, true));
        top.addView(identity);
        View topSpacer = new View(this);
        top.addView(topSpacer, new LinearLayout.LayoutParams(0, 1, 1));
        TextView account = text("♙  Local Account", 10, white, true);
        account.setGravity(Gravity.CENTER);
        account.setPadding(dp(12), dp(9), dp(12), dp(9));
        account.setBackground(round(0xFF0C1C37, line, 30));
        top.addView(account);
        TextView settings = text("⚙", 18, white, true);
        settings.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams settingsLp = new LinearLayout.LayoutParams(dp(42), dp(42));
        settingsLp.leftMargin = dp(8);
        settings.setBackground(round(0xFF0C1C37, line, 30));
        top.addView(settings, settingsLp);
        settings.setOnClickListener(v -> showSettings());
        content.addView(top);

        // Hero banner with a custom block-world illustration.
        FrameLayout hero = new FrameLayout(this);
        GradientDrawable heroBg = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{0xFF092B61, 0xFF07152D, 0xFF17294A});
        heroBg.setCornerRadius(dp(18));
        hero.setBackground(heroBg);
        hero.setClipToOutline(true);
        LinearLayout.LayoutParams heroLp = new LinearLayout.LayoutParams(-1, 0, 1.15f);
        heroLp.topMargin = dp(12);
        content.addView(hero, heroLp);
        BlockWorldArt art = new BlockWorldArt(this);
        hero.addView(art, new FrameLayout.LayoutParams(-1, -1));
        LinearLayout heroText = new LinearLayout(this);
        heroText.setOrientation(LinearLayout.VERTICAL);
        heroText.setPadding(dp(20), dp(12), dp(12), dp(12));
        heroText.addView(text("ZQURM CLIENT", 9, blue, true));
        TextView title = text("Your Minecraft.\nYour adventure.", 25, white, true);
        title.setPadding(0, dp(5), 0, dp(4));
        heroText.addView(title);
        heroText.addView(text("A better way to play Java Edition.", 11, muted, false));
        FrameLayout.LayoutParams heroTextLp = new FrameLayout.LayoutParams(
                dp(310), -2, Gravity.CENTER_VERTICAL | Gravity.LEFT);
        hero.addView(heroText, heroTextLp);

        // Main profile / version / play strip.
        LinearLayout playStrip = new LinearLayout(this);
        playStrip.setGravity(Gravity.CENTER_VERTICAL);
        playStrip.setPadding(dp(12), dp(10), dp(12), dp(10));
        playStrip.setBackground(round(panel, blue, 15));
        LinearLayout.LayoutParams stripLp = new LinearLayout.LayoutParams(-1, 0, 0.78f);
        stripLp.topMargin = dp(10);
        content.addView(playStrip, stripLp);

        LinearLayout playerBox = new LinearLayout(this);
        playerBox.setOrientation(LinearLayout.VERTICAL);
        playerBox.setPadding(dp(8), 0, dp(8), 0);
        playerBox.addView(text("♟  PLAYER PROFILE", 9, muted, true));
        playerValue = text(playerName, 17, white, true);
        playerValue.setPadding(0, dp(7), 0, dp(2));
        playerBox.addView(playerValue);
        TextView change = text("Change profile  ›", 9, blue, true);
        playerBox.addView(change);
        change.setOnClickListener(v -> editPlayer());
        playStrip.addView(playerBox, new LinearLayout.LayoutParams(0, -2, 1));

        View divider = new View(this);
        divider.setBackgroundColor(line);
        playStrip.addView(divider, new LinearLayout.LayoutParams(dp(1), dp(55)));
        LinearLayout versionBox = new LinearLayout(this);
        versionBox.setOrientation(LinearLayout.VERTICAL);
        versionBox.setPadding(dp(14), 0, dp(12), 0);
        versionBox.addView(text("◆  MINECRAFT VERSION", 9, muted, true));
        versionValue = text(versionId + "  ▾", 17, white, true);
        versionValue.setPadding(0, dp(7), 0, dp(2));
        versionBox.addView(versionValue);
        TextView browse = text("Browse versions  ›", 9, blue, true);
        versionBox.addView(browse);
        versionBox.setOnClickListener(v -> chooseVersion());
        browse.setOnClickListener(v -> chooseVersion());
        versionValue.setOnClickListener(v -> chooseVersion());
        playStrip.addView(versionBox, new LinearLayout.LayoutParams(0, -2, 1));

        TextView play = text("▶  PLAY\nStart your adventure", 15, white, true);
        play.setGravity(Gravity.CENTER);
        play.setBackground(round(0xFF087EFF, 0, 13));
        play.setElevation(dp(5));
        LinearLayout.LayoutParams playLp = new LinearLayout.LayoutParams(0, -1, 1.05f);
        playLp.leftMargin = dp(10);
        playStrip.addView(play, playLp);
        play.setOnClickListener(v -> launchMinecraft());

        // News and feature panels.
        LinearLayout lower = new LinearLayout(this);
        lower.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams lowerLp = new LinearLayout.LayoutParams(-1, 0, 0.9f);
        lowerLp.topMargin = dp(10);
        content.addView(lower, lowerLp);
        LinearLayout news = panelColumn("★  LATEST NEWS", panel, line);
        lower.addView(news, new LinearLayout.LayoutParams(0, -1, 1.6f));
        TextView newsTitle = text("Welcome to ZqurmClient", 13, white, true);
        newsTitle.setPadding(0, dp(10), 0, dp(4));
        news.addView(newsTitle);
        news.addView(text("Your Java Edition experience, with a clean launcher and an integrated Android runtime.", 10, muted, false));
        LinearLayout features = panelColumn("⚡  QUICK FEATURES", panel, line);
        LinearLayout.LayoutParams featureLp = new LinearLayout.LayoutParams(0, -1, 1f);
        featureLp.leftMargin = dp(10);
        lower.addView(features, featureLp);
        features.addView(text("✓  Local player profiles", 10, white, false));
        features.addView(text("✓  Minecraft version selector", 10, white, false));
        features.addView(text("✓  Integrated Java runtime", 10, white, false));
        features.addView(text("✓  Download status", 10, white, false));

        // Live download panel.
        LinearLayout download = new LinearLayout(this);
        download.setOrientation(LinearLayout.VERTICAL);
        download.setPadding(dp(14), dp(10), dp(14), dp(10));
        download.setBackground(round(0xF0061B39, blue, 15));
        LinearLayout.LayoutParams downloadLp = new LinearLayout.LayoutParams(-1, 0, 0.72f);
        downloadLp.topMargin = dp(10);
        content.addView(download, downloadLp);
        statusValue = text("⬇  DOWNLOAD STATUS  •  Ready to play", 12, white, true);
        download.addView(statusValue);
        downloadProgress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        downloadProgress.setMax(100);
        downloadProgress.setProgress(0);
        downloadProgress.setProgressTintList(android.content.res.ColorStateList.valueOf(blue));
        downloadProgress.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF263B5B));
        LinearLayout.LayoutParams progressLp = new LinearLayout.LayoutParams(-1, dp(7));
        progressLp.topMargin = dp(8);
        download.addView(downloadProgress, progressLp);
        progressDetails = text("No downloads running", 9, muted, false);
        progressDetails.setPadding(0, dp(5), 0, 0);
        download.addView(progressDetails);

        TextView footer = text("ZQURM CLIENT  •  JAVA EDITION", 8, 0xFF6683AB, true);
        footer.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams footerLp = new LinearLayout.LayoutParams(-1, dp(20));
        footerLp.topMargin = dp(3);
        content.addView(footer, footerLp);
    }

    private void addNavItem(LinearLayout nav, String icon, String label, boolean selected,
                            android.view.View.OnClickListener listener) {
        TextView item = text(icon + "   " + label, 11, selected ? 0xFFFFFFFF : 0xFF9CB1D3, true);
        item.setGravity(Gravity.CENTER_VERTICAL);
        item.setPadding(dp(10), 0, dp(4), 0);
        item.setBackground(round(selected ? 0xFF103D7A : 0x00000000,
                selected ? 0xFF168BFF : 0, 10));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, dp(42));
        lp.topMargin = dp(10);
        nav.addView(item, lp);
        if (listener != null) item.setOnClickListener(listener);
    }

    private LinearLayout panelColumn(String heading, int background, int stroke) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(12), dp(10), dp(12), dp(8));
        box.setBackground(round(background, stroke, 14));
        box.addView(text(heading, 11, 0xFFF3F7FF, true));
        return box;
    }

    private void showSettings() {
        new AlertDialog.Builder(this).setTitle("ZqurmClient Settings")
                .setItems(new String[]{"Change player profile", "Minecraft version", "About ZqurmClient"},
                        (dialog, which) -> {
                            if (which == 0) editPlayer();
                            else if (which == 1) chooseVersion();
                            else showAbout();
                        }).show();
    }

    private void showThemes() {
        new AlertDialog.Builder(this).setTitle("Appearance")
                .setMessage("Zqurm Blue theme is active. More themes can be added in a future update.")
                .setPositiveButton("OK", null).show();
    }

    private void showAbout() {
        new AlertDialog.Builder(this).setTitle("ZqurmClient")
                .setMessage("Minecraft Java Edition launcher with an integrated Android runtime.\\n\\nLocal profiles are offline identities.")
                .setPositiveButton("OK", null).show();
    }

    private static final class BlockWorldArt extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        BlockWorldArt(android.content.Context context) { super(context); }
        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float w = getWidth(), h = getHeight();
            paint.setColor(0x553D8BFF);
            for (int i = 0; i < 24; i++) {
                float x = (i * 83f) % Math.max(1, w);
                float y = (i * 47f) % Math.max(1, h);
                canvas.drawCircle(x, y, (i % 3) + 1, paint);
            }
            float baseX = w * 0.79f, baseY = h * 0.72f, s = Math.min(w, h) * 0.18f;
            paint.setColor(0xFF398E43);
            Path top = new Path();
            top.moveTo(baseX, baseY - s * 0.65f);
            top.lineTo(baseX + s, baseY - s * 1.05f);
            top.lineTo(baseX + s * 1.65f, baseY - s * 0.62f);
            top.lineTo(baseX + s * 0.65f, baseY - s * 0.2f);
            top.close();
            canvas.drawPath(top, paint);
            paint.setColor(0xFF6B492E);
            Path left = new Path();
            left.moveTo(baseX, baseY - s * 0.65f);
            left.lineTo(baseX + s * 0.65f, baseY - s * 0.2f);
            left.lineTo(baseX + s * 0.65f, baseY + s * 0.9f);
            left.lineTo(baseX, baseY + s * 0.42f);
            left.close();
            canvas.drawPath(left, paint);
            paint.setColor(0xFF4B321F);
            Path right = new Path();
            right.moveTo(baseX + s * 0.65f, baseY - s * 0.2f);
            right.lineTo(baseX + s * 1.65f, baseY - s * 0.62f);
            right.lineTo(baseX + s * 1.65f, baseY + s * 0.48f);
            right.lineTo(baseX + s * 0.65f, baseY + s * 0.9f);
            right.close();
            canvas.drawPath(right, paint);
            paint.setColor(0xFF63C86C);
            canvas.drawRect(baseX + s * 0.1f, baseY - s * 0.58f,
                    baseX + s * 0.4f, baseY - s * 0.48f, paint);
        }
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
