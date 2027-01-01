# GAME-001 — Registro técnico y respaldos: sesiones 28–31

Actualizado: 2027-01-01. Fuente: información y extracto de `04_BACKUPS.md` aportados por el responsable del proyecto.

> **Estado de verificación:** este documento registra lo comunicado; no se han podido descargar ni verificar de forma independiente los paquetes, APK, hashes, informes de dispositivo o pruebas. No implica que el proyecto sea jugable. El extracto histórico recibido terminó truncado durante la sesión 27.

## Sesión 31 — E-094 y Shell B4 v1.3

- El informe v1.2 atribuye un fallo de carga nativa a: `dlopen failed: library "libc++_shared.so" not found: needed by libgame001_port.so`. Se reportó que `llvm-readelf` mostraba esa dependencia en la biblioteca de v1.2. La afirmación de que esto explica todos los cierres anteriores requiere verificación adicional.
- Se informó de Shell B4 v1.3, archivo `GAME001_ShellB4_v1.3_s31.apk`, versionCode 5 / versionName 0.2.4, con STL C++ enlazada estáticamente, alineación de 16 KB y controles mediante `readelf` en `scripts/build_shell_b4_v13_apk.sh`. Se informó que utiliza la misma firma que las versiones anteriores; confirmar antes de instalar como actualización.
- SHA-256 de APK reportado: `2b463ff6ed8681a3bb5af950e518d5e9610b9f3cb41adf88ca9960244d6ea7d9`. SHA-256 de `.so` reportado: `b5331aa3fd4d48c6070653a3a3ab95514d06a1a1ae3fbf8c7ad5baeb0c4ebb29`.
- [Página de descarga reportada de la v1.3](https://qu.ax/iiL6R). El ZIP se reportó con SHA-256 abreviado `d60a5b76…c351fa`. Ninguno se ha verificado aquí.
- Validación B-4 pendiente en el dispositivo: instalar como actualización si la firma coincide; usar **PROBAR LIBRERÍA**, después **INICIAR SHELL** y compartir el informe. El triángulo esperado es una prueba de renderizado, no una versión jugable.
- Sello informado: `GAME-001_v0.4.84_wip_2027-01-01.tar.gz`, 557 entradas, 13.808.889 bytes; SHA-256 reportado `4c4ff34c44d6c2a1d02e236b77f68fde4f05d873935c7a05632a046b3a9c6550`.
- Paquete de importación informado: `GAME001_repo_github_v0.4.84wip_2027-01-01.tar.gz`, 563 entradas, 13.816.455 bytes; SHA-256 reportado `9c82cd4eb997004e98662cc02dc15567e09a1a64f3e440810cb9c6850bfd8c4f`. Se indicó vencimiento aproximado 2027-01-31 y que sustituye al paquete anterior v0.4.83.
- Según el informe, el sello se creó antes de los últimos registros documentales que mencionan su propia URL; el código y la APK incluidos se describieron como finales para esa sesión. También se informó una fila adicional en la copia viva de `04_BACKUPS.md` frente a la copia del paquete. Estas diferencias no se han comprobado.
- Se reportaron copias previas de `LauncherActivity.java` y `ShellActivity.java` en `historico/` y documentación de DeviceProbe. El informe indica que los discos y artefactos regenerables de build no se incluyeron en el paquete.

## Sesión 30 — Shell B4 v1.2

- Después del cierre de v1.1 se reportó un launcher Java de diagnóstico que permite compartir informes y probar la carga de la biblioteca antes de iniciar la shell.
- APK informada: `GAME001_ShellB4_v1.2_s30.apk`, versionCode 4 / versionName 0.2.3, minSdk 28, targetSdk 34; SHA-256 reportado `2aeb35150f61533e6a19fb2d259d8a310c817e17c3af0b253494d2198adb3f51`.
- [Página del ZIP v1.2 reportado](https://qu.ax/mj608); SHA del ZIP reportado abreviado `f97d08f1…b9565`. Sello v0.4.83-wip reportado; contenido y pruebas no verificados aquí.

## Sesión 29 — Shell B4 v1.1

- Tras el cierre de v1.0, se reportó una APK con captura de señales y fallos, registro de etapa, opciones de compartir y enumeración adicional de GPU/Vulkan.
- APK informada: `GAME001_ShellB4_v1.1_s29.apk`, versionCode 3 / versionName 0.2.2; SHA-256 reportado `9caa5a2bfd95a69a9b073cf0418da0a1d000c782a6b0300b95c1376f9dc83839`.
- [Página del ZIP v1.1 reportado](https://qu.ax/BDrDZ). El ZIP se informó con SHA abreviado `96fd9477…f9eea05`.
- Sello v0.4.82-wip informado: 526 entradas, 12.622.103 bytes; SHA-256 reportado `29ba4ed31e91ae609cc77abe85c9685bc8b99ee83e7ecf699742e6a924768f71`. También se reportaron dos regresiones con salida 0 y suite 12/12, sin verificación independiente.

## Sesión 28 — Shell B4 v1.0

- Se informó de restauración desde v0.4.80, de 12 pruebas y dos regresiones repetidas, y de la primera APK experimental de la shell.
- APK informada: `GAME001_ShellB4_v1.0_s28.apk`; SHA-256 reportado `66a45b2fc53e245d8479f7ae68a29ae31addc89e460b5f1e16b2210913be042d`. [Página de descarga informada](https://qu.ax/YiECg). Su cierre en el dispositivo fue reportado posteriormente.
- Sello v0.4.81-wip informado: 509 entradas, 12.343.977 bytes; SHA-256 reportado `91d467372c5beac864de1edc5b8c7b0e2ea1c6ae7551bac6937bfdef6ac9d240`.
- Paquete GitHub v0.4.81-wip informado: 516 entradas, 12.348.716 bytes; SHA-256 reportado `d8d320d88b4e06a6e29a9e4438c337f0a0ec0c77c34ea5b74a0f6871195da481`.

## Seguridad, licencias y estado de importación

El repositorio es público. Según el material aportado, los paquetes completos y respaldos podrían incluir código y ejecutables derivados del juego y un keystore de firma. **No se han importado ni revisado los archivos del proyecto.** Antes de publicar contenido es necesario inspeccionar el paquete y revisar derechos y licencias. No guardar claves o contraseñas de firma en Git, ni en repositorios privados; almacenar secretos fuera del historial Git. Una clave compartida en un archivo público debe considerarse potencialmente expuesta.

Las páginas de los paquetes completos y sellos se omiten aquí por la posible inclusión de material sensible. Sus enlaces anteriores pueden seguir siendo públicos; su presencia en versiones previas del historial no implica seguridad. Revisar la exposición del almacenamiento externo y la accesibilidad de los enlaces de discos.

El responsable proporcionó también referencias a `SegundoCerebro/`, código del port, pruebas, herramientas, APKs y documentación. La estructura efectiva y el número de ficheros no se han comprobado. Las ISOs, los artefactos regenerables y algunos sellos históricos se describieron como excluidos.
