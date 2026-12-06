package campusbot;

import java.util.Scanner;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Entry point for the Campus Help Chatbot.
 * Launches the Swing chat window by default, or interactive terminal mode with "--cli".
 */
public class Main {

    public static void main(String[] args) {
        CampusChatbot chatbot = new CampusChatbot();

        if (args.length > 0 && "--cli".equalsIgnoreCase(args[0])) {
            runCli(chatbot);
            return;
        }

        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Fall back to default Swing Look & Feel if system L&F is unavailable
            }
            ChatWindow window = new ChatWindow(chatbot);
            window.setVisible(true);
        });
    }

    private static void runCli(CampusChatbot chatbot) {
        System.out.println("=== Campus Help Chatbot (CLI Mode) ===");
        System.out.println("Type a question (or 'exit' to quit):");
        try (Scanner scanner = new Scanner(System.in)) {
            while (true) {
                System.out.print("\nYou: ");
                if (!scanner.hasNextLine()) {
                    break;
                }
                String line = scanner.nextLine().trim();
                if ("exit".equalsIgnoreCase(line) || "quit".equalsIgnoreCase(line)) {
                    System.out.println("Bot: Goodbye!");
                    break;
                }
                CampusChatbot.BotReply reply = chatbot.ask(line);
                System.out.println("Bot: " + reply.getAnswer());
                System.out.println("[" + reply.getMatchDetails() + "]");
            }
        }
    }
}
