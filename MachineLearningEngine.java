import java.util.*;

public class MachineLearningEngine {
    private Map<String, ResponsePattern> learnedPatterns;
    private Map<String, Integer> wordFrequency;
    private List<ConversationLog> conversationHistory;
    private double learningRate;

    public MachineLearningEngine() {
        this.learnedPatterns = new HashMap<>();
        this.wordFrequency = new HashMap<>();
        this.conversationHistory = new ArrayList<>();
        this.learningRate = 0.1;
    }

    public void train(Map<String, String> trainingData) {
        System.out.println("Training machine learning model...");
        
        for (Map.Entry<String, String> entry : trainingData.entrySet()) {
            String question = entry.getKey().toLowerCase();
            String answer = entry.getValue();

            // Extract features from question
            List<String> features = extractFeatures(question);

            // Create pattern
            ResponsePattern pattern = new ResponsePattern(features, answer);
            
            // Store pattern with similarity key
            String key = generatePatternKey(features);
            learnedPatterns.put(key, pattern);

            // Update word frequency
            updateWordFrequency(features);
        }

        System.out.println("Training complete. Learned " + learnedPatterns.size() + " patterns.");
    }

    private List<String> extractFeatures(String text) {
        List<String> features = new ArrayList<>();
        String[] words = text.toLowerCase().split("\\s+");
        
        for (String word : words) {
            if (word.length() > 2) { // Ignore very short words
                features.add(word);
            }
        }
        
        return features;
    }

    private String generatePatternKey(List<String> features) {
        // Create a key based on most significant features
        Collections.sort(features);
        return String.join("_", features.subList(0, Math.min(3, features.size())));
    }

    private void updateWordFrequency(List<String> features) {
        for (String feature : features) {
            wordFrequency.put(feature, wordFrequency.getOrDefault(feature, 0) + 1);
        }
    }

    public String generateResponse(String input, Intent intent, List<String> entities) {
        // Extract features from input
        List<String> inputFeatures = extractFeatures(input);

        // Find best matching pattern
        ResponsePattern bestMatch = findBestMatch(inputFeatures);

        String response;
        if (bestMatch != null && bestMatch.getConfidence() > 0.6) {
            response = bestMatch.getResponse();
        } else {
            // Use intent-based response generation
            response = generateIntentBasedResponse(intent, entities, input);
        }

        // Log conversation for future learning
        logConversation(input, response);

        return response;
    }

    private ResponsePattern findBestMatch(List<String> inputFeatures) {
        ResponsePattern bestPattern = null;
        double bestScore = 0.0;

        for (ResponsePattern pattern : learnedPatterns.values()) {
            double score = calculateSimilarity(inputFeatures, pattern.getFeatures());
            if (score > bestScore) {
                bestScore = score;
                bestPattern = pattern;
            }
        }

        if (bestPattern != null) {
            bestPattern.setConfidence(bestScore);
        }

        return bestPattern;
    }

    private double calculateSimilarity(List<String> features1, List<String> features2) {
        Set<String> set1 = new HashSet<>(features1);
        Set<String> set2 = new HashSet<>(features2);

        // Calculate Jaccard similarity
        Set<String> intersection = new HashSet<>(set1);
        intersection.retainAll(set2);

        Set<String> union = new HashSet<>(set1);
        union.addAll(set2);

        return union.isEmpty() ? 0.0 : (double) intersection.size() / union.size();
    }

    private String generateIntentBasedResponse(Intent intent, List<String> entities, String input) {
        switch (intent.getName()) {
            case "GREETING":
                return generateGreeting();
            
            case "FAREWELL":
                return "Goodbye! It was nice talking to you. Have a great day!";
            
            case "THANKS":
                return "You're welcome! I'm happy to help. Is there anything else you'd like to know?";
            
            case "HELP":
                return "I'm here to help! You can ask me about:\n" +
                       "• General knowledge questions\n" +
                       "• Weather information\n" +
                       "• Time and date\n" +
                       "• My capabilities\n" +
                       "Just ask me anything!";
            
            case "WEATHER":
                return "I don't have real-time weather data, but I can help you understand weather concepts. " +
                       "For current weather, I'd recommend checking weather.com or your local weather service.";
            
            case "TIME":
                return "The current time is: " + java.time.LocalTime.now().toString().substring(0, 5) +
                       "\nToday's date is: " + java.time.LocalDate.now().toString();
            
            case "NAME":
                return "I'm an AI Chatbot Assistant, powered by Natural Language Processing and Machine Learning. " +
                       "You can call me AI Bot. I'm here to help answer your questions!";
            
            case "CAPABILITIES":
                return "I can do many things! Here are my main capabilities:\n" +
                       "• Answer frequently asked questions\n" +
                       "• Understand natural language using NLP\n" +
                       "• Learn from conversations using machine learning\n" +
                       "• Provide helpful information on various topics\n" +
                       "• Maintain conversation context\n" +
                       "What would you like to know more about?";
            
            default:
                return generateDefaultResponse(input);
        }
    }

    private String generateGreeting() {
        String[] greetings = {
            "Hello! How can I help you today?",
            "Hi there! What can I do for you?",
            "Greetings! I'm here to assist you.",
            "Hey! Nice to see you. How can I assist?"
        };
        return greetings[new Random().nextInt(greetings.length)];
    }

    private String generateDefaultResponse(String input) {
        // Check if it's a question
        if (input.contains("?")) {
            return "That's an interesting question! While I may not have a specific answer in my knowledge base, " +
                   "I'm continuously learning. Could you rephrase your question or ask something else?";
        } else {
            return "I understand you're saying: \"" + input + "\". " +
                   "I'm still learning about this topic. Can you provide more details or ask a different question?";
        }
    }

    private void logConversation(String input, String response) {
        ConversationLog log = new ConversationLog(input, response, System.currentTimeMillis());
        conversationHistory.add(log);

        // Keep only recent history (last 100 conversations)
        if (conversationHistory.size() > 100) {
            conversationHistory.remove(0);
        }

        // Learn from conversation patterns
        adaptFromConversation(input, response);
    }

    private void adaptFromConversation(String input, String response) {
        // Simple adaptive learning - increase weight of successful patterns
        List<String> features = extractFeatures(input);
        String key = generatePatternKey(features);

        if (!learnedPatterns.containsKey(key)) {
            ResponsePattern newPattern = new ResponsePattern(features, response);
            learnedPatterns.put(key, newPattern);
        }
    }

    public int getTrainedPatternsCount() {
        return learnedPatterns.size();
    }

    public int getConversationHistorySize() {
        return conversationHistory.size();
    }
}

class ResponsePattern {
    private List<String> features;
    private String response;
    private double confidence;
    private int usageCount;

    public ResponsePattern(List<String> features, String response) {
        this.features = features;
        this.response = response;
        this.confidence = 0.0;
        this.usageCount = 0;
    }

    public List<String> getFeatures() {
        return features;
    }

    public String getResponse() {
        usageCount++;
        return response;
    }

    public double getConfidence() {
        return confidence;
    }

    public void setConfidence(double confidence) {
        this.confidence = confidence;
    }

    public int getUsageCount() {
        return usageCount;
    }
}

class ConversationLog {
    private String input;
    private String response;
    private long timestamp;

    public ConversationLog(String input, String response, long timestamp) {
        this.input = input;
        this.response = response;
        this.timestamp = timestamp;
    }

    public String getInput() {
        return input;
    }

    public String getResponse() {
        return response;
    }

    public long getTimestamp() {
        return timestamp;
    }
}
