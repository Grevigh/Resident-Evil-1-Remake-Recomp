# Resident Evil 1 Remake — proyecto de recompilación

Proyecto experimental de Grevigh para explorar un port de la versión de GameCube a Android mediante recompilación estática.

## Estado del repositorio

**Los archivos del proyecto aún no están importados en GitHub.** Este README resume información proporcionada por el responsable; ni el código ni las pruebas han sido revisados de forma independiente. No hay un juego ejecutable confirmado ni una versión jugable publicada aquí.

## Actualización informada: sesiones 29–31, v0.4.84-wip

La siguiente información fue proporcionada por el responsable; el paquete, el código y las pruebas aún no se han podido verificar ni importar a este repositorio.

- Sesión 29: se informó de Shell B4 v1.1 para Android.
- Sesión 30: se informó de Shell B4 v1.2 con diagnóstico y de un informe obtenido en el dispositivo.
- Sesión 31: el informe atribuye un fallo de carga nativa a la ausencia de `libc++_shared.so`. Se indica que la v1.3 enlaza la biblioteca estándar de C++ de forma estática e incorpora ajustes de alineación de 16 KB y comprobaciones de build. El alcance exacto del fallo y la solución aún deben comprobarse.
- La validación de la v1.3 en el teléfono sigue pendiente: probar la carga de la biblioteca, iniciar la shell, observar el triángulo y compartir el informe. Esta APK experimental no constituye una versión jugable.
- Se informó de avances en el harness y el renderizador; están pendientes su revisión y la integración de TEV.

**Seguridad y derechos:** no se han importado los artefactos del juego ni el keystore. Los archivos derivados del juego requieren una revisión de derechos y deben mantenerse fuera del repositorio público; las claves de firma y sus contraseñas no deben guardarse en Git, ni siquiera en un repositorio privado.

## Actualización histórica informada: sesión 28, v0.4.81-wip

- Se informó de una APK experimental Shell B4 para Android ARM64, compilada con NDK r27c y diseñada para probar Vulkan 1.1 y mostrar un triángulo.
- **Fallo reportado por el usuario:** la APK se cerraba al abrirse. En ese momento su causa no estaba diagnosticada. Véase la actualización de la sesión 31 arriba; la validación en el dispositivo sigue pendiente.
- Se informó de cuatro correcciones del esqueleto Android (E-090), de una restauración v15, una suite con 12 pruebas y dos regresiones coincidentes. Estos resultados no se han comprobado aquí.
- Se informó de un paquete completo v0.4.81-wip y un respaldo de la misma versión; su contenido e integridad no se han podido verificar aquí.
- Siguiente tarea técnica propuesta: mapeador de registros BP a TEV, seguida de integración y pruebas. Las estimaciones previas de avance y plazos son orientativas y no verificadas.

## Enlaces proporcionados por el responsable

Los enlaces siguientes son externos. Su contenido, integridad, permisos y disponibilidad no se han verificado de forma independiente. Podrían caducar. Las descripciones de contenido proceden del resumen facilitado.

- **APK experimental Shell B4 v1.3:** [página de descarga](https://qu.ax/iiL6R). Se reportó SHA-256 de la APK `2b463ff6ed8681a3bb5af950e518d5e9610b9f3cb41adf88ca9960244d6ea7d9`; no se ha verificado aquí. La prueba en el dispositivo sigue pendiente.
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
3. Probar la APK v1.3 y recopilar el informe del dispositivo para confirmar la carga y el estado del renderizado.
4. Mantener copias de seguridad privadas e independientes del repositorio público.

Proyecto no oficial, sin afiliación declarada con Capcom.
