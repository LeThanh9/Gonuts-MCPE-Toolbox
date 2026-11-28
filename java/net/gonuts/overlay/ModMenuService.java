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
            Toast.makeText(this, "[GoNuts] EMERGENCY KILLSWITCH TRIGGERED! All trading and hooks stopped.", Toast.LENGTH_SHORT).show();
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
                720, 920, layoutType,
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
                PixelFormat.TRANSLUCENT
        );
        params.gravity = Gravity.CENTER;

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(30, 25, 30, 25);

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor("#F511121A"));
        bg.setCornerRadius(28);
        bg.setStroke(2, Color.parseColor("#3300FF80"));
        root.setBackground(bg);

        // Header Title
        TextView title = new TextView(this);
        title.setText("GONUTS 1:1 CLIENT (DONUTSMP)");
        title.setTextSize(16);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(Color.parseColor("#00FF80"));
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        TextView sub = new TextView(this);
        sub.setText("DonutSMP Arbitrage & Advanced Quad-ESP Engine");
        sub.setTextSize(11);
        sub.setTextColor(Color.parseColor("#9090A0"));
        sub.setGravity(Gravity.CENTER);
        sub.setPadding(0, 4, 0, 14);
        root.addView(sub);

        // Tab Selector
        LinearLayout tabRow = new LinearLayout(this);
        tabRow.setOrientation(LinearLayout.HORIZONTAL);
        tabRow.setGravity(Gravity.CENTER);

        final LinearLayout marketContainer = new LinearLayout(this);
        marketContainer.setOrientation(LinearLayout.VERTICAL);

        final LinearLayout espContainer = new LinearLayout(this);
        espContainer.setOrientation(LinearLayout.VERTICAL);
        espContainer.setVisibility(View.GONE);

        final Button btnTabMarket = createTabButton("Market Engine", true);
        final Button btnTabESP = createTabButton("Visuals & ESP", false);

        btnTabMarket.setOnClickListener(v -> {
            marketContainer.setVisibility(View.VISIBLE);
            espContainer.setVisibility(View.GONE);
            btnTabMarket.setTextColor(Color.parseColor("#00FF80"));
            btnTabESP.setTextColor(Color.parseColor("#808090"));
        });

        btnTabESP.setOnClickListener(v -> {
            marketContainer.setVisibility(View.GONE);
            espContainer.setVisibility(View.VISIBLE);
            btnTabMarket.setTextColor(Color.parseColor("#808090"));
            btnTabESP.setTextColor(Color.parseColor("#00FF80"));
        });

        tabRow.addView(btnTabMarket);
        tabRow.addView(btnTabESP);
        root.addView(tabRow);

        ScrollView scroll = new ScrollView(this);
        scroll.setPadding(0, 10, 0, 0);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);

        // --- TAB 1: MARKET ENGINE (1:1 GONUTS) ---
        buildMarketTab(marketContainer);
        content.addView(marketContainer);

        // --- TAB 2: ADVANCED QUAD-ESP ---
        buildESPTab(espContainer);
        content.addView(espContainer);

        scroll.addView(content);
        root.addView(scroll);

        menuView = root;
        menuView.setVisibility(View.GONE);
        windowManager.addView(menuView, params);
    }

    private Button createTabButton(String text, boolean active) {
        Button btn = new Button(this);
        btn.setText(text);
        btn.setTextSize(12);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setTextColor(active ? Color.parseColor("#00FF80") : Color.parseColor("#808090"));
        btn.setBackgroundColor(Color.TRANSPARENT);
        return btn;
    }

    private void buildMarketTab(LinearLayout parent) {
        addSectionHeader(parent, "[1] START HERE: BALANCE & SAFETY");
        addToggle(parent, "Balance Protection (Caps & Limits)", true, (v, c) -> GonutsBridge.setBalanceProtection(c));
        addInputField(parent, "Max Spend Per Trade ($):", "50000");
        addInputField(parent, "Session Spend Cap ($):", "1000000");
        addInputField(parent, "Humanized Touch Delay (ms):", "250");

        addSectionHeader(parent, "[2] TRADING & ORDER BOOK SCANNER");
        addToggle(parent, "Auto-Sniper (Instant Buy Underpriced)", false, (v, c) -> GonutsBridge.setAutoSniper(c));
        addToggle(parent, "Auto-Flip (Resell at Optimal Margin)", false, (v, c) -> GonutsBridge.setAutoFlip(c));
        addToggle(parent, "Paper Trading Mode (Simulation Only)", true, (v, c) -> GonutsBridge.setPaperTrading(c));
        addToggle(parent, "Simulated GUI Slot Clicker", true, (v, c) -> GonutsBridge.setGuiSlotClicker(c));

        addSectionHeader(parent, "[3] TOOLS & DONUTSMP API");
        addInputField(parent, "DonutSMP API Key (secret.dat):", "donut_sec_***");
    }

    private void buildESPTab(LinearLayout parent) {
        addSectionHeader(parent, "[QUAD-ESP] RECONNAISSANCE & RADAR");
        addToggle(parent, "ESP Base (Player Bases / Claims Finder)", false, (v, c) -> {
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
        addToggle(parent, "ESP Anh Sang Nhan Tao (Torches / Lanterns / Glowstone)", false, (v, c) -> {
            GonutsBridge.setEspLight(c);
            espView.setEspLightEnabled(c);
        });
        addToggle(parent, "Tracer Lines (Snap-lines from Crosshair)", false, (v, c) -> espView.setTracersEnabled(c));
    }

    private void addSectionHeader(LinearLayout parent, String title) {
        TextView tv = new TextView(this);
        tv.setText(title);
        tv.setTextSize(12);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setTextColor(Color.parseColor("#00E5FF"));
        tv.setPadding(0, 16, 0, 6);
        parent.addView(tv);
    }

    private void addToggle(LinearLayout parent, String label, boolean def, CompoundButton.OnCheckedChangeListener listener) {
        CheckBox cb = new CheckBox(this);
        cb.setText(label);
        cb.setChecked(def);
        cb.setTextColor(Color.WHITE);
        cb.setTextSize(12.5f);
        cb.setPadding(10, 8, 10, 8);
        cb.setOnCheckedChangeListener(listener);
        parent.addView(cb);
    }

    private void addInputField(LinearLayout parent, String label, String defValue) {
        TextView tv = new TextView(this);
        tv.setText(label);
        tv.setTextSize(11);
        tv.setTextColor(Color.parseColor("#B0B0C0"));
        tv.setPadding(12, 4, 0, 2);
        parent.addView(tv);

        EditText et = new EditText(this);
        et.setText(defValue);
        et.setTextSize(12);
        et.setTextColor(Color.WHITE);
        et.setPadding(16, 10, 16, 10);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor("#222332"));
        bg.setCornerRadius(10);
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
