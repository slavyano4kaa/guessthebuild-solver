package guessthebuildsolver;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.MinecraftClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class GuessTheBuildClient implements ClientModInitializer {
    private static final Logger LOGGER = LoggerFactory.getLogger("guessthebuildsolver");
    private static final List<String> wordsEn = new ArrayList<>();
    private static final List<String> wordsRu = new ArrayList<>();
    private static String lastDetectedActionbar = "";
    private static long lastMessageTime = 0;

    @Override
    public void onInitializeClient() {
        LOGGER.info("Initializing Guess the Build Solver by slavyano4kaa...");
        
        try (InputStream is = GuessTheBuildClient.class.getResourceAsStream("/assets/guessthebuildsolver/words.txt")) {
            if (is == null) {
                LOGGER.error("words.txt not found in resources!");
                return;
            }
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                String line;
                Pattern pattern = Pattern.compile("\"([^\"]+)\"");
                while ((line = reader.readLine()) != null) {
                    Matcher matcher = pattern.matcher(line);
                    if (matcher.find()) {
                        wordsEn.add(matcher.group(1));
                    }
                }
            }
            LOGGER.info("Loaded {} English words.", wordsEn.size());
        } catch (Exception e) {
            LOGGER.error("Failed to load English words", e);
        }

        try (InputStream is = GuessTheBuildClient.class.getResourceAsStream("/assets/guessthebuildsolver/words_ru.txt")) {
            if (is == null) {
                LOGGER.error("words_ru.txt not found in resources!");
                return;
            }
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String trimmed = line.trim();
                    if (!trimmed.isEmpty()) {
                        wordsRu.add(trimmed);
                    }
                }
            }
            LOGGER.info("Loaded {} Russian words.", wordsRu.size());
        } catch (Exception e) {
            LOGGER.error("Failed to load Russian words", e);
        }
    }

    public static void handleActionBar(String text) {
        if (text == null || text.trim().isEmpty()) {
            return;
        }

        String cleanedText = text.replaceAll("§[0-9a-fk-or]", "");

        boolean isRussian = cleanedText.toLowerCase().contains("тема");

        String maskSource = cleanedText;
        String lower = cleanedText.toLowerCase();

        if (lower.contains("theme is")) {
            maskSource = cleanedText.substring(lower.indexOf("theme is") + "theme is".length()).trim();
        } else if (lower.contains("theme")) {
            maskSource = cleanedText.substring(lower.indexOf("theme") + "theme".length()).trim();
        } else if (lower.contains("тема")) {
            maskSource = cleanedText.substring(lower.indexOf("тема") + "тема".length()).trim();
        } else if (cleanedText.contains(":")) {
            maskSource = cleanedText.substring(cleanedText.indexOf(":") + 1).trim();
        }

        maskSource = maskSource.replaceAll("^[^a-zA-Zа-яА-Я0-9_#]+", "");

        if (!maskSource.contains("_")) {
            return;
        }

        if (maskSource.equals(lastDetectedActionbar)) {
            return;
        }
        lastDetectedActionbar = maskSource;

        long now = System.currentTimeMillis();
        if (now - lastMessageTime < 500) {
            return;
        }
        lastMessageTime = now;

        String regex = "^" + maskSource.replace("_", "[^ ]") + "$";
        Pattern pattern;
        try {
            pattern = Pattern.compile(regex, Pattern.CASE_INSENSITIVE);
        } catch (Exception e) {
            return;
        }

        List<String> matches = new ArrayList<>();
        List<String> dictionary = isRussian ? wordsRu : wordsEn;

        for (String word : dictionary) {
            if (pattern.matcher(word).matches()) {
                matches.add(word);
            }
        }

        if (!matches.isEmpty()) {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player != null) {
                String prefix = "§8[§9GuessTheBuild Solver§8] ";
                String message;
                if (isRussian) {
                    if (matches.size() > 10) {
                        message = prefix + "§fВариантов: §e" + matches.size() + "§f. Первые 10: §b" 
                                + String.join(", ", matches.subList(0, 10)) + " §7(могут быть неточности)";
                    } else {
                        message = prefix + "§fВозможные варианты: §b" + String.join(", ", matches) 
                                + " §7(могут быть неточности)";
                    }
                } else {
                    if (matches.size() > 10) {
                        message = prefix + "§fOptions: §e" + matches.size() + "§f. First 10: §b" 
                                + String.join(", ", matches.subList(0, 10)) + " §7(there may be inaccuracies)";
                    } else {
                        message = prefix + "§fPossible options: §b" + String.join(", ", matches) 
                                + " §7(there may be inaccuracies)";
                    }
                }
                client.player.sendMessage(net.minecraft.text.Text.literal(message), false);
            }
        }
    }
}
