# E-069 — AVANCE s38: la cadena de despertar del OS guest FUNCIONA; el bloqueo preciso es el ctx a cero en el switch

Fecha: 2027-01-02 (sesión 38) · Método: 6 experimentos HOST con el harness SELLADO
v0.4.59-wip SIN TOCAR (solo flags de receta por env + budget) — binario de
pre-validación v1.8 (`scripts/bs_host_out/bs_host_test`, 03:46) + receta r5
(dspsem + BOOT_DSP_TASK, idéntica a la APK v1.8).

## Estado de partida (s37)

- La v1.8 en DISPOSITIVO (informe validado 644/646 vs sello r5) llega al IDLE del
  OS guest: pc final 0x80151E08, MSR final 0x9002 (**EE=1** — ¡entregable!),
  callback VI registrado (slot17=0x80166364), 350 IRQs entregadas (si_irq_force),
  0 batches (NORMAL).
- El experimento s37 (100M + BOOT_VI_FLAGS) fue INCONCLUSO: corría sobre la receta
  dspsem SIN BOOT_DSP_TASK → el juego nunca llegó al idle (murió en el spin DSP
  0x801A52D4 con 4 IRQs). Había que repetirlo sobre r5.

## Experimentos (todos en host, r5 base, 1.5M salvo indicación)

| # | Flags | Resultado |
|---|---|---|
| 1 | + BOOT_VI_FLAGS | vi@0x8026B100 vi->0x8 = 0x15→0x1D @691762 (bits de notificación armados). Resto **idéntico al sello** (solo +2 líneas). No despierta por sí solo. |
| 2 | + THREADS+DISPATCH+TRACE | El scan estructural encuentra los 2 hilos: **main th=0x8026A388** (ctx pc=0x80151DD4, state=2, prio=16, sp=0x802AD918) y **alarmas th=0x802AD60C** (ctx pc=0x8015CD74, state=2, prio=0, cola 0x802AD938). El dispatcher host entra al hilo de alarmas y el run muere rc=2 (muro B-7: el cuerpo de alarmas restaura LR=0). LECCIÓN: el dispatcher host no es la vía. |
| 3 | + BOOT_DEC_IRQ + VI_FLAGS (1.5M) | **El guest ARMA el decrementer**: `mtspr DEC=0x000B6031` (pc=0x8014C5B4, bloque 698374) — pero 1.5M bloques no bastan para que expire (necesita ~3M ticks TB). excepciones=0. |
| 4 | idem, budget 20M | **El DEC EXPIRA @1642619** (srr0=0x8014D590: el main estaba ESPERANDO en el path del decrementer). El OS DESPIERTA: 109 excepciones DEC, 230 mtspr (el idle lo re-carga cada ciclo), 1470 IRQs externas, 27.887 cambios MSR. Corre hasta **3.738.480** y muere rc=2: `dispatch fallo pc=0x80000000` — **OSSwitchContext restauró un ctx a CERO** (r13=0x06F267EB basura, todo lo demás 0). Firma idéntica a la lección v0.4.50 (fake retrace). |
| 5 | idem + BOOT_TRACE_STOP | Últimos pcs: `0x8014D568 → 0x80152908 → 0x8014D568 → 0x80151EF0 → 0x80151D08 → 0x8014E4F4 → 0x80151CD0 → (basura)`. La vía del despertar es EXACTAMENTE la diagnósticada en s37: **0x80151D08 y sus 3 vías** — el handler DEC → scheduler → OSSwitchContext (0x80151EF0) → ctx a cero. |
| 6 | idem + ALARM_SCAN + THREAD_TRACE | Línea de hilos: *(0xE4): main (20660) → idle (691560) → **main (692580)** → [creación worker: OSCreateThread r3=0x801A5670 stack=0x81740E9F @702012] → **tercer hilo 0x802584B8 (724919)** → main (809661) → idle (811944, para siempre hasta el STOP). El flag DSP_TASK 1→0 @715842. |

## Diagnóstico preciso (pared E-069 redefinida)

La cadena hardware→OS **FUNCIONA**: DEC expira → excepción 0x900 → handler[8]
0x8014D590 → el OS del juego procesa la alarma → el scheduler (0x80151D08) toma un
hilo → OSSwitchContext (0x80151EF0) restaura **un OSContext A CERO** (SRR0=0 →
pc=0x80000000 → dispatch fail rc=2 a los 3.74M bloques).

El ctx a cero NO es el del main (0x8026A388, ctx pc válido 0x80151DD4) ni el de
alarmas (0x802AD60C, pc 0x8015CD74). Candidatos: el **worker creado @702012**
(entry 0x801A5670, stack 0x81740E9F — el OS del guest lo crea con ctx sembrado)
o el **hilo 0x802584B8** — sospecha principal: el ctx que el scheduler restaura
fue PUESTO A CERO por el camino de excepción del harness (frame en 0xC0/0xD4) o
es un hilo cuyo ctx nunca se sembró (creación por camino interno del OS, caso
alarmas en E-067).

## Siguiente paso (v1.9_s38)

1. Receta v1.9 = r5 + **BOOT_DEC_IRQ=1** + BOOT_VI_FLAGS=1 + budget 20M (el
   despertar completo cabe en ~3.8M; 20M da margen). En host ya está pre-validado
   (exp4/exp5/exp6): el run muere LIMPIO en rc=2 con [STOP] capturado por el
   harness (no es crash nativo de la app).
2. En DISPOSITIVO confirmar los hitos BOOT_DEC_IRQ + la línea de hilos + el
   [STOP] con pc=0x80000000 (determinista).
3. Diagnóstico del ctx a cero (host, lectura pura): dump de los 3 ctx en el
   bloque 3738479 (main/worker/alarmas: th+0x2C8 estado, th+0x198 SRR0) para
   identificar el ctx cero y sembrarlo (E-066 ya tiene el formato del seed del
   OS: ctx+0x198=entry, ctx+0x004=sp, ctx+0x19C=0x9032, ctx+0x084=0x80012020).
4. La solución final (v1.10) sería el seed del ctx cero a nivel efecto
   (equivalente BOOT_DSP_TASK/BOOT_DSP_SEM): cuando el scheduler del guest vaya a
   restaurar un ctx con SRR0=0, sembrarlo con el seed canónico del OS.

## Evidencia

- `e069_exp1_viflags_1.5M_s38.log` … `e069_exp6_scan20M_s38.log` (esta carpeta).
- El run de referencia r5 sin experimentos sigue siendo el sello
  `boot_v18_host.txt` (642/646 vs sello b3e65478).
- Los 6 logs son byte-a-bit comparables entre sí (mismo binario, env distinto).
