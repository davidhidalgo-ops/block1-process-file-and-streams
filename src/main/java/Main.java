import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import java.util.Optional;

public class Main {
    public static void main(String[] args) {
        if (args.length == 0) {
            System.err.println("Error: Debes pasar la ruta del fichero CSV como argumento.");
            return;
        }

        Path path = Path.of(args[0]);
        List<Person> people = new ArrayList<>();
        List<String> allLines;

        try (Stream<String> lines = Files.lines(path)) {
            allLines = lines.toList();
        } catch (IOException e) {
            System.err.println("Error al leer el fichero: " + e.getMessage());
            return;
        }

        int errorCount = 0;

        for (int i = 0; i < allLines.size(); i++) {
            int currentLine = i + 1;
            String line = allLines.get(i);
            try {
                Person person = parseLine(line, currentLine);
                people.add(person);
            } catch (InvalidLineFormatException e) {
                errorCount++;
                System.err.println(e.getMessage() + " -> [" + line + "]");
            }
        }

        System.out.println("\n--- Personas cargadas ---");
        people.forEach(System.out::println);

        System.out.println("\n--- Resumen ---");
        System.out.println("Total de personas cargadas correctamente: " + people.size());
        System.out.println("Total de líneas incorrectas: " + errorCount);

        // --- 2.2.1 Filtrar personas menores de 25 años (excluyendo edad == 0) ---
        System.out.println("\n--- 2.2.1 Menores de 25 años (edad conocida) ---");
        List<Person> under25 = people.stream()
                .filter(p -> p.getAge() > 0 && p.getAge() < 25)
                .toList();
        under25.forEach(System.out::println);

        // --- 2.2.2 Eliminar personas cuyo nombre empieza por "A" ---
        System.out.println("\n--- 2.2.2 Personas cuyo nombre no empieza por 'A' ---");
        people.stream()
                .filter(p -> !p.getName().startsWith("A"))
                .forEach(System.out::println);

        // --- 2.2.3 Buscar la primera persona menor de 25 años en "Madrid" ---
        System.out.println("\n--- 2.2.3 Primera persona menor de 25 años en Madrid ---");
        Optional<Person> firstMadrid = under25.stream()
                .filter(p -> "Madrid".equalsIgnoreCase(p.getTown()))
                .findFirst();
        firstMadrid.ifPresentOrElse(
                System.out::println,
                () -> System.out.println("No se encontró ninguna persona menor de 25 años en Madrid")
        );

        // --- 2.2.4 Buscar la primera persona menor de 25 años en "Barcelona" ---
        System.out.println("\n--- 2.2.4 Primera persona menor de 25 años en Barcelona ---");
        Optional<Person> firstBarcelona = under25.stream()
                .filter(p -> "Barcelona".equalsIgnoreCase(p.getTown()))
                .findFirst();
        firstBarcelona.ifPresentOrElse(
                System.out::println,
                () -> System.out.println("No se encontró ninguna persona menor de 25 años en Barcelona")
        );


    }

    private static Person parseLine(String line, int lineNumber) throws InvalidLineFormatException {
        String[] parts = line.split(":", -1);

        if (parts.length != 3) {
            throw new InvalidLineFormatException(
                    lineNumber,
                    "Faltan delimitadores ':' o hay demasiados campos (se esperan 3 campos separados por ':')."
            );
        }

        String name = parts[0].trim();
        String town = parts[1].trim();
        String ageStr = parts[2].trim();

        if (name.isEmpty()) {
            throw new InvalidLineFormatException(lineNumber, "El campo 'name' es obligatorio y está vacío.");
        }

        int age = 0;
        if (!ageStr.isEmpty()) {
            try {
                age = Integer.parseInt(ageStr);
                if (age < 0) {
                    throw new InvalidLineFormatException(lineNumber, "La edad no puede ser negativa.");
                }
            } catch (NumberFormatException e) {
                throw new InvalidLineFormatException(lineNumber, "La edad '" + ageStr + "' no es un número válido.");
            }
        }

        return new Person(name, town, age);
    }
}