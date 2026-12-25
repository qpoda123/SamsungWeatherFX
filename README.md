# Samsung Weather FX

An LSPosed module that forces the animated background in **Samsung Weather** to any weather effect and time of day you pick, no matter what the weather really is.

Want snow on a sunny day, a thunderstorm at sunrise, or fog all the time? Pick it from a menu.

Tested on One UI 5 to 8.

## Features

- 30 effects: sunny, cloudy, fog, rain, heavy rain, showers, thunder, snow, heavy snow, flurries, sleet, hail, ice, hot, cold, windy, dust, hurricane and the mixed variants
- Force the time of day: day, night, sunrise or sunset
- Only the background changes. The forecast, temperatures and everything else stay real
- Settings are applied from the module app, with no rebuild or reboot
- Set either option back to "Real ... (off)" to get the normal behavior

## Requirements

- Rooted device with [LSPosed](https://github.com/LSPosed/LSPosed)
- Samsung Weather (`com.sec.android.daemonapp`)

## Install

1. Download the APK from the [latest release](../../releases/latest) and install it
2. In LSPosed, enable **Weather FX** and add **Weather** (`com.sec.android.daemonapp`) to its scope
3. Force stop Weather once
4. Open **Weather FX**, choose an effect and a time of day, and tap **Apply and restart Weather**

If the button can't get root, it saves your choice and asks you to force stop Weather yourself. Open Weather again afterwards.

## How it works

The Weather app builds a `DetailHqBgState` (weather code, sun position, temperature) and passes it to its shader renderer to pick the background. The module hooks that constructor in `com.sec.android.daemonapp` and replaces the weather code and sun type with your saved choice. Settings are shared between the module app and the hook through world-readable `SharedPreferences`, which LSPosed supports.

## Limitations

- Only the background in the Weather app is changed. The home screen widget renders separately and is not affected
- Some combinations may have no matching animation (for example night + hot). If the background goes blank, try another time of day
- A Weather app update can rename the hooked class. If that happens, open an issue and include the LSPosed log lines containing `WeatherFX`

## Troubleshooting

Search the LSPosed log for `WeatherFX`:

| Log | Meaning |
| --- | --- |
| nothing | Module not enabled, or Weather not in scope |
| `hook failed` | Class or constructor changed in your Weather version |
| `readable=false` | Hook works but can't read your saved settings |

## Build

Open the project in Android Studio and run **Build > Build APK(s)**, or fork the repo and run the **Build APK** workflow in GitHub Actions. Pushing a tag like `v1.0` builds the APK and attaches it to a release.

Release APKs are signed with the debug key of the build machine, so a later version may not install over an earlier one. Uninstall first if Android refuses the update.

## Disclaimer

Not affiliated with or endorsed by Samsung. Use at your own risk.
