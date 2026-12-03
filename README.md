# PDF Reader — Android App

Phone-er sob PDF list kore dekhay, tap korle porte parben. Ekbare 1 page render hoy (Android-er built-in PdfRenderer), tai 500MB RAM-er phone-eo smoothly cholbe. Purotai offline — internet lage na, kono library-o na.

## Folder structure

```
PdfReaderApp/
├── build.gradle                  (project level)
├── settings.gradle
├── gradle.properties
├── .github/workflows/
│   └── build-apk.yml             (online auto APK build)
└── app/
    ├── build.gradle              (app level)
    └── src/main/
        ├── AndroidManifest.xml   (permission + app settings)
        ├── java/com/hasib/pdfreader/
        │   ├── MainActivity.java (phone-er sob PDF-er list)
        │   ├── ReaderActivity.java (page pora — prev/next/zoom)
        │   └── PdfItem.java      (ekta PDF-er naam/size)
        └── res/
            ├── layout/           (screen design)
            └── values/           (naam, theme)
```

## Browser theke online APK banano (GitHub — free, PC lage na)

1. Phone/PC-r browser-e **github.com**-e jeye free account khulun (age thakle login).
2. Upar dan dike **+ → New repository** → naam din `PdfReader` → **Create repository**.
3. Repository page-e **uploading an existing file** link-e click korun (na pele: **Add file → Upload files**).
4. `PdfReaderApp` folder-er **vitore ja ja ache shob** drag kore ba beche upload korun — folder structure jeno thik thake (bisesh kore `.github` folder ta jeno miss na hoy; phone theke upload korle file manager-e "show hidden files" on kore nile subidha hobe). Tarpor **Commit changes**.
5. Repository-r **Actions** tab-e click korun. "Build APK" workflow nije nije cholbe — 3-5 minute wait korun, sobuj tick asha porjonto.
6. Shei build run-e click korun → niche **Artifacts** theke **PdfReader-APK** download korun (ekta zip asbe).
7. Zip khulle bhitore **app-debug.apk** paben. Seta phone-e niye install korun — prothombar "Install unknown apps / Unknown sources" allow chaile diye din.
8. App khule prothombar **Storage permission** din — tahole phone-er sob PDF list-e chole asbe.

Notun code upload korle ba "Actions → Build APK → Run workflow" chaple abar notun APK toiri hobe.

## Note

- Eta debug APK — nijer phone-e beboharer jonno thik ache; Play Store-e deyar jonno na.
- Android 11+ e sob PDF list dekhate "All files access" permission chaibe — eta normal, PDF reader app-ra evabei kaj kore.
