# GAME-001 Shell B4 v1.9 — INSTRUCCIONES (2 minutos)

**Qué es**: la APK real del port (shell Android + backend Vulkan + pipeline GX B-9), versión
**v1.9 «E-069: despertar el OS del juego por decrementer» (Port-5d, s38)**.

## Primero: tu informe v1.8 cerró el Port-5c — LA FRONTERA r5 SE CRUZÓ EN TU TELÉFONO

Tu bloque `[boot]` de 646 líneas salió **644 idénticas línea a línea** al sello r5 del
escritorio: `BOOT_DSP_TASK completada=1 @bloque 715841` (la tarea DSP del juego se completó
EN tu teléfono), 0 fallos de dispatch, 350 IRQs reales, pushes GX 958, pc final 0x80151E08
(idle del OS guest) y el DOL que extrajo tu dispositivo volvió a verificar
`9fe8d62c…acef4` idéntico al canónico. El E-069 quedó definido con precisión: el OS guest
se duerme en idle y su hilo principal no despierta.

## Novedades v1.9 (s38) — el experimento E-069 llega al teléfono

En host (6 experimentos, evidencia `E069_AVANCE_s38.md`) se descubrió **cómo despierta el
OS del juego**: el guest ARMA el decrementer (`mtspr DEC=0xB6031 @698374`) y al expirar
(@1642619) el OS entero despierta — handler DEC → scheduler (0x80151D08) →
OSSwitchContext — con 109 excepciones DEC, 1470 IRQs, 27.887 cambios MSR y **3 hilos
alternando** (main 0x8026A388 · alarmas 0x802AD60C · worker 0x802584B8). La v1.9 activa
eso con dos flags nuevos en la receta (el harness SELLADO sigue sin tocar un byte):

1. `BOOT_DEC_IRQ=1`: excepciones del decrementer operativas (vector 0x900).
2. `BOOT_VI_FLAGS=1`: arma `vi->0x8 |= 0xC` (notificaciones VI sin gate).
3. Budget sube a **20.000.000 bloques** (~8 s en tu teléfono).

## Qué ESPERAR en tu informe v1.9 (importante: el rc=2 es CORRECTO)

- `== BOOT_DEC_IRQ=1: excepción DEC (vector 0x900, id 8)…` — el flag nuevo está dentro.
- `ito] BOOT_VI_FLAGS: vi@0x8026B100 vi->0x8 = 0x00000015 -> 0x0000001D (bloque 691762)`.
- `ito] BOOT_DEC_IRQ: mtspr DEC=0x000B6031 (pc=0x8014C5B4, bloque 698374)`.
- `ito] BOOT_DEC_IRQ: excepción DEC #1 entregada (r3=8) srr0=0x8014D590 → handler
  0x8014D590 (bloque 1642619)` — **EL OS DEL JUEGO DESPIERTA EN TU TELÉFONO**.
- Después: `#2`, `#3`, … `#100` y más (109 excepciones, 1470 IRQs externas, 27887 MSR).
- `bloques ejecutados: 3738480` y luego
  `[STOP] dispatch fallo: pc=0x80000000 fuera de chunks y sin host_call (bloque 3738480)`
  → **RESULTADO ESPERADO Y DETERMINISTA** (igual en host): el scheduler restauró un
  contexto a cero (pared E-069 redefinida). `game_boot_entry rc=2` NO es un crash: el
  harness lo captura y el informe lo registra completo.
- Sigue siendo NORMAL: pantalla verde, `vkSubmitGxFrame=0 batches` y los hitos de la
  frontera r5 (BOOT_DSP_TASK @715841, pushes 958, DSP TASK completadas=1).

## Pasos (v1.9 se instala ENCIMA, no desinstales nada)

1. **Instalar** `GAME001_ShellB4_v1.9_s38.apk` (versionCode 11 / 0.2.10, mismo paquete y
   misma firma que v1.0…v1.8 → se actualiza encima).
2. **Abrir la app** → pantalla DIAGNÓSTICO (título dice v1.9 (s38)).
3. **PROBAR LIBRERÍA** (botón azul): «dlopen correcto».
4. **INICIAR SHELL** (botón morado): triángulo verde; el boot completo dura ~8 s (20M
   bloques). Espera ~30 s sin salir.
5. **Volver al launcher** y pulsar **COMPARTIR INFORME** → enviar el texto a este chat.

## Notas técnicas (honestas)

- Pre-validado en host con el MISMO binario de receta: 1.5M = sello r5 + líneas aditivas;
  20M = idéntico a los experimentos (mismo [STOP] @3738480, mismo pc final 0x80000000).
  Evidencia: `evidencia/E069_AVANCE_s38.md` + `e069_exp1..exp6_*.log` + sello r5
  `boot_v18_host.txt`.
- El [STOP] del bloque 3738480 es la MEJOR noticia posible: la cadena hardware→OS del
  juego funciona completa en el brazo; el bloqueo preciso es un OSContext a cero en el
  switch (r13 basura, resto 0). Siguiente paso: sembrar ese ctx (formato del seed ya
  conocido por E-066) en la v1.10.
- El puente E-101 (texturas↔RAM real) sigue en el .so, inerte hasta que el juego dibuje.
- Ficheros en `Android/data/com.game001.shell/files/`: `GAME001_informe.txt` (anexo),
  `GAME001_dol.bin`, `GAME001_ultimo_crash.txt`, `GAME001_launcher_log.txt`.
- La app no pide permisos y no tiene acceso a red.
- SHA-256 APK v1.9: `932a811f518f968900be886e6d80b7d29d787d37e1a2185e16b222e98d368e81`
  · `.so`: `0c35510b6275e3cc1a21228fe35de61020e3220a377be831bcbca3189e273715` (16.664.832 B).
- Gates del build v1.9: NEEDED=7 sin libc++_shared (E-094) · align 16KB · 0 UND mangled +
  resolver-sim 2367 exports (E-096) · E-097/E-100 en el .so · (f) recomp + puente +
  budget 20000000 · (g) receta r5 + E-101 · **(h) NUEVO**: BOOT_DEC_IRQ + BOOT_VI_FLAGS +
  banner DEC del harness · asset DOL 2.173.696 B exacto.
- Descarga: espejo publicado en `SegundoCerebro/05_ENLACES_Y_VENCIMIENTOS.md` (sección s38)
  y en el chat.
