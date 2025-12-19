# Prompts del Proyecto Rick and Morty API Console

Este documento contiene todos los prompts utilizados durante el desarrollo del proyecto de la aplicación de consola en Java para interactuar con la API de Rick and Morty.

---

## Prompt 1: Especificación Inicial del Proyecto

**Rol**: Senior Java Software Architect & Procedural Programming Expert

**Contexto**: Desarrollar una aplicación de consola (CLI) en Java para interactuar con la API de Rick y Morty (https://rickandmortyapi.com/api) bajo un paradigma puramente modular y procedural.

**Restricciones**:
- PROHIBIDO el uso de Programación Orientada a Objetos (OOP)
- Todo el código debe residir en una única clase llamada 'RickAndMortyApp'
- Aplicar el principio de 'Divide y Vencerás'
- No usar mapeo de objetos (ORM/POJO)

**Módulos Funcionales**:
1. Networking: Gestión de peticiones HTTP
2. Parser: Extracción de datos JSON
3. UI_Console: Formateo de salida
4. Control_Flow: Gestión del menú principal

**Entregables**:
1. Código fuente completo
2. Comentarios detallados
3. Guía de ejecución

---

## Prompt 2: Corrección de Resource Leaks

**Rol**: Senior Java Developer & Debugging Expert

**Objetivo**: Analizar y corregir el error de ejecución relacionado con el manejo de flujos de entrada.

**Error Reportado**:
- Excepción: `java.util.NoSuchElementException: No line found`
- Ubicación: `RickAndMortyApp.main(RickAndMortyApp.java:290)`
- Método: `java.util.Scanner.nextLine()`

**Instrucciones**:
- Revisar el código enfocado en la línea 290
- Identificar cierres prematuros de instancias de Scanner
- Verificar inconsistencias entre métodos de lectura
- Proponer solución basada en patrón Singleton o try-with-resources

---

## Prompt 3: Corrección de Errores de Parsing

**Rol**: Senior Java Developer & Debugging Expert

**Problema**: El programa no funciona correctamente, mostrando datos vacíos o incorrectos en la tabla de personajes.

**Síntomas**:
- Columnas ESTADO, ESPECIE, GÉNERO aparecen vacías
- ORIGEN y UBICACIÓN muestran "Desconocido"
- Solo se muestran 2 resultados en lugar de 20

**Instrucción**: Primero soluciona los errores y luego reescribe el código que necesites.

---

## Prompt 4: Implementación de Sistema de Paginación

**Rol**: Expert Backend Developer & API Integration Specialist

**Objetivo**: Implementar un sistema de paginación robusto para acceder a la totalidad de los personajes y no solo a los primeros 20 resultados.

**Contexto**: La API devuelve resultados paginados por defecto. Es necesario leer el objeto "info" para navegar por páginas restantes.

**Requisitos**:
- Extraer campos 'pages' y 'next' del objeto 'info'
- Implementar bucle para iterar través de todas las páginas
- Almacenar eficientemente los objetos en colecciones
- Manejar control de errores en llamadas intermedias

**Instrucciones**:
- Analizar estructura de respuesta de la API
- Proporcionar método 'fetchAllCharacters'
- Mostrar conteo total de personajes
- Optimizar para evitar bloqueos de red

---

## Prompt 5: Generación de Documentación de Prompts

**Rol**: Documentación de Proyecto

**Objetivo**: Generar un documento markdown con todos los prompts utilizados hasta el momento en este proyecto.

**Contexto**: El usuario ha utilizado varios prompts durante el desarrollo y quiere documentarlos para referencia futura.

**Instrucciones**:
- Recopilar todos los prompts utilizados
- Formatear en markdown claro y estructurado
- Incluir roles, contextos, restricciones y entregables
- Mantener orden cronológico

---

## Prompt 6: Migración a GUI Swing

**Rol**: Java GUI Architect (Specialized in Procedural Layouts)

**Objetivo**: Migrar la aplicación de consola a una interfaz gráfica (GUI) usando Java Swing, manteniendo el paradigma procedural estricto.

**Restricciones**:
- **PROHIBIDO** heredar de JFrame o JPanel.
- Todo debe gestionarse con métodos estáticos.
- Flujo de 'Estado Único'.

**Módulos GUI**:
1. **Window_Factory**: Creación de JFrame y contenedores.
2. **Component_Builder**: Creación de componentes (paneles, tarjetas, botones).
3. **Event_Dispatcher**: Manejo de eventos y llamadas asíncronas.
4. **Renderer**: Actualización visual de la interfaz.

**Requisitos**:
- Búsqueda asíncrona (Threads).
- Carga de imágenes.
- Orquestación mediante `SwingUtilities.invokeLater`.

---

## Resumen del Proceso de Desarrollo

El proyecto siguió una evolución iterativa:

1. **Diseño Inicial**: Establecimiento de arquitectura procedural con restricciones OOP
2. **Depuración**: Corrección de fugas de recursos en Scanner
3. **Corrección Lógica**: Reparación del parser JSON para manejar datos anidados
4. **Escalabilidad**: Implementación de paginación para acceso completo a datos
5. **Documentación**: Creación de registro histórico del proceso
6. **Migración GUI**: Transformación a interfaz gráfica Swing manteniendo paradigma procedural

Cada prompt construyó sobre el trabajo anterior, demostrando que es posible mantener una arquitectura limpia y modular sin utilizar clases instanciables ni herencia, incluso para aplicaciones gráficas complejas.
