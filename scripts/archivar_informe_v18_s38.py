#!/usr/bin/env python3
# archivar_informe_v18_s38.py — s38: valida el informe v1.8 del dispositivo contra el
# sello host boot_v18_host.txt (frontera r5 E-064) y archiva la evidencia.
import re, hashlib, shutil, os

EV = "/home/z/my-project/download/SegundoCerebro/Proyectos/GAME/GAME-001_port/evidencia"
PASTE = "/home/z/my-project/upload/Pasted Content_1798866644479.txt"
HOST = os.path.join(EV, "boot_v18_host.txt")
DOL_RECOV = "/home/z/my-project/upload/GAME001_dol_recuperado.bin"
DOL_CANON = "/home/z/my-project/download/GAME-001_main_dol_GBP08.bin"

txt = open(PASTE, encoding="utf-8", errors="replace").read()

# 1) Archivar el informe completo del dispositivo (incluye launcher v1.7+v1.8, sesiones v1.7 y v1.8)
dst_informe = os.path.join(EV, "informe_v18_2027-01-02_011023_usuario.txt")
open(dst_informe, "w", encoding="utf-8").write(txt)
print("informe archivado:", dst_informe, len(txt), "B")

# 2) DOL extraído POR EL DISPOSITIVO (recuperado del files.zip del usuario)
d1 = hashlib.sha256(open(DOL_RECOV, "rb").read()).hexdigest()
d2 = hashlib.sha256(open(DOL_CANON, "rb").read()).hexdigest()
dst_dol = os.path.join(EV, "dol_del_dispositivo_v1.8.bin")
shutil.copyfile(DOL_RECOV, dst_dol)
print("DOL dispositivo:", d1, "| canónico:", d2, "| IDENTICO:", d1 == d2)

# 3) Extraer bloque [boot] de la sesión v1.8 del dispositivo
m = re.search(r"NUEVA SESION DE LA SHELL \(v1\.8\)", txt)
if not m:
    raise SystemExit("no hay sesión v1.8 en el informe")
ses = txt[m.start():]
i1 = ses.index("== A3 boot_smoke ==")
i2 = ses.index("[game-boot] terminado")
i2fin = ses.index("\n", i2) if "\n" in ses[i2:] else len(ses)
dev_block = ses[i1:i2fin].rstrip("\n") + "\n"

# 4) Bloque del sello host (mismo rango)
htxt = open(HOST, encoding="utf-8").read()
j1 = htxt.index("== A3 boot_smoke ==")
host_block = htxt[j1:].rstrip("\n") + "\n"

# 5) diff línea a línea
dl = dev_block.splitlines()
hl = host_block.splitlines()
print(f"líneas dispositivo: {len(dl)} · sello host: {len(hl)}")
same = diff = 0
diffs = []
for k in range(max(len(dl), len(hl))):
    a = dl[k] if k < len(dl) else "<ausente en dispositivo>"
    b = hl[k] if k < len(hl) else "<ausente en sello>"
    if a == b:
        same += 1
    else:
        diff += 1
        diffs.append(f"L{k+1}\n  dispositivo: {a}\n  sello host : {b}")

print(f"líneas idénticas: {same} · líneas que difieren: {diff}")
for d in diffs[:40]:
    print(d)

rep = []
rep.append("# Diff boot v1.8 dispositivo vs sello host (frontera r5 E-064, 1.5M bloques)")
rep.append(f"# fuente: informe_v18_2027-01-02_011023_usuario.txt (sesión v1.8, 2027-01-02 05:09:04 UTC)")
rep.append(f"# sello : evidencia/boot_v18_host.txt (host, receta r5 dspsem+BOOT_DSP_TASK)")
rep.append(f"# líneas dispositivo={len(dl)} sello_host={len(hl)} identicas={same} difieren={diff}")
rep.append("")
rep.extend(diffs)
open(os.path.join(EV, "boot_v18_dispositivo_vs_sello_diff.txt"), "w", encoding="utf-8").write("\n".join(rep) + "\n")
print("diff archivado:", os.path.join(EV, "boot_v18_dispositivo_vs_sello_diff.txt"))

# 6) Hitos clave de la sesión v1.8 del dispositivo (verificación explícita)
checks = {
    "BOOT_DSP_TASK completada": "BOOT_DSP_TASK: tarea DSP completada a nivel de efecto (flag 0x8029A7F5 -> 0) #1 (bloque 715841)" in ses,
    "resumen DSP TASK=1": "DSP TASK (BOOT_DSP_TASK): completadas=1 · flag 0x8029A7F5 final=0" in ses,
    "bloques 1500000": "bloques ejecutados : 1500000" in ses,
    "0 dispatch fails": "fallos de dispatch : 0" in ses,
    "IRQs externas 350": "IRQs externas reales: 350" in ses,
    "pushes FIFO GX 958": "pushes FIFO GX     : 958" in ses,
    "SI dones 739": "dones=739" in ses,
    "AI ticks 801528": "ticks contador=801528" in ses,
    "pc final idle 0x80151E08": "pc final           : 0x80151E08" in ses,
    "rc=0": "[game-boot] terminado rc=0" in ses,
    "60 fps sostenidos": "~60 fps" in ses,
    "sin crash": "sin fichero de crash" in txt,
}
for k, v in checks.items():
    print(("OK  " if v else "FALTA"), k)
