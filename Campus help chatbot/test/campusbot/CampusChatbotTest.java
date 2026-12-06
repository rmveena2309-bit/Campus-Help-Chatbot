package campusbot;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Self-contained unit test suite for Campus Help Chatbot (zero external test jars required).
 */
public class CampusChatbotTest {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) throws IOException {
        testExactMatches();
        testFuzzySpellingMatches();
        testNoFalsePositives();
        testUnansweredQuestionLogging();
        testLevenshteinDistance();

        System.out.println("\nSummary: " + passed + " passed, " + failed + " failed.");
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void testExactMatches() throws IOException {
        CampusChatbot bot = createTestBot();

        CampusChatbot.BotReply lib = bot.ask("What are the library timings?");
        check("Exact library match answered", lib.isAnswered() && !lib.isFuzzyMatched());
        check("Exact library answer content", lib.getAnswer().contains("Central Library Timings"));

        CampusChatbot.BotReply exam = bot.ask("When are the exam dates?");
        check("Exact exam match answered", exam.isAnswered() && !exam.isFuzzyMatched());
        check("Exact exam answer content", exam.getAnswer().contains("Mid-Semester Exams"));

        CampusChatbot.BotReply canteen = bot.ask("Show canteen menu");
        check("Exact canteen match answered", canteen.isAnswered() && !canteen.isFuzzyMatched());
        check("Exact canteen answer content", canteen.getAnswer().contains("Campus Canteen Menu"));

        CampusChatbot.BotReply contact = bot.ask("Who to contact for fees?");
        check("Exact contact match answered", contact.isAnswered() && !contact.isFuzzyMatched());
        check("Exact contact answer content", contact.getAnswer().contains("Who to Contact"));

        CampusChatbot.BotReply hallTicket = bot.ask("Where do I get my hall ticket?");
        check("Bigram hall ticket match", hallTicket.isAnswered() && hallTicket.getAnswer().contains("Exam Schedule"));

        CampusChatbot.BotReply aiDiff = bot.ask("How do you differ from AI?");
        check("AI difference topic match", aiDiff.isAnswered() && aiDiff.getAnswer().contains("Real AI"));

        CampusChatbot.BotReply greetingPlusQuery = bot.ask("Hi, when does the libary open?");
        check("Domain topic wins over greeting", greetingPlusQuery.isAnswered() && greetingPlusQuery.getAnswer().contains("Central Library Timings"));
    }

    private static void testFuzzySpellingMatches() throws IOException {
        CampusChatbot bot = createTestBot();

        CampusChatbot.BotReply libary = bot.ask("When does the libary open?");
        check("Fuzzy 'libary' answered", libary.isAnswered() && libary.isFuzzyMatched());
        check("Fuzzy 'libary' -> library", libary.getAnswer().contains("Central Library Timings"));

        CampusChatbot.BotReply cantene = bot.ask("What is on the cantene menu?");
        check("Fuzzy 'cantene' -> canteen", cantene.isAnswered() && cantene.getAnswer().contains("Campus Canteen Menu"));

        CampusChatbot.BotReply exmas = bot.ask("Tell me the exmas schedule");
        check("Fuzzy 'exmas' -> exams", exmas.isAnswered() && exmas.getAnswer().contains("Exam Schedule"));

        CampusChatbot.BotReply hostl = bot.ask("What is the hostl curfew?");
        check("Fuzzy 'hostl' -> hostel", hostl.isAnswered() && hostl.isFuzzyMatched());
        check("Fuzzy 'hostl' content", hostl.getAnswer().contains("Hostel Information"));

        CampusChatbot.BotReply scholrship = bot.ask("How to apply for scholrship?");
        check("Fuzzy 'scholrship' -> scholarship", scholrship.isAnswered() && scholrship.isFuzzyMatched());
        check("Fuzzy 'scholrship' content", scholrship.getAnswer().contains("Scholarships & Financial Aid"));
    }

    private static void testNoFalsePositives() throws IOException {
        CampusChatbot bot = createTestBot();

        CampusChatbot.BotReply unknown = bot.ask("Can you predict tomorrow's stock market?");
        check("Unrelated question not answered", !unknown.isAnswered());

        CampusChatbot.BotReply empty = bot.ask("   ");
        check("Blank input handled gracefully", !empty.isAnswered());
    }

    private static void testUnansweredQuestionLogging() throws IOException {
        Path tempLog = Files.createTempFile("unanswered_test_", ".log");
        Files.deleteIfExists(tempLog);
        try {
            UnansweredLogger logger = new UnansweredLogger(tempLog);
            CampusChatbot bot = new CampusChatbot(new KnowledgeBase(), new FuzzyMatcher(), logger);

            CampusChatbot.BotReply reply = bot.ask("Where is the swimming pool?");
            check("Swimming pool is unanswered", !reply.isAnswered());

            List<String> lines = logger.readAll();
            check("One entry logged", lines.size() == 1);
            check("Logged entry contains question", lines.get(0).contains("Where is the swimming pool?"));
        } finally {
            Files.deleteIfExists(tempLog);
        }
    }

    private static void testLevenshteinDistance() {
        check("Distance libary vs library == 1", FuzzyMatcher.levenshteinDistance("libary", "library") == 1);
        check("Distance canteen vs cantene == 2", FuzzyMatcher.levenshteinDistance("canteen", "cantene") == 2);
        check("Distance same word == 0", FuzzyMatcher.levenshteinDistance("exams", "exams") == 0);
    }

    private static CampusChatbot createTestBot() throws IOException {
        Path tempLog = Files.createTempFile("campus_bot_test_", ".log");
        tempLog.toFile().deleteOnExit();
        return new CampusChatbot(new KnowledgeBase(), new FuzzyMatcher(), new UnansweredLogger(tempLog));
    }

    private static void check(String name, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("[PASS] " + name);
        } else {
            failed++;
            System.err.println("[FAIL] " + name);
        }
    }
}
