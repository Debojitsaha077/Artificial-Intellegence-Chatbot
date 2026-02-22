import java.util.*;

/**
 * Simple Test Program for the AI Chatbot
 * This demonstrates the chatbot functionality without GUI
 */
public class ChatbotTest {
    public static void main(String[] args) {
        System.out.println("=".repeat(60));
        System.out.println("AI CHATBOT - CONSOLE TEST MODE");
        System.out.println("=".repeat(60));
        System.out.println();

        // Initialize chatbot engine
        ChatbotEngine chatbot = new ChatbotEngine();
        Scanner scanner = new Scanner(System.in);

        System.out.println("Bot: Hello! I'm your AI Assistant. I can help you with");
        System.out.println("     various questions and tasks. How can I assist you today?");
        System.out.println();
        System.out.println("(Type 'exit' or 'quit' to end the conversation)");
        System.out.println("-".repeat(60));
        System.out.println();

        // Conversation loop
        while (true) {
            System.out.print("You: ");
            String userInput = scanner.nextLine().trim();

            // Check for exit command
            if (userInput.equalsIgnoreCase("exit") || 
                userInput.equalsIgnoreCase("quit") ||
                userInput.equalsIgnoreCase("bye")) {
                System.out.println("\nBot: Goodbye! It was nice talking to you. Have a great day!");
                break;
            }

            // Skip empty input
            if (userInput.isEmpty()) {
                continue;
            }

            // Process input and get response
            String response = chatbot.processInput(userInput);
            
            System.out.println("\nBot: " + response);
            System.out.println();
        }

        scanner.close();
        System.out.println("\n" + "=".repeat(60));
        System.out.println("Conversation ended. Thank you for using AI Chatbot!");
        System.out.println("=".repeat(60));
    }
}
