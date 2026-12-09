# PLUSH WORLD — Windows Edition

PLUSH WORLD is a lightweight Windows 10/11 companion app designed for modest laptops.

## Current features
- Six tabs: Home, Appearance, Wallpaper, Icons & Cursor, Keyboard, Settings.
- Apply a selected image as the Windows desktop wallpaper.
- Five selectable PLUSH palettes, saved locally in Pictures/PLUSH WORLD/settings.json.
- Set supported Windows app/system surfaces to dark or light mode.
- Generate nine reusable PNG-backed .ico files for shortcuts and folders.
- Generate a custom paw .cur cursor and apply it to the Arrow and Hand pointer roles for the current Windows user; restore the default pointer overrides.
- Open the floating PLUSH keyboard with English, Kiswahili, French, Spanish, German, Turkish and Arabic character layouts. It sends Unicode keystrokes into the currently focused normal text field, runs locally/offline, and can be used in many Windows apps.\n- Launch Windows' built-in on-screen keyboard separately and open Windows language, typing and accessibility settings.
- Generated assets are stored in Pictures/PLUSH WORLD.

## Build
The GitHub Actions workflow builds a self-contained Windows x64 executable:
```powershell
dotnet publish windows/PlushWorld.Windows.csproj -c Release -r win-x64 --self-contained true -p:PublishSingleFile=true -p:IncludeNativeLibrariesForSelfExtract=true -o publish/windows
```

## Windows limitations
- The app does not replace the physical keyboard. It launches the Windows on-screen keyboard; Windows controls its layout and supported languages.
- Icon files are generated for the user to assign to individual shortcuts via Properties → Change Icon. Windows does not permit a normal app to silently replace every app's icon.
- Some third-party apps keep their own appearance and do not follow Windows theme settings.
- Applying cursor scheme changes is per Windows user and may require signing out/in on some Windows builds.
- No background service or internet connection is required for wallpaper, palette preferences, icon generation or cursor generation.
