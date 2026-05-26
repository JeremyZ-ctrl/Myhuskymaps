import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;

import minpq.DoubleMapMinPQ;
import minpq.MinPQ;

/**
 * Display the most commonly-reported WCAG recommendations.
 */
public class ReportAnalyzer {
    public static void main(String[] args) throws IOException {
        File inputFile = new File("data/wcag.tsv");
        Map<String, String> wcagDefinitions = new LinkedHashMap<>();
        try (Scanner scanner = new Scanner(inputFile)) {
            while (scanner.hasNextLine()) {
                String[] line = scanner.nextLine().split("\t", 2);
                String index = "wcag" + line[0].replace(".", "");
                String title = line[1];
                wcagDefinitions.put(index, title);
            }
        }
        Pattern re = Pattern.compile("wcag\\d{3,4}");
        List<String> wcagTags = Files.walk(Paths.get("data/reports"))
                .map(path -> {
                    try {
                        return Files.readString(path);
                    } catch (IOException e) {
                        return "";
                    }
                })
                .flatMap(contents -> re.matcher(contents).results())
                .map(MatchResult::group)
                .toList();
        Map<String, Integer> tags = new HashMap<String, Integer>();
        int maxPriority = 1;
        for(String wcagTag : wcagTags){
            if(!tags.containsKey(wcagTag)){
                tags.put(wcagTag, 1);
            }
            else{
                tags.put(wcagTag, tags.get(wcagTag) + 1);
                if(tags.get(wcagTag) > maxPriority){
                    maxPriority = tags.get(wcagTag);
                }
            }
        }
        
        MinPQ<String> commonTags = new DoubleMapMinPQ<String>();

        for(String tag : tags.keySet()){
            commonTags.add(tag, maxPriority - tags.get(tag));
        }

        for (int i = 0; i < 3; i++) {
            String tag = commonTags.removeMin();
            System.out.println(wcagDefinitions.get(tag));
        }
    }
}