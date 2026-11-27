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
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class ModMenuService extends Service {
    private WindowManager windowManager;
    private View floatingIcon;
    private View menuView;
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
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        GonutsBridge.init();

        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        createFloatingIcon();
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

        Button iconBtn = new Button(this);
        iconBtn.setText("GN");
        iconBtn.setTextSize(14);
        iconBtn.setTypeface(Typeface.DEFAULT_BOLD);
        iconBtn.setTextColor(Color.WHITE);

        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(Color.parseColor("#E61E1E28"));
        bg.setStroke(3, Color.parseColor("#00FF80"));
        iconBtn.setBackground(bg);

        iconBtn.setOnTouchListener(new View.OnTouchListener() {
            private int initialX, initialY;
            private float initialTouchX, initialTouchY;
            private boolean isClick = false;

            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        initialX = params.x;
                        initialY = params.y;
                        initialTouchX = event.getRawX();
                        initialTouchY = event.getRawY();
                        isClick = true;
                        return true;

                    case MotionEvent.ACTION_MOVE:
                        if (Math.abs(event.getRawX() - initialTouchX) > 10 || Math.abs(event.getRawY() - initialTouchY) > 10) {
                            isClick = false;
                        }
                        params.x = initialX + (int) (event.getRawX() - initialTouchX);
                        params.y = initialY + (int) (event.getRawY() - initialTouchY);
                        windowManager.updateViewLayout(floatingIcon, params);
                        return true;

                    case MotionEvent.ACTION_UP:
                        if (isClick) {
                            toggleMenu();
                        }
                        return true;
                }
                return false;
            }
        });

        floatingIcon = iconBtn;
        windowManager.addView(floatingIcon, params);
    }

    private void createMenuView() {
        int layoutType = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE;

        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                680, 850, layoutType,
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
                PixelFormat.TRANSLUCENT
        );

        params.gravity = Gravity.CENTER;

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(30, 25, 30, 25);

        GradientDrawable menuBg = new GradientDrawable();
        menuBg.setColor(Color.parseColor("#F216161E"));
        menuBg.setCornerRadius(24);
        menuBg.setStroke(2, Color.parseColor("#3300FF80"));
        root.setBackground(menuBg);

        // Header
        TextView title = new TextView(this);
        title.setText("GONUTS CLIENT (BEDROCK)");
        title.setTextSize(16);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(Color.parseColor("#00FF80"));
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        TextView sub = new TextView(this);
        sub.setText("MCPE 1.21.x Edition • In-Game Mod Menu");
        sub.setTextSize(11);
        sub.setTextColor(Color.parseColor("#A0A0B0"));
        sub.setGravity(Gravity.CENTER);
        sub.setPadding(0, 4, 0, 16);
        root.addView(sub);

        ScrollView scroll = new ScrollView(this);
        LinearLayout items = new LinearLayout(this);
        items.setOrientation(LinearLayout.VERTICAL);

        // Cheat Toggles
        addToggle(items, "Flight (NoClip / Free Cam)", (v, checked) -> GonutsBridge.setFlight(checked));
        addToggle(items, "KillAura (Sweep Reach 5.0m)", (v, checked) -> GonutsBridge.setKillAura(checked));
        addToggle(items, "Speed (2.0x Boost)", (v, checked) -> GonutsBridge.setSpeed(checked ? 2.0f : 1.0f));
        addToggle(items, "NoFall (Packet Spoof)", (v, checked) -> GonutsBridge.setNoFall(checked));
        addToggle(items, "Fullbright / NightVision", (v, checked) -> GonutsBridge.setNightVision(checked));
        addToggle(items, "ESP (Player / Mob Tracer)", (v, checked) -> GonutsBridge.setESP(checked));

        scroll.addView(items);
        root.addView(scroll);

        menuView = root;
        menuView.setVisibility(View.GONE);
        windowManager.addView(menuView, params);
    }

    private void addToggle(LinearLayout parent, String label, CheckBox.OnCheckedChangeListener listener) {
        CheckBox cb = new CheckBox(this);
        cb.setText(label);
        cb.setTextColor(Color.WHITE);
        cb.setTextSize(13);
        cb.setPadding(12, 10, 12, 10);
        cb.setOnCheckedChangeListener(listener);
        parent.addView(cb);
    }

    private void toggleMenu() {
        isMenuOpen = !isMenuOpen;
        menuView.setVisibility(isMenuOpen ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (floatingIcon != null) windowManager.removeView(floatingIcon);
        if (menuView != null) windowManager.removeView(menuView);
    }
}
