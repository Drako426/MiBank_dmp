# MiBank

Billetera virtual para Android inspirada en Nequi, desarrollada en Kotlin con Jetpack Compose.

## Cómo Abrir y Compilar

1. Abrir la carpeta del proyecto en **Android Studio**.
2. Sincronizar Gradle cuando la IDE lo solicite (`Sync Project with Gradle Files`).
3. Compilar desde la terminal utilizando Gradle Wrapper:
   ```bash
   ./gradlew assembleDebug
   ```
   o ejecutar la app en un emulador/dispositivo físico con la configuración `app`.

## Estructura del Proyecto (`/app/src/main/java/com/example/mibank_dmp/`)

```
com.example.mibank_dmp/
├── MainActivity.kt               # Punto de entrada principal con enableEdgeToEdge y AppNavHost
├── presentation/                 # Capa de Presentación (UI con Jetpack Compose y ViewModels)
│   ├── login/                    # Pantalla e interfaz de inicio de sesión
│   ├── register/                 # Pantalla e interfaz de registro de usuarios
│   ├── home/                     # Pantalla principal con saldo y resumen
│   ├── profile/                  # Perfil del usuario
│   ├── transfer/                 # Transferencia de dinero a contactos
│   └── history/                  # Historial de movimientos
├── core/                         # Capa del Dominio y Datos
│   ├── model/                    # Data classes (User, Account, Transaction, Contact)
│   ├── data/                     # Interfaces y repositorios (AuthRepository, AccountRepository, FakeRepository)
│   ├── navigation/               # Definición de rutas y NavHost (Routes, AppNavHost)
│   └── util/                     # Funciones de utilidad (MoneyFormat.toCOP)
└── ui/theme/                     # Sistema de diseño centralizado
    ├── Color.kt                  # Paleta de colores para modo Claro y Oscuro
    ├── Theme.kt                  # MiBankTheme y ExtraColors (success / successContainer)
    ├── Type.kt                   # Tipografía de la aplicación
    └── Shape.kt                  # Formas y bordes redondeados (12.dp, 16.dp, 24.dp)
```

## Regla de Estilo de Colores

> **REGLA FUNDAMENTAL:** Toda la aplicación toma sus colores de un solo lugar. Ninguna pantalla o componente debe instanciar `Color(0xFF...)` directamente. Todos los colores deben obtenerse exclusivamente de `MaterialTheme.colorScheme` o de `MiBankTheme.extraColors` (para `success` y `successContainer`). Si se requiere ajustar algún tono de la marca, debe realizarse únicamente en `ui/theme/Color.kt`.
