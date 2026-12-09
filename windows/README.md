# PLUSH WORLD — Windows Edition

A lightweight Windows 10/11 companion app for the PLUSH WORLD theme.

## Build
Run on Windows with .NET 8 SDK:
```powershell
dotnet publish PlushWorld.Windows.csproj -c Release -r win-x64 --self-contained true -p:PublishSingleFile=true
```

The app currently provides wallpaper application, Windows personalization shortcuts, mouse pointer settings, Windows on-screen keyboard launch, language/typing settings, and light/dark mode preferences.

Windows restricts third-party apps from silently replacing system icons, cursor schemes, or the physical keyboard. Those settings must be confirmed through Windows settings. The built-in on-screen keyboard is opened through Windows.
