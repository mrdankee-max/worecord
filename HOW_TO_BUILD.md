# Как собрать WoreCord

## Через GitHub Actions (рекомендуется)

1. Создай новый репозиторий на GitHub
2. Залей **содержимое** папки WoreCord (не сам ZIP как один файл, а файлы внутри)
3. Actions → Build WoreCord → Run workflow
4. После сборки скачай артефакт **WoreCord-Installer** (APK)

## Локально

Нужны:
- Android SDK
- Flutter 3.24+
- JDK 17

```bash
cd installer
flutter pub get
flutter build apk --debug
```

APK появится в `installer/build/app/outputs/flutter-apk/`

## Важно

- Apktool M **не умеет** собирать Gradle/Flutter проекты. Он только для готовых APK.
- Liquid Glass Kit (React) не интегрирован — он несовместим с нативным Discord/Android.
