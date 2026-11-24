# RutasDeViaje — Diari de viatges (Jetpack Compose + MVVM)

Aplicació Android que permet registrar rutes o escapades mitjançant un formulari
complet, generar una "postal / crònica" de viatge, consultar l'històric privat i
exportar/compartir la crònica.

## Com s'ha fet el projecte (resum)

1. Es va crear el projecte Android amb Gradle (AGP 8.7.3), Kotlin 2.0.21 i Jetpack Compose (BOM 2024.12.01).
2. Es va definir el model immutable (`RouteEntry`, `TravelDiaryUiState`) i el `TravelDiaryViewModel` amb `StateFlow`.
3. Es van implementar les pantalles `FormScreen`, `PostalScreen` i `HistoryScreen` amb Navigation Compose.
4. La persistència interna es fa a `filesDir/diari_viatges.json` amb `org.json`.
5. L'exportació externa utilitza `ActivityResultContracts.CreateDocument` i la compartició `Intent.ACTION_SEND`.
6. Es va compilar i provar l'app a l'emulador `Pixel_10`, generant les captures de les dues vistes.

Les captures estan a la carpeta `screenshots/` del projecte:
- `screenshots/form_screen.png`
- `screenshots/postal_screen.png`

## Arquitectura MVVM

El projecte separa responsabilitats en tres capes:

- **Model** (`model/RouteEntry.kt`, `model/TravelDiaryUiState.kt`):
  `RouteEntry` és una `data class` immutable que representa una ruta (id, nom,
  destí, dificultat, pressupost, data, viatge en solitari, notes).
  `TravelDiaryUiState` és l'estat immutable de la UI: camps del formulari,
  errors de validació i llista de rutes guardades.
- **ViewModel** (`viewmodel/TravelDiaryViewModel.kt`): gestiona l'estat reactiu amb
  `MutableStateFlow` privat i `StateFlow` públic (`asStateFlow()`), actualitzant
  sempre de forma immutable amb `.copy()`. Conté la validació del formulari i els
  mètodes per desar (persistència interna) i generar la crònica.
- **View** (`ui/screens/*`, `ui/navigation/AppNavigation.kt`): pantalles en
  Jetpack Compose que observen l'estat amb `collectAsState()` i deleguen les
  accions al ViewModel.

La navegació entre pantalles es fa amb **Navigation Compose** (`NavHost`,
`rememberNavController`).

## Captures de pantalla

### Formulari de nova ruta
![Formulari](screenshots/form_screen.png)

### Postal / crònica de viatge
![Postal](screenshots/postal_screen.png)

## Emmagatzematge: intern vs extern

### Emmagatzematge intern (`filesDir`)
- Fitxer `diari_viatges.json` dins `context.filesDir` (directori privat de l'app).
- S'utilitza per l'històric personal de rutes. Es llegeix a l'iniciar l'app i
  s'actualitza cada vegada que es genera una crònica.
- **Si es desinstal·la l'app, les dades s'eliminen** (Android esborra el
  directori privat de l'aplicació).

### Emmagatzematge extern (Storage Access Framework)
- A la pantalla de la postal, el botó "Exportar Crònica" utilitza
  `ActivityResultContracts.CreateDocument("text/plain")` per obrir el selector de
  carpetes del sistema i desar el relat formatat a Documents/Descàrregues.
- L'usuari tria la ubicació; l'app no necessita permisos d'emmagatzematge.
- **Si es desinstal·la l'app, els fitxers exportats romanen** al dispositiu perquè
  són a l'emmagatzematge compartit de l'usuari.

## Conceptes apresos

- **FilterChip**: selector d'opció única per al nivell de dificultat.
- **DatePicker / DatePickerDialog (Material 3)**: selecció de la data de la ruta.
- **CreateDocument (SAF)**: exportació de la crònica a una carpeta triada per
  l'usuari.
- **Intent.ACTION_SEND**: compartició del text de la crònica (WhatsApp, correu...).
- **Serialització JSON** amb `org.json` per persistir la llista de rutes a
  `filesDir`.
- **Navigation Compose**: pas de dades entre pantalles compartint l'objecte
  seleccionat al ViewModel.
- **StateFlow / collectAsState**: estat reactiu i recomposició automàtica.
- **Validació en temps real**: errors visuals als `OutlinedTextField` i botó
  desactivat si el formulari no és vàlid.
