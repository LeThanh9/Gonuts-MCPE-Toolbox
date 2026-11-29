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

    // Gooba DonutSMP Modules
    public static native void setLightDebug(boolean enabled);
    public static native void setStaffRadar(boolean enabled);
    public static native void setBaseStashManager(boolean enabled);
    public static native void setFreecam(boolean enabled);

    // Gooba Combat & Weapon Swaps
    public static native void setMaceSwap(boolean enabled);
    public static native void setAutoInvTotem(boolean enabled);
    public static native void setTotemChams(boolean enabled);
    public static native void setShaderSky(boolean enabled);

    // Prestige Crystal & Mace
    public static native void setAutoCrystal(boolean enabled);
    public static native void setAnchorMacro(boolean enabled);
    public static native void setAutoMace(boolean enabled);

    // Sword PvP
    public static native void setTriggerBot(boolean enabled);
    public static native void setWTap(boolean enabled);
    public static native void setShieldBreaker(boolean enabled);
    public static native void setBackTrack(boolean enabled);
    public static native void setHitbox(boolean enabled);
    public static native void setKillAura(boolean enabled);

    // 32k Enchants
    public static native void apply32kEnchant(int presetType, int customLevel);

    // Movement
    public static native void setFlight(boolean enabled);
    public static native void setSpeed(float multiplier);
    public static native void setJesus(boolean enabled);
    public static native void setStep(boolean enabled);
    public static native void setScaffold(boolean enabled);
    public static native void setNoFall(boolean enabled);

    // Visuals & Base Recon
    public static native void setEspBase(boolean enabled);
    public static native void setXray(boolean enabled);
    public static native void setEspChest(boolean enabled);
    public static native void setEspShulker(boolean enabled);
    public static native void setEspAmethyst(boolean enabled);
    public static native void setEspLight(boolean enabled);
    public static native void setNightVision(boolean enabled);

    // GoNuts Market
    public static native void setAutoSniper(boolean enabled);
    public static native void setAutoFlip(boolean enabled);
    public static native void setPaperTrading(boolean enabled);
}
