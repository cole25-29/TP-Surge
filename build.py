import zipfile,json,pathlib,subprocess,sys
root=pathlib.Path(__file__).parent
base=root/'tpsurge-1.20.1-2.4.3.jar'
out=root/'build';out.mkdir(exist_ok=True)
subprocess.run(['javac','--release','17','-d',str(out),str(root/'src/LegacyRegen.java')],check=True)
with zipfile.ZipFile(base) as z, zipfile.ZipFile(out/'tpsurge-1.20.1-2.4.4.jar','w',zipfile.ZIP_DEFLATED) as w:
 for n in z.namelist():
  d=z.read(n)
  if n=='META-INF/coremods.json':
   v=json.loads(d);v['tpsurge_legacy_regen']='coremods/legacy_regen.js';d=json.dumps(v).encode()
  if n in ('META-INF/mods.toml','META-INF/MANIFEST.MF'):d=d.replace(b'2.4.3',b'2.4.4')
  w.writestr(n,d)
 w.write(root/'legacy.js','coremods/legacy_regen.js')
 w.write(out/'com/example/tpsurge/LegacyRegen.class','com/example/tpsurge/LegacyRegen.class')
with zipfile.ZipFile(out/'tpsurge-1.20.1-2.4.4.jar') as z:assert z.testzip() is None
