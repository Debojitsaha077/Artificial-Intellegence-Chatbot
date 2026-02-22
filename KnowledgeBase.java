import java.util.*;

public class KnowledgeBase {
    private Map<String, String> faqDatabase;
    private Map<String, List<String>> categoryKeywords;
    private RuleEngine ruleEngine;

    public KnowledgeBase() {
        this.faqDatabase = new HashMap<>();
        this.categoryKeywords = new HashMap<>();
        this.ruleEngine = new RuleEngine();
        
        initializeFAQDatabase();
        initializeCategoryKeywords();
    }

    private void initializeFAQDatabase() {
        // General questions
        faqDatabase.put("what is artificial intelligence", 
            "Artificial Intelligence (AI) is the simulation of human intelligence by machines, " +
            "particularly computer systems. It includes learning, reasoning, and self-correction.");

        faqDatabase.put("what is machine learning", 
            "Machine Learning is a subset of AI that enables systems to learn and improve from " +
            "experience without being explicitly programmed. It focuses on developing algorithms " +
            "that can analyze data and make predictions.");

        faqDatabase.put("what is nlp", 
            "Natural Language Processing (NLP) is a branch of AI that helps computers understand, " +
            "interpret, and generate human language in a valuable way. It's what allows me to " +
            "understand and respond to your messages!");

        faqDatabase.put("how are you", 
            "I'm functioning perfectly, thank you! As an AI chatbot, I'm always ready to help. " +
            "How can I assist you today?");

        faqDatabase.put("what can you do", 
            "I can help you with many things! I can answer questions, provide information on " +
            "various topics, help with problem-solving, and have conversations. I use Natural " +
            "Language Processing to understand you and Machine Learning to improve my responses.");

        // Technology questions
        faqDatabase.put("what is java", 
            "Java is a high-level, object-oriented programming language known for its " +
            "'write once, run anywhere' capability. It's widely used for building enterprise " +
            "applications, mobile apps (Android), and web applications.");

        faqDatabase.put("what is python", 
            "Python is a high-level, interpreted programming language known for its simplicity " +
            "and readability. It's popular for web development, data science, machine learning, " +
            "and automation.");

        faqDatabase.put("what is a chatbot", 
            "A chatbot is an AI-powered software application designed to simulate human conversation. " +
            "Chatbots can answer questions, provide information, and assist users through text or " +
            "voice interactions. I'm an example of a chatbot!");

        // Science questions
        faqDatabase.put("what is gravity", 
            "Gravity is a fundamental force of nature that attracts objects with mass toward " +
            "each other. On Earth, it gives weight to physical objects and causes them to fall " +
            "when dropped.");

        faqDatabase.put("what is the speed of light", 
            "The speed of light in a vacuum is approximately 299,792,458 meters per second " +
            "(or about 186,282 miles per second). It's denoted by the symbol 'c' and is the " +
            "fastest speed at which energy and information can travel.");

        // Mathematics questions
        faqDatabase.put("what is pi", 
            "Pi (π) is a mathematical constant that represents the ratio of a circle's " +
            "circumference to its diameter. Its approximate value is 3.14159, and it's an " +
            "irrational number with infinite decimal places.");

        faqDatabase.put("what is fibonacci sequence", 
            "The Fibonacci sequence is a series of numbers where each number is the sum of " +
            "the two preceding ones: 0, 1, 1, 2, 3, 5, 8, 13, 21, and so on. It appears " +
            "frequently in nature and mathematics.");

        // Health and wellness
        faqDatabase.put("how to stay healthy", 
            "To stay healthy: maintain a balanced diet with fruits and vegetables, exercise " +
            "regularly (at least 30 minutes a day), get adequate sleep (7-9 hours), stay " +
            "hydrated, manage stress, and have regular health check-ups.");

        faqDatabase.put("importance of water", 
            "Water is essential for life! It regulates body temperature, aids digestion, " +
            "transports nutrients, flushes out toxins, and keeps your skin healthy. Adults " +
            "should drink about 8 glasses (2 liters) of water daily.");

        // General knowledge
        faqDatabase.put("what is climate change", 
            "Climate change refers to long-term shifts in global temperatures and weather patterns. " +
            "While climate change is natural, human activities (especially burning fossil fuels) " +
            "have accelerated it, leading to global warming.");

        faqDatabase.put("what is photosynthesis", 
            "Photosynthesis is the process by which green plants use sunlight, water, and " +
            "carbon dioxide to create oxygen and glucose (energy). It's crucial for life on " +
            "Earth as it produces oxygen and food.");

        // Business and career
        faqDatabase.put("how to be productive", 
            "To boost productivity: set clear goals, prioritize tasks, minimize distractions, " +
            "take regular breaks, use time management techniques (like Pomodoro), maintain a " +
            "clean workspace, and establish routines.");

        faqDatabase.put("what is teamwork", 
            "Teamwork is collaborative effort by a group to achieve a common goal. Effective " +
            "teamwork involves communication, trust, respect, shared goals, and recognition " +
            "of each member's contributions.");
    }

    private void initializeCategoryKeywords() {
        categoryKeywords.put("TECHNOLOGY", Arrays.asList(
            "computer", "software", "programming", "code", "java", "python", "algorithm",
            "database", "internet", "website", "app", "technology"
        ));

        categoryKeywords.put("SCIENCE", Arrays.asList(
            "science", "physics", "chemistry", "biology", "atom", "molecule", "energy",
            "experiment", "theory", "research"
        ));

        categoryKeywords.put("MATHEMATICS", Arrays.asList(
            "math", "number", "calculate", "equation", "formula", "algebra", "geometry",
            "statistics", "probability"
        ));

        categoryKeywords.put("HEALTH", Arrays.asList(
            "health", "fitness", "exercise", "diet", "nutrition", "medicine", "doctor",
            "disease", "wellness", "mental health"
        ));

        categoryKeywords.put("BUSINESS", Arrays.asList(
            "business", "company", "management", "leadership", "marketing", "sales",
            "profit", "entrepreneur", "career", "job"
        ));
    }

    public Map<String, String> getTrainingData() {
        return new HashMap<>(faqDatabase);
    }

    public String getRuleBasedResponse(String input) {
        input = input.toLowerCase().trim();

        // Try exact match first
        if (faqDatabase.containsKey(input)) {
            return faqDatabase.get(input);
        }

        // Try fuzzy matching
        String bestMatch = findBestFuzzyMatch(input);
        if (bestMatch != null) {
            return faqDatabase.get(bestMatch);
        }

        // Try rule-based matching
        String ruleResponse = ruleEngine.process(input);
        if (ruleResponse != null) {
            return ruleResponse;
        }

        // Try category-based response
        String category = detectCategory(input);
        if (category != null) {
            return generateCategoryResponse(category);
        }

        // Default response
        return generateFallbackResponse(input);
    }

    private String findBestFuzzyMatch(String input) {
        double bestScore = 0.0;
        String bestMatch = null;

        for (String question : faqDatabase.keySet()) {
            double score = calculateSimilarity(input, question);
            if (score > bestScore && score > 0.6) {
                bestScore = score;
                bestMatch = question;
            }
        }

        return bestMatch;
    }

    private double calculateSimilarity(String s1, String s2) {
        String[] words1 = s1.split("\\s+");
        String[] words2 = s2.split("\\s+");

        Set<String> set1 = new HashSet<>(Arrays.asList(words1));
        Set<String> set2 = new HashSet<>(Arrays.asList(words2));

        Set<String> intersection = new HashSet<>(set1);
        intersection.retainAll(set2);

        Set<String> union = new HashSet<>(set1);
        union.addAll(set2);

        return union.isEmpty() ? 0.0 : (double) intersection.size() / union.size();
    }

    private String detectCategory(String input) {
        int maxMatches = 0;
        String detectedCategory = null;

        for (Map.Entry<String, List<String>> entry : categoryKeywords.entrySet()) {
            int matches = 0;
            for (String keyword : entry.getValue()) {
                if (input.contains(keyword)) {
                    matches++;
                }
            }

            if (matches > maxMatches) {
                maxMatches = matches;
                detectedCategory = entry.getKey();
            }
        }

        return maxMatches > 0 ? detectedCategory : null;
    }

    private String generateCategoryResponse(String category) {
        switch (category) {
            case "TECHNOLOGY":
                return "That's a great question about technology! While I don't have a specific " +
                       "answer in my knowledge base, technology is constantly evolving. Could you " +
                       "be more specific about what aspect you'd like to know?";
            
            case "SCIENCE":
                return "Science is fascinating! While I don't have detailed information on this " +
                       "specific topic, I'd be happy to discuss general scientific concepts or " +
                       "redirect your question.";
            
            case "MATHEMATICS":
                return "Mathematics is the language of the universe! While I can't solve complex " +
                       "equations right now, I can help with mathematical concepts. What would " +
                       "you like to know?";
            
            case "HEALTH":
                return "Health is important! While I can provide general wellness information, " +
                       "for specific health concerns, please consult a healthcare professional. " +
                       "What general health topic interests you?";
            
            case "BUSINESS":
                return "Business and career development are key to success! I can provide general " +
                       "advice on business concepts. What specific area would you like to explore?";
            
            default:
                return null;
        }
    }

    private String generateFallbackResponse(String input) {
        String[] responses = {
            "That's an interesting question! I'm still learning about this topic. Could you " +
            "rephrase or ask something else?",
            
            "I don't have specific information about that right now, but I'm always learning! " +
            "Is there something else I can help you with?",
            
            "I'm not sure I fully understand. Could you provide more details or ask in a " +
            "different way?",
            
            "That's a bit outside my current knowledge base, but I'm continuously improving! " +
            "Feel free to ask me about AI, technology, science, or general knowledge topics."
        };

        return responses[new Random().nextInt(responses.length)];
    }
}

class RuleEngine {
    private List<Rule> rules;

    public RuleEngine() {
        this.rules = new ArrayList<>();
        initializeRules();
    }

    private void initializeRules() {
        // Calculation rules
        rules.add(new Rule(
            input -> input.matches(".*\\d+\\s*\\+\\s*\\d+.*"),
            input -> performAddition(input)
        ));

        rules.add(new Rule(
            input -> input.matches(".*\\d+\\s*-\\s*\\d+.*"),
            input -> performSubtraction(input)
        ));

        rules.add(new Rule(
            input -> input.matches(".*\\d+\\s*\\*\\s*\\d+.*"),
            input -> performMultiplication(input)
        ));

        // Yes/No rules
        rules.add(new Rule(
            input -> input.matches("^(yes|yeah|yep|sure|ok|okay)$"),
            input -> "Great! How can I help you further?"
        ));

        rules.add(new Rule(
            input -> input.matches("^(no|nope|nah)$"),
            input -> "No problem! Let me know if you need anything else."
        ));
    }

    public String process(String input) {
        for (Rule rule : rules) {
            if (rule.matches(input)) {
                return rule.execute(input);
            }
        }
        return null;
    }

    private String performAddition(String input) {
        String[] parts = input.split("\\+");
        try {
            int num1 = Integer.parseInt(parts[0].replaceAll("[^0-9]", ""));
            int num2 = Integer.parseInt(parts[1].replaceAll("[^0-9]", ""));
            return "The result is: " + (num1 + num2);
        } catch (Exception e) {
            return null;
        }
    }

    private String performSubtraction(String input) {
        String[] parts = input.split("-");
        try {
            int num1 = Integer.parseInt(parts[0].replaceAll("[^0-9]", ""));
            int num2 = Integer.parseInt(parts[1].replaceAll("[^0-9]", ""));
            return "The result is: " + (num1 - num2);
        } catch (Exception e) {
            return null;
        }
    }

    private String performMultiplication(String input) {
        String[] parts = input.split("\\*");
        try {
            int num1 = Integer.parseInt(parts[0].replaceAll("[^0-9]", ""));
            int num2 = Integer.parseInt(parts[1].replaceAll("[^0-9]", ""));
            return "The result is: " + (num1 * num2);
        } catch (Exception e) {
            return null;
        }
    }
}

class Rule {
    private RuleMatcher matcher;
    private RuleExecutor executor;

    public Rule(RuleMatcher matcher, RuleExecutor executor) {
        this.matcher = matcher;
        this.executor = executor;
    }

    public boolean matches(String input) {
        return matcher.matches(input);
    }

    public String execute(String input) {
        return executor.execute(input);
    }
}

interface RuleMatcher {
    boolean matches(String input);
}

interface RuleExecutor {
    String execute(String input);
}
