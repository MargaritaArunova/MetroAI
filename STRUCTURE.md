# MetroAI — структура проекта

## Папки и основные классы

```
app/src/main/java/com/hacaton/metroai/
├── MainActivity.kt                    # Точка входа, NavHost (main → report)
├── data/
│   ├── model/
│   │   ├── DefectCategory.kt         # enum: Сиденье, Поручень, … Другое + иконки
│   │   └── DefectReport.kt            # Модель отчёта + DefectApiRequest для API
│   ├── local/
│   │   ├── AppDatabase.kt             # Room DB
│   │   ├── DefectDraftEntity.kt       # Entity черновиков
│   │   └── DefectDraftDao.kt         # DAO (getAllDrafts, getAllDraftsOnce, insert, delete)
│   ├── remote/
│   │   ├── DefectApi.kt              # Retrofit: POST api/defects
│   │   └── RetrofitModule.kt          # OkHttp + Retrofit, BASE_URL
│   ├── repository/
│   │   └── DefectRepository.kt        # submitReport, сохранение черновика, WorkManager
│   └── location/
│       ├── MetroStation.kt            # id, name, lineId, lineName, lat, lon
│       ├── StationsDataSource.kt       # Список станций + findNearestStation(lat, lon)
│       └── LocationHelper.kt         # FusedLocationProvider → LocationResult + станция
├── worker/
│   └── UploadDefectWorker.kt          # WorkManager: отправка черновиков при наличии сети
├── util/
│   ├── ConnectivityHelper.kt          # isConnected, connectivityFlow
│   └── ImageUtils.kt                  # compressAndEncode, сжатие до 500 KB
└── ui/
    ├── main/
    │   └── MainScreen.kt              # Кнопка «Сообщить о дефекте»
    ├── report/
    │   ├── ReportViewModel.kt         # Состояние формы, фото, категория, станция, submit
    │   └── ReportScreen.kt            # Шаги: камера → форма (категория, описание, станция, отправить)
    ├── camera/
    │   └── CameraCapture.kt           # CameraX Preview + FAB съёмки, onImageCaptured(File)
    └── theme/
        ├── Theme.kt
        ├── Color.kt
        └── Type.kt
```

## Настройка API

В `RetrofitModule.kt` замените `BASE_URL` на реальный адрес сервера:

```kotlin
private const val BASE_URL = "https://your-api.com/"
```

## Разрешения

- `CAMERA` — запрашивается при открытии экрана съёмки.
- `ACCESS_FINE_LOCATION` — для определения ближайшей станции (добавьте запрос при необходимости).
- `INTERNET` — для отправки отчётов.

## Оффлайн

- При отсутствии сети отчёт сохраняется в Room как черновик.
- При восстановлении сети WorkManager (`UploadDefectWorker`) отправляет черновики на `POST /api/defects`.
