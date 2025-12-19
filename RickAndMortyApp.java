import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.URI;
import java.time.Duration;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;
import java.util.regex.Pattern;
import java.util.regex.Matcher;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.net.URL;

/**
 * Aplicación GUI para interactuar con la API de Rick y Morty
 * Paradigma: Programación Procedural Pura (Sin OOP - Static Methods Only)
 * Arquitectura: Swing Modular
 */
public class RickAndMortyApp {
    
    // =================== MÓDULO NETWORKING ===================
    // Función atómica: Realizar petición HTTP y retornar JSON como String
    public static String hacerPeticionHttp(String url) {
        try {
            HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
            
            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(10))
                .header("Accept", "application/json")
                .GET()
                .build();
            
            HttpResponse<String> response = client.send(request, 
                HttpResponse.BodyHandlers.ofString());
            
            if (response.statusCode() == 200) {
                return response.body();
            } else {
                return "ERROR: HTTP " + response.statusCode();
            }
        } catch (Exception e) {
            return "ERROR: " + e.getMessage();
        }
    }
    
    // =================== MÓDULO PARSER ===================
    
    // Función atómica: Extraer array de resultados del JSON (Soporta anidamiento)
    public static List<String> extraerArrayResultados(String json) {
        List<String> resultados = new ArrayList<>();
        
        // 1. Localizar el inicio del array "results"
        int indiceResults = json.indexOf("\"results\"");
        if (indiceResults == -1) return resultados;
        
        int inicioArray = json.indexOf("[", indiceResults);
        if (inicioArray == -1) return resultados;
        
        // 2. Iterar sobre el contenido y extraer objetos completos contando llaves
        int llavesAbiertas = 0;
        int inicioObjeto = -1;
        boolean enComillas = false;
        
        for (int i = inicioArray + 1; i < json.length(); i++) {
            char c = json.charAt(i);
            
            // Manejar comillas para ignorar llaves dentro de strings
            if (c == '"' && json.charAt(i - 1) != '\\') {
                enComillas = !enComillas;
                continue;
            }
            
            if (!enComillas) {
                if (c == '{') {
                    if (llavesAbiertas == 0) inicioObjeto = i;
                    llavesAbiertas++;
                } else if (c == '}') {
                    llavesAbiertas--;
                    if (llavesAbiertas == 0 && inicioObjeto != -1) {
                        // Encontramos un objeto completo
                        resultados.add(json.substring(inicioObjeto, i + 1));
                        inicioObjeto = -1;
                    }
                } else if (c == ']' && llavesAbiertas == 0) {
                    // Fin del array results
                    break;
                }
            }
        }
        
        return resultados;
    }

    // Función atómica: Extraer valor de campo (String o Primitivo)
    public static String extraerCampoJson(String json, String campo) {
        // Busca "campo": y captura:
        // 1. "valor" (grupo 1) -> Strings
        // 2. valor (grupo 2) -> Números, null, booleanos
        String patron = "\"" + campo + "\"\\s*:\\s*(?:\"([^\"]*)\"|([^,}\\]\\s]+))";
        Pattern pattern = Pattern.compile(patron);
        Matcher matcher = pattern.matcher(json);
        
        if (matcher.find()) {
            if (matcher.group(1) != null) {
                return matcher.group(1); // Es un string
            } else {
                return matcher.group(2); // Es un número/primitivo
            }
        }
        return "Desconocido";
    }
    
    // Función atómica: Extraer un sub-objeto JSON como String (para origin, location)
    public static String extraerSubObjeto(String json, String campo) {
        String clave = "\"" + campo + "\"";
        int indiceClave = json.indexOf(clave);
        if (indiceClave == -1) return "";
        
        int inicioObjeto = json.indexOf("{", indiceClave);
        if (inicioObjeto == -1) return "";
        
        int llavesAbiertas = 0;
        boolean enComillas = false;
        
        for (int i = inicioObjeto; i < json.length(); i++) {
            char c = json.charAt(i);
            if (c == '"' && json.charAt(i - 1) != '\\') {
                enComillas = !enComillas;
            }
            
            if (!enComillas) {
                if (c == '{') llavesAbiertas++;
                if (c == '}') {
                    llavesAbiertas--;
                    if (llavesAbiertas == 0) {
                        return json.substring(inicioObjeto, i + 1);
                    }
                }
            }
        }
        return "";
    }
    
    // Función atómica: Extraer información específica de un objeto personaje
    public static Map<String, String> extraerInfoPersonaje(String personajeJson) {
        Map<String, String> info = new HashMap<>();
        
        // Campos primitivos
        info.put("id", extraerCampoJson(personajeJson, "id"));
        info.put("name", extraerCampoJson(personajeJson, "name"));
        info.put("status", extraerCampoJson(personajeJson, "status"));
        info.put("species", extraerCampoJson(personajeJson, "species"));
        info.put("gender", extraerCampoJson(personajeJson, "gender"));
        info.put("image", extraerCampoJson(personajeJson, "image"));
        
        // Campos anidados (Objetos)
        String originJson = extraerSubObjeto(personajeJson, "origin");
        String locationJson = extraerSubObjeto(personajeJson, "location");
        
        info.put("origin", extraerCampoJson(originJson, "name"));
        info.put("location", extraerCampoJson(locationJson, "name"));
        
        return info;
    }
    
    // =================== MÓDULO WINDOW_FACTORY ===================
    
    // Función atómica: Crear y configurar la ventana principal
    public static JFrame createMainWindow() {
        JFrame frame = new JFrame("Rick and Morty Explorer");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1000, 800);
        frame.setLayout(new BorderLayout(10, 10));
        frame.setLocationRelativeTo(null); // Centrar en pantalla
        return frame;
    }
    
    // Función atómica: Crear panel contenedor principal
    public static JPanel createMainContainer() {
        JPanel container = new JPanel(new BorderLayout(10, 10));
        container.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        return container;
    }

    // =================== MÓDULO COMPONENT_BUILDER ===================
    
    // Función atómica: Crear panel de búsqueda
    public static JPanel createSearchPanel(JTextField searchField, JButton searchButton) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        panel.setBackground(new Color(240, 240, 240));
        panel.setBorder(BorderFactory.createEtchedBorder());
        
        JLabel label = new JLabel("Buscar Personaje:");
        label.setFont(new Font("Arial", Font.BOLD, 14));
        
        searchField.setPreferredSize(new Dimension(300, 30));
        searchField.setFont(new Font("SansSerif", Font.PLAIN, 14));
        
        searchButton.setPreferredSize(new Dimension(100, 30));
        searchButton.setBackground(new Color(60, 179, 113));
        searchButton.setForeground(Color.WHITE);
        searchButton.setFocusPainted(false);
        searchButton.setFont(new Font("Arial", Font.BOLD, 12));
        
        panel.add(label);
        panel.add(searchField);
        panel.add(searchButton);
        
        return panel;
    }
    
    // Función atómica: Crear panel de resultados (Grid)
    public static JPanel createResultsGrid() {
        JPanel panel = new JPanel(new GridLayout(0, 3, 15, 15)); // 3 columnas, filas dinámicas
        panel.setBackground(Color.WHITE);
        return panel;
    }
    
    // Función atómica: Crear tarjeta individual para un personaje
    public static JPanel createResultCard(Map<String, String> data) {
        JPanel card = new JPanel(new BorderLayout(5, 5));
        card.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 1));
        card.setBackground(new Color(250, 250, 250));
        
        // Imagen (si existe)
        String imageUrl = data.get("image");
        if (imageUrl != null && !imageUrl.equals("Desconocido")) {
            try {
                // Escalado simple de imagen
                ImageIcon originalIcon = new ImageIcon(new URL(imageUrl));
                Image image = originalIcon.getImage().getScaledInstance(150, 150, Image.SCALE_SMOOTH);
                JLabel imageLabel = new JLabel(new ImageIcon(image));
                imageLabel.setHorizontalAlignment(JLabel.CENTER);
                card.add(imageLabel, BorderLayout.CENTER);
            } catch (Exception e) {
                card.add(new JLabel("Sin Imagen", SwingConstants.CENTER), BorderLayout.CENTER);
            }
        }
        
        // Información textual
        JPanel infoPanel = new JPanel(new GridLayout(4, 1, 2, 2));
        infoPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        infoPanel.setBackground(new Color(250, 250, 250));
        
        JLabel nameLabel = new JLabel(data.get("name"));
        nameLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        nameLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        JLabel statusLabel = new JLabel("Status: " + data.get("status"));
        JLabel speciesLabel = new JLabel("Species: " + data.get("species"));
        JLabel genderLabel = new JLabel("Gender: " + data.get("gender"));
        
        // Colorear status
        if ("Alive".equalsIgnoreCase(data.get("status"))) {
            statusLabel.setForeground(new Color(34, 139, 34));
        } else if ("Dead".equalsIgnoreCase(data.get("status"))) {
            statusLabel.setForeground(Color.RED);
        }
        
        infoPanel.add(nameLabel);
        infoPanel.add(statusLabel);
        infoPanel.add(speciesLabel);
        infoPanel.add(genderLabel);
        
        card.add(infoPanel, BorderLayout.SOUTH);
        
        return card;
    }
    
    // Función atómica: Crear loading spinner (Label simple)
    public static JLabel createLoadingSpinner() {
        JLabel loading = new JLabel("Cargando resultados...", SwingConstants.CENTER);
        loading.setFont(new Font("Arial", Font.ITALIC, 16));
        return loading;
    }

    // =================== MÓDULO RENDERER ===================
    
    // Función atómica: Renderizar lista de personajes en el panel
    public static void renderCharacters(JPanel resultsPanel, List<Map<String, String>> characters) {
        resultsPanel.removeAll();
        
        if (characters.isEmpty()) {
            JLabel emptyLabel = new JLabel("No se encontraron resultados.", SwingConstants.CENTER);
            emptyLabel.setFont(new Font("Arial", Font.BOLD, 18));
            // Usar un panel intermedio para centrar el mensaje en el Grid
             JPanel centerPanel = new JPanel(new GridBagLayout());
             centerPanel.add(emptyLabel);
             centerPanel.setBackground(Color.WHITE);
             // Cambiar layout temporalmente para mensaje
             resultsPanel.setLayout(new BorderLayout());
             resultsPanel.add(centerPanel, BorderLayout.CENTER);
        } else {
            // Restaurar GridLayout
            resultsPanel.setLayout(new GridLayout(0, 3, 15, 15));
            
            for (Map<String, String> charData : characters) {
                resultsPanel.add(createResultCard(charData));
            }
        }
        
        resultsPanel.revalidate();
        resultsPanel.repaint();
    }

    // =================== MÓDULO EVENT_DISPATCHER ===================
    
    // Función atómica: Manejar evento de búsqueda (Listener Logic)
    public static void handleSearchEvent(String query, JPanel resultsPanel) {
        // 1. Mostrar estado de carga
        resultsPanel.removeAll();
        resultsPanel.setLayout(new BorderLayout());
        resultsPanel.add(createLoadingSpinner(), BorderLayout.CENTER);
        resultsPanel.revalidate();
        resultsPanel.repaint();
        
        // 2. Ejecutar búsqueda en hilo secundario (Async)
        new Thread(() -> {
            String url;
            if (query == null || query.trim().isEmpty()) {
                url = "https://rickandmortyapi.com/api/character";
            } else {
                url = "https://rickandmortyapi.com/api/character/?name=" + query.trim().replace(" ", "%20");
            }
            
            String jsonResponse = hacerPeticionHttp(url);
            List<Map<String, String>> characters = new ArrayList<>();
            
            if (!jsonResponse.startsWith("ERROR")) {
                List<String> rawResults = extraerArrayResultados(jsonResponse);
                for (String raw : rawResults) {
                    characters.add(extraerInfoPersonaje(raw));
                }
            }
            
            // 3. Actualizar UI en el Hilo de Despacho de Eventos (EDT)
            final List<Map<String, String>> finalResults = characters;
            SwingUtilities.invokeLater(() -> {
                renderCharacters(resultsPanel, finalResults);
            });
            
        }).start();
    }

    // =================== CONTROL_FLOW (MAIN) ===================
    
    public static void main(String[] args) {
        // Orquestación en el hilo de Swing
        SwingUtilities.invokeLater(() -> {
            // 1. Crear ventana y contenedores (Window_Factory)
            JFrame frame = createMainWindow();
            JPanel mainContainer = createMainContainer();
            
            // 2. Crear componentes interactivos (Component_Builder)
            JTextField searchField = new JTextField();
            JButton searchButton = new JButton("Buscar");
            JPanel searchPanel = createSearchPanel(searchField, searchButton);
            
            JPanel resultsGrid = createResultsGrid();
            JScrollPane scrollPane = new JScrollPane(resultsGrid);
            scrollPane.getVerticalScrollBar().setUnitIncrement(16);
            
            // 3. Ensamblar layout
            mainContainer.add(searchPanel, BorderLayout.NORTH);
            mainContainer.add(scrollPane, BorderLayout.CENTER);
            frame.add(mainContainer);
            
            // 4. Configurar eventos (Event_Dispatcher)
            // Evento click botón
            searchButton.addActionListener(e -> {
                handleSearchEvent(searchField.getText(), resultsGrid);
            });
            
            // Evento Enter en text field
            searchField.addActionListener(e -> {
                handleSearchEvent(searchField.getText(), resultsGrid);
            });
            
            // 5. Carga inicial
            handleSearchEvent("", resultsGrid);
            
            // 6. Mostrar
            frame.setVisible(true);
        });
    }
}
