import java.util.*;
import java.util.regex.*;

public class ChatbotEngine {
    private NLPProcessor nlpProcessor;
    private MachineLearningEngine mlEngine;
    private KnowledgeBase knowledgeBase;
    private ConversationContext context;

    public ChatbotEngine() {
        this.nlpProcessor = new NLPProcessor();
        this.mlEngine = new MachineLearningEngine();
        this.knowledgeBase = new KnowledgeBase();
        this.context = new ConversationContext();
        
        // Train the bot with initial data
        trainBot();
    }

    private void trainBot() {
        // Train with common questions and responses
        Map<String, String> trainingData = knowledgeBase.getTrainingData();
        mlEngine.train(trainingData);
    }

    public String processInput(String input) {
        // Store conversation context
        context.addUserMessage(input);

        // Step 1: Preprocess input with NLP
        String processedInput = nlpProcessor.preprocess(input);

        // Step 2: Extract intent and entities
        Intent intent = nlpProcessor.extractIntent(processedInput);
        List<String> entities = nlpProcessor.extractEntities(processedInput);

        // Step 3: Generate response using ML or rule-based logic
        String response;
        
        if (intent.getConfidence() > 0.7) {
            // High confidence - use ML-based response
            response = mlEngine.generateResponse(processedInput, intent, entities);
        } else {
            // Lower confidence - use rule-based response
            response = knowledgeBase.getRuleBasedResponse(processedInput);
        }

        // Step 4: Personalize response based on context
        response = context.personalizeResponse(response);

        // Store bot response in context
        context.addBotMessage(response);

        return response;
    }
}

class NLPProcessor {
    private Map<String, List<String>> intentPatterns;
    private StopWordsRemover stopWordsRemover;
    private Stemmer stemmer;

    public NLPProcessor() {
        this.stopWordsRemover = new StopWordsRemover();
        this.stemmer = new Stemmer();
        initializeIntentPatterns();
    }

    private void initializeIntentPatterns() {
        intentPatterns = new HashMap<>();
        
        intentPatterns.put("GREETING", Arrays.asList(
            "hello", "hi", "hey", "greetings", "good morning", "good afternoon", "good evening"
        ));
        
        intentPatterns.put("FAREWELL", Arrays.asList(
            "bye", "goodbye", "see you", "farewell", "take care"
        ));
        
        intentPatterns.put("THANKS", Arrays.asList(
            "thank", "thanks", "appreciate", "grateful"
        ));
        
        intentPatterns.put("HELP", Arrays.asList(
            "help", "assist", "support", "guide", "how to"
        ));
        
        intentPatterns.put("WEATHER", Arrays.asList(
            "weather", "temperature", "forecast", "rain", "sunny", "climate"
        ));
        
        intentPatterns.put("TIME", Arrays.asList(
            "time", "date", "today", "now", "current"
        ));
        
        intentPatterns.put("NAME", Arrays.asList(
            "name", "who are you", "what are you", "your name"
        ));
        
        intentPatterns.put("CAPABILITIES", Arrays.asList(
            "can you", "what can you do", "your capabilities", "features", "abilities"
        ));
    }

    public String preprocess(String input) {
        // Convert to lowercase
        String processed = input.toLowerCase().trim();
        
        // Remove special characters but keep spaces
        processed = processed.replaceAll("[^a-z0-9\\s]", "");
        
        return processed;
    }

    public Intent extractIntent(String input) {
        double maxScore = 0.0;
        String detectedIntent = "UNKNOWN";

        for (Map.Entry<String, List<String>> entry : intentPatterns.entrySet()) {
            String intentName = entry.getKey();
            List<String> patterns = entry.getValue();

            double score = calculateIntentScore(input, patterns);
            if (score > maxScore) {
                maxScore = score;
                detectedIntent = intentName;
            }
        }

        return new Intent(detectedIntent, maxScore);
    }

    private double calculateIntentScore(String input, List<String> patterns) {
        int matches = 0;
        String[] words = input.split("\\s+");

        for (String pattern : patterns) {
            for (String word : words) {
                if (word.contains(pattern) || pattern.contains(word)) {
                    matches++;
                }
            }
        }

        return words.length > 0 ? (double) matches / words.length : 0.0;
    }

    public List<String> extractEntities(String input) {
        List<String> entities = new ArrayList<>();
        
        // Extract numbers
        Pattern numberPattern = Pattern.compile("\\d+");
        Matcher numberMatcher = numberPattern.matcher(input);
        while (numberMatcher.find()) {
            entities.add("NUMBER:" + numberMatcher.group());
        }

        // Extract capitalized words (potential names/places)
        Pattern namePattern = Pattern.compile("\\b[A-Z][a-z]+\\b");
        Matcher nameMatcher = namePattern.matcher(input);
        while (nameMatcher.find()) {
            entities.add("NAME:" + nameMatcher.group());
        }

        return entities;
    }
}

class StopWordsRemover {
    private Set<String> stopWords;

    public StopWordsRemover() {
        stopWords = new HashSet<>(Arrays.asList(
            "a", "an", "the", "is", "are", "was", "were", "be", "been",
            "being", "have", "has", "had", "do", "does", "did", "will",
            "would", "should", "could", "may", "might", "must", "can"
        ));
    }

    public String remove(String text) {
        String[] words = text.split("\\s+");
        StringBuilder result = new StringBuilder();

        for (String word : words) {
            if (!stopWords.contains(word.toLowerCase())) {
                result.append(word).append(" ");
            }
        }

        return result.toString().trim();
    }
}

class Stemmer {
    public String stem(String word) {
        // Simple suffix removal stemming
        if (word.endsWith("ing")) {
            return word.substring(0, word.length() - 3);
        } else if (word.endsWith("ed")) {
            return word.substring(0, word.length() - 2);
        } else if (word.endsWith("ly")) {
            return word.substring(0, word.length() - 2);
        }
        return word;
    }
}

class Intent {
    private String name;
    private double confidence;

    public Intent(String name, double confidence) {
        this.name = name;
        this.confidence = confidence;
    }

    public String getName() {
        return name;
    }

    public double getConfidence() {
        return confidence;
    }
}
