# Rick and Morty API Explorer - Java Swing GUI

Aplicación de escritorio en Java Swing para interactuar con la API de Rick and Morty (https://rickandmortyapi.com/api), desarrollada bajo un paradigma **puramente procedural** (sin herencia de componentes UI).

## Características

- **Paradigma Procedural Estricto**: No se heredan clases de Swing (`extends JFrame` prohibido). Todo se maneja mediante métodos estáticos.
- **Interfaz Gráfica Modular**: Construcción de UI separada en fábricas y constructores de componentes.
- **Asincronía Manual**: Uso de `Thread` y `SwingUtilities.invokeLater` para evitar congelar la interfaz.
- **Visualización Rica**: Carga de imágenes de personajes directamente desde URLs.
- **Manejo JSON Artesanal**: Sin librerías externas (Jackson/Gson), parser propio basado en Strings y Regex.

## Módulos Implementados

### 1. Networking (Backend)
- `hacerPeticionHttp()`: Cliente HTTP agnóstico.
- `extraerArrayResultados()`, `extraerInfoPersonaje()`: Parser JSON artesanal.

### 2. Window_Factory (GUI Core)
- `createMainWindow()`: Configura el JFrame principal.
- `createMainContainer()`: Establece el layout base.

### 3. Component_Builder (GUI Components)
- `createSearchPanel()`: Construye la barra de búsqueda.
- `createResultCard()`: Genera tarjetas visuales con imagen, nombre y estado coloreado.
- `createResultsGrid()`: Gestiona la rejilla de resultados.

### 4. Event_Dispatcher & Renderer (Logic)
- `handleSearchEvent()`: Gestiona la lógica de búsqueda en hilos secundarios.
- `renderCharacters()`: Actualiza dinámicamente el panel de resultados.

## Requisitos

- Java 11 o superior.
- Conexión a internet (para API e imágenes).

## Compilación y Ejecución

```bash
# Compilar
javac RickAndMortyApp.java

# Ejecutar
java RickAndMortyApp
```

## Uso

1. La aplicación abrirá una ventana.
2. Escribe un nombre en la barra de búsqueda (o deja vacío para ver todos).
3. Presiona "Buscar" o Enter.
4. Los resultados aparecerán como tarjetas con imágenes.

## Arquitectura Procedural en GUI

A diferencia de las aplicaciones Swing tradicionales, aquí no hay objetos de estado persistente en clases (como `this.button`). El estado fluye a través de los argumentos de los métodos:

```java
// Ejemplo de flujo sin estado de objeto
JPanel panel = createPanel();
configurarEventos(panel); // Pasamos la referencia explícitamente
```

Esto demuestra que el principio de "Divide y Vencerás" es aplicable incluso en entornos orientados a eventos.
