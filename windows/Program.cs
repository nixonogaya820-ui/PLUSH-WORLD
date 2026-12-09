using System.Diagnostics;
using System.Drawing;
using System.Runtime.InteropServices;
using Microsoft.Win32;

namespace PlushWorld.Windows;

internal static class Program
{
    [STAThread]
    static void Main()
    {
        ApplicationConfiguration.Initialize();
        Application.Run(new PlushForm());
    }
}

sealed class PlushForm : Form
{
    [DllImport("user32.dll", SetLastError = true, CharSet = CharSet.Auto)]
    static extern bool SystemParametersInfo(uint action, uint param, string value, uint winIni);
    const uint SPI_SETDESKWALLPAPER = 0x0014, SPIF_UPDATEINIFILE = 0x01, SPIF_SENDCHANGE = 0x02;

    readonly FlowLayoutPanel content = new() { Dock = DockStyle.Fill, Padding = new Padding(26), AutoScroll = true, WrapContents = true };
    readonly Label status = new() { AutoSize = true, ForeColor = Color.FromArgb(220, 205, 255), Padding = new Padding(0, 14, 0, 0) };
    Color accent = Color.FromArgb(207, 130, 255);

    public PlushForm()
    {
        Text = "PLUSH WORLD — Windows Edition";
        MinimumSize = new Size(760, 560);
        Size = new Size(980, 700);
        StartPosition = FormStartPosition.CenterScreen;
        BackColor = Color.FromArgb(25, 15, 42);
        ForeColor = Color.White;
        Font = new Font("Segoe UI", 10);
        var header = new Panel { Dock = DockStyle.Top, Height = 142, Padding = new Padding(28, 20, 20, 12), BackColor = Color.FromArgb(39, 23, 62) };
        var title = new Label { Text = "🐻  PLUSH WORLD", Font = new Font("Segoe UI", 25, FontStyle.Bold), AutoSize = true, ForeColor = Color.FromArgb(238, 207, 255), Location = new Point(26, 18) };
        var tagline = new Label { Text = "Your Device. Your Style. Your Language.", AutoSize = true, ForeColor = Color.FromArgb(210, 190, 230), Location = new Point(31, 70) };
        header.Controls.Add(title); header.Controls.Add(tagline);
        var shell = new Panel { Dock = DockStyle.Fill, Padding = new Padding(0) };
        shell.Controls.Add(content);
        Controls.Add(shell); Controls.Add(header);
        AddSection("PERSONALIZE YOUR DESKTOP");
        AddButton("Choose wallpaper", "Pick an image and apply it as your Windows desktop background.", ChooseWallpaper);
        AddButton("Windows appearance", "Open Windows personalization for colors, themes and background options.", () => OpenUri("ms-settings:personalization"));
        AddButton("Desktop icons", "Open the Windows desktop icon settings.", () => OpenUri("ms-settings:themes"));
        AddButton("Mouse cursor", "Open classic mouse pointer settings. Choose a cursor scheme or browse a cursor file.", () => Run("control.exe", "main.cpl"));
        AddSection("KEYBOARD & ACCESSIBILITY");
        AddButton("Open on-screen keyboard", "Launch the built-in Windows touch keyboard / on-screen keyboard.", () => Run("osk.exe"));
        AddButton("Typing settings", "Configure Windows typing, touch keyboard and language preferences.", () => OpenUri("ms-settings:typing"));
        AddButton("Language settings", "Add and manage Windows display and typing languages.", () => OpenUri("ms-settings:regionlanguage"));
        AddSection("PLUSH COLOR STYLE");
        var palette = new FlowLayoutPanel { AutoSize = true, Width = 820, BackColor = Color.Transparent, Margin = new Padding(0, 5, 0, 18) };
        content.Controls.Add(palette);
        AddSwatch(palette, "Purple Cloud", Color.FromArgb(207,130,255));
        AddSwatch(palette, "Pink Bunny", Color.FromArgb(255,145,205));
        AddSwatch(palette, "Baby Blue", Color.FromArgb(130,190,255));
        AddSwatch(palette, "White Teddy", Color.FromArgb(235,225,245));
        AddButton("Apply dark Windows mode", "Switch supported Windows app surfaces to dark mode.", ApplyDarkMode);
        AddButton("Apply light Windows mode", "Switch supported Windows app surfaces to light mode.", ApplyLightMode);
        content.Controls.Add(status);
    }

    void AddSection(string text) {
        content.Controls.Add(new Label { Text = text, AutoSize = true, Width = 820, Font = new Font("Segoe UI", 10, FontStyle.Bold), ForeColor = Color.FromArgb(226,190,255), Margin = new Padding(0, 22, 0, 8) });
    }
    void AddButton(string title, string detail, Action action) {
        var card = new Panel { Width = 390, Height = 112, BackColor = Color.FromArgb(49,32,72), Margin = new Padding(0,0,16,14), Padding = new Padding(14) };
        var b = new Button { Text = title, Width = 350, Height = 38, FlatStyle = FlatStyle.Flat, BackColor = Color.FromArgb(94,55,128), ForeColor = Color.White, Font = new Font("Segoe UI", 10, FontStyle.Bold), Cursor = Cursors.Hand };
        b.FlatAppearance.BorderSize = 0; b.Click += (_,_) => action();
        var d = new Label { Text = detail, Width = 350, Height = 43, ForeColor = Color.FromArgb(210,198,222), Location = new Point(14,58) };
        card.Controls.Add(b); card.Controls.Add(d); content.Controls.Add(card);
    }
    void AddSwatch(FlowLayoutPanel panel, string name, Color color) {
        var b = new Button { Text = name, Width = 150, Height = 42, BackColor = color, ForeColor = Color.FromArgb(35,20,45), FlatStyle = FlatStyle.Flat, Margin = new Padding(0,0,10,0) };
        b.FlatAppearance.BorderSize = 0; b.Click += (_,_) => { accent = color; BackColor = Color.FromArgb(25,15,42); status.Text = name + " selected for PLUSH WORLD."; };
        panel.Controls.Add(b);
    }
    void ChooseWallpaper() {
        using var dialog = new OpenFileDialog { Title = "Choose PLUSH WORLD wallpaper", Filter = "Image files|*.jpg;*.jpeg;*.png;*.bmp;*.webp" };
        if (dialog.ShowDialog() != DialogResult.OK) return;
        bool ok = SystemParametersInfo(SPI_SETDESKWALLPAPER, 0, dialog.FileName, SPIF_UPDATEINIFILE | SPIF_SENDCHANGE);
        status.Text = ok ? "Desktop wallpaper applied." : "Windows could not apply that wallpaper. Try a JPG or PNG image.";
    }
    void ApplyDarkMode() => SetAppsTheme(0);
    void ApplyLightMode() => SetAppsTheme(1);
    void SetAppsTheme(int light) {
        try {
            using var key = Registry.CurrentUser.OpenSubKey(@"Software\Microsoft\Windows\CurrentVersion\Themes\Personalize", true)
                ?? Registry.CurrentUser.CreateSubKey(@"Software\Microsoft\Windows\CurrentVersion\Themes\Personalize");
            key.SetValue("AppsUseLightTheme", light, RegistryValueKind.DWord);
            key.SetValue("SystemUsesLightTheme", light, RegistryValueKind.DWord);
            status.Text = (light == 0 ? "Dark" : "Light") + " mode preference saved. Some apps may need to restart.";
        } catch (Exception ex) { status.Text = "Could not change Windows theme: " + ex.Message; }
    }
    void OpenUri(string uri) { try { Process.Start(new ProcessStartInfo(uri) { UseShellExecute = true }); } catch (Exception ex) { status.Text = ex.Message; } }
    void Run(string file, string? args = null) { try { Process.Start(new ProcessStartInfo(file, args ?? "") { UseShellExecute = true }); } catch (Exception ex) { status.Text = ex.Message; } }
}
