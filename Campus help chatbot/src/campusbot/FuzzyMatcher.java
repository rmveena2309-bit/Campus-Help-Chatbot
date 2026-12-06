package campusbot;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Matches user input against KnowledgeBase keywords using:
 * 1) Exact keyword lookup across normalized tokens
 * 2) Fuzzy matching via Levenshtein edit distance (e.g., "libary" -> "library")
 */
public class FuzzyMatcher {

    private static final Set<String> CONVERSATIONAL_TOPICS = new HashSet<>(Arrays.asList(
        "hello", "thanks", "help"
    ));

    /**
     * Common filler words skipped during fuzzy matching so short/common words
     * like "where", "when", "what", "about" don't accidentally fuzzy-match topics.
     */
    private static final Set<String> STOP_WORDS = new HashSet<>(Arrays.asList(
        "a", "an", "the", "is", "are", "was", "were", "am", "be", "to", "of", "in",
        "on", "at", "for", "with", "about", "from", "by", "and", "or", "can", "could",
        "do", "does", "did", "what", "when", "where", "who", "whom", "which", "why",
        "how", "i", "me", "my", "you", "your", "we", "our", "please", "tell", "give",
        "know", "get", "need", "want", "find", "show", "time", "date", "college", "campus"
    ));

    /**
     * Result of matching a user query against the KnowledgeBase.
     */
    public static class MatchResult {
        private final boolean matched;
        private final String canonicalKeyword;
        private final String matchedKeyword;
        private final String inputToken;
        private final boolean fuzzy;
        private final int editDistance;

        private MatchResult(
            boolean matched,
            String canonicalKeyword,
            String matchedKeyword,
            String inputToken,
            boolean fuzzy,
            int editDistance
        ) {
            this.matched = matched;
            this.canonicalKeyword = canonicalKeyword;
            this.matchedKeyword = matchedKeyword;
            this.inputToken = inputToken;
            this.fuzzy = fuzzy;
            this.editDistance = editDistance;
        }

        public static MatchResult exact(String canonicalKeyword, String matchedKeyword, String inputToken) {
            return new MatchResult(true, canonicalKeyword, matchedKeyword, inputToken, false, 0);
        }

        public static MatchResult fuzzy(
            String canonicalKeyword,
            String matchedKeyword,
            String inputToken,
            int editDistance
        ) {
            return new MatchResult(true, canonicalKeyword, matchedKeyword, inputToken, true, editDistance);
        }

        public static MatchResult none() {
            return new MatchResult(false, null, null, null, false, -1);
        }

        public boolean isMatched() {
            return matched;
        }

        public String getCanonicalKeyword() {
            return canonicalKeyword;
        }

        public String getMatchedKeyword() {
            return matchedKeyword;
        }

        public String getInputToken() {
            return inputToken;
        }

        public boolean isFuzzy() {
            return fuzzy;
        }

        public int getEditDistance() {
            return editDistance;
        }
    }

    /**
     * Finds the best matching keyword in the knowledge base for the given user question.
     */
    public MatchResult match(String userInput, KnowledgeBase kb) {
        if (userInput == null || userInput.trim().isEmpty()) {
            return MatchResult.none();
        }

        List<String> tokens = tokenize(userInput);
        if (tokens.isEmpty()) {
            return MatchResult.none();
        }

        // Pass 1: Exact token matches (prefer domain topics over greetings/thanks/help)
        MatchResult conversationalFallback = null;
        for (String token : tokens) {
            if (kb.getAnswerForCanonical(token) != null) {
                MatchResult res = MatchResult.exact(token, token, token);
                if (!CONVERSATIONAL_TOPICS.contains(token)) {
                    return res;
                }
                if (conversationalFallback == null) {
                    conversationalFallback = res;
                }
            }
        }
        for (String token : tokens) {
            String canonical = kb.resolveCanonical(token);
            if (canonical != null) {
                MatchResult res = MatchResult.exact(canonical, token, token);
                if (!CONVERSATIONAL_TOPICS.contains(canonical)) {
                    return res;
                }
                if (conversationalFallback == null) {
                    conversationalFallback = res;
                }
            }
        }

        // Pass 2: Check joined bigrams for words accidentally split by a space (e.g. "hall ticket")
        for (int i = 0; i < tokens.size() - 1; i++) {
            String combined = tokens.get(i) + tokens.get(i + 1);
            String canonical = kb.resolveCanonical(combined);
            if (canonical != null) {
                return MatchResult.exact(canonical, combined, tokens.get(i) + " " + tokens.get(i + 1));
            }
        }

        // Pass 3: Fuzzy spelling match using Levenshtein edit distance
        MatchResult bestFuzzy = null;
        int bestDistance = Integer.MAX_VALUE;
        double bestRatio = Double.MAX_VALUE;

        Set<String> allKeywords = kb.getAllSearchableKeywords();
        for (String token : tokens) {
            if (token.length() < 4 || STOP_WORDS.contains(token)) {
                continue;
            }
            int maxAllowedDistance = maxAllowedDistance(token.length());

            for (String keyword : allKeywords) {
                if (keyword.length() < 4) {
                    continue;
                }
                // Quick length-difference filter before computing DP table
                if (Math.abs(token.length() - keyword.length()) > maxAllowedDistance) {
                    continue;
                }

                int distance = levenshteinDistance(token, keyword);
                int allowed = Math.min(maxAllowedDistance, maxAllowedDistance(keyword.length()));
                if (distance <= allowed) {
                    double ratio = (double) distance / Math.max(token.length(), keyword.length());
                    if (distance < bestDistance || (distance == bestDistance && ratio < bestRatio)) {
                        bestDistance = distance;
                        bestRatio = ratio;
                        String canonical = kb.resolveCanonical(keyword);
                        bestFuzzy = MatchResult.fuzzy(canonical, keyword, token, distance);
                    }
                }
            }
        }

        if (bestFuzzy != null) {
            return bestFuzzy;
        }
        return conversationalFallback != null ? conversationalFallback : MatchResult.none();
    }

    /**
     * Allows 1 edit for 4-5 letter words and up to 2 edits for 6+ letter words.
     */
    private static int maxAllowedDistance(int wordLength) {
        if (wordLength >= 6) {
            return 2;
        }
        if (wordLength >= 4) {
            return 1;
        }
        return 0;
    }

    /**
     * Normalizes input to lowercase alphanumeric word tokens.
     */
    public static List<String> tokenize(String input) {
        String cleaned = input.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9\\s]", " ").trim();
        if (cleaned.isEmpty()) {
            return new ArrayList<>();
        }
        return Arrays.asList(cleaned.split("\\s+"));
    }

    /**
     * Computes standard Levenshtein edit distance (insertions, deletions, substitutions).
     */
    public static int levenshteinDistance(String a, String b) {
        int m = a.length();
        int n = b.length();
        int[] prev = new int[n + 1];
        int[] curr = new int[n + 1];

        for (int j = 0; j <= n; j++) {
            prev[j] = j;
        }

        for (int i = 1; i <= m; i++) {
            curr[0] = i;
            char ca = a.charAt(i - 1);
            for (int j = 1; j <= n; j++) {
                int cost = (ca == b.charAt(j - 1)) ? 0 : 1;
                curr[j] = Math.min(
                    Math.min(curr[j - 1] + 1, prev[j] + 1),
                    prev[j - 1] + cost
                );
            }
            int[] temp = prev;
            prev = curr;
            curr = temp;
        }
        return prev[n];
    }
}
