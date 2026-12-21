# Konforik app

## APK yig'ish
**Android Studio:** papkani oching → Sync → Build > Build APK(s).
**GitHub:** loyihani repo'ga yuklang → Actions > Build APK → Artifacts'dan APK'ni oling.

## Nima tayyor
- AudioRouter: simli > Bluetooth > karnay ustuvorligi
- MicHub / ProxyAudioRecord: bitta mikrofon hamma klonga
- Overlay ruxsati, MediaProjection (ekran ulashish) va ruxsatlar ko'prigi
- CloneHooks: virtual konteyner ulanadigan nuqtalar

## Nima yo'q
Klonlash dvigateli (CloneEngine.clone) hali yozilmagan. Unga VirtualApp kabi
virtual konteyner kutubxonasi ulanishi va CloneHooks tegishli joylardan chaqirilishi kerak.
