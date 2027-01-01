# Resident Evil 1 Remake — proyecto de recompilación

Proyecto experimental de Grevigh para explorar un port de la versión de GameCube a Android mediante recompilación estática.

## Estado del repositorio

**Los archivos del proyecto aún no están importados.** Este README resume información proporcionada por el responsable del proyecto; ni el código ni las pruebas han sido revisados de forma independiente. No hay un juego ejecutable confirmado ni una versión jugable publicada aquí.

## Actualización informada: sesión 28, v0.4.81-wip

- Se informó de una APK experimental Shell B4 para Android ARM64, compilada con NDK r27c y diseñada para probar Vulkan 1.1 y mostrar un triángulo.
- **Fallo reportado por el usuario:** la APK se cierra al abrirse. La causa aún no está diagnosticada y la validación en el dispositivo está pendiente.
- Se informó de cuatro correcciones del esqueleto Android (E-090), de una restauración v15, una suite con 12 pruebas y dos regresiones coincidentes. Estos resultados no se han comprobado aquí.
- Se informó de un paquete completo v0.4.81-wip y un respaldo de la misma versión; su contenido e integridad no se han podido verificar aquí.
- Siguiente tarea técnica propuesta: mapeador de registros BP a TEV, seguida de integración y pruebas. Las estimaciones previas de avance y plazos son orientativas y no verificadas.

## Contenido previsto y precauciones

La documentación proporcionada describe código, pruebas, shell Android y herramientas, pero advierte que algunos paquetes también contienen archivos derivados del juego. **No publicar imágenes de disco, ejecutables originales ni código derivado sin verificar derechos y licencias.** No se incluyen los discos ni datos del juego en este repositorio.

## Próximos pasos

1. Recuperar y verificar los archivos originales y sus hashes completos.
2. Revisar licencias, secretos y contenido antes de decidir qué puede publicarse.
3. Reproducir las pruebas y diagnosticar el cierre de la APK con un registro de error, sin dar por hecho la causa.
4. Mantener copias de seguridad privadas e independientes del repositorio público.

Proyecto no oficial, sin afiliación declarada con Capcom.
