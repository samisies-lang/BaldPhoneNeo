# BaldPhone Neo, versión de la abuela

Versión de [BaldPhone Neo](https://github.com/DamianKuzmiak/BaldPhoneNeo) 15.1.1 para su ZTE Blade A53 Pro (Android 12).
La rama `abuela` lleva estos cambios sobre la versión oficial:

- **Traducción al gallego**: `app/src/main/res/values-b+gl/strings.xml`. Se le envió al desarrollador en el issue #6.
- **Orden de los contactos**: los contactos anclados y los del SOS salen en el orden en que se añaden, gracias a `PinOrder.java`. Antes iban en orden alfabético o aleatorio.
- **Quitar del SOS**: con una pulsación larga sobre un contacto del SOS aparece "Quitar de SOS".
- **Emerxencias llama al 112**: antes llamaba al primer número de la lista de la SIM, que podía ser el 091 o el 062.
- **Portada primero**: si la página de Notas está oculta, la portada es la página 1 y la de Axustes va a su derecha.

## Compilar e instalar

Todo está en el disco externo **Contenido multimedia**, en `Desarrollo/baldphone-abuela/`:
- `codigo/`: este proyecto. En el Mac hay un acceso directo en `~/80_Codigo_y_desarrollo/Proyectos_propios/baldphone-abuela`.
- `android-sdk/`: el SDK de Android.
- `gradle-cache/`: la caché de Gradle. Se puede borrar; se vuelve a descargar al compilar.
- `clave-firma-COPIA/`: copia de seguridad de la clave de firma.

La clave de firma está en el Mac, en `~/.android/baldphone-abuela/`, y hay una copia en el disco. **No la borres**: sin ella no se puede actualizar la app sin desinstalarla.
También hace falta JDK 21 (`brew install openjdk@21`).

```bash
cp ~/.android/baldphone-abuela/release-key.jks ~/.android/baldphone-abuela/keystore.properties app/
D="/Volumes/Contenido multimedia/Desarrollo/baldphone-abuela"
export JAVA_HOME=/opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home ANDROID_HOME="$D/android-sdk" GRADLE_USER_HOME="$D/gradle-cache"
sh ./gradlew assembleRelease
adb install -r app/build/outputs/apk/release/app-release.apk
```

**Después de cada reinstalación**, hay que volver a activar el permiso de accesibilidad de BaldPhone Neo en Axustes → Accesibilidade → BaldPhone Neo, porque Android lo desactiva al actualizar.

### Compilar sin el disco externo

`~/.android/baldphone-build/build.sh` descarga el kit de Android en el disco interno
(`~/.android/baldphone-build/`), baja la rama `abuela`, compila firmado con la clave de
siempre y deja el APK en `~/.android/baldphone-build/out/`.

### AnyDesk: que no se apague el control remoto

Android apaga el servicio de accesibilidad de AnyDesk (AD1) cuando la app se actualiza o
se cierra. BaldPhone lo vuelve a encender cada vez que se vuelve a la pantalla de inicio,
pero solo si tiene este permiso, que se da **una vez** con el cable:

```bash
adb shell pm grant app.baldphone.neo android.permission.WRITE_SECURE_SETTINGS
```

Además conviene dejar AnyDesk y AD1 con la batería en «Sen restricións».

## Pasar a una versión nueva del desarrollador

```bash
git fetch upstream --tags
git rebase <nueva-versión>   # por ejemplo v15.2.0
```

Si el desarrollador ya ha incluido el gallego, se descarta nuestro `values-b+gl`.
