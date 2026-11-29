package net.gonuts.overlay;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;

public class InGameMenu {
    private static boolean isInitialized = false;
    private static Activity currentActivity = null;
    private static FrameLayout decorView = null;
    private static Button floatingButton = null;
    private static LinearLayout menuContainer = null;
    private static ESPOverlayView espOverlay = null;
    private static boolean isMenuVisible = false;

    // Active tab
    private static int currentTab = 0; // 0: Gooba, 1: Combat, 2: 32k, 3: Movement, 4: Visuals, 5: Market
    private static LinearLayout tabContentArea = null;

    public static void init(final Activity activity) {
        if (activity == null) return;
        currentActivity = activity;

        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public void run() {
                try {
                    setupInGameUI(activity);
                } catch (Throwable t) {
                    t.printStackTrace();
                }
            }
        }, 1500); // 1.5s delay to ensure surface is ready
    }

    private static void setupInGameUI(final Activity activity) {
        if (isInitialized && floatingButton != null) return;
        isInitialized = true;

        decorView = (FrameLayout) activity.getWindow().getDecorView();

        // 1. Add ESP Overlay
        try {
            espOverlay = new ESPOverlayView(activity);
            FrameLayout.LayoutParams espParams = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
            );
            decorView.addView(espOverlay, espParams);
        } catch (Throwable ignored) {}

        // 2. Add Floating Toolbox Button
        floatingButton = new Button(activity);
        floatingButton.setText("🧰 TOOLBOX");
        floatingButton.setTextSize(11f);
        floatingButton.setTextColor(Color.WHITE);
        floatingButton.setTypeface(Typeface.DEFAULT_BOLD);

        GradientDrawable btnBg = new GradientDrawable();
        btnBg.setColor(Color.parseColor("#E6121418"));
        btnBg.setCornerRadius(30f);
        btnBg.setStroke(3, Color.parseColor("#00E676")); // Neon green border
        floatingButton.setBackground(btnBg);

        final int btnWidth = 220;
        final int btnHeight = 90;
        final FrameLayout.LayoutParams btnParams = new FrameLayout.LayoutParams(btnWidth, btnHeight);
        btnParams.gravity = Gravity.TOP | Gravity.START;
        btnParams.leftMargin = 40;
        btnParams.topMargin = 160;
        floatingButton.setLayoutParams(btnParams);

        // Make button draggable
        floatingButton.setOnTouchListener(new View.OnTouchListener() {
            private int initialX, initialY;
            private float initialTouchX, initialTouchY;
            private boolean isDragging = false;

            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        initialX = btnParams.leftMargin;
                        initialY = btnParams.topMargin;
                        initialTouchX = event.getRawX();
                        initialTouchY = event.getRawY();
                        isDragging = false;
                        return true;

                    case MotionEvent.ACTION_MOVE:
                        float dx = event.getRawX() - initialTouchX;
                        float dy = event.getRawY() - initialTouchY;
                        if (Math.abs(dx) > 10 || Math.abs(dy) > 10) {
                            isDragging = true;
                            btnParams.leftMargin = initialX + (int) dx;
                            btnParams.topMargin = initialY + (int) dy;
                            btnParams.gravity = Gravity.TOP | Gravity.START;
                            floatingButton.setLayoutParams(btnParams);
                        }
                        return true;

                    case MotionEvent.ACTION_UP:
                        if (!isDragging) {
                            toggleMenu(activity);
                        }
                        return true;
                }
                return false;
            }
        });

        decorView.addView(floatingButton);

        // 3. Create In-Game Menu Panel (Hidden by default)
        createMenuPanel(activity);
    }

    private static void toggleMenu(Activity activity) {
        if (menuContainer == null) {
            createMenuPanel(activity);
        }
        isMenuVisible = !isMenuVisible;
        menuContainer.setVisibility(isMenuVisible ? View.VISIBLE : View.GONE);
    }

    private static void createMenuPanel(final Activity activity) {
        menuContainer = new LinearLayout(activity);
        menuContainer.setOrientation(LinearLayout.VERTICAL);
        menuContainer.setVisibility(View.GONE);

        GradientDrawable panelBg = new GradientDrawable();
        panelBg.setColor(Color.parseColor("#F2101318")); // Translucent OLED Dark
        panelBg.setCornerRadius(24f);
        panelBg.setStroke(2, Color.parseColor("#00E676"));
        menuContainer.setBackground(panelBg);
        menuContainer.setPadding(24, 20, 24, 24);

        int panelWidth = 720;
        int panelHeight = 880;
        FrameLayout.LayoutParams panelParams = new FrameLayout.LayoutParams(panelWidth, panelHeight);
        panelParams.gravity = Gravity.CENTER;
        menuContainer.setLayoutParams(panelParams);

        // Header
        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        TextView title = new TextView(activity);
        title.setText("⚡ TOOLBOX x GONUTS v1.4");
        title.setTextColor(Color.parseColor("#00E676"));
        title.setTextSize(15f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        header.addView(title, titleParams);

        Button closeBtn = new Button(activity);
        closeBtn.setText("✕");
        closeBtn.setTextColor(Color.WHITE);
        closeBtn.setTextSize(14f);
        closeBtn.setBackgroundColor(Color.TRANSPARENT);
        closeBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                toggleMenu(activity);
            }
        });
        header.addView(closeBtn, new LinearLayout.LayoutParams(90, 80));
        menuContainer.addView(header);

        // Tab Bar ScrollView
        HorizontalScrollView tabScroll = new HorizontalScrollView(activity);
        tabScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout tabBar = new LinearLayout(activity);
        tabBar.setOrientation(LinearLayout.HORIZONTAL);
        tabBar.setPadding(0, 8, 0, 12);

        final String[] tabs = {"Gooba", "Combat", "32k Enchants", "Movement", "Visuals", "Market"};
        for (int i = 0; i < tabs.length; i++) {
            final int tabIdx = i;
            Button tabBtn = new Button(activity);
            tabBtn.setText(tabs[i]);
            tabBtn.setTextSize(11f);
            tabBtn.setTextColor(Color.WHITE);

            GradientDrawable tBg = new GradientDrawable();
            tBg.setColor(Color.parseColor("#263238"));
            tBg.setCornerRadius(14f);
            tabBtn.setBackground(tBg);

            LinearLayout.LayoutParams tParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, 75);
            tParams.setMargins(6, 0, 6, 0);
            tabBtn.setLayoutParams(tParams);

            tabBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    currentTab = tabIdx;
                    loadTabContent(activity);
                }
            });
            tabBar.addView(tabBtn);
        }
        tabScroll.addView(tabBar);
        menuContainer.addView(tabScroll);

        // Content Area ScrollView
        ScrollView contentScroll = new ScrollView(activity);
        tabContentArea = new LinearLayout(activity);
        tabContentArea.setOrientation(LinearLayout.VERTICAL);
        tabContentArea.setPadding(10, 10, 10, 10);
        contentScroll.addView(tabContentArea);

        LinearLayout.LayoutParams scrollParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1.0f);
        menuContainer.addView(contentScroll, scrollParams);

        // Load initial tab
        loadTabContent(activity);

        decorView.addView(menuContainer);
    }

    private static void loadTabContent(final Activity activity) {
        if (tabContentArea == null) return;
        tabContentArea.removeAllViews();

        switch (currentTab) {
            case 0: // Gooba
                addSectionHeader(activity, "GOOBA DONUTSMP TOOLS");
                addToggle(activity, "Light Debug (8x8 Grid)", false, new ToggleCallback() {
                    public void onToggle(boolean v) {
                        GonutsBridge.setLightDebug(v);
                        if (espOverlay != null) espOverlay.setLightDebugEnabled(v);
                    }
                });
                addToggle(activity, "Staff Radar (Vanished Mod Alert)", true, new ToggleCallback() {
                    public void onToggle(boolean v) { GonutsBridge.setStaffRadar(v); }
                });
                addToggle(activity, "Base & Stash Manager", true, new ToggleCallback() {
                    public void onToggle(boolean v) {
                        GonutsBridge.setBaseStashManager(v);
                        if (espOverlay != null) espOverlay.setEspBaseEnabled(v);
                    }
                });
                addToggle(activity, "Totem Chams & Fast Totem", true, new ToggleCallback() {
                    public void onToggle(boolean v) {
                        GonutsBridge.setAutoInvTotem(v);
                        GonutsBridge.setTotemChams(v);
                    }
                });
                addToggle(activity, "Shader Sky & Night Vision", true, new ToggleCallback() {
                    public void onToggle(boolean v) {
                        GonutsBridge.setShaderSky(v);
                        GonutsBridge.setNightVision(v);
                    }
                });
                break;

            case 1: // Combat
                addSectionHeader(activity, "PVP & CRYSTAL / MACE");
                addToggle(activity, "KillAura (Range 4.8 blocks)", false, new ToggleCallback() {
                    public void onToggle(boolean v) { GonutsBridge.setKillAura(v); }
                });
                addToggle(activity, "Auto Crystal (Fast Double-Hit)", false, new ToggleCallback() {
                    public void onToggle(boolean v) { GonutsBridge.setAutoCrystal(v); }
                });
                addToggle(activity, "Auto Mace Smash Macro", false, new ToggleCallback() {
                    public void onToggle(boolean v) { GonutsBridge.setAutoMace(v); }
                });
                addToggle(activity, "TriggerBot (0ms Attack Delay)", false, new ToggleCallback() {
                    public void onToggle(boolean v) { GonutsBridge.setTriggerBot(v); }
                });
                addToggle(activity, "Shield Breaker (Auto Axe Swap)", false, new ToggleCallback() {
                    public void onToggle(boolean v) { GonutsBridge.setShieldBreaker(v); }
                });
                addToggle(activity, "W-Tap Sprint Reset", false, new ToggleCallback() {
                    public void onToggle(boolean v) { GonutsBridge.setWTap(v); }
                });
                addToggle(activity, "Hitbox Expander (1.5x)", false, new ToggleCallback() {
                    public void onToggle(boolean v) { GonutsBridge.setHitbox(v); }
                });
                break;

            case 2: // 32k Enchants
                addSectionHeader(activity, "TOOLBOX 32,767 ENCHANT PRESETS");
                addButton(activity, "⚔️ Apply 32,767 GOD SWORD", Color.parseColor("#E91E63"), new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        GonutsBridge.apply32kEnchant(0, 32767);
                        Toast.makeText(activity, "God Sword 32k Applied to Mainhand!", Toast.LENGTH_SHORT).show();
                    }
                });
                addButton(activity, "🛡️ Apply 32,767 GOD ARMOR SET", Color.parseColor("#9C27B0"), new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        GonutsBridge.apply32kEnchant(1, 32767);
                        Toast.makeText(activity, "God Armor 32k Applied!", Toast.LENGTH_SHORT).show();
                    }
                });
                addButton(activity, "🏹 Apply 32,767 INSTA-KILL BOW", Color.parseColor("#FF9800"), new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        GonutsBridge.apply32kEnchant(2, 32767);
                        Toast.makeText(activity, "God Bow 32k Applied!", Toast.LENGTH_SHORT).show();
                    }
                });
                addButton(activity, "⛏️ Apply 32,767 INSTA-MINE PICKAXE", Color.parseColor("#00BCD4"), new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        GonutsBridge.apply32kEnchant(3, 32767);
                        Toast.makeText(activity, "God Pickaxe 32k Applied!", Toast.LENGTH_SHORT).show();
                    }
                });
                break;

            case 3: // Movement
                addSectionHeader(activity, "MOVEMENT MODIFIERS");
                addToggle(activity, "Flight (Creative Fly in Survival)", false, new ToggleCallback() {
                    public void onToggle(boolean v) { GonutsBridge.setFlight(v); }
                });
                addToggle(activity, "Jesus (Water Walking)", false, new ToggleCallback() {
                    public void onToggle(boolean v) { GonutsBridge.setJesus(v); }
                });
                addToggle(activity, "Step (Auto Step 2.5 Blocks)", false, new ToggleCallback() {
                    public void onToggle(boolean v) { GonutsBridge.setStep(v); }
                });
                addToggle(activity, "Scaffold (Auto Bridge Underneath)", false, new ToggleCallback() {
                    public void onToggle(boolean v) { GonutsBridge.setScaffold(v); }
                });
                addToggle(activity, "NoFall (Zero Fall Damage)", true, new ToggleCallback() {
                    public void onToggle(boolean v) { GonutsBridge.setNoFall(v); }
                });
                addSpeedSelector(activity);
                break;

            case 4: // Visuals
                addSectionHeader(activity, "ESP & RECON OVERLAY");
                addToggle(activity, "Base & Underground Stash ESP", false, new ToggleCallback() {
                    public void onToggle(boolean v) {
                        GonutsBridge.setEspBase(v);
                        if (espOverlay != null) espOverlay.setEspBaseEnabled(v);
                    }
                });
                                addToggle(activity, "Shulker Box ESP (Hidden Stashes/Totems)", false, new ToggleCallback() {
                    public void onToggle(boolean v) {
                        GonutsBridge.setEspShulker(v);
                        if (espOverlay != null) espOverlay.setEspShulkerEnabled(v);
                    }
                });
                addToggle(activity, "Chest & Container ESP", false, new ToggleCallback() {
                    public void onToggle(boolean v) {
                        GonutsBridge.setEspChest(v);
                        if (espOverlay != null) espOverlay.setEspChestEnabled(v);
                    }
                });
                addToggle(activity, "Amethyst Cluster ESP", false, new ToggleCallback() {
                    public void onToggle(boolean v) {
                        GonutsBridge.setEspAmethyst(v);
                        if (espOverlay != null) espOverlay.setEspAmethystEnabled(v);
                    }
                });
                addToggle(activity, "Player Nametags & Health", true, new ToggleCallback() {
                    public void onToggle(boolean v) {
                        if (espOverlay != null) espOverlay.setNameTagsEnabled(v);
                    }
                });
                addToggle(activity, "Player Tracers", false, new ToggleCallback() {
                    public void onToggle(boolean v) {
                        if (espOverlay != null) espOverlay.setTracersEnabled(v);
                    }
                });
                addToggle(activity, "X-Ray Ores (Diamond/Netherite)", false, new ToggleCallback() {
                    public void onToggle(boolean v) {
                        GonutsBridge.setXray(v);
                        if (espOverlay != null) espOverlay.setXrayEnabled(v);
                    }
                });
                addToggle(activity, "Night Vision (Fullbright)", true, new ToggleCallback() {
                    public void onToggle(boolean v) {
                        GonutsBridge.setNightVision(v);
                    }
                });
                break;

            case 5: // Market
                addSectionHeader(activity, "MARKET & DONUT AUCTION");
                addToggle(activity, "Auto Market Sniper (50ms scan)", false, new ToggleCallback() {
                    public void onToggle(boolean v) { GonutsBridge.setAutoSniper(v); }
                });
                addToggle(activity, "Auto Flip Assistant", false, new ToggleCallback() {
                    public void onToggle(boolean v) { GonutsBridge.setAutoFlip(v); }
                });
                addToggle(activity, "Paper Trading Mode (Safe Test)", true, new ToggleCallback() {
                    public void onToggle(boolean v) { GonutsBridge.setPaperTrading(v); }
                });
                break;
        }

        // Emergency Stop Button on every tab
        addEmergencyStopButton(activity);
    }

    private interface ToggleCallback {
        void onToggle(boolean enabled);
    }

    private static void addSectionHeader(Activity activity, String text) {
        TextView tv = new TextView(activity);
        tv.setText(text);
        tv.setTextColor(Color.parseColor("#90CAF9"));
        tv.setTextSize(12f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setPadding(0, 10, 0, 10);
        tabContentArea.addView(tv);
    }

    private static void addToggle(Activity activity, String title, boolean initial, final ToggleCallback cb) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(8, 12, 8, 12);

        TextView label = new TextView(activity);
        label.setText(title);
        label.setTextColor(Color.WHITE);
        label.setTextSize(13f);
        LinearLayout.LayoutParams lParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        row.addView(label, lParams);

        Switch sw = new Switch(activity);
        sw.setChecked(initial);
        sw.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                cb.onToggle(isChecked);
            }
        });
        row.addView(sw);

        tabContentArea.addView(row);
    }

    private static void addButton(Activity activity, String title, int color, View.OnClickListener listener) {
        Button btn = new Button(activity);
        btn.setText(title);
        btn.setTextColor(Color.WHITE);
        btn.setTextSize(12f);
        btn.setTypeface(Typeface.DEFAULT_BOLD);

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(color);
        bg.setCornerRadius(14f);
        btn.setBackground(bg);

        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 80);
        p.setMargins(0, 8, 0, 8);
        btn.setLayoutParams(p);
        btn.setOnClickListener(listener);

        tabContentArea.addView(btn);
    }

    private static void addSpeedSelector(final Activity activity) {
        TextView tv = new TextView(activity);
        tv.setText("Speed Multiplier:");
        tv.setTextColor(Color.WHITE);
        tv.setTextSize(13f);
        tv.setPadding(8, 16, 8, 8);
        tabContentArea.addView(tv);

        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);

        float[] speeds = {1.0f, 1.5f, 2.5f, 4.0f};
        String[] labels = {"1x (Norm)", "1.5x", "2.5x (Fast)", "4x (Sonic)"};

        for (int i = 0; i < speeds.length; i++) {
            final float spd = speeds[i];
            Button b = new Button(activity);
            b.setText(labels[i]);
            b.setTextSize(10f);
            b.setTextColor(Color.WHITE);
            b.setBackgroundColor(Color.parseColor("#37474F"));
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, 75, 1.0f);
            p.setMargins(4, 0, 4, 0);
            b.setLayoutParams(p);
            b.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    GonutsBridge.setSpeed(spd);
                    Toast.makeText(activity, "Speed set to " + spd + "x", Toast.LENGTH_SHORT).show();
                }
            });
            row.addView(b);
        }
        tabContentArea.addView(row);
    }

    private static void addEmergencyStopButton(final Activity activity) {
        View divider = new View(activity);
        divider.setBackgroundColor(Color.parseColor("#334155"));
        LinearLayout.LayoutParams dp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 2);
        dp.setMargins(0, 16, 0, 16);
        tabContentArea.addView(divider, dp);

        Button stopBtn = new Button(activity);
        stopBtn.setText("🛑 EMERGENCY STOP (RESET ALL)");
        stopBtn.setTextColor(Color.WHITE);
        stopBtn.setTextSize(12f);
        stopBtn.setTypeface(Typeface.DEFAULT_BOLD);

        GradientDrawable sBg = new GradientDrawable();
        sBg.setColor(Color.parseColor("#D32F2F")); // Alert red
        sBg.setCornerRadius(14f);
        stopBtn.setBackground(sBg);

        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 85);
        stopBtn.setLayoutParams(sp);
        stopBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                GonutsBridge.emergencyStop();
                if (espOverlay != null) {
                    espOverlay.setEspBaseEnabled(false);
                    espOverlay.setEspChestEnabled(false);
                    espOverlay.setEspShulkerEnabled(false);
                    espOverlay.setEspAmethystEnabled(false);
                    espOverlay.setXrayEnabled(false);
                    espOverlay.setLightDebugEnabled(false);
                }
                Toast.makeText(activity, "All Cheats & Macros Stopped!", Toast.LENGTH_SHORT).show();
                loadTabContent(activity);
            }
        });
        tabContentArea.addView(stopBtn);
    }
}
