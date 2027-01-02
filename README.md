# Resident Evil 1 Remake Recomp — GAME-001 · Estado s38 (2027-01-02)

Port nativo Android de un juego GameCube por **recompilación estática** (sin emulación de instrucciones a alto nivel: el código del juego corre recompilado a C sobre ARM64). Árbol de trabajo: `SegundoCerebro/` (documentación viva), `SegundoCerebro/Proyectos/GAME/GAME-001_port/` (el port), `scripts/` (recetas reproducibles), `download/GAME-001_ShellB4/` (las APK).

## Estado hoy (sesión 38, v0.4.88-wip + Shell B4 v1.9_s38)

- **Port ≈ 60 %** (estimación honesta; desglose en `SegundoCerebro/03_BITACORA_GENERAL.md`, incluido en el paquete espejo).
- **Port-5b VALIDADO EN DISPOSITIVO** (s37): el juego real arranca en la shell — bloque `[boot]` de 273 líneas idéntico al sello de escritorio, IRQ real @688233, primer push GX @690776, rc=0.
- **Port-5c VALIDADO EN DISPOSITIVO** (s38): frontera r5 E-064 cruzada — `BOOT_DSP_TASK completada=1 @715841`, 1.5M bloques / 0 fallos dispatch / 350 IRQs reales / 958 pushes GX / pc final = idle del OS guest (0x80151E08). DOL del dispositivo = SHA `9fe8d62c…acef4` idéntico al canónico (3 veces).
- **E-069 ATACADA (s38)**: en host se demostró que **la cadena de despertar del OS guest FUNCIONA** — el juego arma el decrementer (@698374), al expirar (@1642619) el OS entero despierta (109 excepciones DEC, 1470 IRQs, 27.887 MSR, 3 hilos alternando) y muere determinista en rc=2 @3738480 porque `OSSwitchContext` restaura un **contexto a cero** (pared redefinida; el seed del ctx ya se conoce por E-066). Resumen: `SegundoCerebro/Proyectos/GAME/GAME-001_port/evidencia/E069_AVANCE_s38.md`.
- **Shell B4 v1.9_s38** (versionCode 11): lleva el experimento al teléfono (receta r5 + BOOT_DEC_IRQ + BOOT_VI_FLAGS + budget 20M). El `rc=2`/`[STOP]` final es **el resultado esperado**, no un crash. Espejo verificado: https://qu.ax/JTtYa · APK SHA-256 `932a811f518f968900be886e6d80b7d29d787d37e1a2185e16b222e98d368e81`.
- `vkSubmitGxFrame=0 batches` sigue siendo NORMAL hasta cruzar E-069: la pantalla verde es el triángulo de prueba (B-4), no el juego dibujando.

## Qué hay EN ESTE REPOSITORIO (y qué vive en los espejos)

**En el repo (texto, recuperable siempre)**: este índice, `docs/` (auditoría previa preservada + sesiones 36-38 + delta de código v1.9), el **código fuente completo de la Shell B4 v1.9** (Java + C puente), las **INSTRUCCIONES v1.9**, la receta completa del experimento E-069 y su evidencia resumida.

**En los espejos qu.ax (binarios + árbol completo, verificados byte-a-bit)**:

| Enlace | Contenido | SHA-256 | Vence |
|---|---|---|---|
| https://qu.ax/4ekOZ | Paquete repo v0.4.88wip (árbol s37 completo, 979 entradas, 95 MB) | `852af7b9…d12a` | ~2027-02-01 |
| https://qu.ax/Tj2fa | Sello v0.4.88-wip autocontenido (98.5 MB) | `0dd7ebd1…5771` | ~2027-02-01 |
| https://qu.ax/JTtYa | APK v1.9_s38 + INSTRUCCIONES (zip 6.9 MB) | `d86e1f00…6395` | ~2027-02-01 |
| https://qu.ax/jMhps | APK v1.8_s37 (zip) | `ab38fa61…2f00` | ~2027-02-01 |

Patrón de descarga directa: `https://qu.ax/x/{id}.gz` (tar) o `https://qu.ax/x/{id}.zip` (zip), con User-Agent de navegador y Referer `https://qu.ax/{id}`.

**NO está en el repo ni en los espejos por diseño**: las ISO del juego (2.9 GB, copyright), el keystore de firma (secreto; los binarios publicados son los firmados con él) y artefactos regenerables de build. El DOL principal (`9fe8d62c…acef4`, 2.173.696 B) viaja DENTRO de cada APK como asset.

## Política de recuperación (el sandbox se recicla, el conocimiento no)

1. **Este repositorio = índice autoritativo + código fuente clave**. Si el sandbox pierde algo, se reconstruye desde aquí + los espejos.
2. **Paquete v0.4.88wip (qu.ax/4ekOZ) = árbol completo del estado s37** (source + recomp generado + 8 APKs + scripts + docs). Al llegar el informe v1.9 del dispositivo se genera el v0.4.89wip con todo el s38 y se importa completo aquí.
3. Toda subida nueva se verifica **byte-a-bit por descarga inversa** (SHA-256 cruzado) antes de declararse entregada.
4. Los sellos (logs de referencia) se comparan línea a línea: cualquier cambio no-aditivo es un bug.

## Hoja de ruta hacia "jugable"

1. **Ahora**: probar la v1.9_s38 en el dispositivo → confirmar los hitos `BOOT_DEC_IRQ` + `[STOP] pc=0x80000000` determinista.
2. **v1.10 (Port-5e)**: sembrar el ctx a cero con el formato del OS (E-066: ctx+0x198=SRR0=entry, ctx+0x004=sp, ctx+0x19C=0x9032, ctx+0x084=0x80012020) → el hilo principal despierta → el juego entra en su bucle → primeros draws reales (`vkSubmitGxFrame > 0`).
3. **Port-2d**: TEV fases 2-3 + texturas por el puente E-101 → los draws se ven con el aspecto del juego.
4. **Port-3**: AAudio real (hoy el audio es silencio con ticks AI).
5. **Jugable**: controles táctiles mapeados al SI + guardado. El orden 2→3→5 es el camino crítico; cada paso se pre-valida en host y se sella byte-a-bit antes de gastar ciclos de dispositivo.

Proyecto no oficial, sin afiliación con Capcom. Los archivos derivados del juego requieren la copia propia del usuario.

---

## Documentación

- `docs/GAME001_SESIONES_36_38.md` — cronología verificada de las tres últimas sesiones.
- `docs/GAME001_s38_CODIGO_v1.9.md` — delta exacto de código de la v1.9 sobre la base v1.8.
- `docs/GAME001_README_AUDITORIA_PREVIA.md` — el README anterior de este repositorio, preservado sin cambios.
- `docs/GAME001_BACKUPS_SESIONES_28_31.md` y `docs/GAME001_SESIONES_36_37.md` — histórico previo (sin cambios).
