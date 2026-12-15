package com.qpoda.weatherfx;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XSharedPreferences;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public class Hook implements IXposedHookLoadPackage {
    private static final String TARGET = "com.sec.android.daemonapp";
    private static final String STATE =
            "com.samsung.android.weather.ui.common.detail.state.DetailHqBgState";
    private static final String SUN =
            "com.samsung.android.weather.ui.common.detail.state.SunType";

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpp) {
        if (!TARGET.equals(lpp.packageName)) return;

        final XSharedPreferences prefs = new XSharedPreferences("com.qpoda.weatherfx", "settings");
        try {
            final Class<?> sun = XposedHelpers.findClass(SUN, lpp.classLoader);
            XposedHelpers.findAndHookConstructor(STATE, lpp.classLoader,
                    String.class, int.class, sun, float.class, boolean.class,
                    new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam p) {
                    prefs.reload();
                    int code = prefs.getInt("code", -1);
                    String time = prefs.getString("time", "");
                    if (code >= 0) p.args[1] = code;
                    if (!time.isEmpty()) {
                        for (Object v : sun.getEnumConstants()) {
                            if (((Enum<?>) v).name().equals(time)) p.args[2] = v;
                        }
                    }
                    XposedBridge.log("WeatherFX: code=" + p.args[1] + " sun=" + p.args[2]
                            + " readable=" + prefs.getFile().canRead());
                }
            });
            XposedBridge.log("WeatherFX: hooked");
        } catch (Throwable t) {
            XposedBridge.log("WeatherFX: hook failed");
            XposedBridge.log(t);
        }
    }
}
