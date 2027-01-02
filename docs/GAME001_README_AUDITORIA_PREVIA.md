# (PRESERVADO) README anterior del repositorio — auditoría previa a la importación

> Este documento es el README original del repositorio, conservado íntegro como registro histórico. El README actual (raíz) es el índice vivo del proyecto. Nada de lo aquí escrito se ha borrado.

# Resident Evil 1 Remake — proyecto de recompilación

Proyecto experimental de Grevigh para explorar un port de la versión de GameCube a Android mediante recompilación estática.

## Estado del repositorio

**Los archivos del proyecto aún no están importados en GitHub.** Este README resume información proporcionada por el responsable; ni el código ni las pruebas han sido revisados de forma independiente. No hay un juego ejecutable confirmado ni una versión jugable publicada aquí.

## Avances informados: sesiones 36–37, Shell B4 v1.7–v1.8

El responsable compartió un resumen de **Port-5b y Port-5c**, junto con un fragmento truncado de un registro host. No se han revisado los paquetes, los binarios, el diff completo ni los logs originales; estas son afirmaciones reportadas, no pruebas reproducidas de forma independiente.

- **v1.7 / Port-5b:** se reporta una comparación del arranque del dispositivo con el sello de escritorio: mismos hitos principales y resumen, con diferencias de ruta y duración. Se afirma que el DOL extraído coincide con el sello; falta verificar los archivos y el hash completo. Esto no demuestra determinismo de todo el juego ni jugabilidad.
- **v1.8 / Port-5c:** se informan una frontera r5 de 1.500.000 bloques, el hito `BOOT_DSP_TASK`, un puente de memoria E-101, telemetría `gxfifo` y protección de arranque único. Su código y la APK siguen sin verificar.
- **E-069:** el resumen describe una prueba host de 100 millones de bloques sin superar la espera del hilo principal. El fragmento recibido no llega al resumen final, por lo que la causa y el resultado completo quedan pendientes de comprobar.
- **Límite actual:** el propio informe señala pantalla verde de prueba y `vkSubmitGxFrame=0`; no acredita geometría del juego, audio ni una versión jugable. No confundir el arranque parcial informado con gameplay.

La [bitácora detallada de las sesiones 36 y 37](docs/GAME001_SESIONES_36_37.md) recoge la cronología, las cifras aportadas, los límites de la evidencia y los próximos pasos.

## Informe de dispositivo: Shell B4 v1.6, sesión 35

El responsable compartió un registro identificado como **GAME-001 Shell B4 v1.6 (s35)**, fechado el 2027-01-02 01:21:26 UTC. Es evidencia aportada por el usuario, no una prueba reproducida ni una verificación independiente del código o de la APK. El texto recibido quedó truncado al final.

- **Dispositivo registrado:** Infinix X6725, UMS9230E, GPU Mali-G57, Android 15 (SDK 35).
- **Vulkan:** el registro informa versión de instancia 1.3.0, API GPU 1.3.278, superficie de 1526 × 720, cinco imágenes de swapchain y formato R8G8B8A8_UNORM. Declara inicialización correcta del pipeline y `vkCmdDraw` de prueba.
- **Carga nativa:** el historial del launcher de la v1.6 registra `dlopen correcto`. Hay entradas históricas también para v1.4 y v1.5; estas no validan por sí mismas el binario v1.3.
- **Bucle:** se registraron 3477 fotogramas en 57,9 segundos (~60 fps) durante el primer ciclo. Esto mide la shell de prueba, no el juego. El registro indica que la pantalla verde completa corresponde al triángulo de prueba; no se adjuntó captura visual independiente.
- **Ciclo de vida:** se registran pausa, destrucción de ventana y detención del bucle; al reanudar, se reinicializa Vulkan. En dos ciclos posteriores breves vuelve a detenerse al destruirse la ventana. Los FPS de miles en esos ciclos son artefactos de cálculo: el contador de frames parece acumulado y el tiempo se reinicia; no reflejan el rendimiento real.
- **Límites:** `vkSubmitGxFrame=0` lotes significa que la shell de prueba no está enviando lotes del juego; el propio informe indica que el juego aún no arranca. No prueba jugabilidad, audio audible ni compatibilidad general. No se recibió el código, la APK ni el archivo de crash completo; no se ha comprobado su integridad.

## Actualización informada: sesiones 29–31, v0.4.84-wip

La siguiente información fue proporcionada por el responsable; el paquete, el código y las pruebas aún no se han podido verificar ni importar a este repositorio.

- Sesión 29: se informó de Shell B4 v1.1 para Android.
- Sesión 30: se informó de Shell B4 v1.2 con diagnóstico y de un informe obtenido en el dispositivo.
- Sesión 31: el informe atribuye un fallo de carga nativa a la ausencia de `libc++_shared.so`. Se indica que la v1.3 enlaza la biblioteca estándar de C++ de forma estática e incorpora ajustes de alineación de 16 KB y comprobaciones de build. El alcance exacto del fallo y la solución aún deben comprobarse.
- No se ha recibido un informe que valide específicamente la v1.3. El informe posterior de la v1.6 se describe arriba; ninguna de estas shells constituye una versión jugable.
- Se informó de avances en el harness y el renderizador; están pendientes su revisión y la integración de TEV.

**Seguridad y derechos:** no se han importado los artefactos del juego ni el keystore. Los archivos derivados del juego requieren una revisión de derechos y deben mantenerse fuera del repositorio público; las claves de firma y sus contraseñas no deben guardarse en Git, ni siquiera en un repositorio privado.

## Actualización histórica informada: sesión 28, v0.4.81-wip

- Se informó de una APK experimental Shell B4 para Android ARM64, compilada con NDK r27c y diseñada para probar Vulkan 1.1 y mostrar un triángulo.
- **Fallo reportado por el usuario:** la APK se cerraba al abrirse. En ese momento su causa no estaba diagnosticada. Véanse el informe de la v1.6 y la actualización de la sesión 31 arriba; la v1.3 no se ha validado específicamente.
- Se informó de cuatro correcciones del esqueleto Android (E-090), de una restauración v15, una suite con 12 pruebas y dos regresiones coincidentes. Estos resultados no se han comprobado aquí.
- Se informó de un paquete completo v0.4.81-wip y un respaldo de la misma versión; su contenido e integridad no se han podido verificar aquí.
- Siguiente tarea técnica propuesta: mapeador de registros BP a TEV, seguida de integración y pruebas. Las estimaciones previas de avance y plazos son orientativas y no verificadas.

## Enlaces proporcionados por el responsable

Los enlaces siguientes son externos. Su contenido, integridad, permisos y disponibilidad no se han verificado de forma independiente. Podrían caducar. Las descripciones de contenido proceden del resumen facilitado.

- **APK experimental Shell B4 v1.3:** [página de descarga](https://qu.ax/iiL6R). Se reportó SHA-256 de la APK `2b463ff6ed8681a3bb5af950e518d5e9610b9f3cb41adf88ca9960244d6ea7d9`; no se ha verificado aquí. La validación específica de la v1.3 sigue pendiente; existe un informe posterior de la v1.6.
- **Paquete para GitHub v0.4.81-wip, sesión 28:** [página de descarga](https://qu.ax/mG3FM) · [enlace directo](https://qu.ax/x/mG3FM.gz). Se reportó SHA-256 abreviado: `d8d320d8…5da481`.
- **Sello de respaldo v0.4.81-wip:** [página de descarga](https://qu.ax/0EFgZ) · [enlace directo](https://qu.ax/x/0EFgZ.gz). Se reportó SHA-256 abreviado: `91d46737…d9d240`.
- **APK experimental Shell B4 anterior:** [página de descarga](https://qu.ax/YiECg) · [enlace directo ZIP](https://qu.ax/x/YiECg.zip). El usuario reportó que la APK se cerraba al abrirse. El resumen indica SHA-256 abreviado de la APK `66a45b2f…042d` y del ZIP `b0cc99d1…dfa2c2`.
- [Paquete para GitHub v0.4.79-wip](https://qu.ax/94Jbj), reemplazado según el resumen por el paquete v0.4.81-wip.
- [Respaldo v0.4.80-wip](https://qu.ax/svWQ9).
- [Respaldo v0.4.79-wip](https://qu.ax/aypmd).

### Masters de los discos en Drive

Enlaces proporcionados por el responsable; su acceso depende de los permisos configurados en Drive:

- [Disco 1](https://drive.google.com/file/d/1265Oefx0BrapBLaDsqaM3fdKI-nXhqlI/view?usp=drivesdk).
- [Disco 2](https://drive.google.com/file/d/1R8VbZoVuAGDWezFjE96f1SFZ_dusdz22/view?usp=drivesdk).

## Contenido previsto y precauciones

La documentación proporcionada describe código, pruebas, shell Android y herramientas, pero advierte que algunos paquetes también contienen archivos derivados del juego. El paquete completo fue descrito con una advertencia de uso en un repositorio privado; estos enlaces son públicos por decisión del responsable. **Revisar derechos, licencias y permisos antes de distribuir imágenes de disco, ejecutables originales o código derivado.** No se han subido los discos ni datos del juego directamente a este repositorio.

## Próximos pasos

1. Recuperar y verificar los archivos originales y sus hashes completos.
2. Revisar licencias, secretos y contenido antes de decidir qué puede publicarse directamente en el repositorio.
3. Verificar las APK y el código de v1.6–v1.8; contrastar los logs y sellos originales, reproducir las pruebas y revisar FPS, E-069 y el puente de memoria. No confundir la shell con una versión jugable.
4. Mantener copias de seguridad privadas e independientes del repositorio público.

Proyecto no oficial, sin afiliación declarada con Capcom.
