using System.Diagnostics;
using System.Drawing;
using System.Drawing.Drawing2D;
using System.Drawing.Imaging;
using System.Runtime.InteropServices;
using System.Text.Json;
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
    [DllImport("user32.dll", SetLastError = true)]
    static extern bool SystemParametersInfo(uint action, uint param, IntPtr value, uint winIni);
    const uint SPI_SETDESKWALLPAPER = 0x0014, SPI_SETCURSORS = 0x0057;
    const uint SPIF_UPDATEINIFILE = 0x01, SPIF_SENDCHANGE = 0x02;

    readonly string dataDir = Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.MyPictures), "PLUSH WORLD");
    readonly Label status = new() { AutoSize = true, ForeColor = Color.FromArgb(226, 210, 245), Padding = new Padding(2, 12, 2, 12) };
    readonly FlowLayoutPanel cards = new() { Dock = DockStyle.Fill, Padding = new Padding(22), AutoScroll = true, WrapContents = true };
    Color accent = Color.FromArgb(207, 130, 255);
    string paletteName = "Purple Cloud";

    public PlushForm()
    {
        Directory.CreateDirectory(dataDir);
        LoadPreferences();
        Text = "PLUSH WORLD — Windows Edition";
        MinimumSize = new Size(800, 600);
        Size = new Size(1020, 740);
        StartPosition = FormStartPosition.CenterScreen;
        BackColor = Color.FromArgb(25, 15, 42);
        ForeColor = Color.White;
        Font = new Font("Segoe UI", 10);
        BuildInterface();
    }

    void BuildInterface()
    {
        var header = new Panel { Dock = DockStyle.Top, Height = 126, Padding = new Padding(28, 18, 20, 10), BackColor = Color.FromArgb(39, 23, 62) };
        header.Controls.Add(new Label { Text = "🐻  PLUSH WORLD", Font = new Font("Segoe UI", 25, FontStyle.Bold), AutoSize = true, ForeColor = Color.FromArgb(242, 218, 255), Location = new Point(24, 12) });
        header.Controls.Add(new Label { Text = "Your Device. Your Style. Your Language.", AutoSize = true, ForeColor = Color.FromArgb(216, 197, 234), Location = new Point(30, 66) });
        var tabs = new TabControl { Dock = DockStyle.Fill, Appearance = TabAppearance.Normal, Padding = new Point(18, 7) };
        tabs.TabPages.Add(MakeTab("Home", "Welcome to your soft desktop."));
        tabs.TabPages.Add(MakeTab("Appearance", "Choose a PLUSH palette and Windows look."));
        tabs.TabPages.Add(MakeTab("Wallpaper", "Apply a picture as your desktop background."));
        tabs.TabPages.Add(MakeTab("Icons & Cursor", "Generate PLUSH icon and cursor files."));
        tabs.TabPages.Add(MakeTab("Keyboard", "Use Windows' built-in on-screen keyboard."));
        tabs.TabPages.Add(MakeTab("Settings", "Language, accessibility and app preferences."));
        status.Dock = DockStyle.Bottom;
        status.Height = 42;
        status.BackColor = Color.FromArgb(39, 23, 62);
        Controls.Add(tabs);
        Controls.Add(status);
        Controls.Add(header);
        BuildHome((FlowLayoutPanel)tabs.TabPages[0].Controls[0]);
        BuildAppearance((FlowLayoutPanel)tabs.TabPages[1].Controls[0]);
        BuildWallpaper((FlowLayoutPanel)tabs.TabPages[2].Controls[0]);
        BuildIcons((FlowLayoutPanel)tabs.TabPages[3].Controls[0]);
        BuildKeyboard((FlowLayoutPanel)tabs.TabPages[4].Controls[0]);
        BuildSettings((FlowLayoutPanel)tabs.TabPages[5].Controls[0]);
    }

    TabPage MakeTab(string name, string description)
    {
        var page = new TabPage(name) { BackColor = Color.FromArgb(25, 15, 42), ForeColor = Color.White };
        var panel = new FlowLayoutPanel { Dock = DockStyle.Fill, AutoScroll = true, Padding = new Padding(24), WrapContents = true, BackColor = Color.FromArgb(25, 15, 42) };
        panel.Controls.Add(new Label { Text = description, AutoSize = true, Width = 850, ForeColor = Color.FromArgb(220, 202, 238), Font = new Font("Segoe UI", 11), Margin = new Padding(0, 0, 0, 18) });
        page.Controls.Add(panel);
        return page;
    }

    void BuildHome(FlowLayoutPanel p)
    {
        AddSection(p, "MAKE WINDOWS FEEL LIKE PLUSH WORLD");
        AddCard(p, "Choose your wallpaper", "Set a favourite image as your desktop background.", ChooseWallpaper);
        AddCard(p, "Pick a colour palette", "Personalize the PLUSH WORLD app and supported Windows surfaces.", () => ApplyPalette("Purple Cloud", Color.FromArgb(207,130,255)));
        AddCard(p, "Create plush icons", "Generate a local set of .ico files for desktop shortcuts.", CreateIconPack);
        AddCard(p, "Create plush cursor", "Generate and apply a paw cursor for the standard pointer and link hand.", CreateAndApplyCursor);
        AddCard(p, "Open on-screen keyboard", "Launch the Windows keyboard for touch or mouse typing.", LaunchKeyboard);
    }

    void BuildAppearance(FlowLayoutPanel p)
    {
        AddSection(p, "PLUSH PALETTES");
        AddSwatch(p, "Purple Cloud", Color.FromArgb(207,130,255));
        AddSwatch(p, "Pink Bunny", Color.FromArgb(255,145,205));
        AddSwatch(p, "Baby Blue Plush", Color.FromArgb(130,190,255));
        AddSwatch(p, "White Teddy", Color.FromArgb(235,225,245));
        AddSwatch(p, "Rainbow Cotton", Color.FromArgb(255,170,190));
        AddSection(p, "WINDOWS APPEARANCE");
        AddCard(p, "Dark mode", "Set supported Windows app and system surfaces to dark mode.", () => SetWindowsTheme(0));
        AddCard(p, "Light mode", "Set supported Windows app and system surfaces to light mode.", () => SetWindowsTheme(1));
        AddCard(p, "More Windows themes", "Open Windows personalization settings.", () => OpenUri("ms-settings:personalization"));
    }

    void BuildWallpaper(FlowLayoutPanel p)
    {
        AddSection(p, "DESKTOP BACKGROUND");
        AddCard(p, "Choose picture", "Select JPG, PNG or BMP from your laptop and apply it.", ChooseWallpaper);
        AddCard(p, "Open wallpaper folder", "Open the PLUSH WORLD folder in Pictures.", () => OpenPath(dataDir));
        AddCard(p, "Windows background settings", "Adjust fit, slideshow and other Windows background options.", () => OpenUri("ms-settings:personalization-background"));
    }

    void BuildIcons(FlowLayoutPanel p)
    {
        AddSection(p, "DESKTOP ICON PACK");
        AddCard(p, "Generate PLUSH icon pack", "Create reusable .ico files for folders, browser, music, photos, settings and more.", CreateIconPack);
        AddCard(p, "Open generated icons", "Browse the icon files and assign them to shortcuts using Properties → Change Icon.", () => OpenPath(Path.Combine(dataDir, "Icons")));
        AddSection(p, "MOUSE CURSOR");
        AddCard(p, "Create & apply plush paw cursor", "Create a custom paw pointer and link cursor, then apply them to your Windows profile.", CreateAndApplyCursor);
        AddCard(p, "Restore default cursors", "Remove the PLUSH cursor overrides and reload the Windows default scheme.", RestoreCursors);
        AddCard(p, "Cursor settings", "Open the Windows pointer settings to review or customize the scheme.", () => Run("control.exe", "main.cpl"));
    }

    void BuildKeyboard(FlowLayoutPanel p)
    {
        AddSection(p, "WINDOWS KEYBOARD");
        AddCard(p, "Open on-screen keyboard", "Launch Windows OSK. Works with mouse and touch; Windows controls its layout.", LaunchKeyboard);
        AddCard(p, "Touch keyboard settings", "Open Windows typing settings for the touch keyboard.", () => OpenUri("ms-settings:typing"));
        AddCard(p, "Language & layouts", "Add languages and keyboard layouts in Windows.", () => OpenUri("ms-settings:regionlanguage"));
        AddCard(p, "Accessibility keyboard", "Open Windows accessibility options for keyboard controls.", () => OpenUri("ms-settings:easeofaccess-keyboard"));
    }

    void BuildSettings(FlowLayoutPanel p)
    {
        AddSection(p, "PLUSH WORLD SETTINGS");
        AddCard(p, "Language settings", "Manage Windows display language and typing languages.", () => OpenUri("ms-settings:regionlanguage"));
        AddCard(p, "Accessibility", "Open Windows accessibility settings.", () => OpenUri("ms-settings:easeofaccess"));
        AddCard(p, "Open PLUSH WORLD folder", "Find generated icons and cursor files.", () => OpenPath(dataDir));
        AddCard(p, "About PLUSH WORLD", "Lightweight Windows companion for wallpaper, palettes, icon files and cursor customization.", () => MessageBox.Show("PLUSH WORLD Windows Edition\nYour Device. Your Style. Your Language.\n\nWindows controls system-wide theme support. Some apps keep their own appearance.", "About PLUSH WORLD", MessageBoxButtons.OK, MessageBoxIcon.Information));
    }

    void AddSection(FlowLayoutPanel p, string text) =>
        p.Controls.Add(new Label { Text = text, AutoSize = true, Width = 850, Font = new Font("Segoe UI", 10, FontStyle.Bold), ForeColor = Color.FromArgb(232, 197, 255), Margin = new Padding(0, 18, 0, 10) });

    void AddCard(FlowLayoutPanel p, string title, string detail, Action action)
    {
        var card = new Panel { Width = 405, Height = 118, BackColor = Color.FromArgb(49,32,72), Margin = new Padding(0,0,14,14), Padding = new Padding(13) };
        var b = new Button { Text = title, Width = 375, Height = 38, FlatStyle = FlatStyle.Flat, BackColor = Darken(accent, .65f), ForeColor = Color.White, Font = new Font("Segoe UI", 10, FontStyle.Bold), Cursor = Cursors.Hand };
        b.FlatAppearance.BorderSize = 0;
        b.Click += (_, _) => { try { action(); } catch (Exception ex) { SetStatus("Action failed: " + ex.Message); } };
        var d = new Label { Text = detail, Width = 375, Height = 48, ForeColor = Color.FromArgb(214,202,226), Location = new Point(14,60) };
        card.Controls.Add(b); card.Controls.Add(d); p.Controls.Add(card);
    }

    void AddSwatch(FlowLayoutPanel p, string name, Color color)
    {
        var b = new Button { Text = name, Width = 180, Height = 46, BackColor = color, ForeColor = Color.FromArgb(35,20,45), FlatStyle = FlatStyle.Flat, Margin = new Padding(0,0,12,12), Font = new Font("Segoe UI", 9, FontStyle.Bold) };
        b.FlatAppearance.BorderSize = 0;
        b.Click += (_, _) => ApplyPalette(name, color);
        p.Controls.Add(b);
    }

    void ApplyPalette(string name, Color color)
    {
        paletteName = name; accent = color;
        BackColor = Color.FromArgb(25,15,42);
        SavePreferences();
        SetStatus(name + " selected and saved for PLUSH WORLD.");
        foreach (Control c in Controls) if (c is TabControl tc) foreach (TabPage page in tc.TabPages) RepaintButtons(page, color);
    }

    static void RepaintButtons(Control parent, Color color)
    {
        foreach (Control c in parent.Controls) {
            if (c is Button b) b.BackColor = Darken(color, .65f);
            if (c.HasChildren) RepaintButtons(c, color);
        }
    }

    void ChooseWallpaper()
    {
        using var dialog = new OpenFileDialog { Title = "Choose PLUSH WORLD wallpaper", Filter = "Image files|*.jpg;*.jpeg;*.png;*.bmp" };
        if (dialog.ShowDialog() != DialogResult.OK) return;
        bool ok = SystemParametersInfo(SPI_SETDESKWALLPAPER, 0, dialog.FileName, SPIF_UPDATEINIFILE | SPIF_SENDCHANGE);
        SetStatus(ok ? "Desktop wallpaper applied." : "Windows could not apply that wallpaper.");
    }

    void SetWindowsTheme(int light)
    {
        using var key = Registry.CurrentUser.CreateSubKey(@"Software\Microsoft\Windows\CurrentVersion\Themes\Personalize");
        key.SetValue("AppsUseLightTheme", light, RegistryValueKind.DWord);
        key.SetValue("SystemUsesLightTheme", light, RegistryValueKind.DWord);
        SetStatus((light == 0 ? "Dark" : "Light") + " mode preference saved. Some apps may need to restart.");
    }

    void CreateIconPack()
    {
        var dir = Path.Combine(dataDir, "Icons");
        Directory.CreateDirectory(dir);
        var items = new[] { ("Folder","F"), ("Browser","W"), ("Music","♪"), ("Photos","P"), ("Settings","⚙"), ("Documents","D"), ("Downloads","↓"), ("Games","★"), ("PLUSH WORLD","♥") };
        int i = 0;
        foreach (var item in items) {
            var color = ColorFromPalette(i++);
            using var bmp = DrawPlushIcon(color, item.Item2);
            SavePngIcon(bmp, Path.Combine(dir, item.Item1.Replace(" ", "_") + ".ico"));
            bmp.Save(Path.Combine(dir, item.Item1.Replace(" ", "_") + ".png"), ImageFormat.Png);
        }
        SetStatus("Created 9 PLUSH WORLD icon files in Pictures\\PLUSH WORLD\\Icons. Right-click a shortcut → Properties → Change Icon to assign one.");
        OpenPath(dir);
    }

    Bitmap DrawPlushIcon(Color color, string glyph)
    {
        var bmp = new Bitmap(128,128,PixelFormat.Format32bppArgb);
        using var g = Graphics.FromImage(bmp);
        g.SmoothingMode = SmoothingMode.AntiAlias;
        g.Clear(Color.Transparent);
        using var shadow = new SolidBrush(Color.FromArgb(65,0,0,0));
        g.FillEllipse(shadow, 14, 17, 102, 102);
        using var bg = new LinearGradientBrush(new Rectangle(10,8,108,108), Lighten(color,.25f), Darken(color,.55f), 45f);
        g.FillEllipse(bg, 10, 8, 108, 108);
        using var fur = new Pen(Color.FromArgb(145,255,255,255), 3);
        for (int a=0;a<360;a+=18) {
            double rad=a*Math.PI/180;
            float x=64+(float)Math.Cos(rad)*48, y=62+(float)Math.Sin(rad)*48;
            g.DrawLine(fur,x,y,x+(float)Math.Cos(rad)*4,y+(float)Math.Sin(rad)*4);
        }
        using var white = new SolidBrush(Color.FromArgb(245,255,255,255));
        using var font = new Font("Segoe UI Symbol", glyph.Length>1?19:34, FontStyle.Bold, GraphicsUnit.Pixel);
        var rect = new RectangleF(20,25,88,75);
        var sf = new StringFormat { Alignment=StringAlignment.Center, LineAlignment=StringAlignment.Center };
        g.DrawString(glyph, font, white, rect, sf);
        return bmp;
    }

    void SavePngIcon(Bitmap bmp, string path)
    {
        using var ms = new MemoryStream();
        bmp.Save(ms, ImageFormat.Png);
        var png = ms.ToArray();
        using var fs = File.Create(path);
        using var bw = new BinaryWriter(fs);
        bw.Write((short)0); bw.Write((short)1); bw.Write((short)1);
        bw.Write((byte)0); bw.Write((byte)0); bw.Write((byte)0); bw.Write((byte)0);
        bw.Write((short)1); bw.Write((short)32); bw.Write(png.Length); bw.Write(22);
        bw.Write(png);
    }

    void CreateAndApplyCursor()
    {
        var dir = Path.Combine(dataDir, "Cursors");
        Directory.CreateDirectory(dir);
        var arrow = Path.Combine(dir, "Plush-Paw-Arrow.cur");
        var hand = Path.Combine(dir, "Plush-Paw-Hand.cur");
        SaveCursor(arrow, Color.FromArgb(207,130,255), 8, 7);
        SaveCursor(hand, Color.FromArgb(255,145,205), 30, 8);
        using var key = Registry.CurrentUser.CreateSubKey(@"Control Panel\Cursors");
        key.SetValue("Arrow", arrow, RegistryValueKind.String);
        key.SetValue("Hand", hand, RegistryValueKind.String);
        bool ok = SystemParametersInfo(SPI_SETCURSORS, 0, IntPtr.Zero, SPIF_UPDATEINIFILE | SPIF_SENDCHANGE);
        SetStatus(ok ? "PLUSH paw arrow and link cursors applied. If Windows does not refresh immediately, sign out and back in." : "Cursor files created. Open Cursor settings to select them manually.");
        OpenPath(dir);
    }

    void SaveCursor(string path, Color color, int hotX, int hotY)
    {
        using var bmp = new Bitmap(64,64,PixelFormat.Format32bppArgb);
        using (var g=Graphics.FromImage(bmp)) {
            g.SmoothingMode=SmoothingMode.AntiAlias; g.Clear(Color.Transparent);
            using var outline=new Pen(Color.FromArgb(110,20,10,35),5);
            using var fill=new SolidBrush(color);
            g.FillEllipse(fill,19,25,31,28); g.DrawEllipse(outline,19,25,31,28);
            g.FillEllipse(fill,12,12,12,18); g.FillEllipse(fill,26,5,12,20);
            g.FillEllipse(fill,40,11,12,18); g.FillEllipse(fill,49,25,10,15);
            g.DrawEllipse(outline,12,12,12,18); g.DrawEllipse(outline,26,5,12,20);
            g.DrawEllipse(outline,40,11,12,18); g.DrawEllipse(outline,49,25,10,15);
            using var shine=new Pen(Color.FromArgb(180,255,255,255),2);
            g.DrawArc(shine,24,29,18,14,205,95);
        }
        using var ms=new MemoryStream(); bmp.Save(ms,ImageFormat.Png); var png=ms.ToArray();
        using var fs=File.Create(path); using var bw=new BinaryWriter(fs);
        bw.Write((short)0); bw.Write((short)2); bw.Write((short)1);
        bw.Write((byte)64); bw.Write((byte)64); bw.Write((byte)0); bw.Write((byte)0);
        bw.Write((short)hotX); bw.Write((short)hotY); bw.Write(png.Length); bw.Write(22); bw.Write(png);
    }

    void RestoreCursors()
    {
        using var key=Registry.CurrentUser.OpenSubKey(@"Control Panel\Cursors", true);
        key?.DeleteValue("Arrow", false); key?.DeleteValue("Hand", false);
        bool ok=SystemParametersInfo(SPI_SETCURSORS,0,IntPtr.Zero,SPIF_UPDATEINIFILE|SPIF_SENDCHANGE);
        SetStatus(ok ? "Windows default cursor scheme restored." : "Removed custom cursor overrides. Open Cursor settings to finish restoring.");
    }

    void LaunchKeyboard()
    {
        try { Process.Start(new ProcessStartInfo("osk.exe") { UseShellExecute=true }); SetStatus("Windows on-screen keyboard opened. Windows manages its language layouts."); }
        catch { OpenUri("ms-settings:easeofaccess-keyboard"); }
    }

    void LoadPreferences()
    {
        try {
            var file=Path.Combine(dataDir,"settings.json");
            if (!File.Exists(file)) return;
            using var doc=JsonDocument.Parse(File.ReadAllText(file));
            paletteName=doc.RootElement.GetProperty("palette").GetString() ?? paletteName;
            var html=doc.RootElement.GetProperty("accent").GetString();
            if (html is not null) accent=ColorTranslator.FromHtml(html);
        } catch { }
    }

    void SavePreferences()
    {
        File.WriteAllText(Path.Combine(dataDir,"settings.json"),JsonSerializer.Serialize(new { palette=paletteName, accent=ColorTranslator.ToHtml(accent) },new JsonSerializerOptions { WriteIndented=true }));
    }

    static Color ColorFromPalette(int i) => new[] { Color.FromArgb(207,130,255), Color.FromArgb(255,145,205), Color.FromArgb(130,190,255), Color.FromArgb(235,225,245), Color.FromArgb(255,170,190) }[i%5];
    static Color Darken(Color c,float f) => Color.FromArgb((int)(c.R*f),(int)(c.G*f),(int)(c.B*f));
    static Color Lighten(Color c,float f) => Color.FromArgb(Math.Min(255,c.R+(int)((255-c.R)*f)),Math.Min(255,c.G+(int)((255-c.G)*f)),Math.Min(255,c.B+(int)((255-c.B)*f)));
    void SetStatus(string message) { status.Text=message; }
    void OpenUri(string uri) { try { Process.Start(new ProcessStartInfo(uri) { UseShellExecute=true }); } catch(Exception ex) { SetStatus(ex.Message); } }
    void OpenPath(string path) { try { Directory.CreateDirectory(path); Process.Start(new ProcessStartInfo(path) { UseShellExecute=true }); } catch(Exception ex) { SetStatus(ex.Message); } }
    void Run(string file,string? args=null) { try { Process.Start(new ProcessStartInfo(file,args??"") { UseShellExecute=true }); } catch(Exception ex) { SetStatus(ex.Message); } }
}
