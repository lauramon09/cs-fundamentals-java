# Huffman Compression Tool (Java)
Este repositorio contiene una implementación del **Algoritmo de Huffman**, una técnica de compresión de datos sin pérdida (*lossless*) que utiliza códigos de longitud variable basados en la frecuencia de los caracteres.

## Estructuras de Datos Utilizadas
Para lograr una implementación eficiente, el proyecto hace uso de:
* **Árboles Binarios:** Para la representación de los códigos de prefijo.
* **Colas de Prioridad (Min-Heap):** Utilizadas para la construcción óptima del árbol de Huffman.
* **Tablas de Frecuencia (HashMaps):** Para el análisis previo del cuerpo del texto.

## Funcionalidades
1. **Análisis de Frecuencias:** Escaneo del texto para determinar el peso de cada carácter.
2. **Generación de Árbol:** Construcción dinámica del árbol de codificación.
3. **Compresión:** Transformación de texto plano en una cadena de bits optimizada.
4. **Descompresión:** Reconstrucción exacta del mensaje original mediante el recorrido del árbol.

## Requisitos
* Java JDK 8 o superior.
