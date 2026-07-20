\# 🧩 WordMatchMamalon 



\*\*WordMatchMamalon\*\* es una aplicación nativa para Android diseñada para hacer el aprendizaje y repaso de vocabulario (inglés/español) de manera ágil, dinámica e interactiva. 



El proyecto permite a los usuarios cargar sus propios archivos de texto (`.txt`) con pares de palabras, generando rondas de emparejamiento aleatorias para poner a prueba la memoria y velocidad de respuesta.



\---



\## 🚀 Características Principales



\* 📂 \*\*Carga Dinámica de Vocabulario:\*\* Soporte para archivos `.txt` locales mediante el explorador de archivos nativo de Android.

\* 🎲 \*\*Algoritmo Aleatorio e Impredecible:\*\* Barajado automático de términos de todo el archivo para garantizar que ninguna ronda sea igual a la anterior y evitar repeticiones dentro del mismo juego.

\* ⏱️ \*\*Cronómetro y Estadísticas en Tiempo Real:\*\* Seguimiento interactivo del tiempo transcurrido, aciertos y errores cometidos.

\* 🎨 \*\*Interfaz Dinámica e Intuitiva:\*\* Adaptación automática de botones y tipografías para garantizar que el texto siempre sea legible sin importar la longitud de las palabras.

\* 🏆 \*\*Resumen al Finalizar:\*\* Ventana de felicitaciones con el tiempo total acumulado y marcador al completar todo el listado de palabras.



\---



\## 🛠️ Tecnologías Utilizadas



\* \*\*Lenguaje:\*\* Kotlin

\* \*\*UI/Layouts:\*\* Android XML (Material Design \& View System)

\* \*\*Arquitectura/Componentes:\*\*

&#x20; \* Activity \& View Management

&#x20; \* Storage Access Framework (SAF / Storage Uri) para lectura segura de archivos.

&#x20; \* Layouts adaptativos (LinearLayout \& ScrollView dinámicos).



\---



\## 📋 Estructura del Archivo de Vocabulario (`.txt`)



Para que la aplicación procese correctamente el vocabulario, el archivo de texto plano debe seguir la estructura `PalabraIngles - PalabraEspanol` por cada línea.



\*\*Ejemplo de `listaVerbos.txt`:\*\*

```text

go - ir

run - correr

eat - comer

sleep - dormir

write - escribir

read - leer





