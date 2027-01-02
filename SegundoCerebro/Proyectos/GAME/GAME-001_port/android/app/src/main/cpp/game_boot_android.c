/* game_boot_android.c — Port-5d (s38): ENTRADA DEL JUEGO REAL en la shell B4.
 *
 * Qué hace (y qué NO inventa):
 *   - Instala con setenv() la RECETA v1.9 (s38): la FRONTERA r5 E-064 sellada
 *     (RESTAURACION_v8 §3: dspsem + BOOT_DSP_TASK = BOOT_REAL_IRQ=1 +
 *     SI_BIT=0x100 + DSP_POLL + AI_TICK/PERIOD=1 + IPL_GLOBALS + DSP_MAIL +
 *     DSP_SEM + DSP_TASK) que el harness desktop ejecutó byte-a-bit (sello
 *     b3e65478…a745, exit 0 a 1.5M bloques — la frontera más lejana sellada).
 *     Es el puente E-064/E-068 conocido: SEM del DSP en efecto + tarea DSP +
 *     IRQs reales VI/SI. Sin ella el boot no pasa del idle.
 *   - Añade los gates PRODUCTOR de vértices (BOOT_GXVERT_DECODE +
 *     BOOT_GXDRAW_COLLECT): E-074 y E-081 verificaron en runs reales 1.5M
 *     exit 0 que estos gates NO perturban el boot (los 2 draws del boot son
 *     flush). Con ellos, cada escritura del juego al puerto FIFO 0xCC008000
 *     alimenta gxfifo → gx_vtx → colector gx_draw, cuyo ring ya consume
 *     vkSubmitGxFrame() en el hilo de render (B-9, vkCmdDraw reales).
 *   - AÑADE los dos flags del experimento E-069 pre-validado en host (s38,
 *     evidencia/E069_AVANCE_s38.md): BOOT_DEC_IRQ=1 (el guest arma el DEC
 *     @698374; al expirar @1642619 el OS del juego DESPIERTA — handler[8]
 *     0x8014D590 → scheduler 0x80151D08 → OSSwitchContext; 109 excepciones,
 *     1470 IRQs, 27887 MSR — la cadena de despertar FUNCIONA) y
 *     BOOT_VI_FLAGS=1 (arma vi->0x8 |= 0xC @0x8026B100 para que las
 *     notificaciones de __VIRetraceHandler no estén gated). El run host
 *     determinista muere LIMPIO en rc=2 @3738480 ([STOP] pc=0x80000000:
 *     OSSwitchContext restaura un ctx A CERO — pared E-069 redefinida; el
 *     harness lo captura y el informe lo muestra; NO es crash nativo).
 *   - Llama a game_boot_main() = el main() ORIGINAL de boot_smoke.c compilado
 *     SIN TOCARLO (-Dmain=game_boot_main): misma carga de DOL, mismas
 *     detecciones de hitos, mismo bucle de 1 bloque por llamada, mismo
 *     resumen final. El budget de bloques llega por argumento (igual que la
 *     CLI desktop) y termina solo: cpu_free() + return (no exit()).
 *
 * HONESTO (v1.8):
 *   - La RAM del guest vive en cpu->ram del harness (calloc de cpu_init);
 *     DESDE v1.8 cpu_init la ADJUNTA a gc::mem (gc_mem_attach_external) y el
 *     render la consume vía gxtb_bind_stage(stage, ram, MEM1_SIZE) — las
 *     texturas leen memoria del juego REAL (puente E-101 HECHO). El velón:
 *     el juego sigue sin emitir draws de vértices (pared E-069: despertar su
 *     hilo principal desde el idle del OS), así que el puente está probado de
 *     inercia (sellos byte-a-bit intactos) pero aún sin efecto visible.
 *   - Los hitos del boot salen por bs_logf → informe + logcat; el progreso
 *     por bloques no se reporta por segundo (el harness no lo imprimía
 *     tampoco; solo hitos y resumen final).
 *
 * Licencia del runtime vendido: GPL-3 (ver src/recomp_host/LICENSE).
 */
/* _GNU_SOURCE ANTES de todo: con -std=c11 estricto, glibc esconde setenv/
 * clock_gettime/flockfile si no se pide POSIX explícitamente. En bionic no
 * hacen falta pero tampoco dañan (la receta de compilación es la misma). */
#ifndef _GNU_SOURCE
#define _GNU_SOURCE 1
#endif
#if defined(__ANDROID__)
#include <android/log.h>
#endif
#include <stdio.h>
#include <stdarg.h>
#include <stdlib.h>
#include <string.h>
#include <time.h>
#include "bs_android_shim.h"

/* FILE* del informe de la shell (main.cpp lo fija con bs_set_sink). */
static FILE* g_bs_sink;

void bs_set_sink(FILE* f) { g_bs_sink = f; }

void bs_logf(const char* fmt, ...) {
  char buf[1024];
  va_list ap;
  va_start(ap, fmt);
  vsnprintf(buf, sizeof(buf), fmt, ap);
  va_end(ap);
#if defined(__ANDROID__)
  __android_log_print(ANDROID_LOG_INFO, "GAME-001-BOOT", "%s", buf);
#else
  fputs(buf, stderr);
#endif
  if (g_bs_sink) {
    /* flockfile: cada bs_logf es atómico frente a shellRep del hilo de render
     * (bionic implementa flockfile recursivo por FILE*).
     * VERBATIM sin prefijo ni \n añadido: boot_smoke imprimía a stdout EXACTO
     * (varios printf llevan \n internos — un prefijo por llamada rompería las
     * líneas 2+ y un \n extra crearía blancos); el informe debe quedar tan
     * fiel al sellado como el sink permita. En logcat el tag GAME-001-BOOT
     * ya aporta el prefijo por línea. */
    flockfile(g_bs_sink);
    fputs(buf, g_bs_sink);
    fflush(g_bs_sink);
    funlockfile(g_bs_sink);
  }
}

/* Receta de la FRONTERA r5 E-064 (RESTAURACION_v8 §3, sello b3e65478…a745,
 * byte-a-bit exit 0 a 1.5M bloques) + gates productor E-074/E-081.
 * v1.7 usaba la receta canónica dspsem-800k (abb3a91d…); v1.8 sube a la
 * frontera sellada MÁS LEJANA conocida: dspsem + BOOT_DSP_TASK (la tarea DSP
 * del juego se completa a nivel de efecto, flag 0x8029A7F5 -> 0 @715841).
 * Orden sin importancia (getenv); los valores SON IMPORTANTES: sin el env
 * LITERAL no hay comportamiento sellado (lección R-H2 de s16). */
static const struct { const char* k; const char* v; } BS_ENV_RECIPE[] = {
  { "BOOT_REAL_IRQ",       "1" },     /* entrega real de IRQs (A3-bis)       */
  { "BOOT_SI_IRQ",         "1" },     /* planificador SI                     */
  { "BOOT_SI_BIT",         "0x100" }, /* bit PI del SI (canónico dspsem)     */
  { "BOOT_DSP_POLL",       "1" },     /* 0xCC005016 bit0=1                   */
  { "BOOT_AI_TICK",        "1" },     /* contador AI 0xCC006C08              */
  { "BOOT_AI_PERIOD",      "1" },     /* cada 1 bloque (canónico dspsem)     */
  { "BOOT_IPL_GLOBALS",    "1" },     /* 0xC8/0xCC/0xF8 relojes retail       */
  { "BOOT_DSP_MAIL",       "1" },     /* el DSP virtual consume el mail      */
  { "BOOT_DSP_SEM",        "1" },     /* puente E-064: post del semáforo     */
  { "BOOT_DSP_TASK",       "1" },     /* v1.8: tarea DSP completada (r5 E-064) */
  { "BOOT_GXVERT_DECODE",  "1" },     /* productor vértices (E-074, implica GXFIFO) */
  { "BOOT_GXDRAW_COLLECT", "1" },     /* colector de draws (E-081)           */
  { "BOOT_DEC_IRQ",        "1" },     /* v1.9 (E-069): excepciones DEC — el OS del juego despierta @1642619 */
  { "BOOT_VI_FLAGS",       "1" },     /* v1.9 (E-069): vi->0x8 |= 0xC — notificaciones VI sin gate */
};

int game_boot_entry(const char* dol_path, unsigned long long max_blocks) {
  size_t i;
  char blk[32];
  char* argv[3];
  static double t0;
  struct timespec ts;
  int rc;

  for (i = 0; i < sizeof(BS_ENV_RECIPE) / sizeof(BS_ENV_RECIPE[0]); ++i)
    setenv(BS_ENV_RECIPE[i].k, BS_ENV_RECIPE[i].v, 1 /* sobreescribe */);

  snprintf(blk, sizeof(blk), "%llu", (unsigned long long)max_blocks);
  argv[0] = (char*)"game001_boot";
  argv[1] = (char*)dol_path;
  argv[2] = blk;

  clock_gettime(CLOCK_MONOTONIC, &ts);
  t0 = (double)ts.tv_sec + (double)ts.tv_nsec * 1e-9;

  rc = game_boot_main(3, argv);

  clock_gettime(CLOCK_MONOTONIC, &ts);
  bs_logf("\n[game-boot] terminado rc=%d duracion=%.1fs (budget %s bloques)\n",
          rc, (double)ts.tv_sec + (double)ts.tv_nsec * 1e-9 - t0, blk);
  return rc;
}
