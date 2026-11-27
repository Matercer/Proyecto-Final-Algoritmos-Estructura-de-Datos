# Interfaz Swing - Explorador AED

## Alcance

- `PanelExplorador`: JTree de carpetas y JTable con los hijos inmediatos. Buscar archivo por nombre exacto en el indice AVL o por coincidencias parciales en el N-ario; crear y eliminar elementos; ruta y tamano recursivo. El explorador es **virtual**, no modifica archivos reales del sistema operativo.
- `PanelArboles`: presenta el arbol ABB o AVL rotado 90 grados, su factor de equilibrio y sus recorridos. El boton de consola llama a las implementaciones originales de los arboles.
- `PanelExperimento`: compara 100, 1 000 y 10 000 claves en dos ordenes con `SwingWorker` para no congelar la interfaz. Grafico de alturas en escala log10(valor+1).
- `VentanaPrincipal`: solo un JFrame; navegacion por pestanas. Guarda cambios al salir y al pulsar el boton de guardado.
- `TemaUI` y `ComponentesUI`: componentes comunes del grupo. No modificados.

## Ejecucion sin Maven

Desde la carpeta que contiene `src/` y `data/`, con JDK 17+:

```powershell
New-Item -ItemType Directory -Force out | Out-Null
$archivos = Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object FullName
javac -encoding UTF-8 -d out $archivos
java -cp out explorador.test.TestLogica
java -cp out explorador.Main
```

> El explorador carga `data/archivos.csv` al iniciarse y lo guarda al pulsar `Guardar CSV` o cerrar si hay cambios. Haga una copia del CSV antes de experimentar con eliminaciones.

## Restricciones de datos

- Los nombres globales deben ser unicos. Esta es la politica actual del servicio y no permite dos archivos/carpetas con el mismo nombre en distintas ubicaciones.
- Los CSV se validan con el esquema `id,nombre,tipo,padreId,tamanoBytes`.
- El indice AVL y ABB contiene **archivos**, no carpetas. La jerarquia N-aria contiene ambos tipos.
- En la tabla el tamano de una carpeta es la suma recursiva de todos sus archivos.
- La representacion Swing no almacena la logica de ABB/AVL. La vista genera instantaneas de solo lectura para mostrar recorridos.
- El boton `Eliminar` sobre una carpeta elimina tambien sus descendientes virtuales.

## Nota de las pruebas

Las pruebas de logica verifican el nucleo de estructuras y CSV. Las pruebas de interfaz deben ejecutarse tambien en un entorno grafico para validar botones, seleccion y mensajes.

## Busqueda por nombre sin extension

1. Si el texto coincide exactamente con una clave, se consulta el indice AVL.
2. Si no coincide, `SistemaExplorador.buscarArchivos(consulta)` recorre la jerarquia N-aria de carpetas y compara nombres de archivos con `contains`, sin distinguir mayusculas/minusculas.
3. Si hay varios resultados, el usuario escoge un archivo de una lista con rutas completas; la interfaz selecciona su carpeta y fila.
4. El AVL mantiene la busqueda exacta O(log n) en un indice equilibrado; la busqueda parcial tiene coste O(N) sobre los nodos del N-ario. No se han modificado los arboles.

## Colores de acciones

- Buscar: azul petroleo.
- Nueva carpeta: verde bosque.
- Nuevo archivo: azul acero.
- Eliminar: rojo oscuro.
- Ver detalles: violeta oscuro.
- Actualizar: pardo.

`ComponentesUI.crearBoton(texto, colorNormal, colorHover)` permite reutilizar la configuracion compartida con colores diferenciados.
