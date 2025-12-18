import java.io.*;
import java.util.*;
import java.util.regex.*;

public class Main {

    static Map<String, Integer> wordCount = new LinkedHashMap<>();
    static Map<String, Set<String>> synonymsMap = new HashMap<>();

    public static void main(String[] args) throws Exception {

        if (args.length == 0) {
            System.out.println("Commands:");
            System.out.println("index <corpus_dir>");
            System.out.println("lookup <word>");
            System.out.println("synonyms <word>");
            System.out.println("export");
            return;
        }

        switch (args[0]) {

            case "index":
                indexCorpus(args[1]);
                break;

            case "lookup":
                lookupWord(args[1]);
                break;

            case "synonyms":
                loadSynonyms();
                showSynonyms(args[1]);
                break;

            case "export":
                exportFiles();
                break;
        }
    }

    // ------------------ INDEX ------------------
    static void indexCorpus(String dir) throws Exception {
        File folder = new File(dir);

        Pattern pattern = Pattern.compile("[a-zA-Z]+");

        for (File file : folder.listFiles()) {
            BufferedReader br = new BufferedReader(new FileReader(file));
            String line;

            while ((line = br.readLine()) != null) {
                Matcher m = pattern.matcher(line.toLowerCase());
                while (m.find()) {
                    String word = m.group();
                    wordCount.put(word, wordCount.getOrDefault(word, 0) + 1);
                }
            }
            br.close();
        }
        System.out.println("Indexing completed!");
    }

    // ------------------ LOOKUP ------------------
    static void lookupWord(String word) {
        System.out.println(word + " -> " + wordCount.getOrDefault(word, 0));
    }

    // ------------------ SYNONYMS ------------------
    static void loadSynonyms() throws Exception {
        BufferedReader br = new BufferedReader(new FileReader("synonyms.csv"));
        String line;

        while ((line = br.readLine()) != null) {
            String[] parts = line.split(",");
            synonymsMap.putIfAbsent(parts[0], new HashSet<>());
            synonymsMap.putIfAbsent(parts[1], new HashSet<>());

            synonymsMap.get(parts[0]).add(parts[1]);
            synonymsMap.get(parts[1]).add(parts[0]);
        }
        br.close();
    }

    static void showSynonyms(String word) {
        System.out.println("Synonyms of " + word + ": " +
                synonymsMap.getOrDefault(word, new HashSet<>()));
    }

    // ------------------ EXPORT ------------------
    static void exportFiles() throws Exception {

        new File("output").mkdir();

        BufferedWriter dict = new BufferedWriter(
                new FileWriter("output/dictionary.csv"));
        dict.write("word,frequency\n");

        for (String w : wordCount.keySet()) {
            dict.write(w + "," + wordCount.get(w) + "\n");
        }
        dict.close();

        BufferedWriter thes = new BufferedWriter(
                new FileWriter("output/thesaurus.csv"));
        thes.write("word,synonyms\n");

        for (String w : synonymsMap.keySet()) {
            thes.write(w + "," + synonymsMap.get(w) + "\n");
        }
        thes.close();

        BufferedWriter log = new BufferedWriter(
                new FileWriter("output/activity.log", true));
        log.write("Export done\n");
        log.close();

        System.out.println("Files exported!");
    }
}

