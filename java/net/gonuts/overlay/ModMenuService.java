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
        final LinearLayout espContainer = new LinearLayout(this);
        final LinearLayout marketContainer = new LinearLayout(this);

        final LinearLayout[] containers = {combatContainer, movementContainer, worldContainer, espContainer, marketContainer};
        for (LinearLayout c : containers) {
            c.setOrientation(LinearLayout.VERTICAL);
            c.setVisibility(View.GONE);
        }
        combatContainer.setVisibility(View.VISIBLE); // default

        final Button btnCombat = createTabBtn("Combat");
        final Button btnMovement = createTabBtn("Movement");
        final Button btnWorld = createTabBtn("World");
        final Button btnESP = createTabBtn("Visuals & ESP");
        final Button btnMarket = createTabBtn("Market");

        final Button[] tabBtns = {btnCombat, btnMovement, btnWorld, btnESP, btnMarket};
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
