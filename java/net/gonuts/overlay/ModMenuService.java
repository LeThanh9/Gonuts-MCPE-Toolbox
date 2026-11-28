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
        btn.setText("P+");
        btn.setTextSize(14);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setTextColor(Color.WHITE);

        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(Color.parseColor("#E612131C"));
        bg.setStroke(3, Color.parseColor("#8A2BE2")); // Purple Neon for Prestige Edition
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
            Toast.makeText(this, "[Prestige] EMERGENCY STOP: All combat, mace, crystal & trading stopped!", Toast.LENGTH_SHORT).show();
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
                760, 980, layoutType,
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
                PixelFormat.TRANSLUCENT
        );
        params.gravity = Gravity.CENTER;

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(26, 22, 26, 22);

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor("#F50D0E15"));
        bg.setCornerRadius(28);
        bg.setStroke(2, Color.parseColor("#668A2BE2"));
        root.setBackground(bg);

        // Header Title
        TextView title = new TextView(this);
        title.setText("PRESTIGE TOOLBOX (MCPE 1.21)");
        title.setTextSize(16f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(Color.parseColor("#BA68C8"));
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        TextView sub = new TextView(this);
        sub.setText("Crystal PvP • Auto Mace • 32k Enchants • Quad-ESP • Market");
        sub.setTextSize(11);
        sub.setTextColor(Color.parseColor("#9090A5"));
        sub.setGravity(Gravity.CENTER);
        sub.setPadding(0, 4, 0, 12);
        root.addView(sub);

        // 6 Tabs Selector Scrollable
        HorizontalScrollView tabScroll = new HorizontalScrollView(this);
        LinearLayout tabRow = new LinearLayout(this);
        tabRow.setOrientation(LinearLayout.HORIZONTAL);

        final LinearLayout crystalContainer = new LinearLayout(this);
        final LinearLayout swordContainer = new LinearLayout(this);
        final LinearLayout enchantContainer = new LinearLayout(this);
        final LinearLayout movementContainer = new LinearLayout(this);
        final LinearLayout espContainer = new LinearLayout(this);
        final LinearLayout marketContainer = new LinearLayout(this);

        final LinearLayout[] containers = {crystalContainer, swordContainer, enchantContainer, movementContainer, espContainer, marketContainer};
        for (LinearLayout c : containers) {
            c.setOrientation(LinearLayout.VERTICAL);
            c.setVisibility(View.GONE);
        }
        crystalContainer.setVisibility(View.VISIBLE);

        final Button btnCrystal = createTabBtn("Crystal/Mace");
        final Button btnSword = createTabBtn("Sword PvP");
        final Button btnEnchant = createTabBtn("32k Enchants");
        final Button btnMovement = createTabBtn("Movement");
        final Button btnESP = createTabBtn("Visuals/ESP");
        final Button btnMarket = createTabBtn("GoNuts Market");

        final Button[] tabBtns = {btnCrystal, btnSword, btnEnchant, btnMovement, btnESP, btnMarket};
        btnCrystal.setTextColor(Color.parseColor("#BA68C8"));

        for (int i = 0; i < tabBtns.length; i++) {
            final int idx = i;
            tabBtns[i].setOnClickListener(v -> {
                for (int j = 0; j < containers.length; j++) {
                    containers[j].setVisibility(j == idx ? View.VISIBLE : View.GONE);
                    tabBtns[j].setTextColor(j == idx ? Color.parseColor("#BA68C8") : Color.parseColor("#808090"));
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

        // Build 6 Containers
        buildCrystalMaceTab(crystalContainer);
        buildSwordCombatTab(swordContainer);
        build32kEnchantTab(enchantContainer);
        buildMovementTab(movementContainer);
        buildVisualsTab(espContainer);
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
        btn.setPadding(16, 6, 16, 6);
        return btn;
    }

    // --- TAB 1: PRESTIGE CRYSTAL & MACE ---
    private void buildCrystalMaceTab(LinearLayout parent) {
        addSectionHeader(parent, "[CRYSTAL PVP MECHANICS]");
        addToggle(parent, "AutoCrystal (Fast Place & Pop)", false, (v, c) -> GonutsBridge.setAutoCrystal(c));
        addToggle(parent, "Auto Hit Crystal (Obsidian Double-Tap)", false, (v, c) -> GonutsBridge.setAutoHitCrystal(c));
        addToggle(parent, "Anchor Macro (Safe Place & Explode)", false, (v, c) -> GonutsBridge.setAnchorMacro(c));
        addToggle(parent, "AutoTotem Pro (Smart Danger Refill)", true, (v, c) -> GonutsBridge.setAutoTotem(c));

        addSectionHeader(parent, "[1.21 MACE COMBOS & WIND CHARGE]");
        addToggle(parent, "Auto Mace (Stun Slam & Breach Check)", false, (v, c) -> GonutsBridge.setAutoMace(c));
        addToggle(parent, "Breach Swap (Auto Equip Breach Mace)", false, (v, c) -> GonutsBridge.setBreachSwap(c));
        addToggle(parent, "Wind Charge Aura (Pearl Intercept)", false, (v, c) -> GonutsBridge.setWindChargeAura(c));
    }

    // --- TAB 2: SWORD & GHOST PVP ---
    private void buildSwordCombatTab(LinearLayout parent) {
        addSectionHeader(parent, "[PRESTIGE SWORD SUITE]");
        addToggle(parent, "Triggerbot (Zero-Delay Click on Crosshair)", false, (v, c) -> GonutsBridge.setTriggerBot(c));
        addToggle(parent, "W-Tap / Sprint Reset (Max Knockback)", false, (v, c) -> GonutsBridge.setWTap(c));
        addToggle(parent, "Auto Shield Breaker (Swap to Axe)", false, (v, c) -> GonutsBridge.setShieldBreaker(c));
        addToggle(parent, "BackTrack / FakeLag (Hitbox Lag Extender)", false, (v, c) -> GonutsBridge.setBackTrack(c));
        addToggle(parent, "Silent Aim / Aim Assist", false, (v, c) -> GonutsBridge.setSilentAim(c));
        addToggle(parent, "Hitbox Expander (4.0m)", false, (v, c) -> GonutsBridge.setHitbox(c));
        addToggle(parent, "KillAura (Blatant Sweep 6.0m)", false, (v, c) -> GonutsBridge.setKillAura(c));
    }

    // --- TAB 3: 32K ENCHANTS (GOD ITEMS) ---
    private void build32kEnchantTab(LinearLayout parent) {
        addSectionHeader(parent, "[32,767 OVER-LEVEL ENCHANTS]");
        addActionButton(parent, "ENCHANT: God Sword 32k (Sharpness 32767, Looting 32767)", "#8A2BE2", v -> {
            GonutsBridge.apply32kEnchant(1, 32767);
            Toast.makeText(this, "[Prestige] Applied 32k God Sword Enchants!", Toast.LENGTH_SHORT).show();
        });
        addActionButton(parent, "ENCHANT: God Armor 32k (Protection 32767, Thorns 32767)", "#2E7D32", v -> {
            GonutsBridge.apply32kEnchant(2, 32767);
            Toast.makeText(this, "[Prestige] Applied 32k God Armor Enchants!", Toast.LENGTH_SHORT).show();
        });
        addActionButton(parent, "ENCHANT: God Bow 32k (Power 32767, Punch 255)", "#E65100", v -> {
            GonutsBridge.apply32kEnchant(3, 32767);
            Toast.makeText(this, "[Prestige] Applied 32k God Bow Enchants!", Toast.LENGTH_SHORT).show();
        });
    }

    // --- TAB 4: MOVEMENT ---
    private void buildMovementTab(LinearLayout parent) {
        addSectionHeader(parent, "[MOVEMENT & MOBILITY]");
        addToggle(parent, "Flight (Creative / Vanilla Fly)", false, (v, c) -> GonutsBridge.setFlight(c));
        addToggle(parent, "Speed (2.5x Ground Bhop)", false, (v, c) -> GonutsBridge.setSpeed(c ? 2.5f : 1.0f));
        addToggle(parent, "Jesus / WaterWalk", false, (v, c) -> GonutsBridge.setJesus(c));
        addToggle(parent, "Step (2.0 Blocks Step Up)", false, (v, c) -> GonutsBridge.setStep(c));
        addToggle(parent, "Scaffold (Auto-Bridge Under Feet)", false, (v, c) -> GonutsBridge.setScaffold(c));
        addToggle(parent, "NoFall (Cancel Fall Damage)", true, (v, c) -> GonutsBridge.setNoFall(c));
    }

    // --- TAB 5: VISUALS & BASE RECON ---
    private void buildVisualsTab(LinearLayout parent) {
        addSectionHeader(parent, "[PRESTIGE RECON & BASE FINDER]");
        addToggle(parent, "Chunk Base Finder (Donut SMP Potential)", false, (v, c) -> {
            GonutsBridge.setEspBase(c);
            espView.setEspBaseEnabled(c);
        });
        addToggle(parent, "Ancient Debris & Netherite Finder", false, (v, c) -> {
            GonutsBridge.setXray(c);
            espView.setXrayEnabled(c);
        });
        addToggle(parent, "ESP Ruong (Chests / Barrels / Ender)", false, (v, c) -> {
            GonutsBridge.setEspChest(c);
            espView.setEspChestEnabled(c);
        });
        addToggle(parent, "ESP Thach Anh Lon (Amethyst Clusters)", false, (v, c) -> {
            GonutsBridge.setEspAmethyst(c);
            espView.setEspAmethystEnabled(c);
        });
        addToggle(parent, "ESP Anh Sang Nhan Tao (Torches / Lanterns)", false, (v, c) -> {
            GonutsBridge.setEspLight(c);
            espView.setEspLightEnabled(c);
        });
        addToggle(parent, "NameTags (Armor & Health Display)", true, (v, c) -> espView.setNameTagsEnabled(c));
        addToggle(parent, "Fullbright / NightVision", true, (v, c) -> GonutsBridge.setNightVision(c));
    }

    // --- TAB 6: GONUTS MARKET ---
    private void buildMarketTab(LinearLayout parent) {
        addSectionHeader(parent, "[DONUTSMP 1:1 MARKET SUITE]");
        addToggle(parent, "Balance Protection (Caps & Limits)", true, (v, c) -> GonutsBridge.setBalanceProtection(c));
        addToggle(parent, "Auto-Sniper (Instant Buy Underpriced)", false, (v, c) -> GonutsBridge.setAutoSniper(c));
        addToggle(parent, "Auto-Flip (Resell at Optimal Margin)", false, (v, c) -> GonutsBridge.setAutoFlip(c));
        addToggle(parent, "Paper Trading Mode (Simulation Only)", true, (v, c) -> GonutsBridge.setPaperTrading(c));
        addToggle(parent, "Simulated GUI Slot Touch Clicker", true, (v, c) -> GonutsBridge.setGuiSlotClicker(c));
    }

    private void addSectionHeader(LinearLayout parent, String title) {
        TextView tv = new TextView(this);
        tv.setText(title);
        tv.setTextSize(11f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setTextColor(Color.parseColor("#BA68C8"));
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

    private void addActionButton(LinearLayout parent, String text, String colorHex, View.OnClickListener listener) {
        Button btn = new Button(this);
        btn.setText(text);
        btn.setTextSize(11.5f);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setTextColor(Color.WHITE);
        btn.setPadding(12, 10, 12, 10);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor(colorHex));
        bg.setCornerRadius(12);
        btn.setBackground(bg);
        btn.setOnClickListener(listener);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 6, 0, 6);
        btn.setLayoutParams(lp);
        parent.addView(btn);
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
