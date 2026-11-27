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
    public static native void setFlight(boolean enabled);
    public static native void setKillAura(boolean enabled);
    public static native void setSpeed(float multiplier);
    public static native void setNoFall(boolean enabled);
    public static native void setNightVision(boolean enabled);
    public static native void setESP(boolean enabled);
}
