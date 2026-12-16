"""Uygulamayı öykünücüde açar, kilit ekranına koyar ve ekran görüntüleri alır."""
import re
import subprocess
import time

from PIL import Image, ImageDraw


def adb(*a, **k):
    return subprocess.run(["adb", *a], check=k.pop("check", True), capture_output=True, **k).stdout


def ekran(ad):
    open(f"{ad}.png", "wb").write(adb("exec-out", "screencap", "-p"))


def dokun(yazi, sure=60, ozellik="text", basla=False):
    """Ekranda bu yazıyı taşıyan (ya da onunla başlayan) öğeye dokunur."""
    son = time.time() + sure
    agac = ""
    while time.time() < son:
        adb("shell", "uiautomator", "dump", "/sdcard/d.xml", check=False)
        agac = adb("exec-out", "cat", "/sdcard/d.xml", check=False).decode("utf-8", "replace")
        for dugum in re.findall(r"<node [^>]*>", agac):
            t = re.search(rf' {ozellik}="([^"]*)"', dugum)
            if t and (t.group(1).startswith(yazi) if basla else t.group(1) == yazi):
                x1, y1, x2, y2 = map(int, re.search(r'bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"', dugum).groups())
                adb("shell", "input", "tap", str((x1 + x2) // 2), str((y1 + y2) // 2))
                return
        time.sleep(1)
    ekran("hata")
    print(re.findall(r' (?:text|content-desc)="([^"]+)"', agac))
    raise SystemExit(f"Ekranda bulunamadı: {yazi}")


def kilitle_ve_uyandir():
    adb("shell", "input", "keyevent", "223")
    time.sleep(3)
    adb("shell", "input", "keyevent", "224")
    time.sleep(3)


def kilidi_ac():
    adb("shell", "wm", "dismiss-keyguard")
    time.sleep(3)


def buyuk_saat(acik):
    """Pixel'in, bildirim yokken ekranın ortasını kaplayan iki satırlı saati."""
    adb("shell", "settings", "put", "secure", "lockscreen_use_double_line_clock", "1" if acik else "0")


def ornek_fotograf():
    """Açık renkli, telefonla dik çekilmiş gibi (yan kaydedilip EXIF ile çevrilen) bir fotoğraf."""
    f = Image.new("RGB", (3000, 4000), (225, 236, 245))
    c = ImageDraw.Draw(f)
    c.rectangle((0, 2600, 3000, 4000), fill=(120, 170, 110))
    c.ellipse((2000, 300, 2500, 800), fill=(255, 210, 90))
    c.polygon([(300, 2600), (1100, 1500), (1900, 2600)], fill=(170, 150, 190))
    exif = Image.Exif()
    exif[0x0112] = 6
    f.transpose(Image.Transpose.ROTATE_90).save("/tmp/ornek.jpg", quality=90, exif=exif)
    adb("push", "/tmp/ornek.jpg", "/sdcard/Pictures/ornek.jpg")
    adb("shell", "content", "call", "--uri", "content://media", "--method", "scan_volume",
        "--arg", "external_primary", check=False)


# Öykünücüde kilit ekranı kapalı gelir.
adb("shell", "locksettings", "set-disabled", "false", check=False)
# Yavaş sunucuda telefonun kendi uygulamaları takılınca çıkan pencereler testi örtmesin.
adb("shell", "settings", "put", "global", "hide_error_dialogs", "1", check=False)
buyuk_saat(False)
ornek_fotograf()
time.sleep(20)

# Gece manzarası
adb("shell", "am", "start", "-W", "-n", "app.nasihat.gunlukhadis/.AnaEkran")
time.sleep(4)
ekran("1_uygulama")
dokun("Kilit ekranıma koy")
time.sleep(1)
ekran("2_soru")
dokun("Gece manzarası")
dokun("Tamam")
time.sleep(1)
ekran("3_konuldu")
kilitle_ve_uyandir()
ekran("4_kilit_manzara")

# Kullanıcının kendi fotoğrafı
kilidi_ac()
dokun("Arka planı değiştir")
time.sleep(1)
ekran("5_arka_plan_sorusu")
dokun("Kendi fotoğrafım")
time.sleep(5)
ekran("6_fotograf_secici")
dokun("Photo taken", ozellik="content-desc", basla=True)
dokun("Tamam")
kilitle_ve_uyandir()
ekran("7_kilit_fotograf")

# Büyük saat yazının üstüne gelince yazı aşağı alınabilir.
kilidi_ac()
dokun("Yazıyı aşağı al")
time.sleep(5)
buyuk_saat(True)
kilitle_ve_uyandir()
ekran("8_kilit_yazi_altta")
kilidi_ac()
dokun("Yazıyı yukarı al")
time.sleep(5)
buyuk_saat(False)
print(adb("shell", "dumpsys", "wallpaper").decode("utf-8", "replace")[:2500])

# Ertesi güne geçince hadis kendiliğinden değişmeli, fotoğraf kalmalı.
adb("root", check=False)
time.sleep(4)
adb("wait-for-device")
adb("shell", "settings", "put", "global", "auto_time", "0")
yarin = int(adb("shell", "date", "+%s").strip()) + 86400
adb("shell", "date", f"@{yarin}", check=False)
adb("shell", "am", "broadcast", "-a", "android.intent.action.TIME_SET", check=False)
time.sleep(8)
kilitle_ve_uyandir()
ekran("9_ertesi_gun")
