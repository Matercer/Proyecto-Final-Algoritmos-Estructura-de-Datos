# Formato de `data/archivos.csv`

Archivo UTF-8 con cabecera:

```csv
id,nombre,tipo,padreId,tamanoBytes
1,MiUnidad,CARPETA,,0
2,Documentos,CARPETA,1,0
3,informe.pdf,ARCHIVO,2,2048
```

- `id`: entero positivo único.
- `nombre`: nombre de carpeta o archivo. Para el dataset inicial, único, evitando duplicados en el índice AVL.
- `tipo`: `CARPETA` o `ARCHIVO`.
- `padreId`: ID de carpeta padre; vacío solo para la raíz.
- `tamanoBytes`: entero no negativo; para carpetas se calcula el tamaño de forma recursiva, no se almacena el total precalculado.

## Validaciones propuestas
- Al menos 50 registros en la carga inicial.
- Padre existente y de tipo `CARPETA` para todo elemento salvo la raíz.
- Sin ciclos ni múltiples raíces.
- ID único y nombre no vacío.
- Guardar los cambios al salir, sin duplicar cabecera ni registros.
