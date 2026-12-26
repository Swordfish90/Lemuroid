
# Called from native code (the "play together" frame hook).
-keepclassmembers class com.swordfish.libretrodroid.GLRetroView {
    private boolean frameHookBeforeFrame();
    void refreshAspectRatio();
    void sendRumbleEvent(int, float, float);
}
