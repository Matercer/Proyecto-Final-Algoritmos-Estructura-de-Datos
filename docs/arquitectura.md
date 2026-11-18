# Arquitectura propuesta — Explorador de archivos

## Objetivo
Simular un explorador jerárquico de archivos en Java 17+ con interfaz Swing, un árbol general n-ario (hijo izquierdo–hermano derecho), índice AVL propio y ABB propio para comparación.

## Paquetes
- `model`: datos de archivo y carpeta.
- `structure`: ABB, AVL, n-ario, cola y pila implementados por el equipo.
- `service`: operaciones y reglas del explorador.
- `persistence`: carga y guardado de CSV.
- `ui`: ventanas y paneles Swing.
- `test`: casos de prueba.

## Flujo de datos
`data/archivos.csv` -> `persistence` -> `service` -> `structure` -> `ui`.
Al salir: `service` -> `persistence` -> `data/archivos.csv`.

## Decisiones pendientes
- Qué hacer con nombres iguales en distintas carpetas (AVL exige nombres únicos).
- Política para crear, mover y eliminar carpetas con contenido.
- Convención de tamaño de carpeta y rutas.

## Restricciones
No usar las colecciones Java prohibidas en la rúbrica para sustituir estructuras propias. El recorrido por niveles requiere cola propia y al menos un recorrido iterativo requiere pila propia.
