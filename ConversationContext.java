import java.util.*;

public class ConversationContext {
    private List<Message> conversationHistory;
    private Map<String, Object> userProfile;
    private String userName;
    private int messageCount;
    private long conversationStartTime;
    private Map<String, Integer> topicFrequency;

    public ConversationContext() {
        this.conversationHistory = new ArrayList<>();
        this.userProfile = new HashMap<>();
        this.userName = null;
        this.messageCount = 0;
        this.conversationStartTime = System.currentTimeMillis();
        this.topicFrequency = new HashMap<>();
    }

    public void addUserMessage(String message) {
        Message msg = new Message("user", message, System.currentTimeMillis());
        conversationHistory.add(msg);
        messageCount++;

        // Extract and store potential user name
        extractUserName(message);

        // Track topics
        updateTopicFrequency(message);

        // Keep only recent history (last 50 messages)
        if (conversationHistory.size() > 50) {
            conversationHistory.remove(0);
        }
    }

    public void addBotMessage(String message) {
        Message msg = new Message("bot", message, System.currentTimeMillis());
        conversationHistory.add(msg);

        // Keep only recent history
        if (conversationHistory.size() > 50) {
            conversationHistory.remove(0);
        }
    }

    private void extractUserName(String message) {
        // Simple pattern matching for name extraction
        String lowerMessage = message.toLowerCase();
        
        if (lowerMessage.contains("my name is") || lowerMessage.contains("i am") || 
            lowerMessage.contains("i'm") || lowerMessage.contains("call me")) {
            
            String[] words = message.split("\\s+");
            for (int i = 0; i < words.length - 1; i++) {
                if (words[i].equalsIgnoreCase("is") || words[i].equalsIgnoreCase("am") ||
                    words[i].equalsIgnoreCase("i'm") || words[i].equalsIgnoreCase("me")) {
                    
                    String potentialName = words[i + 1].replaceAll("[^a-zA-Z]", "");
                    if (potentialName.length() > 1 && Character.isUpperCase(potentialName.charAt(0))) {
                        userName = potentialName;
                        userProfile.put("name", userName);
                        break;
                    }
                }
            }
        }
    }

    private void updateTopicFrequency(String message) {
        String[] topics = {"technology", "science", "health", "business", "ai", "programming"};
        
        for (String topic : topics) {
            if (message.toLowerCase().contains(topic)) {
                topicFrequency.put(topic, topicFrequency.getOrDefault(topic, 0) + 1);
            }
        }
    }

    public String personalizeResponse(String response) {
        // Add user name if known
        if (userName != null && messageCount % 5 == 0) {
            response = response + " " + userName + "!";
        }

        // Add contextual information for long conversations
        if (messageCount > 20 && messageCount % 10 == 0) {
            response = response + "\n\nBy the way, we've been chatting for a while now. " +
                       "Feel free to take a break if you need one!";
        }

        // Suggest topics based on user interests
        if (messageCount > 5 && messageCount % 15 == 0) {
            String suggestedTopic = getMostFrequentTopic();
            if (suggestedTopic != null) {
                response = response + "\n\nI notice you're interested in " + suggestedTopic + 
                           ". Feel free to ask me more about it!";
            }
        }

        return response;
    }

    private String getMostFrequentTopic() {
        if (topicFrequency.isEmpty()) {
            return null;
        }

        return topicFrequency.entrySet()
                .stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);
    }

    public List<Message> getRecentHistory(int count) {
        int size = conversationHistory.size();
        int start = Math.max(0, size - count);
        return new ArrayList<>(conversationHistory.subList(start, size));
    }

    public String getUserName() {
        return userName;
    }

    public int getMessageCount() {
        return messageCount;
    }

    public long getConversationDuration() {
        return System.currentTimeMillis() - conversationStartTime;
    }

    public Map<String, Integer> getTopicFrequency() {
        return new HashMap<>(topicFrequency);
    }

    public String getConversationSummary() {
        long durationMinutes = getConversationDuration() / (1000 * 60);
        StringBuilder summary = new StringBuilder();

        summary.append("Conversation Summary:\n");
        summary.append("Duration: ").append(durationMinutes).append(" minutes\n");
        summary.append("Messages exchanged: ").append(messageCount).append("\n");

        if (userName != null) {
            summary.append("User name: ").append(userName).append("\n");
        }

        if (!topicFrequency.isEmpty()) {
            summary.append("Topics discussed: ");
            summary.append(String.join(", ", topicFrequency.keySet()));
            summary.append("\n");
        }

        return summary.toString();
    }

    public void reset() {
        conversationHistory.clear();
        userProfile.clear();
        userName = null;
        messageCount = 0;
        conversationStartTime = System.currentTimeMillis();
        topicFrequency.clear();
    }
}

class Message {
    private String sender;
    private String content;
    private long timestamp;

    public Message(String sender, String content, long timestamp) {
        this.sender = sender;
        this.content = content;
        this.timestamp = timestamp;
    }

    public String getSender() {
        return sender;
    }

    public String getContent() {
        return content;
    }

    public long getTimestamp() {
        return timestamp;
    }

    @Override
    public String toString() {
        return sender + ": " + content;
    }
}
