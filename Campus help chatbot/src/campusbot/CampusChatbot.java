package campusbot;

/**
 * Coordinates the KnowledgeBase, FuzzyMatcher, and UnansweredLogger to produce
 * structured replies for the GUI or CLI.
 */
public class CampusChatbot {

    /**
     * Response object containing the reply text and diagnostic metadata about how it was matched.
     */
    public static class BotReply {
        private final String answer;
        private final boolean answered;
        private final boolean fuzzyMatched;
        private final String matchDetails;

        public BotReply(String answer, boolean answered, boolean fuzzyMatched, String matchDetails) {
            this.answer = answer;
            this.answered = answered;
            this.fuzzyMatched = fuzzyMatched;
            this.matchDetails = matchDetails;
        }

        public String getAnswer() {
            return answer;
        }

        public boolean isAnswered() {
            return answered;
        }

        public boolean isFuzzyMatched() {
            return fuzzyMatched;
        }

        public String getMatchDetails() {
            return matchDetails;
        }
    }

    private final KnowledgeBase knowledgeBase;
    private final FuzzyMatcher matcher;
    private final UnansweredLogger logger;

    public CampusChatbot() {
        this(new KnowledgeBase(), new FuzzyMatcher(), new UnansweredLogger());
    }

    public CampusChatbot(KnowledgeBase knowledgeBase, FuzzyMatcher matcher, UnansweredLogger logger) {
        this.knowledgeBase = knowledgeBase;
        this.matcher = matcher;
        this.logger = logger;
    }

    public KnowledgeBase getKnowledgeBase() {
        return knowledgeBase;
    }

    public UnansweredLogger getLogger() {
        return logger;
    }

    /**
     * Processes a user question and returns a BotReply.
     * Unanswered questions are automatically logged to disk.
     */
    public BotReply ask(String userQuestion) {
        if (userQuestion == null || userQuestion.trim().isEmpty()) {
            return new BotReply(
                "Please type a question first (for example: 'library timings' or 'canteen menu').",
                false,
                false,
                "Empty input"
            );
        }

        FuzzyMatcher.MatchResult result = matcher.match(userQuestion, knowledgeBase);
        if (result.isMatched()) {
            String answer = knowledgeBase.getAnswerForCanonical(result.getCanonicalKeyword());
            String detail;
            if (result.isFuzzy()) {
                detail = String.format(
                    "Fuzzy match: \"%s\" -> \"%s\" (topic: %s, edit distance: %d)",
                    result.getInputToken(),
                    result.getMatchedKeyword(),
                    result.getCanonicalKeyword(),
                    result.getEditDistance()
                );
            } else {
                detail = String.format(
                    "HashMap exact match: \"%s\" (topic: %s)",
                    result.getMatchedKeyword(),
                    result.getCanonicalKeyword()
                );
            }
            return new BotReply(answer, true, result.isFuzzy(), detail);
        }

        logger.log(userQuestion);
        String fallback = "Sorry, I don't have an answer for that yet.\n"
            + "I've logged your question to " + logger.getLogFile().toString()
            + " so our team can add it.\n\n"
            + "Try asking about: library timings, exam dates, canteen menu, contacts, fees, hostel, Wi-Fi, or bus transport.";
        return new BotReply(fallback, false, false, "No keyword match (logged as unanswered)");
    }
}
