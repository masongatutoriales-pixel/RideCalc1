# RideCalc - Calculadora de viajes para Uber/DiDi/inDrive

Aplicación Android que calcula la rentabilidad de viajes de ridesharing en República Dominicana (DOP).

## 🚗 Características

- **Overlay flotante** sobre Uber, DiDi e inDrive
- **Calculadora en tiempo real** con tu configuración personal
- **Decisión instantánea** ✅ TÓMALO / ❌ RECHÁZALO
- **Configuración personalizable** (precio mínimo/km, costos, ganancia mínima/hr)
- **Moneda:** Peso Dominicano (RD$)

## 📱 Capturas

| Principal | Ajustes | Overlay |
|-----------|---------|---------|
| ![Main](docs/main.png) | ![Settings](docs/settings.png) | ![Overlay](docs/overlay.png) |

## 🛠 Compilación

### Requisitos
- Android Studio Hedgehog (2023.1.1) o superior
- JDK 17+
- Android SDK 34
- Gradle 8.5+

### Compilar APK
```bash
# Clonar el repositorio
git clone https://github.com/TU_USUARIO/RideCalc.git
cd RideCalc

# Compilar debug APK
./gradlew assembleDebug

# APK generado en:
# app/build/outputs/apk/debug/app-debug.apk
```

### Compilar AAB (para Play Store)
```bash
./gradlew bundleRelease
# AAB en: app/build/outputs/bundle/release/app-release.aab
```

## 📦 Estructura del proyecto

```
RideCalc/
├── app/
│   ├── src/main/
│   │   ├── java/com/ridecalc/app/
│   │   │   ├── RideCalcApplication.kt      # Application + DataStore
│   │   │   ├── MainActivity.kt             # Pantalla principal
│   │   │   ├── SettingsActivity.kt         # Configuración
│   │   │   ├── SettingsFragment.kt         # Preferencias
│   │   │   ├── MainViewModel.kt            # Estado UI
│   │   │   ├── RideCalcRepository.kt       # DataStore + cálculos
│   │   │   └── overlay/
│   │   │       └── CalculatorOverlayService.kt  # Servicio overlay
│   │   ├── res/
│   │   │   ├── layout/
│   │   │   │   ├── activity_main.xml
│   │   │   │   ├── activity_settings.xml
│   │   │   │   └── overlay_calculator.xml
│   │   │   ├── values/
│   │   │   │   ├── strings.xml
│   │   │   │   ├── colors.xml
│   │   │   │   └── themes.xml
│   │   │   ├── xml/
│   │   │   │   ├── preferences.xml
│   │   │   │   ├── data_extraction_rules.xml
│   │   │   │   └── backup_rules.xml
│   │   │   └── drawable/
│   │   └── AndroidManifest.xml
│   ├── build.gradle.kts
│   └── proguard-rules.pro
├── gradle/
│   └── wrapper/
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
└── .gitignore
```

## ⚙️ Configuración

### Valores por defecto
| Parámetro | Valor | Descripción |
|-----------|-------|-------------|
| Precio mínimo/km | RD$35 | Rechaza viajes que paguen menos |
| Tu costo/km | RD$12 | Gasolina + desgaste |
| Tu costo/min | RD$2.5 | Tiempo = dinero |
| Costo fijo/viaje | RD$50 | Base operativa |
| Ganancia mín/hr | RD$500 | Debajo no vale la pena |

### Permisos requeridos
- `SYSTEM_ALERT_WINDOW` - Overlay flotante
- `FOREGROUND_SERVICE` - Servicio persistente

## 🔐 Permisos de superposición
Al instalar, la app solicitará permiso "Dibujar sobre otras apps". Debes concederlo para que funcione el overlay.

## 📋 Flujo de uso

1. **Abre RideCalc** → Configura tus costos en Ajustes
2. **Activa el Overlay** → Botón "Activar overlay"
3. **Abre Uber/DiDi/inDrive** → Verás el cuadro flotante
4. **Llega un viaje** → Ingresa: RD$, km, min
5. **Toca CALCULAR** → ✅ TÓMALO o ❌ RECHÁZALO

## 🧮 Fórmula de cálculo

```
Costo total = (km × costo/km) + (min/60 × costo/min) + costo_fijo
Ganancia neta = monto_viaje - costo_total
Ganancia/hr = ganancia_neta / (min/60)
Ganancia/km = ganancia_neta / km

✅ ACEPTAR si: (monto/km ≥ mínimo/km) Y (ganancia/hr ≥ 500)
❌ RECHAZAR si: no cumple ambas condiciones
```

## 📄 Licencia

MIT License - Libre para uso personal y comercial.

## 🤝 Contribuir

1. Fork el repo
2. Crea tu rama (`git checkout -b feature/nueva-funcion`)
3. Commit (`git commit -am 'Agrega nueva función'`)
4. Push (`git push origin feature/nueva-funcion`)
5. Abre un Pull Request

---

**Desarrollado para conductores de República Dominicana 🇩🇴**