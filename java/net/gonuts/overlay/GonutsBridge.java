package net.gonuts.overlay;

public class GonutsBridge {
    static {
        try {
            System.loadLibrary("gonuts");
        } catch (UnsatisfiedLinkError e) {
            e.printStackTrace();
        }
    }

    public static native void init();
    public static native void emergencyStop();

    // Combat
    public static native void setKillAura(boolean enabled);
    public static native void setHitbox(boolean enabled);
    public static native void setAutoTotem(boolean enabled);
    public static native void setVelocity(boolean enabled);
    public static native void setTriggerBot(boolean enabled);
    public static native void setCriticals(boolean enabled);

    // Movement
    public static native void setFlight(boolean enabled);
    public static native void setJesus(boolean enabled);
    public static native void setSpeed(float multiplier);
    public static native void setStep(boolean enabled);
    public static native void setHighJump(boolean enabled);
    public static native void setNoFall(boolean enabled);

    // World
    public static native void setScaffold(boolean enabled);
    public static native void setFastBreak(boolean enabled);
    public static native void setInstaBreak(boolean enabled);
    public static native void setNbtEnchants(boolean enabled);

    // 32k Over-level Enchanter & NBT Editor
    public static native void nativeApply32kEnchant(int presetType, int customLevel);

    // Visuals & Quad-ESP
    public static native void setEspBase(boolean enabled);
    public static native void setEspChest(boolean enabled);
    public static native void setEspAmethyst(boolean enabled);
    public static native void setEspLight(boolean enabled);
    public static native void setXray(boolean enabled);
    public static native void setNightVision(boolean enabled);

    // Market Engine
    public static native void setBalanceProtection(boolean enabled);
    public static native void setAutoSniper(boolean enabled);
    public static native void setAutoFlip(boolean enabled);
    public static native void setPaperTrading(boolean enabled);
    public static native void setGuiSlotClicker(boolean enabled);
}
