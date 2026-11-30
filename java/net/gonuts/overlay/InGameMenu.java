package net.gonuts.overlay;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.widget.*;

import java.util.Locale;

/**
 * Production-Grade Landscape In-Game Mod Menu
 * Inspired by authentic Toolbox for Minecraft: PE and Horion/Zephyr client designs.
 */
public class InGameMenu {
    // State
    private static boolean isInitialized = false;
    private static Activity currentActivity = null;
    private static FrameLayout decorView = null;
    private static FloatingBadgeView floatingBadge = null;
    private static FrameLayout menuOverlayWrapper = null;
    private static LinearLayout menuContainer = null;
    private static ESPOverlayView espOverlay = null;
    private static boolean isMenuVisible = false;

    // Responsive Display Scaling
    private static float density = 1.0f;
    private static float scaledDensity = 1.0f;
    private static int screenWidthPx = 1920;
    private static int screenHeightPx = 1080;

    // Palette Colors (Horion / Toolbox PE Theme)
    public static final int COLOR_BG = 0xE616191E;           // Translucent dark slate ~90%
    public static final int COLOR_SIDEBAR_BG = 0xFF12141A;   // Deep dark slate
    public static final int COLOR_CARD_BG = 0xFF20252C;      // Card background
    public static final int COLOR_CARD_BORDER = 0xFF2E343E;  // 1dp card border
    public static final int COLOR_DIVIDER = 0xFF2E343E;      // Divider lines
    public static final int COLOR_ACCENT = 0xFF22C55E;       // Vibrant Neon Emerald
    public static final int COLOR_ACCENT_HOVER = 0x2622C55E; // Neon Emerald glow/hover
    public static final int COLOR_TEXT_PRIMARY = 0xFFF3F4F6; // High contrast white
    public static final int COLOR_TEXT_MUTED = 0xFF9CA3AF;   // Muted silver/grey
    public static final int COLOR_TEXT_SUBTLE = 0xFF64748B;  // Dark muted
    public static final int COLOR_TOGGLE_OFF = 0xFF3A3F47;   // Off capsule grey
    public static final int COLOR_ALERT_RED = 0xFFEF4444;    // Alert red

    // Active Category Tab
    // 0: Gooba Donut, 1: Combat, 2: 32k Enchants, 3: Movement, 4: Visuals, 5: Market
    private static int currentTab = 0;
    private static LinearLayout sidebarTabList = null;
    private static TextView contentTitleText = null;
    private static LinearLayout cardContainer = null;

    // Cached module states
    private static boolean stateFlight = false;
    private static boolean stateJesus = false;
    private static boolean stateStep = false;
    private static boolean stateScaffold = false;
    private static boolean stateNoFall = true;
    private static float currentSpeedMultiplier = 2.0f;

    private static boolean stateKillAura = false;
    private static float currentKillAuraRange = 4.8f;
    private static boolean stateAutoCrystal = false;
    private static boolean stateAutoMace = false;
    private static boolean stateAnchorMacro = false;
    private static boolean stateTriggerBot = false;
    private static boolean stateShieldBreaker = false;
    private static boolean stateWTap = false;
    private static boolean stateHitbox = false;
    private static float currentHitboxScale = 1.5f;
    private static boolean stateBackTrack = false;

    private static int current32kLevel = 32767;

    private static boolean stateLightDebug = false;
    private static boolean stateStaffRadar = true;
    private static boolean stateBaseStash = false;
    private static boolean stateFreecam = false;
    private static boolean stateMaceSwap = false;
    private static boolean stateAutoTotem = true;
    private static boolean stateTotemChams = true;
    private static boolean stateShaderSky = false;

    private static boolean stateEspBase = false;
    private static boolean stateEspShulker = false;
    private static boolean stateEspChest = false;
    private static boolean stateEspAmethyst = false;
    private static boolean stateNameTags = true;
    private static boolean stateTracers = false;
    private static boolean stateXray = false;
    private static boolean stateNightVision = true;

    private static boolean stateAutoSniper = false;
    private static boolean stateAutoFlip = false;
    private static boolean statePaperTrading = true;

    // Dimensions in dp
    public static int dp(float value) {
        return Math.round(value * density);
    }

    public static float sp(float value) {
        return value * scaledDensity;
    }

    /**
     * Initializes the overlay menu on top of the MCPE activity decor view.
     */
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
        }, 1200);
    }

    private static void setupInGameUI(final Activity activity) {
        if (isInitialized && floatingBadge != null) return;
        isInitialized = true;

        DisplayMetrics dm = activity.getResources().getDisplayMetrics();
        density = dm.density;
        scaledDensity = dm.scaledDensity;
        screenWidthPx = dm.widthPixels;
        screenHeightPx = dm.heightPixels;

        decorView = (FrameLayout) activity.getWindow().getDecorView();

        // 1. ESP Overlay View
        try {
            espOverlay = new ESPOverlayView(activity);
            FrameLayout.LayoutParams espParams = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
            );
            decorView.addView(espOverlay, espParams);
        } catch (Throwable ignored) {}

        // 2. Floating Action Badge (44x44dp)
        final int badgeSize = dp(44);
        floatingBadge = new FloatingBadgeView(activity);
        final FrameLayout.LayoutParams badgeParams = new FrameLayout.LayoutParams(badgeSize, badgeSize);
        badgeParams.gravity = Gravity.TOP | Gravity.START;
        badgeParams.leftMargin = dp(24);
        badgeParams.topMargin = dp(40);
        floatingBadge.setLayoutParams(badgeParams);

        // Smooth Draggable Touch Listener with drag threshold
        floatingBadge.setOnTouchListener(new View.OnTouchListener() {
            private int initialX, initialY;
            private float initialTouchX, initialTouchY;
            private boolean isDragging = false;
            private final int touchSlop = dp(6);

            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        initialX = badgeParams.leftMargin;
                        initialY = badgeParams.topMargin;
                        initialTouchX = event.getRawX();
                        initialTouchY = event.getRawY();
                        isDragging = false;
                        floatingBadge.animate().scaleX(0.92f).scaleY(0.92f).setDuration(80).start();
                        return true;

                    case MotionEvent.ACTION_MOVE:
                        float dx = event.getRawX() - initialTouchX;
                        float dy = event.getRawY() - initialTouchY;
                        if (!isDragging && (Math.abs(dx) > touchSlop || Math.abs(dy) > touchSlop)) {
                            isDragging = true;
                        }
                        if (isDragging) {
                            int newX = initialX + (int) dx;
                            int newY = initialY + (int) dy;

                            // Clamp within screen boundaries
                            int maxX = decorView.getWidth() > 0 ? decorView.getWidth() - badgeSize : screenWidthPx - badgeSize;
                            int maxY = decorView.getHeight() > 0 ? decorView.getHeight() - badgeSize : screenHeightPx - badgeSize;
                            newX = Math.max(0, Math.min(newX, maxX));
                            newY = Math.max(0, Math.min(newY, maxY));

                            badgeParams.leftMargin = newX;
                            badgeParams.topMargin = newY;
                            floatingBadge.setLayoutParams(badgeParams);
                        }
                        return true;

                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        floatingBadge.animate().scaleX(1.0f).scaleY(1.0f).setDuration(120).start();
                        if (!isDragging) {
                            toggleMenu(activity);
                        }
                        return true;
                }
                return false;
            }
        });

        decorView.addView(floatingBadge);

        // 3. Build Landscape Master-Detail Menu Dialog
        createMenuPanel(activity);
    }

    public static void toggleMenu(Activity activity) {
        if (menuOverlayWrapper == null) {
            createMenuPanel(activity);
        }
        if (isMenuVisible) {
            hideMenu();
        } else {
            showMenu(activity);
        }
    }

    private static void showMenu(Activity activity) {
        if (menuOverlayWrapper == null) return;
        isMenuVisible = true;
        menuOverlayWrapper.setVisibility(View.VISIBLE);
        menuContainer.setAlpha(0f);
        menuContainer.setScaleX(0.88f);
        menuContainer.setScaleY(0.88f);

        menuContainer.animate()
                .alpha(1.0f)
                .scaleX(1.0f)
                .scaleY(1.0f)
                .setDuration(220)
                .setInterpolator(new DecelerateInterpolator(1.6f))
                .setListener(null)
                .start();
    }

    private static void hideMenu() {
        if (menuOverlayWrapper == null) return;
        isMenuVisible = false;

        menuContainer.animate()
                .alpha(0f)
                .scaleX(0.88f)
                .scaleY(0.88f)
                .setDuration(180)
                .setInterpolator(new AccelerateInterpolator(1.6f))
                .setListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        if (!isMenuVisible && menuOverlayWrapper != null) {
                            menuOverlayWrapper.setVisibility(View.GONE);
                        }
                    }
                })
                .start();
    }

    /**
     * Builds the 2-column landscape gaming menu dialog.
     */
    private static void createMenuPanel(final Activity activity) {
        DisplayMetrics dm = activity.getResources().getDisplayMetrics();
        density = dm.density;
        scaledDensity = dm.scaledDensity;
        screenWidthPx = dm.widthPixels;
        screenHeightPx = dm.heightPixels;

        // Dim background overlay wrapper
        menuOverlayWrapper = new FrameLayout(activity);
        menuOverlayWrapper.setBackgroundColor(0x70000000); // 44% dark scrim
        menuOverlayWrapper.setVisibility(View.GONE);
        menuOverlayWrapper.setClickable(true);
        menuOverlayWrapper.setFocusable(true);

        // Tap outside dialog to close
        menuOverlayWrapper.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                hideMenu();
            }
        });

        // Landscape Dimensions: Width ~82% screen (max 760dp), Height ~85% screen (max 440dp)
        int targetWidthDp = 720;
        int targetHeightDp = 420;

        int screenWidthDp = Math.round(screenWidthPx / density);
        int screenHeightDp = Math.round(screenHeightPx / density);

        int dialogWidth = dp(Math.min(targetWidthDp, Math.max(540, (int) (screenWidthDp * 0.82f))));
        int dialogHeight = dp(Math.min(targetHeightDp, Math.max(340, (int) (screenHeightDp * 0.86f))));

        menuContainer = new LinearLayout(activity);
        menuContainer.setOrientation(LinearLayout.HORIZONTAL);
        menuContainer.setClickable(true); // Prevent clicks from falling through to wrapper

        // Dialog background styling (Translucent dark slate with subtle emerald border)
        GradientDrawable dialogBg = new GradientDrawable();
        dialogBg.setColor(COLOR_BG);
        dialogBg.setCornerRadius(dp(16));
        dialogBg.setStroke(dp(1.5f), 0x5522C55E); // subtle emerald glow outline
        menuContainer.setBackground(dialogBg);

        FrameLayout.LayoutParams dialogParams = new FrameLayout.LayoutParams(dialogWidth, dialogHeight);
        dialogParams.gravity = Gravity.CENTER;
        menuContainer.setLayoutParams(dialogParams);

        // ==========================================
        // LEFT SIDEBAR (160dp width)
        // ==========================================
        int sidebarWidth = dp(160);
        LinearLayout sidebar = new LinearLayout(activity);
        sidebar.setOrientation(LinearLayout.VERTICAL);
        sidebar.setLayoutParams(new LinearLayout.LayoutParams(sidebarWidth, ViewGroup.LayoutParams.MATCH_PARENT));
        sidebar.setPadding(dp(12), dp(14), dp(12), dp(14));

        GradientDrawable sidebarBg = new GradientDrawable();
        sidebarBg.setColor(COLOR_SIDEBAR_BG);
        // Round only top-left and bottom-left corners (16dp)
        float r = dp(16);
        sidebarBg.setCornerRadii(new float[]{r, r, 0, 0, 0, 0, r, r});
        sidebar.setBackground(sidebarBg);

        // 1. Sidebar Brand Header
        LinearLayout brandLayout = new LinearLayout(activity);
        brandLayout.setOrientation(LinearLayout.HORIZONTAL);
        brandLayout.setGravity(Gravity.CENTER_VERTICAL);
        brandLayout.setPadding(dp(4), dp(2), dp(4), dp(10));

        // Pulsing Neon Emerald Dot
        View statusDot = new View(activity);
        GradientDrawable dotDrawable = new GradientDrawable();
        dotDrawable.setShape(GradientDrawable.OVAL);
        dotDrawable.setColor(COLOR_ACCENT);
        statusDot.setBackground(dotDrawable);
        LinearLayout.LayoutParams dotParams = new LinearLayout.LayoutParams(dp(8), dp(8));
        dotParams.setMargins(0, 0, dp(8), 0);
        brandLayout.addView(statusDot, dotParams);

        LinearLayout brandTextGroup = new LinearLayout(activity);
        brandTextGroup.setOrientation(LinearLayout.VERTICAL);

        TextView brandTitle = new TextView(activity);
        brandTitle.setText("TOOLBOX PE");
        brandTitle.setTextColor(COLOR_ACCENT);
        brandTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        brandTitle.setTypeface(Typeface.DEFAULT_BOLD);
        brandTextGroup.addView(brandTitle);

        TextView brandSub = new TextView(activity);
        brandSub.setText("GONUTS v1.4.2");
        brandSub.setTextColor(COLOR_TEXT_MUTED);
        brandSub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 9f);
        brandTextGroup.addView(brandSub);

        brandLayout.addView(brandTextGroup);
        sidebar.addView(brandLayout);

        // Separator below brand
        View brandSep = new View(activity);
        brandSep.setBackgroundColor(COLOR_DIVIDER);
        sidebar.addView(brandSep, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1)));

        // 2. Sidebar Navigation Tabs List
        ScrollView tabScrollView = new ScrollView(activity);
        tabScrollView.setVerticalScrollBarEnabled(false);
        sidebarTabList = new LinearLayout(activity);
        sidebarTabList.setOrientation(LinearLayout.VERTICAL);
        sidebarTabList.setPadding(0, dp(10), 0, dp(10));

        final String[][] tabItems = {
                {"🛡️", "Gooba Donut"},
                {"⚔️", "Combat"},
                {"🔮", "32k Enchants"},
                {"🚀", "Movement"},
                {"👁️", "Visuals"},
                {"💎", "Market"}
        };

        for (int i = 0; i < tabItems.length; i++) {
            final int index = i;
            final String icon = tabItems[i][0];
            final String label = tabItems[i][1];

            final LinearLayout tabBtn = new LinearLayout(activity);
            tabBtn.setOrientation(LinearLayout.HORIZONTAL);
            tabBtn.setGravity(Gravity.CENTER_VERTICAL);
            tabBtn.setPadding(dp(10), dp(8), dp(10), dp(8));
            tabBtn.setTag(i);

            LinearLayout.LayoutParams tabParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            tabParams.setMargins(0, dp(2), 0, dp(2));
            tabBtn.setLayoutParams(tabParams);

            TextView iconView = new TextView(activity);
            iconView.setText(icon);
            iconView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
            iconView.setPadding(0, 0, dp(8), 0);
            tabBtn.addView(iconView);

            TextView labelView = new TextView(activity);
            labelView.setText(label);
            labelView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
            tabBtn.addView(labelView);

            tabBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (currentTab == index) return;
                    currentTab = index;
                    updateSidebarTabStyles();
                    loadTabContent(activity);
                }
            });

            sidebarTabList.addView(tabBtn);
        }

        tabScrollView.addView(sidebarTabList);
        sidebar.addView(tabScrollView, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1.0f));

        // 3. Sidebar Footer: Client Status Badge
        LinearLayout footerLayout = new LinearLayout(activity);
        footerLayout.setOrientation(LinearLayout.HORIZONTAL);
        footerLayout.setGravity(Gravity.CENTER);
        footerLayout.setPadding(dp(6), dp(8), dp(6), dp(4));

        TextView footerStatus = new TextView(activity);
        footerStatus.setText("● ONLINE • MS 14ms");
        footerStatus.setTextColor(0xFF10B981);
        footerStatus.setTextSize(TypedValue.COMPLEX_UNIT_SP, 9f);
        footerStatus.setTypeface(Typeface.DEFAULT_BOLD);
        footerLayout.addView(footerStatus);
        sidebar.addView(footerLayout);

        menuContainer.addView(sidebar);

        // Vertical Divider between sidebar and content
        View vDivider = new View(activity);
        vDivider.setBackgroundColor(COLOR_DIVIDER);
        menuContainer.addView(vDivider, new LinearLayout.LayoutParams(dp(1), ViewGroup.LayoutParams.MATCH_PARENT));

        // ==========================================
        // RIGHT CONTENT PANEL (Responsive ~460-560dp)
        // ==========================================
        LinearLayout rightPanel = new LinearLayout(activity);
        rightPanel.setOrientation(LinearLayout.VERTICAL);
        rightPanel.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1.0f));

        // Top Navigation Bar
        LinearLayout topBar = new LinearLayout(activity);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);
        topBar.setPadding(dp(16), dp(10), dp(14), dp(10));
        topBar.setBackgroundColor(0x3312141A);

        contentTitleText = new TextView(activity);
        contentTitleText.setText("🛡️ GOOBA DONUTSMP MODULES");
        contentTitleText.setTextColor(COLOR_TEXT_PRIMARY);
        contentTitleText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        contentTitleText.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        topBar.addView(contentTitleText, titleParams);

        // Close / Minimize Button (✕)
        final TextView closeButton = new TextView(activity);
        closeButton.setText("✕");
        closeButton.setTextColor(COLOR_TEXT_MUTED);
        closeButton.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        closeButton.setTypeface(Typeface.DEFAULT_BOLD);
        closeButton.setGravity(Gravity.CENTER);

        GradientDrawable closeBg = new GradientDrawable();
        closeBg.setColor(0xFF262C36);
        closeBg.setCornerRadius(dp(8));
        closeButton.setBackground(closeBg);

        LinearLayout.LayoutParams closeParams = new LinearLayout.LayoutParams(dp(30), dp(30));
        closeButton.setLayoutParams(closeParams);
        closeButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                hideMenu();
            }
        });
        topBar.addView(closeButton);
        rightPanel.addView(topBar);

        // Top Bar Separator
        View topSep = new View(activity);
        topSep.setBackgroundColor(COLOR_DIVIDER);
        rightPanel.addView(topSep, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1)));

        // Scrollable Content View with grouped glassmorphic cards
        ScrollView contentScrollView = new ScrollView(activity);
        contentScrollView.setVerticalScrollBarEnabled(true);
        cardContainer = new LinearLayout(activity);
        cardContainer.setOrientation(LinearLayout.VERTICAL);
        cardContainer.setPadding(dp(14), dp(14), dp(14), dp(14));
        contentScrollView.addView(cardContainer);

        rightPanel.addView(contentScrollView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1.0f));

        menuContainer.addView(rightPanel);
        menuOverlayWrapper.addView(menuContainer);

        decorView.addView(menuOverlayWrapper, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        // Initial tab load
        updateSidebarTabStyles();
        loadTabContent(activity);
    }

    /**
     * Updates the highlight state of the left sidebar tabs.
     */
    private static void updateSidebarTabStyles() {
        if (sidebarTabList == null) return;
        int count = sidebarTabList.getChildCount();
        for (int i = 0; i < count; i++) {
            View child = sidebarTabList.getChildAt(i);
            if (child instanceof LinearLayout) {
                LinearLayout tabLayout = (LinearLayout) child;
                TextView icon = (TextView) tabLayout.getChildAt(0);
                TextView label = (TextView) tabLayout.getChildAt(1);

                GradientDrawable bg = new GradientDrawable();
                bg.setCornerRadius(dp(8));

                if (i == currentTab) {
                    // Active: neon emerald capsule with deep slate text
                    bg.setColor(COLOR_ACCENT);
                    label.setTextColor(0xFF0F172A);
                    label.setTypeface(Typeface.DEFAULT_BOLD);
                } else {
                    // Inactive: transparent background with muted text
                    bg.setColor(0x00000000);
                    label.setTextColor(COLOR_TEXT_MUTED);
                    label.setTypeface(Typeface.DEFAULT);
                }
                tabLayout.setBackground(bg);
            }
        }
    }

    /**
     * Loads grouped cards corresponding to the selected category tab.
     */
    private static void loadTabContent(final Activity activity) {
        if (cardContainer == null) return;
        cardContainer.removeAllViews();

        switch (currentTab) {
            case 0: // Gooba Donut
                if (contentTitleText != null) contentTitleText.setText("🛡️ GOOBA DONUTSMP MODULES");

                LinearLayout goobaCard1 = createGlassmorphicCard(activity, "BASE RECON & RADAR");
                addToggleRow(activity, goobaCard1, "Light Debug Heatmap", "8x8 Chunk light levels & stash detector", stateLightDebug, new ToggleCallback() {
                    @Override
                    public void onToggle(boolean enabled) {
                        stateLightDebug = enabled;
                        GonutsBridge.setLightDebug(enabled);
                        if (espOverlay != null) espOverlay.setLightDebugEnabled(enabled);
                    }
                });
                addToggleRow(activity, goobaCard1, "Staff Radar", "Instant alert on vanished staff members", stateStaffRadar, new ToggleCallback() {
                    @Override
                    public void onToggle(boolean enabled) {
                        stateStaffRadar = enabled;
                        GonutsBridge.setStaffRadar(enabled);
                    }
                });
                addToggleRow(activity, goobaCard1, "Base & Stash Manager", "Pinpoint chests, spawners and hoppers", stateBaseStash, new ToggleCallback() {
                    @Override
                    public void onToggle(boolean enabled) {
                        stateBaseStash = enabled;
                        GonutsBridge.setBaseStashManager(enabled);
                        if (espOverlay != null) espOverlay.setEspBaseEnabled(enabled);
                    }
                });
                addToggleRow(activity, goobaCard1, "Freecam Mode", "Explore chunks outside player body", stateFreecam, new ToggleCallback() {
                    @Override
                    public void onToggle(boolean enabled) {
                        stateFreecam = enabled;
                        GonutsBridge.setFreecam(enabled);
                    }
                });
                cardContainer.addView(goobaCard1);

                LinearLayout goobaCard2 = createGlassmorphicCard(activity, "PVP & UTILITIES");
                addToggleRow(activity, goobaCard2, "Totem Chams & Fast Totem", "Auto replenish offhand totems & visuals", stateAutoTotem, new ToggleCallback() {
                    @Override
                    public void onToggle(boolean enabled) {
                        stateAutoTotem = enabled;
                        stateTotemChams = enabled;
                        GonutsBridge.setAutoInvTotem(enabled);
                        GonutsBridge.setTotemChams(enabled);
                    }
                });
                addToggleRow(activity, goobaCard2, "Instant Mace Swap", "Swap to heavy mace automatically on fall", stateMaceSwap, new ToggleCallback() {
                    @Override
                    public void onToggle(boolean enabled) {
                        stateMaceSwap = enabled;
                        GonutsBridge.setMaceSwap(enabled);
                    }
                });
                addToggleRow(activity, goobaCard2, "Shader Sky & Atmosphere", "Custom night sky and visual glow", stateShaderSky, new ToggleCallback() {
                    @Override
                    public void onToggle(boolean enabled) {
                        stateShaderSky = enabled;
                        GonutsBridge.setShaderSky(enabled);
                    }
                });
                cardContainer.addView(goobaCard2);
                break;

            case 1: // Combat
                if (contentTitleText != null) contentTitleText.setText("⚔️ COMBAT & CRYSTAL / MACE");

                LinearLayout combatCard1 = createGlassmorphicCard(activity, "KILLAURA & TARGETING");
                addToggleRow(activity, combatCard1, "KillAura", "Automated multi-target weapon sweep", stateKillAura, new ToggleCallback() {
                    @Override
                    public void onToggle(boolean enabled) {
                        stateKillAura = enabled;
                        GonutsBridge.setKillAura(enabled);
                    }
                });
                addSliderRow(activity, combatCard1, "KillAura Range", currentKillAuraRange, 1.0f, 8.0f, "%.1fm", new SliderCallback() {
                    @Override
                    public void onValueChanged(float value) {
                        currentKillAuraRange = value;
                    }
                });
                addToggleRow(activity, combatCard1, "Hitbox Expander", "Enlarge enemy collision boxes", stateHitbox, new ToggleCallback() {
                    @Override
                    public void onToggle(boolean enabled) {
                        stateHitbox = enabled;
                        GonutsBridge.setHitbox(enabled);
                    }
                });
                addSliderRow(activity, combatCard1, "Hitbox Multiplier", currentHitboxScale, 1.0f, 3.0f, "%.1fx", new SliderCallback() {
                    @Override
                    public void onValueChanged(float value) {
                        currentHitboxScale = value;
                    }
                });
                cardContainer.addView(combatCard1);

                LinearLayout combatCard2 = createGlassmorphicCard(activity, "CRYSTAL & MACROS");
                addToggleRow(activity, combatCard2, "Auto Crystal", "High-frequency double-tap end crystal macro", stateAutoCrystal, new ToggleCallback() {
                    @Override
                    public void onToggle(boolean enabled) {
                        stateAutoCrystal = enabled;
                        GonutsBridge.setAutoCrystal(enabled);
                    }
                });
                addToggleRow(activity, combatCard2, "Auto Mace Smash", "Smash damage synchronization on landing", stateAutoMace, new ToggleCallback() {
                    @Override
                    public void onToggle(boolean enabled) {
                        stateAutoMace = enabled;
                        GonutsBridge.setAutoMace(enabled);
                    }
                });
                addToggleRow(activity, combatCard2, "Respawn Anchor Macro", "Instant anchor place, glowstone charge & explode", stateAnchorMacro, new ToggleCallback() {
                    @Override
                    public void onToggle(boolean enabled) {
                        stateAnchorMacro = enabled;
                        GonutsBridge.setAnchorMacro(enabled);
                    }
                });
                cardContainer.addView(combatCard2);

                LinearLayout combatCard3 = createGlassmorphicCard(activity, "SWORD ASSISTS");
                addToggleRow(activity, combatCard3, "TriggerBot", "0ms attack delay on crosshair intersection", stateTriggerBot, new ToggleCallback() {
                    @Override
                    public void onToggle(boolean enabled) {
                        stateTriggerBot = enabled;
                        GonutsBridge.setTriggerBot(enabled);
                    }
                });
                addToggleRow(activity, combatCard3, "Shield Breaker", "Auto axe swap when target raises shield", stateShieldBreaker, new ToggleCallback() {
                    @Override
                    public void onToggle(boolean enabled) {
                        stateShieldBreaker = enabled;
                        GonutsBridge.setShieldBreaker(enabled);
                    }
                });
                addToggleRow(activity, combatCard3, "W-Tap Sprint Reset", "Micro-pause sprint for maximum knockback", stateWTap, new ToggleCallback() {
                    @Override
                    public void onToggle(boolean enabled) {
                        stateWTap = enabled;
                        GonutsBridge.setWTap(enabled);
                    }
                });
                addToggleRow(activity, combatCard3, "BackTrack", "Compensate for network ping advantage", stateBackTrack, new ToggleCallback() {
                    @Override
                    public void onToggle(boolean enabled) {
                        stateBackTrack = enabled;
                        GonutsBridge.setBackTrack(enabled);
                    }
                });
                cardContainer.addView(combatCard3);
                break;

            case 2: // 32k Enchants
                if (contentTitleText != null) contentTitleText.setText("🔮 32,767 OVER-LEVEL ENCHANTER");

                LinearLayout enchantCard1 = createGlassmorphicCard(activity, "1-CLICK GOD PRESETS");
                addActionButton(activity, enchantCard1, "⚔️ Apply 32,767 GOD SWORD", 0xFFE11D48, new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        GonutsBridge.apply32kEnchant(0, 32767);
                        showNotification(activity, "God Sword (32k Sharpness/Looting) Injected!");
                    }
                });
                addActionButton(activity, enchantCard1, "🛡️ Apply 32,767 GOD ARMOR SET", 0xFF7C3AED, new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        GonutsBridge.apply32kEnchant(1, 32767);
                        showNotification(activity, "God Armor (32k Protection/Thorns) Injected!");
                    }
                });
                addActionButton(activity, enchantCard1, "🏹 Apply 32,767 INSTA-KILL BOW", 0xFFD97706, new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        GonutsBridge.apply32kEnchant(2, 32767);
                        showNotification(activity, "God Bow (32k Power/Punch) Injected!");
                    }
                });
                addActionButton(activity, enchantCard1, "⛏️ Apply 32,767 INSTA-MINE PICKAXE", 0xFF0284C7, new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        GonutsBridge.apply32kEnchant(3, 32767);
                        showNotification(activity, "God Pickaxe (32k Efficiency) Injected!");
                    }
                });
                cardContainer.addView(enchantCard1);

                LinearLayout enchantCard2 = createGlassmorphicCard(activity, "CUSTOM ENCHANT LEVEL SLIDER");
                final NeonSlider levelSlider = addSliderRow(activity, enchantCard2, "Enchantment Level", current32kLevel, 1.0f, 32767.0f, "%,.0f", new SliderCallback() {
                    @Override
                    public void onValueChanged(float value) {
                        current32kLevel = Math.round(value);
                    }
                });

                // Quick Value Chips
                int[] chipValues = {255, 1000, 10000, 32767};
                addChipRow(activity, enchantCard2, chipValues, new ChipCallback() {
                    @Override
                    public void onSelect(int val) {
                        current32kLevel = val;
                        levelSlider.setValue(val);
                    }
                });

                addActionButton(activity, enchantCard2, "✨ INJECT LEVEL TO HELD ITEM", COLOR_ACCENT, new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        GonutsBridge.apply32kEnchant(0, current32kLevel);
                        showNotification(activity, "Injected Level " + current32kLevel + " to Held Item!");
                    }
                });
                cardContainer.addView(enchantCard2);
                break;

            case 3: // Movement
                if (contentTitleText != null) contentTitleText.setText("🚀 MOVEMENT & MOBILITY");

                LinearLayout moveCard1 = createGlassmorphicCard(activity, "FLIGHT & SPEED MODIFIERS");
                addToggleRow(activity, moveCard1, "Flight", "Creative fly in survival mode", stateFlight, new ToggleCallback() {
                    @Override
                    public void onToggle(boolean enabled) {
                        stateFlight = enabled;
                        GonutsBridge.setFlight(enabled);
                    }
                });

                final NeonSlider speedSlider = addSliderRow(activity, moveCard1, "Speed Multiplier", currentSpeedMultiplier, 1.0f, 5.0f, "%.1fx", new SliderCallback() {
                    @Override
                    public void onValueChanged(float value) {
                        currentSpeedMultiplier = value;
                        GonutsBridge.setSpeed(value);
                    }
                });

                // Quick Speed Preset Chips
                int[] speedPresets = {1, 2, 3, 4}; // 1.0x, 1.5x, 2.5x, 4.0x
                String[] speedLabels = {"1.0x Norm", "1.5x Smooth", "2.5x Fast", "4.0x Sonic"};
                addCustomChipRow(activity, moveCard1, speedLabels, new CustomChipCallback() {
                    @Override
                    public void onSelect(int index) {
                        float[] spdValues = {1.0f, 1.5f, 2.5f, 4.0f};
                        currentSpeedMultiplier = spdValues[index];
                        speedSlider.setValue(currentSpeedMultiplier);
                        GonutsBridge.setSpeed(currentSpeedMultiplier);
                        showNotification(activity, "Speed set to " + currentSpeedMultiplier + "x");
                    }
                });

                addToggleRow(activity, moveCard1, "NoFall", "Zero fall damage via packet spoof", stateNoFall, new ToggleCallback() {
                    @Override
                    public void onToggle(boolean enabled) {
                        stateNoFall = enabled;
                        GonutsBridge.setNoFall(enabled);
                    }
                });
                cardContainer.addView(moveCard1);

                LinearLayout moveCard2 = createGlassmorphicCard(activity, "TERRAIN ENHANCEMENTS");
                addToggleRow(activity, moveCard2, "Jesus (Water Walk)", "Walk smoothly over water and lava", stateJesus, new ToggleCallback() {
                    @Override
                    public void onToggle(boolean enabled) {
                        stateJesus = enabled;
                        GonutsBridge.setJesus(enabled);
                    }
                });
                addToggleRow(activity, moveCard2, "Step", "Auto-ascend 2.5 blocks without jumping", stateStep, new ToggleCallback() {
                    @Override
                    public void onToggle(boolean enabled) {
                        stateStep = enabled;
                        GonutsBridge.setStep(enabled);
                    }
                });
                addToggleRow(activity, moveCard2, "Scaffold", "Auto bridge blocks directly underneath", stateScaffold, new ToggleCallback() {
                    @Override
                    public void onToggle(boolean enabled) {
                        stateScaffold = enabled;
                        GonutsBridge.setScaffold(enabled);
                    }
                });
                cardContainer.addView(moveCard2);
                break;

            case 4: // Visuals
                if (contentTitleText != null) contentTitleText.setText("👁️ VISUALS & ESP RECON");

                LinearLayout visCard1 = createGlassmorphicCard(activity, "WORLD & CONTAINER ESP");
                addToggleRow(activity, visCard1, "Base & Stash ESP", "Pink/purple bounding boxes for underground bases", stateEspBase, new ToggleCallback() {
                    @Override
                    public void onToggle(boolean enabled) {
                        stateEspBase = enabled;
                        GonutsBridge.setEspBase(enabled);
                        if (espOverlay != null) espOverlay.setEspBaseEnabled(enabled);
                    }
                });
                addToggleRow(activity, visCard1, "Shulker Box ESP", "Highlight hidden stashes & dropped totems", stateEspShulker, new ToggleCallback() {
                    @Override
                    public void onToggle(boolean enabled) {
                        stateEspShulker = enabled;
                        GonutsBridge.setEspShulker(enabled);
                        if (espOverlay != null) espOverlay.setEspShulkerEnabled(enabled);
                    }
                });
                addToggleRow(activity, visCard1, "Chest & Container ESP", "Golden highlights for chests, barrels and hoppers", stateEspChest, new ToggleCallback() {
                    @Override
                    public void onToggle(boolean enabled) {
                        stateEspChest = enabled;
                        GonutsBridge.setEspChest(enabled);
                        if (espOverlay != null) espOverlay.setEspChestEnabled(enabled);
                    }
                });
                addToggleRow(activity, visCard1, "Amethyst Cluster ESP", "Purple tracking for budding amethyst gems", stateEspAmethyst, new ToggleCallback() {
                    @Override
                    public void onToggle(boolean enabled) {
                        stateEspAmethyst = enabled;
                        GonutsBridge.setEspAmethyst(enabled);
                        if (espOverlay != null) espOverlay.setEspAmethystEnabled(enabled);
                    }
                });
                addToggleRow(activity, visCard1, "X-Ray Ores", "Filter stone to reveal Diamonds and Netherite", stateXray, new ToggleCallback() {
                    @Override
                    public void onToggle(boolean enabled) {
                        stateXray = enabled;
                        GonutsBridge.setXray(enabled);
                        if (espOverlay != null) espOverlay.setXrayEnabled(enabled);
                    }
                });
                cardContainer.addView(visCard1);

                LinearLayout visCard2 = createGlassmorphicCard(activity, "ENTITY & LIGHTING");
                addToggleRow(activity, visCard2, "Player Nametags & Health", "Expanded nametags visible through walls", stateNameTags, new ToggleCallback() {
                    @Override
                    public void onToggle(boolean enabled) {
                        stateNameTags = enabled;
                        if (espOverlay != null) espOverlay.setNameTagsEnabled(enabled);
                    }
                });
                addToggleRow(activity, visCard2, "Player Tracers", "Direct vector lines to nearby players", stateTracers, new ToggleCallback() {
                    @Override
                    public void onToggle(boolean enabled) {
                        stateTracers = enabled;
                        if (espOverlay != null) espOverlay.setTracersEnabled(enabled);
                    }
                });
                addToggleRow(activity, visCard2, "Night Vision (Fullbright)", "Clear 100% gamma illumination everywhere", stateNightVision, new ToggleCallback() {
                    @Override
                    public void onToggle(boolean enabled) {
                        stateNightVision = enabled;
                        GonutsBridge.setNightVision(enabled);
                    }
                });
                cardContainer.addView(visCard2);
                break;

            case 5: // Market
                if (contentTitleText != null) contentTitleText.setText("💎 MARKET & DONUT AUCTION");

                LinearLayout mktCard1 = createGlassmorphicCard(activity, "AUTOMATED AUCTION SNIPER");
                addToggleRow(activity, mktCard1, "Auto Market Sniper", "50ms scan for undervalued items & buy", stateAutoSniper, new ToggleCallback() {
                    @Override
                    public void onToggle(boolean enabled) {
                        stateAutoSniper = enabled;
                        GonutsBridge.setAutoSniper(enabled);
                    }
                });
                addToggleRow(activity, mktCard1, "Auto Flip Assistant", "Calculate profit margin and auto re-list", stateAutoFlip, new ToggleCallback() {
                    @Override
                    public void onToggle(boolean enabled) {
                        stateAutoFlip = enabled;
                        GonutsBridge.setAutoFlip(enabled);
                    }
                });
                addToggleRow(activity, mktCard1, "Paper Trading Mode", "Safe simulation without spending Donut balance", statePaperTrading, new ToggleCallback() {
                    @Override
                    public void onToggle(boolean enabled) {
                        statePaperTrading = enabled;
                        GonutsBridge.setPaperTrading(enabled);
                    }
                });
                cardContainer.addView(mktCard1);
                break;
        }

        // Global Emergency Stop Card on Every Tab
        LinearLayout stopCard = createGlassmorphicCard(activity, "EMERGENCY SAFETY");
        addActionButton(activity, stopCard, COLOR_ALERT_RED, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                triggerEmergencyStop(activity);
            }
        }, "🛑 EMERGENCY STOP (RESET ALL MODULES)");
        cardContainer.addView(stopCard);
    }

    /**
     * Resets all cheats, stops macros, disables ESP, and refreshes UI.
     */
    private static void triggerEmergencyStop(final Activity activity) {
        stateFlight = false;
        stateJesus = false;
        stateStep = false;
        stateScaffold = false;
        stateKillAura = false;
        stateAutoCrystal = false;
        stateAutoMace = false;
        stateAnchorMacro = false;
        stateTriggerBot = false;
        stateShieldBreaker = false;
        stateWTap = false;
        stateHitbox = false;
        stateBackTrack = false;
        stateLightDebug = false;
        stateStaffRadar = false;
        stateBaseStash = false;
        stateFreecam = false;
        stateMaceSwap = false;
        stateEspBase = false;
        stateEspShulker = false;
        stateEspChest = false;
        stateEspAmethyst = false;
        stateXray = false;
        stateTracers = false;
        stateAutoSniper = false;
        stateAutoFlip = false;

        GonutsBridge.emergencyStop();
        if (espOverlay != null) {
            espOverlay.setEspBaseEnabled(false);
            espOverlay.setEspChestEnabled(false);
            espOverlay.setEspShulkerEnabled(false);
            espOverlay.setEspAmethystEnabled(false);
            espOverlay.setXrayEnabled(false);
            espOverlay.setLightDebugEnabled(false);
            espOverlay.setTracersEnabled(false);
        }

        showNotification(activity, "All Cheats, Macros & ESP Disabled!");
        loadTabContent(activity);
    }

    private static void showNotification(Activity activity, String message) {
        Toast.makeText(activity, message, Toast.LENGTH_SHORT).show();
    }

    // ==========================================
    // UI BUILDER HELPERS
    // ==========================================

    private static LinearLayout createGlassmorphicCard(Context context, String sectionTitle) {
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);

        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setColor(COLOR_CARD_BG);
        cardBg.setCornerRadius(dp(12));
        cardBg.setStroke(dp(1), COLOR_CARD_BORDER);
        card.setBackground(cardBg);
        card.setPadding(dp(14), dp(12), dp(14), dp(12));

        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cardParams.setMargins(0, 0, 0, dp(12));
        card.setLayoutParams(cardParams);

        if (sectionTitle != null && !sectionTitle.isEmpty()) {
            TextView titleView = new TextView(context);
            titleView.setText(sectionTitle);
            titleView.setTextColor(COLOR_ACCENT);
            titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f);
            titleView.setTypeface(Typeface.DEFAULT_BOLD);
            titleView.setLetterSpacing(0.08f);
            titleView.setPadding(0, 0, 0, dp(8));
            card.addView(titleView);

            View sep = new View(context);
            sep.setBackgroundColor(COLOR_DIVIDER);
            LinearLayout.LayoutParams sepParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(1));
            sepParams.setMargins(0, 0, 0, dp(10));
            card.addView(sep, sepParams);
        }

        return card;
    }

    private static void addToggleRow(Context context, LinearLayout parent, String title, String subtitle, boolean initial, final ToggleCallback callback) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(6), 0, dp(6));

        LinearLayout textGroup = new LinearLayout(context);
        textGroup.setOrientation(LinearLayout.VERTICAL);

        TextView titleText = new TextView(context);
        titleText.setText(title);
        titleText.setTextColor(COLOR_TEXT_PRIMARY);
        titleText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        titleText.setTypeface(Typeface.DEFAULT_BOLD);
        textGroup.addView(titleText);

        if (subtitle != null && !subtitle.isEmpty()) {
            TextView subText = new TextView(context);
            subText.setText(subtitle);
            subText.setTextColor(COLOR_TEXT_MUTED);
            subText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 9.5f);
            textGroup.addView(subText);
        }

        LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        row.addView(textGroup, textParams);

        // Custom Custom-Drawn Toggle Switch (44dp x 24dp capsule pill)
        final NeonSwitch neonSwitch = new NeonSwitch(context);
        neonSwitch.setCheckedProgrammatic(initial);
        neonSwitch.setOnCheckedChangeListener(new NeonSwitch.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(NeonSwitch view, boolean isChecked) {
                if (callback != null) {
                    callback.onToggle(isChecked);
                }
            }
        });

        LinearLayout.LayoutParams switchParams = new LinearLayout.LayoutParams(dp(44), dp(24));
        row.addView(neonSwitch, switchParams);

        // Clicking the whole row toggles the switch
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                neonSwitch.toggle();
            }
        });

        parent.addView(row);
    }

    private static NeonSlider addSliderRow(Context context, LinearLayout parent, String title, float initial, float min, float max, final String format, final SliderCallback callback) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(0, dp(6), 0, dp(6));

        // Header Row: Label + Value Badge
        LinearLayout header = new LinearLayout(context);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        TextView label = new TextView(context);
        label.setText(title);
        label.setTextColor(COLOR_TEXT_PRIMARY);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        label.setTypeface(Typeface.DEFAULT_BOLD);
        header.addView(label, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));

        final TextView badge = new TextView(context);
        badge.setText(String.format(Locale.US, format, initial));
        badge.setTextColor(COLOR_ACCENT);
        badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
        badge.setTypeface(Typeface.DEFAULT_BOLD);
        badge.setPadding(dp(8), dp(2), dp(8), dp(2));

        GradientDrawable badgeBg = new GradientDrawable();
        badgeBg.setColor(0xFF161B22);
        badgeBg.setCornerRadius(dp(6));
        badgeBg.setStroke(dp(1), 0x6622C55E);
        badge.setBackground(badgeBg);
        header.addView(badge);

        row.addView(header);

        // Slider View
        final NeonSlider slider = new NeonSlider(context, min, max, initial);
        slider.setOnValueChangedListener(new NeonSlider.OnValueChangedListener() {
            @Override
            public void onValueChanged(float value) {
                badge.setText(String.format(Locale.US, format, value));
                if (callback != null) {
                    callback.onValueChanged(value);
                }
            }
        });

        LinearLayout.LayoutParams sliderParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(26));
        sliderParams.setMargins(0, dp(4), 0, 0);
        row.addView(slider, sliderParams);

        parent.addView(row);
        return slider;
    }

    private static void addActionButton(Context context, LinearLayout parent, String title, int bgColor, View.OnClickListener listener) {
        Button btn = new Button(context);
        if (title != null) {
            btn.setText(title);
        }
        btn.setTextColor(Color.WHITE);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
        btn.setTypeface(Typeface.DEFAULT_BOLD);

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(bgColor);
        bg.setCornerRadius(dp(8));
        btn.setBackground(bg);

        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(36));
        p.setMargins(0, dp(4), 0, dp(4));
        btn.setLayoutParams(p);
        btn.setOnClickListener(listener);

        parent.addView(btn);
    }

    private static void addActionButton(Context context, LinearLayout parent, int bgColor, View.OnClickListener listener, String customTitle) {
        addActionButton(context, parent, customTitle, bgColor, listener);
    }

    private static void addActionButton(Context context, LinearLayout parent, int bgColor, View.OnClickListener listener) {
        addActionButton(context, parent, null, bgColor, listener);
    }

    private static void addChipRow(Context context, LinearLayout parent, final int[] values, final ChipCallback callback) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(0, dp(4), 0, dp(6));

        for (int i = 0; i < values.length; i++) {
            final int val = values[i];
            TextView chip = new TextView(context);
            chip.setText(String.format(Locale.US, "%,d", val));
            chip.setTextColor(COLOR_TEXT_PRIMARY);
            chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f);
            chip.setGravity(Gravity.CENTER);

            GradientDrawable chipBg = new GradientDrawable();
            chipBg.setColor(0xFF262C36);
            chipBg.setCornerRadius(dp(6));
            chipBg.setStroke(dp(1), COLOR_CARD_BORDER);
            chip.setBackground(chipBg);

            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(28), 1.0f);
            if (i > 0) p.setMargins(dp(6), 0, 0, 0);
            chip.setLayoutParams(p);

            chip.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (callback != null) callback.onSelect(val);
                }
            });
            row.addView(chip);
        }
        parent.addView(row);
    }

    private static void addCustomChipRow(Context context, LinearLayout parent, final String[] labels, final CustomChipCallback callback) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(0, dp(4), 0, dp(6));

        for (int i = 0; i < labels.length; i++) {
            final int index = i;
            TextView chip = new TextView(context);
            chip.setText(labels[i]);
            chip.setTextColor(COLOR_TEXT_PRIMARY);
            chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 9.5f);
            chip.setGravity(Gravity.CENTER);

            GradientDrawable chipBg = new GradientDrawable();
            chipBg.setColor(0xFF262C36);
            chipBg.setCornerRadius(dp(6));
            chipBg.setStroke(dp(1), COLOR_CARD_BORDER);
            chip.setBackground(chipBg);

            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(28), 1.0f);
            if (i > 0) p.setMargins(dp(6), 0, 0, 0);
            chip.setLayoutParams(p);

            chip.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (callback != null) callback.onSelect(index);
                }
            });
            row.addView(chip);
        }
        parent.addView(row);
    }

    // ==========================================
    // INTERFACES
    // ==========================================

    public interface ToggleCallback {
        void onToggle(boolean enabled);
    }

    public interface SliderCallback {
        void onValueChanged(float value);
    }

    public interface ChipCallback {
        void onSelect(int value);
    }

    public interface CustomChipCallback {
        void onSelect(int index);
    }

    // =========================================================================
    // CUSTOM VIEW: Sleek 44x44dp Floating Action Badge
    // =========================================================================
    public static class FloatingBadgeView extends View {
        private Paint bgPaint;
        private Paint borderPaint;
        private Paint glowPaint;
        private Paint textPaint;

        public FloatingBadgeView(Context context) {
            super(context);
            init();
        }

        private void init() {
            setLayerType(LAYER_TYPE_SOFTWARE, null);

            bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            bgPaint.setColor(0xE616191E); // Translucent Dark Slate
            bgPaint.setStyle(Paint.Style.FILL);

            borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            borderPaint.setColor(COLOR_ACCENT); // Neon Emerald
            borderPaint.setStyle(Paint.Style.STROKE);
            borderPaint.setStrokeWidth(dp(2.2f));

            glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            glowPaint.setColor(0x4022C55E);
            glowPaint.setStyle(Paint.Style.STROKE);
            glowPaint.setStrokeWidth(dp(4.0f));

            textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            textPaint.setColor(Color.WHITE);
            textPaint.setTextSize(sp(17f));
            textPaint.setTextAlign(Paint.Align.CENTER);
            textPaint.setTypeface(Typeface.DEFAULT_BOLD);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float cx = getWidth() / 2f;
            float cy = getHeight() / 2f;
            float radius = Math.min(cx, cy) - dp(3.5f);

            // Subtle outer glow ring
            canvas.drawCircle(cx, cy, radius + dp(1.5f), glowPaint);

            // Dark Slate Emblem circle
            canvas.drawCircle(cx, cy, radius, bgPaint);

            // Neon Emerald crisp border
            canvas.drawCircle(cx, cy, radius, borderPaint);

            // Center Toolbox Icon
            Paint.FontMetrics fm = textPaint.getFontMetrics();
            float yPos = cy - (fm.ascent + fm.descent) / 2f;
            canvas.drawText("🧰", cx, yPos, textPaint);
        }
    }

    // =========================================================================
    // CUSTOM VIEW: Pill-shaped Neon Switch (44dp x 24dp)
    // =========================================================================
    public static class NeonSwitch extends View {
        private boolean isChecked = false;
        private float thumbProgress = 0.0f; // 0.0f = OFF, 1.0f = ON
        private ValueAnimator animator = null;
        private OnCheckedChangeListener listener = null;

        private Paint trackPaint;
        private Paint thumbPaint;
        private Paint glowPaint;
        private RectF trackRect = new RectF();

        public interface OnCheckedChangeListener {
            void onCheckedChanged(NeonSwitch view, boolean isChecked);
        }

        public NeonSwitch(Context context) {
            super(context);
            init();
        }

        private void init() {
            setLayerType(LAYER_TYPE_SOFTWARE, null);

            trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            trackPaint.setStyle(Paint.Style.FILL);

            thumbPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            thumbPaint.setColor(Color.WHITE);
            thumbPaint.setStyle(Paint.Style.FILL);

            glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            glowPaint.setStyle(Paint.Style.FILL);

            // Prevent double-click race condition with parent row
            setClickable(false);
            setFocusable(false);
        }

        public void setChecked(boolean checked) {
            setChecked(checked, false);
        }

        private boolean isBroadcasting = false;

        public void setCheckedProgrammatic(boolean checked) {
            if (this.isChecked == checked) return;
            this.isChecked = checked;
            if (animator != null && animator.isRunning()) animator.cancel();
            thumbProgress = checked ? 1.0f : 0.0f;
            invalidate();
        }

        public void setChecked(boolean checked, boolean animate) {
            if (this.isChecked == checked) return;
            this.isChecked = checked;

            if (animate) {
                if (animator != null && animator.isRunning()) animator.cancel();
                animator = ValueAnimator.ofFloat(thumbProgress, checked ? 1.0f : 0.0f);
                animator.setDuration(160);
                animator.setInterpolator(new DecelerateInterpolator());
                animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                    @Override
                    public void onAnimationUpdate(ValueAnimator a) {
                        thumbProgress = (Float) a.getAnimatedValue();
                        invalidate();
                    }
                });
                animator.start();
            } else {
                thumbProgress = checked ? 1.0f : 0.0f;
                invalidate();
            }

            if (listener != null && !isBroadcasting) {
                isBroadcasting = true;
                try {
                    listener.onCheckedChanged(this, this.isChecked);
                } finally {
                    isBroadcasting = false;
                }
            }
        }

        public void toggle() {
            setChecked(!isChecked, true);
        }

        public boolean isChecked() {
            return isChecked;
        }

        public void setOnCheckedChangeListener(OnCheckedChangeListener l) {
            this.listener = l;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float w = getWidth();
            float h = getHeight();
            if (w <= 0 || h <= 0) return;

            float radius = h / 2f;
            trackRect.set(0, 0, w, h);

            // Interpolate track color: #3A3F47 (OFF) -> #22C55E (ON)
            int trackColor = blendColor(COLOR_TOGGLE_OFF, COLOR_ACCENT, thumbProgress);
            trackPaint.setColor(trackColor);
            canvas.drawRoundRect(trackRect, radius, radius, trackPaint);

            // Draw glowing halo around track when ON
            if (thumbProgress > 0.1f) {
                glowPaint.setColor(0x3322C55E);
                canvas.drawRoundRect(trackRect, radius, radius, glowPaint);
            }

            // Thumb dimensions and position
            float thumbPad = dp(2.5f);
            float thumbRadius = radius - thumbPad;
            float minX = thumbPad + thumbRadius;
            float maxX = w - thumbPad - thumbRadius;
            float currentX = minX + (maxX - minX) * thumbProgress;
            float centerY = h / 2f;

            // Draw Thumb (crisp white with subtle elevation)
            thumbPaint.setColor(Color.WHITE);
            canvas.drawCircle(currentX, centerY, thumbRadius, thumbPaint);
        }

        private static int blendColor(int colorFrom, int colorTo, float ratio) {
            float inverse = 1.0f - ratio;
            float a = (Color.alpha(colorFrom) * inverse) + (Color.alpha(colorTo) * ratio);
            float r = (Color.red(colorFrom) * inverse) + (Color.red(colorTo) * ratio);
            float g = (Color.green(colorFrom) * inverse) + (Color.green(colorTo) * ratio);
            float b = (Color.blue(colorFrom) * inverse) + (Color.blue(colorTo) * ratio);
            return Color.argb((int) a, (int) r, (int) g, (int) b);
        }
    }

    // =========================================================================
    // CUSTOM VIEW: Sleek Neon Slider
    // =========================================================================
    public static class NeonSlider extends View {
        private float minValue = 0f;
        private float maxValue = 100f;
        private float currentValue = 50f;
        private OnValueChangedListener listener = null;

        private Paint trackBgPaint;
        private Paint trackActivePaint;
        private Paint thumbPaint;
        private Paint thumbRingPaint;

        public interface OnValueChangedListener {
            void onValueChanged(float value);
        }

        public NeonSlider(Context context, float min, float max, float initial) {
            super(context);
            this.minValue = min;
            this.maxValue = max;
            this.currentValue = Math.max(min, Math.min(initial, max));
            init();
        }

        private void init() {
            setLayerType(LAYER_TYPE_SOFTWARE, null);

            trackBgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            trackBgPaint.setColor(0xFF262C36);
            trackBgPaint.setStyle(Paint.Style.FILL);

            trackActivePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            trackActivePaint.setColor(COLOR_ACCENT);
            trackActivePaint.setStyle(Paint.Style.FILL);

            thumbPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            thumbPaint.setColor(Color.WHITE);
            thumbPaint.setStyle(Paint.Style.FILL);

            thumbRingPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            thumbRingPaint.setColor(COLOR_ACCENT);
            thumbRingPaint.setStyle(Paint.Style.STROKE);
            thumbRingPaint.setStrokeWidth(dp(2.0f));
        }

        public void setValue(float val) {
            this.currentValue = Math.max(minValue, Math.min(val, maxValue));
            invalidate();
            if (listener != null) {
                listener.onValueChanged(this.currentValue);
            }
        }

        public float getValue() {
            return currentValue;
        }

        public void setOnValueChangedListener(OnValueChangedListener l) {
            this.listener = l;
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                case MotionEvent.ACTION_MOVE:
                    float w = getWidth();
                    float pad = dp(10);
                    float usableW = w - 2 * pad;
                    float touchX = Math.max(pad, Math.min(event.getX(), w - pad));
                    float fraction = (touchX - pad) / usableW;
                    float newValue = minValue + fraction * (maxValue - minValue);

                    this.currentValue = newValue;
                    invalidate();

                    if (listener != null) {
                        listener.onValueChanged(this.currentValue);
                    }
                    return true;
            }
            return super.onTouchEvent(event);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float w = getWidth();
            float h = getHeight();
            if (w <= 0 || h <= 0) return;

            float pad = dp(10);
            float usableW = w - 2 * pad;
            float cy = h / 2f;
            float trackHeight = dp(4.5f);
            float trackRadius = trackHeight / 2f;

            // Inactive Background Track
            RectF bgRect = new RectF(pad, cy - trackRadius, w - pad, cy + trackRadius);
            canvas.drawRoundRect(bgRect, trackRadius, trackRadius, trackBgPaint);

            // Active Track
            float fraction = (currentValue - minValue) / (maxValue - minValue);
            fraction = Math.max(0.0f, Math.min(1.0f, fraction));
            float thumbX = pad + fraction * usableW;

            RectF activeRect = new RectF(pad, cy - trackRadius, thumbX, cy + trackRadius);
            canvas.drawRoundRect(activeRect, trackRadius, trackRadius, trackActivePaint);

            // Thumb Knob (Circle with white center & neon emerald border ring)
            float thumbRadius = dp(7.5f);
            canvas.drawCircle(thumbX, cy, thumbRadius, thumbPaint);
            canvas.drawCircle(thumbX, cy, thumbRadius, thumbRingPaint);
        }
    }
}


