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

    // Market Engine
    public static native void setBalanceProtection(boolean enabled);
    public static native void setAutoSniper(boolean enabled);
    public static native void setAutoFlip(boolean enabled);
    public static native void setPaperTrading(boolean enabled);
    public static native void setGuiSlotClicker(boolean enabled);

    // Quad-ESP Recon
    public static native void setEspBase(boolean enabled);
    public static native void setEspChest(boolean enabled);
    public static native void setEspAmethyst(boolean enabled);
    public static native void setEspLight(boolean enabled);
}
