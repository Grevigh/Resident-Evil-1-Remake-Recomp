# Informe aportado: Shell B4 v1.7–v1.8 y sesión 37

**Estado de la evidencia:** resumen proporcionado por el responsable del proyecto el 2 de enero de 2027. No hemos inspeccionado el paquete ni la APK, contrastado los logs originales, comprobado las sumas completas ni reproducido las pruebas. Los resultados siguientes son afirmaciones del informe, no verificaciones independientes.

## Port-5b: comparación reportada

- Se reporta una comparación del bloque `[boot]` del dispositivo con el sello de escritorio: coincidencia en los hitos y en el resumen, con diferencias de ruta y duración. El relato menciona 273 líneas y también dos líneas diferentes; sin el diff original no se puede precisar el alcance exacto de la comparación.
- Según el informe: IRQ real #1 en el bloque 688233, callback VI registrado en el 690687 y primera escritura al FIFO GX en el 690776. Resumen reportado: SI 389, AI 101528, mails 21, SEM 1, cero fallos de dispatch y `rc=0`.
- Se afirma que el DOL extraído en el teléfono coincide en bytes con el sello; solo se dispone de un hash abreviado (`9fe8d62c…acef4`). Una coincidencia de registros o datos de arranque no demuestra determinismo total ni que todo el juego funcione.

## Información adicional recibida: s36 y log parcial

- El paquete v0.4.87-wip (s36) se reporta con código generado, APK, DOL y un keystore. SHA-256 comunicado: `4da12f68aa490e595a89e72d126599ef05422c65354492f3576eb510b71fe220`; no lo hemos descargado ni verificado. La descripción implica riesgos de secretos y derechos: no importar el paquete sin inspección.
- El fragmento de log host pegado muestra un presupuesto de 100 millones de bloques y los hitos IRQ, registro de callback VI y primera escritura GX en los bloques 688233, 690687 y 690776, respectivamente. El fragmento recibido está truncado y no incluye el resumen final; por sí solo no confirma el resultado completo de la ejecución ni la comparación con el teléfono.

## Port-5c y Shell B4 v1.8: cambios reportados

- Frontera r5 E-064, con `BOOT_DSP_TASK` y presupuesto de 1.500.000 bloques; hito esperado en el bloque 715841.
- Puente E-101 entre RAM del harness y `gc::mem`; su comportamiento y seguridad de memoria requieren revisión de código y pruebas. La fuente afirma que todavía no tiene efecto visual porque no hay dibujos del juego.
- Contador de bytes GX `gxfifo` en el latido y protección contra arranques simultáneos.
- Prevalidación host reportada: 642 de 646 líneas idénticas frente al sello r5, con diferencias descritas como aditivas o de duración. Falta acceder al diff original.
- Se reportan gates de compilación 8/8, ausencia de dependencia `libc++_shared`, alineación 16 KB y otras comprobaciones. No hemos inspeccionado el binario.

## Límite actual y E-069

El relato indica pantalla verde de prueba y `vkSubmitGxFrame=0 batches`: no demuestra geometría del juego, audio ni gameplay. Describe un experimento host de 100 millones de bloques con `BOOT_VI_FLAGS`, sin avance más allá de la frontera, y señala el despertar del hilo principal como investigación pendiente. Se necesitan logs, código y reproducción antes de confirmar la causa.

## Artefactos reportados y revisión pendiente

- APK v1.8 s37, SHA-256 declarado: `fa3c46a1a6316cb411b5efe5d673f94e3af88dc66cf3ea9c3598a304a619644e`.
- Biblioteca `.so`, SHA-256 declarado: `4697e29c123658a959637a997a475ce4a8de1c48488f45c44cf7320592e29f2b`.
- Paquete GitHub v0.4.88-wip: solo se informó el hash abreviado `852af7b9…ed12a`; no sirve para validar la suma completa.
- El enlace del paquete presentó una página de descarga, pero no se obtuvo el archivo; no se han revisado su contenido, derechos o secretos. Los hashes anteriores son datos aportados, no comprobaciones realizadas.
- No subir claves de firma, contraseñas, imágenes de disco, DOL, binarios del juego o archivos derivados sin revisión de seguridad, derechos y licencias.

## Próximos pasos

1. Recuperar el paquete y su SHA-256 completo desde una fuente confiable; comprobarlo e inspeccionar su contenido antes de importar.
2. Verificar firma y compatibilidad de la APK y revisar el código y los logs; no asumir que se puede instalar encima sin esa comprobación.
3. Reproducir la prueba v1.8 en el dispositivo y contrastar el nuevo informe con los sellos originales.
4. Investigar E-069 en el entorno de escritorio y comprobar el puente RAM y la telemetría mediante pruebas controladas.

## Cronología adicional del material comunicado

### Sesión 36: Shell B4 v1.7 / Port-5b

El material describe una integración Android del harness (`bs_android_shim.h` y `game_boot_android.c`), un código recompilado dividido en 109 fragmentos y un DOL de 2.173.696 bytes usado como asset. Según la misma fuente, la prevalidación en host a 800.000 bloques finalizó con `rc=0` y 98/98 hitos coincidentes con el sello; las comprobaciones de compilación a–f habrían terminado correctamente. Se comunica que E-100 quedó cerrado tras la sesión v1.6 y que E-101/E-102 quedaron identificados como pendientes. Ninguna de estas afirmaciones se ha reproducido aquí y no se han subido esos archivos.

La fuente describe v1.7 como `versionCode 9 / 0.2.8`, con biblioteca de aproximadamente 16,6 MB. Para el informe del dispositivo habla de un bloque de 273 líneas, una comparación con dos excepciones (ruta y duración) y un DOL extraído coincidente con el de referencia. Se informó `pc final=0x801A52D4` y `rc=0`. Los ficheros originales no se han recibido para confirmar el diff o el hash completo del DOL.

### Sesión 37: experimento E-069 y Shell B4 v1.8 / Port-5c

El fragmento recibido de la prueba host identifica `budget=100000000`, carga de 10 secciones y entrada `0x80003140`. Aparecen activaciones para decodificación GX, colector de draw-calls, SI, DSP y AI, junto con los hitos indicados arriba. El texto se corta tras el primer push GX: la interpretación posterior de EE, del callback VI y del estado final procede del resumen aportado, no de un log completo revisado.

El informe de v1.8 describe además una guardia de boot único y un gate adicional para `BOOT_DSP_TASK`, el puente E-101 y la telemetría; afirma haber corregido E-096-C2, por un encabezado C consumido desde C++. También describe una política de retención de RAM al acabar el boot: hace falta examinar propiedad, ciclo de vida, fugas y concurrencia antes de asumir que el puente es seguro.

Para una futura prueba en dispositivo, la fuente propone abrir diagnóstico, probar la carga de la biblioteca y ejecutar la shell alrededor de 30 segundos antes de compartir el informe. Se esperaría una referencia al presupuesto de 1.500.000 bloques, al hito `BOOT_DSP_TASK`, a `BOOT_DSP_SEM`, al contador `gxfifo` y a `game_boot_entry rc=0`; se comunicaron 958 pushes FIFO y 1004 accesos como valores del sello de referencia, no como valores verificados en el teléfono. Si alguna vez aparece `batches>0`, habría que contrastar registros y evidencia visual antes de atribuirle geometría real o gameplay.

### Artefactos y seguridad

- La fuente describe v1.8 como `versionCode 10 / 0.2.9` y dice que tiene la misma firma que versiones anteriores. La firma, el nombre de paquete, la integridad de la APK y su compatibilidad de actualización **no se han verificado**.
- Se informó un sello v0.4.88 y un paquete GitHub v0.4.88-wip. Del paquete más reciente solo se recibió un SHA abreviado; no permite verificar la integridad. Tampoco se verificó el hash completo declarado del paquete v0.4.87.
- El archivo s36 fue descrito con un keystore y derivados del juego. Una copia privada también requiere control de acceso; las contraseñas y claves de firma no deben entrar en Git. Si una clave pudo quedar expuesta, tratarla como comprometida y evaluar su sustitución de acuerdo con el método de firma de la aplicación.
- Mantener los respaldos sensibles fuera del repositorio y revisar primero los derechos y licencias de los archivos originales, código generado y binarios. Los reportes de pruebas no sustituyen la revisión del contenido.
