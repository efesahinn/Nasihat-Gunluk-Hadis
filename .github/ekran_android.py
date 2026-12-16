"""Uygulamayı öykünücüde açar, kilit ekranına koyar ve ekran görüntüleri alır."""
import re
import subprocess
import time


def adb(*a, **k):
    return subprocess.run(["adb", *a], check=k.pop("check", True), capture_output=True, **k).stdout


def ekran(ad):
    open(f"{ad}.png", "wb").write(adb("exec-out", "screencap", "-p"))


def dokun(yazi, sure=60):
    """Ekranda bu yazıyı taşıyan öğeye dokunur."""
    son = time.time() + sure
    while time.time() < son:
        adb("shell", "uiautomator", "dump", "/sdcard/d.xml", check=False)
        agac = adb("exec-out", "cat", "/sdcard/d.xml", check=False).decode("utf-8", "replace")
        for dugum in re.findall(r"<node [^>]*>", agac):
            t = re.search(r' text="([^"]*)"', dugum)
            if t and t.group(1).casefold() == yazi.casefold():
                x1, y1, x2, y2 = map(int, re.search(r'bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"', dugum).groups())
                adb("shell", "input", "tap", str((x1 + x2) // 2), str((y1 + y2) // 2))
                return
        time.sleep(1)
    ekran("hata")
    raise SystemExit(f"Ekranda bulunamadı: {yazi}")


def kilitle_ve_uyandir():
    adb("shell", "input", "keyevent", "223")
    time.sleep(3)
    adb("shell", "input", "keyevent", "224")
    time.sleep(3)


# Öykünücüde kilit ekranı kapalı gelir.
adb("shell", "locksettings", "set-disabled", "false", check=False)
# Yavaş sunucuda telefonun kendi uygulamaları takılınca çıkan pencereler testi örtmesin.
adb("shell", "settings", "put", "global", "hide_error_dialogs", "1", check=False)
time.sleep(20)
adb("shell", "am", "start", "-W", "-n", "app.nasihat.gunlukhadis/.AnaEkran")
time.sleep(4)
ekran("1_uygulama")
dokun("Kilit ekranıma koy")
time.sleep(1)
ekran("2_soru")
dokun("Koy")
dokun("Tamam")
time.sleep(1)
ekran("3_konuldu")
kilitle_ve_uyandir()
ekran("4_kilit_ekrani")
pencere = adb("shell", "dumpsys", "window", "policy").decode("utf-8", "replace")
print("\n".join(s.strip() for s in pencere.splitlines() if "showing" in s.lower() or "keyguard" in s.lower())[:1500])
print(adb("shell", "dumpsys", "wallpaper").decode("utf-8", "replace")[:2500])

# Ertesi güne geçince hadis kendiliğinden değişmeli.
adb("root", check=False)
time.sleep(4)
adb("wait-for-device")
adb("shell", "settings", "put", "global", "auto_time", "0")
yarin = int(adb("shell", "date", "+%s").strip()) + 86400
adb("shell", "date", f"@{yarin}", check=False)
adb("shell", "am", "broadcast", "-a", "android.intent.action.TIME_SET", check=False)
time.sleep(8)
kilitle_ve_uyandir()
ekran("5_ertesi_gun")
