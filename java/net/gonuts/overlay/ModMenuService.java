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
    private View staffRadarPill;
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
        createStaffRadarHUD();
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
        btn.setText("G+");
        btn.setTextSize(14);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setTextColor(Color.WHITE);

        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(Color.parseColor("#E612081F")); // Deep Gooba purple
        bg.setStroke(3, Color.parseColor("#9C27B0"));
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
            Toast.makeText(this, "[Gooba] EMERGENCY KILLSWITCH: Stopped all combat, mace, crystal & trading!", Toast.LENGTH_SHORT).show();
            if (isMenuOpen) toggleMenu();
        });

        killswitchBtn = ks;
        windowManager.addView(killswitchBtn, params);
    }

    private void createStaffRadarHUD() {
        int layoutType = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE;

        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                layoutType,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
                PixelFormat.TRANSLUCENT
        );
        params.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        params.y = 20;

        TextView pill = new TextView(this);
        pill.setText("Staff: None Online [SAFE]  |  Region: DonutSMP East");
        pill.setTextSize(10.5f);
        pill.setTypeface(Typeface.DEFAULT_BOLD);
        pill.setTextColor(Color.parseColor("#69F0AE"));
        pill.setPadding(20, 8, 20, 8);

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor("#D912081F"));
        bg.setCornerRadius(16);
        bg.setStroke(1, Color.parseColor("#7B1FA2"));
        pill.setBackground(bg);

        staffRadarPill = pill;
        windowManager.addView(staffRadarPill, params);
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
                780, 1000, layoutType,
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
                PixelFormat.TRANSLUCENT
        );
        params.gravity = Gravity.CENTER;

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(26, 22, 26, 22);

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor("#F50C0714")); // Gooba Ultra Dark
        bg.setCornerRadius(28);
        bg.setStroke(2, Color.parseColor("#9C27B0"));
        root.setBackground(bg);

        // Header Title
        TextView title = new TextView(this);
        title.setText("GOOBA x PRESTIGE CLIENT (MCPE 1.21)");
        title.setTextSize(16f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(Color.parseColor("#E1BEE7"));
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        TextView sub = new TextView(this);
        sub.setText("8x8 Light Heatmap • Staff Radar • Base Stash Manager • CPvP");
        sub.setTextSize(10.5f);
        sub.setTextColor(Color.parseColor("#B39DDB"));
        sub.setGravity(Gravity.CENTER);
        sub.setPadding(0, 4, 0, 12);
        root.addView(sub);

        // Tabs Header Scrollable
        HorizontalScrollView tabScroll = new HorizontalScrollView(this);
        LinearLayout tabRow = new LinearLayout(this);
        tabRow.setOrientation(LinearLayout.HORIZONTAL);

        final LinearLayout donutContainer = new LinearLayout(this);
        final LinearLayout combatContainer = new LinearLayout(this);
        final LinearLayout maceContainer = new LinearLayout(this);
        final LinearLayout enchantContainer = new LinearLayout(this);
        final LinearLayout movementContainer = new LinearLayout(this);
        final LinearLayout espContainer = new LinearLayout(this);

        final LinearLayout[] containers = {donutContainer, combatContainer, maceContainer, enchantContainer, movementContainer, espContainer};
        for (LinearLayout c : containers) {
            c.setOrientation(LinearLayout.VERTICAL);
            c.setVisibility(View.GONE);
        }
        donutContainer.setVisibility(View.VISIBLE);

        final Button btnDonut = createTabBtn("Gooba Donut");
        final Button btnCombat = createTabBtn("Combat");
        final Button btnMace = createTabBtn("Mace/Crystal");
        final Button btnEnchant = createTabBtn("32k Enchants");
        final Button btnMovement = createTabBtn("Movement");
        final Button btnESP = createTabBtn("Visuals/Heatmap");

        final Button[] tabBtns = {btnDonut, btnCombat, btnMace, btnEnchant, btnMovement, btnESP};
        btnDonut.setTextColor(Color.parseColor("#E1BEE7"));

        for (int i = 0; i < tabBtns.length; i++) {
            final int idx = i;
            tabBtns[i].setOnClickListener(v -> {
                for (int j = 0; j < containers.length; j++) {
                    containers[j].setVisibility(j == idx ? View.VISIBLE : View.GONE);
                    tabBtns[j].setTextColor(j == idx ? Color.parseColor("#E1BEE7") : Color.parseColor("#808090"));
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
        buildGoobaDonutTab(donutContainer);
        buildCombatTab(combatContainer);
        buildMaceCrystalTab(maceContainer);
        build32kEnchantTab(enchantContainer);
        buildMovementTab(movementContainer);
        buildVisualsTab(espContainer);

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

    // --- GOOBA DONUTSMP SPECIFIC TAB ---
    private void buildGoobaDonutTab(LinearLayout parent) {
        addSectionHeader(parent, "[GOOBA DONUTSMP TOOLS]");
        addToggle(parent, "8x8 Light Debug Heatmap (Chunk Density)", false, (v, c) -> {
            GonutsBridge.setLightDebug(c);
            espView.setLightDebugEnabled(c);
        });
        addToggle(parent, "Staff Radar (Auto-Panic / Disable on Staff)", true, (v, c) -> GonutsBridge.setStaffRadar(c));
        addToggle(parent, "Base & Stash Manager (Persistent List)", true, (v, c) -> GonutsBridge.setBaseStashManager(c));
        addToggle(parent, "Freecam / Underground Stash Inspection", false, (v, c) -> GonutsBridge.setFreecam(c));

        addSectionHeader(parent, "[DONUTSMP MARKET SUITE]");
        addToggle(parent, "Auto-Sniper (/ah Instant Buy)", false, (v, c) -> GonutsBridge.setAutoSniper(c));
        addToggle(parent, "Auto-Flip (Optimal Resell Margin)", false, (v, c) -> GonutsBridge.setAutoFlip(c));
        addToggle(parent, "Paper Trading Mode (Simulate Only)", true, (v, c) -> GonutsBridge.setPaperTrading(c));
    }

    private void buildCombatTab(LinearLayout parent) {
        addSectionHeader(parent, "[COMBAT & PVP ENGINES]");
        addToggle(parent, "TriggerBot (Zero-Delay Crosshair Click)", false, (v, c) -> GonutsBridge.setTriggerBot(c));
        addToggle(parent, "W-Tap / Sprint Reset (Max Knockback)", false, (v, c) -> GonutsBridge.setWTap(c));
        addToggle(parent, "Auto Shield Breaker (Swap to Axe)", false, (v, c) -> GonutsBridge.setShieldBreaker(c));
        addToggle(parent, "FakeLag / Blink (Hitbox Extender)", false, (v, c) -> GonutsBridge.setBackTrack(c));
        addToggle(parent, "Hitbox Expander (4.0m)", false, (v, c) -> GonutsBridge.setHitbox(c));
        addToggle(parent, "KillAura (Blatant 6.0m)", false, (v, c) -> GonutsBridge.setKillAura(c));
    }

    private void buildMaceCrystalTab(LinearLayout parent) {
        addSectionHeader(parent, "[GOOBA MACE & CRYSTAL SUITE]");
        addToggle(parent, "MaceSwap (Auto-Swap Mace on Falling Hit)", false, (v, c) -> GonutsBridge.setMaceSwap(c));
        addToggle(parent, "MaceExploit / Stun Slam", false, (v, c) -> GonutsBridge.setAutoMace(c));
        addToggle(parent, "Auto Crystal (Fast Place & Pop)", false, (v, c) -> GonutsBridge.setAutoCrystal(c));
        addToggle(parent, "Anchor Macro / Double Anchor", false, (v, c) -> GonutsBridge.setAnchorMacro(c));
        addToggle(parent, "Auto Inv Totem (Refill from Entire Inv)", true, (v, c) -> GonutsBridge.setAutoInvTotem(c));
    }

    private void build32kEnchantTab(LinearLayout parent) {
        addSectionHeader(parent, "[32,767 OVER-LEVEL ENCHANTS]");
        addActionButton(parent, "ENCHANT: God Sword 32k (Sharpness 32767, Looting 32767)", "#7B1FA2", v -> {
            GonutsBridge.apply32kEnchant(1, 32767);
            Toast.makeText(this, "[Gooba] Applied 32k God Sword Enchants!", Toast.LENGTH_SHORT).show();
        });
        addActionButton(parent, "ENCHANT: God Armor 32k (Protection 32767, Thorns 32767)", "#388E3C", v -> {
            GonutsBridge.apply32kEnchant(2, 32767);
            Toast.makeText(this, "[Gooba] Applied 32k God Armor Enchants!", Toast.LENGTH_SHORT).show();
        });
        addActionButton(parent, "ENCHANT: God Bow 32k (Power 32767, Punch 255)", "#F57C00", v -> {
            GonutsBridge.apply32kEnchant(3, 32767);
            Toast.makeText(this, "[Gooba] Applied 32k God Bow Enchants!", Toast.LENGTH_SHORT).show();
        });
    }

    private void buildMovementTab(LinearLayout parent) {
        addSectionHeader(parent, "[MOVEMENT & MOBILITY]");
        addToggle(parent, "Flight (Creative / Glide)", false, (v, c) -> GonutsBridge.setFlight(c));
        addToggle(parent, "Speed (2.5x Ground Bhop)", false, (v, c) -> GonutsBridge.setSpeed(c ? 2.5f : 1.0f));
        addToggle(parent, "Jesus / WaterWalk", false, (v, c) -> GonutsBridge.setJesus(c));
        addToggle(parent, "Scaffold (Auto-Bridge Under Feet)", false, (v, c) -> GonutsBridge.setScaffold(c));
        addToggle(parent, "NoFall (Cancel Fall Damage)", true, (v, c) -> GonutsBridge.setNoFall(c));
    }

    private void buildVisualsTab(LinearLayout parent) {
        addSectionHeader(parent, "[GOOBA SHADERS & VISUALS]");
        addToggle(parent, "Totem Chams (Gold/Orange Glowing Totem)", true, (v, c) -> GonutsBridge.setTotemChams(c));
        addToggle(parent, "Shader Sky (Deep Purple Sky & Fog Blur)", true, (v, c) -> GonutsBridge.setShaderSky(c));
        addToggle(parent, "Chunk Base Finder & Persistent Stash List", false, (v, c) -> {
            GonutsBridge.setEspBase(c);
            espView.setEspBaseEnabled(c);
        });
        addToggle(parent, "Storage ESP (Pink/Purple Chest Outlines)", false, (v, c) -> {
            GonutsBridge.setEspChest(c);
            espView.setEspChestEnabled(c);
        });
        addToggle(parent, "Ancient Debris & Netherite Finder", false, (v, c) -> {
            GonutsBridge.setXray(c);
            espView.setXrayEnabled(c);
        });
        addToggle(parent, "NameTags with Health Numbers", true, (v, c) -> espView.setNameTagsEnabled(c));
        addToggle(parent, "Fullbright / NightVision", true, (v, c) -> GonutsBridge.setNightVision(c));
    }

    private void addSectionHeader(LinearLayout parent, String title) {
        TextView tv = new TextView(this);
        tv.setText(title);
        tv.setTextSize(11f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setTextColor(Color.parseColor("#CE93D8"));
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
        if (staffRadarPill != null) windowManager.removeView(staffRadarPill);
        if (menuView != null) windowManager.removeView(menuView);
        if (espView != null) windowManager.removeView(espView);
    }
}
