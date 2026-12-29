import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor


public class Person {
    private String name;
    private String town;
    private int age;

    @Override
    public String toString() {
        String ciudad = (town == null || town.isBlank()) ? "unknown" : town;
        String edad = (age == 0) ? "unknown" : String.valueOf(age);
        return "Name: " + name + ". Town: " + ciudad + ". Age: " + edad;
    }
}