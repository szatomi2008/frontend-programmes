package hu.szatomi.programmes;

import java.io.IOException;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class ProgrammesCLI {

    public static void main(String[] args) throws IOException {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));

        List<Promise> promises = readPromises("programmes.csv");

        System.out.println("1. feladat");
        System.out.println("Beolvasott sorok száma: " + promises.size());

        System.out.println();
        System.out.println("2. feladat");
        Promise longest = promises.stream()
                .max(Comparator.comparingInt(promise -> promise.promiseTitle().length()))
                .orElseThrow();
        System.out.println("Leghosszabb ígéret címe: " + longest.promiseTitle());
        System.out.println("Kategória: " + longest.category());

        System.out.println();
        System.out.println("3. feladat");
        System.out.println("2022-nél újabb programhoz tartozó pártok (csökkenő év szerint):");
        promises.stream()
                .filter(promise -> promise.programmeYear() != null && promise.programmeYear() > 2022)
                .sorted(Comparator.comparing(Promise::programmeYear).reversed())
                .map(promise -> promise.partyName() + " - " + promise.programmeYear())
                .distinct()
                .forEach(System.out::println);

        System.out.println();
        System.out.println("4. feladat");
        List<Promise> social = promises.stream()
                .filter(promise -> promise.category().equals("Szociális"))
                .toList();
        System.out.println("Szociális kategóriájú ígéretek száma: " + social.size());
        Promise chosen = social.get(new Random().nextInt(social.size()));
        System.out.println("Véletlenszerűen választott ígéret:");
        System.out.println("Ígéret: " + chosen.promiseTitle());
        System.out.println("Párt: " + chosen.partyName());
        System.out.println("Program: " + chosen.programmeTitle());

        System.out.println();
        System.out.println("5. feladat");
        double average = averageYear(promises);
        System.out.println(String.format(Locale.US, "Programévek átlaga (üres értékek nélkül): %.2f", average));
        Promise closest = promises.stream()
                .filter(promise -> promise.programmeYear() != null)
                .min(Comparator.comparingDouble(promise -> Math.abs(promise.programmeYear() - average)))
                .orElseThrow();
        System.out.println("Az átlaghoz legközelebbi program:");
        System.out.println("Párt: " + closest.partyName());
        System.out.println("Program: " + closest.programmeTitle());
        System.out.println("Év: " + closest.programmeYear());

        System.out.println();
        System.out.println("6. feladat");
        System.out.println("Kategóriánkénti darabszám (növekvő sorrend):");
        Map<String, Long> perCategory = promises.stream()
                .collect(Collectors.groupingBy(Promise::category, TreeMap::new, Collectors.counting()));
        List<String> lines = new ArrayList<>();
        perCategory.entrySet().stream()
                .sorted(Map.Entry.comparingByValue())
                .forEach(entry -> lines.add(entry.getKey() + "\t" + entry.getValue()));
        System.out.println(String.join(System.lineSeparator(), lines));

        System.out.println();
        System.out.println("7. feladat");
        List<String> partyNames = promises.stream()
                .map(Promise::partyName)
                .distinct()
                .toList();
        try (PrintWriter writer = new PrintWriter("pnevek.txt", StandardCharsets.UTF_8)) {
            for (String name : partyNames) {
                writer.println(name);
            }
        }
        System.out.println("Egyedi pártnevek mentve a pnevek.txt fájlba.");
        System.out.println("Mentett nevek száma: " + partyNames.size());
        partyNames.forEach(System.out::println);
    }

    static List<Promise> readPromises(String fileName) throws IOException {
        List<String> lines = Files.readAllLines(Path.of(fileName), StandardCharsets.UTF_8);
        List<Promise> promises = new ArrayList<>();
        for (String line : lines.subList(1, lines.size())) {
            if (!line.replace(",", "").isBlank()) {
                promises.add(Promise.fromLine(line));
            }
        }
        return promises;
    }

    static double averageYear(List<Promise> promises) {
        return promises.stream()
                .map(Promise::programmeYear)
                .filter(year -> year != null)
                .mapToInt(Integer::intValue)
                .average()
                .orElse(0);
    }
}
