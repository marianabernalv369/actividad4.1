import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

/**
 * Agenda telefónica basada en HashMap<String,String>
 * Llave = número telefónico, Valor = nombre
 */
public class AddressBook {

    // Atributo solicitado: HashMap que almacena los contactos
    private final Map<String, String> contacts = new HashMap<>();

    // Ruta del archivo CSV
    private final Path filePath;

    public AddressBook(String fileName) {
        this.filePath = Paths.get(fileName);
    }

    /** Cargar contactos desde el archivo CSV (formato: numero,nombre) */
    public void load() throws IOException {
        contacts.clear();
        if (!Files.exists(filePath)) {
            // Si no existe, no es error; se crea al guardar
            return;
        }
        try (BufferedReader br = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                // Partir solo en la PRIMERA coma para permitir comas en el nombre si quisieras
                String[] parts = line.split(",", 2);
                if (parts.length < 2) continue;
                String number = parts[0].trim();
                String name = parts[1].trim();
                if (!number.isEmpty()) {
                    contacts.put(number, name);
                }
            }
        }
    }

    /** Guardar todos los contactos al archivo CSV (ordenados por número para consistencia) */
    public void save() throws IOException {
        // Guardamos en orden (opcional)
        List<String> keys = new ArrayList<>(contacts.keySet());
        Collections.sort(keys);
        try (BufferedWriter bw = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8)) {
            for (String number : keys) {
                String name = contacts.get(number);
                bw.write(number + "," + name);
                bw.newLine();
            }
        }
    }

    /** Mostrar contactos en el formato solicitado */
    public void list() {
        System.out.println("Contactos:");
        if (contacts.isEmpty()) {
            System.out.println("(agenda vacía)");
            return;
        }
        // Imprime ordenado por número
        contacts.keySet().stream().sorted().forEach(number -> {
            String name = contacts.get(number);
            System.out.println(number + " : " + name);
        });
    }

    /** Crear contacto (valida vacío y duplicado) */
    public boolean create(String number, String name) {
        number = number == null ? "" : number.trim();
        name = name == null ? "" : name.trim();

        if (number.isEmpty() || name.isEmpty()) {
            System.out.println("Número y nombre no pueden estar vacíos.");
            return false;
        }
        if (contacts.containsKey(number)) {
            System.out.println("Ya existe un contacto con ese número.");
            return false;
        }
        contacts.put(number, name);
        System.out.println("Contacto guardado: " + number + " : " + name);
        return true;
    }

    /** Borrar contacto por número */
    public boolean delete(String number) {
        if (contacts.remove(number) != null) {
            System.out.println("Contacto eliminado: " + number);
            return true;
        } else {
            System.out.println("No se encontró el número " + number);
            return false;
        }
    }
}
