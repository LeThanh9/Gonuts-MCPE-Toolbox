package net.gonuts.overlay;

import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.IBinder;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.*;

public class ModMenuService extends Service {
    private WindowManager windowManager;
    private View floatingIcon;
    private View killswitchBtn;
    private View menuView;
    private ESPOverlayView espView;
    private boolean isMenuOpen = false;

    public static void start(Context context) {
        try {
            Intent intent = new Intent(context, ModMenuService.class);
            context.startService(intent);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public IBinder onBind(Intent intent) { return null; }

    @Override
    public void onCreate() {
        super.onCreate();
        GonutsBridge.init();

        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        createFloatingIcon();
        createKillswitchButton();
        createESPOverlay();
        createMenuView();
    }

    private void createFloatingIcon() {
        int layoutType = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE;

        final WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                130, 130, layoutType,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT
        );
        params.gravity = Gravity.TOP | Gravity.START;
        params.x = 40;
        params.y = 150;

        Button btn = new Button(this);
        btn.setText("GN");
        btn.setTextSize(14);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setTextColor(Color.WHITE);

        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(Color.parseColor("#E612131C"));
        bg.setStroke(3, Color.parseColor("#00FF80"));
        btn.setBackground(bg);

        btn.setOnTouchListener(new View.OnTouchListener() {
            private int initX, initY;
            private float touchX, touchY;
            private boolean isClick;

            @Override
            public boolean onTouch(View v, MotionEvent e) {
                switch (e.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        initX = params.x; initY = params.y;
                        touchX = e.getRawX(); touchY = e.getRawY();
                        isClick = true;
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        if (Math.abs(e.getRawX() - touchX) > 10 || Math.abs(e.getRawY() - touchY) > 10) isClick = false;
                        params.x = initX + (int) (e.getRawX() - touchX);
                        params.y = initY + (int) (e.getRawY() - touchY);
                        windowManager.updateViewLayout(floatingIcon, params);
                        return true;
                    case MotionEvent.ACTION_UP:
                        if (isClick) toggleMenu();
                        return true;
                }
                return false;
            }
        });

        floatingIcon = btn;
        windowManager.addView(floatingIcon, params);
    }

    private void createKillswitchButton() {
        int layoutType = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE;

        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                110, 110, layoutType,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT
        );
        params.gravity = Gravity.TOP | Gravity.END;
        params.x = 40;
        params.y = 150;

        Button ks = new Button(this);
        ks.setText("STOP");
        ks.setTextSize(11);
        ks.setTypeface(Typeface.DEFAULT_BOLD);
        ks.setTextColor(Color.WHITE);

        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(Color.parseColor("#E6D32F2F"));
        bg.setStroke(2, Color.parseColor("#FF5252"));
        ks.setBackground(bg);

        ks.setOnClickListener(v -> {
            GonutsBridge.emergencyStop();
            Toast.makeText(this, "[GoNuts] EMERGENCY KILLSWITCH: Stopped all combat, movement & trading loops!", Toast.LENGTH_SHORT).show();
            if (isMenuOpen) toggleMenu();
        });

        killswitchBtn = ks;
        windowManager.addView(killswitchBtn, params);
    }

    private void createESPOverlay() {
        int layoutType = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE;

        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT,
                layoutType,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
                PixelFormat.TRANSLUCENT
        );

        espView = new ESPOverlayView(this);
        windowManager.addView(espView, params);
    }

    private void createMenuView() {
        int layoutType = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE;

        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                750, 960, layoutType,
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
                PixelFormat.TRANSLUCENT
        );
        params.gravity = Gravity.CENTER;

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(26, 22, 26, 22);

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor("#F511121A"));
        bg.setCornerRadius(28);
        bg.setStroke(2, Color.parseColor("#3300FF80"));
        root.setBackground(bg);

        // Header Title
        TextView title = new TextView(this);
        title.setText("GONUTS TOOLBOX PRO (MCPE 1.21)");
        title.setTextSize(15.5f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(Color.parseColor("#00FF80"));
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        TextView sub = new TextView(this);
        sub.setText("Combat • Movement • World • Quad-ESP • DonutSMP");
        sub.setTextSize(11);
        sub.setTextColor(Color.parseColor("#9090A0"));
        sub.setGravity(Gravity.CENTER);
        sub.setPadding(0, 4, 0, 12);
        root.addView(sub);

        // Tabs Header Scrollable
        HorizontalScrollView tabScroll = new HorizontalScrollView(this);
        LinearLayout tabRow = new LinearLayout(this);
        tabRow.setOrientation(LinearLayout.HORIZONTAL);

        final LinearLayout combatContainer = new LinearLayout(this);
        final LinearLayout movementContainer = new LinearLayout(this);
        final LinearLayout worldContainer = new LinearLayout(this);
        final LinearLayout enchanterContainer = new LinearLayout(this);
        final LinearLayout espContainer = new LinearLayout(this);
        final LinearLayout marketContainer = new LinearLayout(this);

        final LinearLayout[] containers = {combatContainer, movementContainer, worldContainer, enchanterContainer, espContainer, marketContainer};
        for (LinearLayout c : containers) {
            c.setOrientation(LinearLayout.VERTICAL);
            c.setVisibility(View.GONE);
        }
        combatContainer.setVisibility(View.VISIBLE); // default

        final Button btnCombat = createTabBtn("Combat");
        final Button btnMovement = createTabBtn("Movement");
        final Button btnWorld = createTabBtn("World");
        final Button btnEnchanter = createTabBtn("32k Enchanter");
        final Button btnESP = createTabBtn("Visuals & ESP");
        final Button btnMarket = createTabBtn("Market");

        final Button[] tabBtns = {btnCombat, btnMovement, btnWorld, btnEnchanter, btnESP, btnMarket};
        btnCombat.setTextColor(Color.parseColor("#00FF80"));

        for (int i = 0; i < tabBtns.length; i++) {
            final int idx = i;
            tabBtns[i].setOnClickListener(v -> {
                for (int j = 0; j < containers.length; j++) {
                    containers[j].setVisibility(j == idx ? View.VISIBLE : View.GONE);
                    tabBtns[j].setTextColor(j == idx ? Color.parseColor("#00FF80") : Color.parseColor("#808090"));
                }
            });
            tabRow.addView(tabBtns[i]);
        }
        tabScroll.addView(tabRow);
        root.addView(tabScroll);

        ScrollView scroll = new ScrollView(this);
        scroll.setPadding(0, 10, 0, 0);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);

        // Build all containers
        buildCombatTab(combatContainer);
        buildMovementTab(movementContainer);
        buildWorldTab(worldContainer);
        buildEnchanterTab(enchanterContainer);
        buildESPTab(espContainer);
        buildMarketTab(marketContainer);

        for (LinearLayout c : containers) {
            content.addView(c);
        }

        scroll.addView(content);
        root.addView(scroll);

        menuView = root;
        menuView.setVisibility(View.GONE);
        windowManager.addView(menuView, params);
    }

    private Button createTabBtn(String text) {
        Button btn = new Button(this);
        btn.setText(text);
        btn.setTextSize(11);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setTextColor(Color.parseColor("#808090"));
        btn.setBackgroundColor(Color.TRANSPARENT);
        btn.setPadding(18, 6, 18, 6);
        return btn;
    }

    private void buildCombatTab(LinearLayout parent) {
        addSectionHeader(parent, "[COMBAT & PVP ENGINES]");
        addToggle(parent, "KillAura (Sweep Reach 6.0m)", false, (v, c) -> GonutsBridge.setKillAura(c));
        addToggle(parent, "Hitbox Expander (4.0m Width)", false, (v, c) -> GonutsBridge.setHitbox(c));
        addToggle(parent, "AutoTotem (Instant Offhand Swap)", true, (v, c) -> GonutsBridge.setAutoTotem(c));
        addToggle(parent, "Velocity / Anti-KB (0% Knockback)", false, (v, c) -> GonutsBridge.setVelocity(c));
        addToggle(parent, "TriggerBot (Auto Attack on Crosshair)", false, (v, c) -> GonutsBridge.setTriggerBot(c));
        addToggle(parent, "Criticals (Mini-Hop Packet Crits)", false, (v, c) -> GonutsBridge.setCriticals(c));
    }

    private void buildMovementTab(LinearLayout parent) {
        addSectionHeader(parent, "[MOVEMENT & MOBILITY]");
        addToggle(parent, "Flight (Creative / Vanilla Fly)", false, (v, c) -> GonutsBridge.setFlight(c));
        addToggle(parent, "Jesus / WaterWalk (Walk on Liquids)", false, (v, c) -> GonutsBridge.setJesus(c));
        addToggle(parent, "Speed (2.5x Ground Bhop)", false, (v, c) -> GonutsBridge.setSpeed(c ? 2.5f : 1.0f));
        addToggle(parent, "Step (Auto 2.0 Blocks Step Up)", false, (v, c) -> GonutsBridge.setStep(c));
        addToggle(parent, "HighJump (Super Jump Boost)", false, (v, c) -> GonutsBridge.setHighJump(c));
        addToggle(parent, "NoFall (Cancel Fall Damage)", true, (v, c) -> GonutsBridge.setNoFall(c));
    }

    private void buildWorldTab(LinearLayout parent) {
        addSectionHeader(parent, "[WORLD & BUILDING EXPLOITS]");
        addToggle(parent, "Scaffold (Auto Bridge Under Feet)", false, (v, c) -> GonutsBridge.setScaffold(c));
        addToggle(parent, "FastBreak (Instant Packet Mining)", false, (v, c) -> GonutsBridge.setFastBreak(c));
        addToggle(parent, "InstaBreak (Nuker Radius 4)", false, (v, c) -> GonutsBridge.setInstaBreak(c));
        addToggle(parent, "NBT Enchants (Sharpness 32767 / KB 255)", false, (v, c) -> GonutsBridge.setNbtEnchants(c));
    }

    private void buildESPTab(LinearLayout parent) {
        addSectionHeader(parent, "[QUAD-ESP & X-RAY SUITE]");
        addToggle(parent, "ESP Base (Player Bases / Clan Claims)", false, (v, c) -> {
            GonutsBridge.setEspBase(c);
            espView.setEspBaseEnabled(c);
        });
        addToggle(parent, "ESP Ruong (Chests / Trapped / Barrels / Ender)", false, (v, c) -> {
            GonutsBridge.setEspChest(c);
            espView.setEspChestEnabled(c);
        });
        addToggle(parent, "ESP Thach Anh Lon (Large Amethyst Clusters)", false, (v, c) -> {
            GonutsBridge.setEspAmethyst(c);
            espView.setEspAmethystEnabled(c);
        });
        addToggle(parent, "ESP Anh Sang Nhan Tao (Torches / Lanterns)", false, (v, c) -> {
            GonutsBridge.setEspLight(c);
            espView.setEspLightEnabled(c);
        });
        addToggle(parent, "X-Ray Ores (Diamonds, Debris, Gold, Iron)", false, (v, c) -> {
            GonutsBridge.setXray(c);
            espView.setXrayEnabled(c);
        });
        addToggle(parent, "NameTags (Armor & Health Display)", true, (v, c) -> espView.setNameTagsEnabled(c));
        addToggle(parent, "Fullbright / NightVision", true, (v, c) -> GonutsBridge.setNightVision(c));
        addToggle(parent, "Tracer Lines (Snap-lines from Crosshair)", false, (v, c) -> espView.setTracersEnabled(c));
    }

    private void buildMarketTab(LinearLayout parent) {
        addSectionHeader(parent, "[DONUTSMP 1:1 MARKET ENGINE]");
        addToggle(parent, "Balance Protection (Caps & Limits)", true, (v, c) -> GonutsBridge.setBalanceProtection(c));
        addInputField(parent, "Max Spend Per Trade ($):", "50000");
        addInputField(parent, "Session Spend Cap ($):", "1000000");
        addToggle(parent, "Auto-Sniper (Instant Buy Underpriced)", false, (v, c) -> GonutsBridge.setAutoSniper(c));
        addToggle(parent, "Auto-Flip (Resell at Optimal Margin)", false, (v, c) -> GonutsBridge.setAutoFlip(c));
        addToggle(parent, "Paper Trading Mode (Simulation Only)", true, (v, c) -> GonutsBridge.setPaperTrading(c));
        addToggle(parent, "Simulated GUI Slot Touch Clicker", true, (v, c) -> GonutsBridge.setGuiSlotClicker(c));
        addInputField(parent, "DonutSMP API Key (secret.dat):", "donut_sec_***");
    }

    private void buildEnchanterTab(LinearLayout parent) {
        addSectionHeader(parent, "[32K OVER-LEVEL ENCHANTMENT EDITOR]");

        TextView desc = new TextView(this);
        desc.setText("Toolbox 32k NBT Engine: Injects over-level enchantment structures (0x7FFF / 32767) into held ItemStack.");
        desc.setTextSize(10.5f);
        desc.setTextColor(Color.parseColor("#9090A0"));
        desc.setPadding(4, 2, 4, 10);
        parent.addView(desc);

        // 1-Click Presets Header
        TextView presetHeader = new TextView(this);
        presetHeader.setText("⚡ 1-Click Instant 32k Presets:");
        presetHeader.setTextSize(11f);
        presetHeader.setTypeface(Typeface.DEFAULT_BOLD);
        presetHeader.setTextColor(Color.parseColor("#FFCC00"));
        presetHeader.setPadding(4, 6, 4, 4);
        parent.addView(presetHeader);

        // Preset 1: God Sword 32k
        addPresetButton(parent, "⚔️ God Sword 32k", 
                "Sharpness 32767 • Looting 32767 • Fire Aspect 32767 • Knockback 255 • Unbreaking 32767", 
                "#E61D2A44", "#00FF80", v -> {
                    GonutsBridge.nativeApply32kEnchant(1, 32767);
                    Toast.makeText(ModMenuService.this, "Applied: God Sword 32k to held item!", Toast.LENGTH_SHORT).show();
                });

        // Preset 2: God Armor 32k
        addPresetButton(parent, "🛡️ God Armor 32k", 
                "Protection 32767 • Thorns 32767 • Unbreaking 32767 • Mending 1", 
                "#E62E1C38", "#FF007F", v -> {
                    GonutsBridge.nativeApply32kEnchant(2, 32767);
                    Toast.makeText(ModMenuService.this, "Applied: God Armor 32k to held item!", Toast.LENGTH_SHORT).show();
                });

        // Preset 3: God Bow 32k
        addPresetButton(parent, "🏹 God Bow 32k", 
                "Power 32767 • Punch 255 • Flame 1 • Infinity 1", 
                "#E6182E38", "#00E5FF", v -> {
                    GonutsBridge.nativeApply32kEnchant(3, 32767);
                    Toast.makeText(ModMenuService.this, "Applied: God Bow 32k to held item!", Toast.LENGTH_SHORT).show();
                });

        // Custom Level Section
        TextView customHeader = new TextView(this);
        customHeader.setText("⚙️ Custom Level Editor (Up to 32767):");
        customHeader.setTextSize(11f);
        customHeader.setTypeface(Typeface.DEFAULT_BOLD);
        customHeader.setTextColor(Color.parseColor("#00E5FF"));
        customHeader.setPadding(4, 14, 4, 4);
        parent.addView(customHeader);

        final EditText etLevel = new EditText(this);
        etLevel.setText("32767");
        etLevel.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        etLevel.setTextSize(12f);
        etLevel.setTextColor(Color.WHITE);
        etLevel.setPadding(14, 8, 14, 8);
        GradientDrawable etBg = new GradientDrawable();
        etBg.setColor(Color.parseColor("#222332"));
        etBg.setCornerRadius(8);
        etLevel.setBackground(etBg);
        parent.addView(etLevel);

        final SeekBar sbLevel = new SeekBar(this);
        sbLevel.setMax(32767);
        sbLevel.setProgress(32767);
        sbLevel.setPadding(10, 10, 10, 10);
        parent.addView(sbLevel);

        // Synchronize Slider and Input Text
        final boolean[] updating = {false};
        sbLevel.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser && !updating[0]) {
                    updating[0] = true;
                    int val = Math.max(1, progress);
                    etLevel.setText(String.valueOf(val));
                    updating[0] = false;
                }
            }
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        etLevel.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(android.text.Editable s) {
                if (!updating[0]) {
                    updating[0] = true;
                    try {
                        String text = s.toString().trim();
                        if (!text.isEmpty()) {
                            int val = Integer.parseInt(text);
                            if (val > 32767) val = 32767;
                            if (val < 1) val = 1;
                            sbLevel.setProgress(val);
                        }
                    } catch (NumberFormatException ignored) {}
                    updating[0] = false;
                }
            }
        });

        // Preset Chips Row (Quick jump buttons)
        LinearLayout chipsRow = new LinearLayout(this);
        chipsRow.setOrientation(LinearLayout.HORIZONTAL);
        chipsRow.setPadding(0, 6, 0, 8);

        int[] quickLevels = {32767, 10000, 1000, 255};
        for (int ql : quickLevels) {
            final int targetLvl = ql;
            Button chip = new Button(this);
            chip.setText(String.valueOf(targetLvl));
            chip.setTextSize(10f);
            chip.setTextColor(Color.parseColor("#00FF80"));
            chip.setBackgroundColor(Color.parseColor("#1B2333"));
            chip.setPadding(8, 2, 8, 2);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f);
            lp.setMargins(4, 0, 4, 0);
            chip.setLayoutParams(lp);
            chip.setOnClickListener(v -> {
                sbLevel.setProgress(targetLvl);
                etLevel.setText(String.valueOf(targetLvl));
            });
            chipsRow.addView(chip);
        }
        parent.addView(chipsRow);

        // Apply Custom Button
        Button btnApplyCustom = new Button(this);
        btnApplyCustom.setText("✨ Apply Custom Level to Held Item");
        btnApplyCustom.setTextSize(12f);
        btnApplyCustom.setTypeface(Typeface.DEFAULT_BOLD);
        btnApplyCustom.setTextColor(Color.WHITE);
        GradientDrawable applyBg = new GradientDrawable();
        applyBg.setColor(Color.parseColor("#0080FF"));
        applyBg.setCornerRadius(10);
        btnApplyCustom.setBackground(applyBg);
        btnApplyCustom.setPadding(10, 10, 10, 10);

        LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        btnLp.setMargins(0, 8, 0, 12);
        btnApplyCustom.setLayoutParams(btnLp);

        btnApplyCustom.setOnClickListener(v -> {
            int level = 32767;
            try {
                String str = etLevel.getText().toString().trim();
                level = Integer.parseInt(str);
                if (level < 1) level = 1;
                if (level > 32767) level = 32767;
            } catch (Exception e) {
                level = 32767;
            }
            GonutsBridge.nativeApply32kEnchant(0, level);
            Toast.makeText(ModMenuService.this, "Applied Custom 32k Enchants (Level: " + level + ") to held item!", Toast.LENGTH_SHORT).show();
        });
        parent.addView(btnApplyCustom);
    }

    private void addPresetButton(LinearLayout parent, String titleText, String subtitleText, 
                                 String bgColor, String strokeColor, View.OnClickListener listener) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(12, 10, 12, 10);
        card.setClickable(true);
        card.setFocusable(true);

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor(bgColor));
        bg.setCornerRadius(10);
        bg.setStroke(2, Color.parseColor(strokeColor));
        card.setBackground(bg);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 4, 0, 8);
        card.setLayoutParams(lp);

        TextView tvTitle = new TextView(this);
        tvTitle.setText(titleText);
        tvTitle.setTextSize(12f);
        tvTitle.setTypeface(Typeface.DEFAULT_BOLD);
        tvTitle.setTextColor(Color.WHITE);
        card.addView(tvTitle);

        TextView tvSub = new TextView(this);
        tvSub.setText(subtitleText);
        tvSub.setTextSize(9.5f);
        tvSub.setTextColor(Color.parseColor("#B0B8C8"));
        tvSub.setPadding(0, 2, 0, 0);
        card.addView(tvSub);

        card.setOnClickListener(listener);
        parent.addView(card);
    }

    private void addSectionHeader(LinearLayout parent, String title) {
        TextView tv = new TextView(this);
        tv.setText(title);
        tv.setTextSize(11.5f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setTextColor(Color.parseColor("#00E5FF"));
        tv.setPadding(0, 14, 0, 4);
        parent.addView(tv);
    }

    private void addToggle(LinearLayout parent, String label, boolean def, CompoundButton.OnCheckedChangeListener listener) {
        CheckBox cb = new CheckBox(this);
        cb.setText(label);
        cb.setChecked(def);
        cb.setTextColor(Color.WHITE);
        cb.setTextSize(12f);
        cb.setPadding(8, 6, 8, 6);
        cb.setOnCheckedChangeListener(listener);
        parent.addView(cb);
    }

    private void addInputField(LinearLayout parent, String label, String defValue) {
        TextView tv = new TextView(this);
        tv.setText(label);
        tv.setTextSize(10.5f);
        tv.setTextColor(Color.parseColor("#B0B0C0"));
        tv.setPadding(10, 4, 0, 2);
        parent.addView(tv);

        EditText et = new EditText(this);
        et.setText(defValue);
        et.setTextSize(11.5f);
        et.setTextColor(Color.WHITE);
        et.setPadding(14, 8, 14, 8);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor("#222332"));
        bg.setCornerRadius(8);
        et.setBackground(bg);
        parent.addView(et);
    }

    private void toggleMenu() {
        isMenuOpen = !isMenuOpen;
        menuView.setVisibility(isMenuOpen ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (floatingIcon != null) windowManager.removeView(floatingIcon);
        if (killswitchBtn != null) windowManager.removeView(killswitchBtn);
        if (menuView != null) windowManager.removeView(menuView);
        if (espView != null) windowManager.removeView(espView);
    }
}
