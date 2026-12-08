# 📱 Recordatorios Contextuales

Aplicación móvil desarrollada en **Android** con **Kotlin** y **Jetpack Compose** para la gestión de recordatorios contextuales con categorías, niveles de prioridad, estados de avance y datos opcionales de ubicación o aviso.

> **Materia:** Programación Mobile — Teclab Instituto Técnico Superior  
> **Actividad:** Actividad 1 (Módulo 1)  
> **Alumno:** Andres Cardoza

---

##  Objetivo del Proyecto

Construir una primera versión funcional y ejecutable en Android que permita modelar recordatorios de manera segura mediante estructuras inmutables de Kotlin, gestionar colecciones de datos simulados y renderizar una interfaz moderna y declarativa con Jetpack Compose.

---

## Características Implementadas

* **Modelado estricto e inmutable (`Models.kt`):**
  * Uso de `sealed classes` para acotar estados y clasificaciones válidas (`Categoria`, `Prioridad`, `EstadoRecordatorio` y `EstadoAplicacion`).
  * Definición de `data classes` (`Recordatorio` y `Ubicacion`) con soporte para propiedades opcionales anulables (`fechaVencimiento`, `ubicacion`, `aviso`).
* **Gestión de datos y colecciones (`ReminderData.kt`):**
  * `List<Recordatorio>`: Almacenamiento ordenado de los recordatorios simulados.
  * `Set<Categoria>`: Extracción de categorías únicas sin duplicados.
  * `Map<Categoria, Pair<String, Color>>`: Asociación de cada categoría con su etiqueta textual y color identificatorio.
  * Funciones de filtrado (`porEstado`, `porPrioridad`, `pendientes`).
* **Interfaz de usuario declarativa (`MainActivity.kt`):**
  * Construida íntegramente con **Jetpack Compose** y **Material 3**.
  * Tarjetas superiores de resumen dinámico (*Total* y *Pendientes*).
  * Lista desplazable (`LazyColumn`) con tarjetas personalizadas (`RecordatorioCard`) y etiquetas visuales (`Etiqueta`).

