package campusbot;

import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Stores keyword-to-answer mappings for campus help topics using a HashMap.
 * Synonyms/aliases map back to canonical topic keys so answers stay single-sourced.
 */
public class KnowledgeBase {

    private final HashMap<String, String> keywordToAnswer = new LinkedHashMap<>();
    private final HashMap<String, String> aliasToCanonical = new HashMap<>();

    public KnowledgeBase() {
        loadDefaultTopics();
    }

    private void loadDefaultTopics() {
        // Core campus topics
        registerTopic(
            "library",
            "Central Library Timings:\n"
                + "- Mon - Fri: 10:00 AM - 05:00 PM\n"
                + "- Saturday: 10:30 AM - 4:30 PM\n"
                + "- Sunday & Public Holidays: Closed\n"
                + "- Borrowing limit: 1 books for 15 days with your Student ID.",
            "lib", "books", "book", "reading", "borrow", "timings"
        );

        registerTopic(
            "exam",
            "Upcoming Exam Schedule:\n"
                + "- Mid-Semester Exams: 14th - 21st of next month (9:30 AM - 12:30 PM)\n"
                + "- Practical / Lab Exams: 1st - 5th of the following month\n"
                + "- End-Semester Finals: Starting 15th of the following month\n"
                + "- Hall tickets are issued 7 days prior at the Exam Cell & Student Portal.",
            "exams", "midterm", "finals", "schedule", "timetable", "hallticket", "results", "dates"
        );

        registerTopic(
            "canteen",
            "Campus Canteen Menu & Hours (Open 8:00 AM - 7:30 PM):\n"
                + "- Breakfast (8:00 - 10:30 AM): Idli/Dosa (Rs.35), Poha (Rs.25), Sandwich (Rs.40), Tea/Coffee (Rs.15)\n"
                + "- Lunch (12:00 - 2:30 PM): Veg Thali (Rs.70), Fried Rice (Rs.65), Rajma Chawal (Rs.60)\n"
                + "- Snacks (3:00 - 7:30 PM): Samosa (Rs.15), Maggi (Rs.35), masal puri (Rs.45)\n"
                + "- UPI & smart campus cards accepted.",
            "menu", "food", "cafeteria", "lunch", "breakfast", "snacks", "mess"
        );

        registerTopic(
            "contact",
            "Who to Contact on Campus:\n"
                + "- Admissions & ID Cards: Admin Office  | admissions@campus.edu \n"
                + "- Fees & Scholarships: Accounts Desk (AD block,1 st floor) | accounts@campus.edu \n"
                + "- Exams & Hall Tickets: Exam Cell (AD block, Ground Floor) | exams@campus.edu \n"
                + "- Wi-Fi & Portal Login: IT Helpdesk (respective department) | ithelp@campus.edu \n"
                + "- Hostel & Mess Issues: Chief Warden | hostel@campus.edu | \n",
            "contacts", "helpline", "directory", "email", "phone", "office", "admin"
        );

        registerTopic(
            "fees",
            "Fees & Accounts Office:\n"
                + "- Semester fees can be paid online via the Student Portal or at Accounts Desk .\n"
                + "- Office Hours: Mon - Fri, 9:30 AM - 4:00 PM.\n"
                + "- Contact: accounts@campus.edu .",
            "fee", "tuition", "payment", "accounts"
        );

        registerTopic(
            "scholarship",
            "Scholarships & Financial Aid:\n"
                + "- Merit and need-based scholarship forms open in the first 3 weeks of each semester.\n"
                + "- Submit income/marksheet copies at the Scholarship Desk .\n"
                + "- Contact: scholarships@campus.edu | Ext. AD block ground floor.",
            "scholarships", "financial", "aid", "stipend"
        );

        registerTopic(
            "hostel",
            "Hostel Information:\n"
                + "- Curfew: 10:00 PM on weekdays, 11:00 PM on weekends.\n"
                + "- Visitor hours: 4:00 PM - 7:00 PM at the main reception.\n"
                + "- Maintenance requests: Log on the Hostel Portal or contact Chief Warden (Ext. 402).",
            "dorm", "warden", "room", "accommodation"
        );

        registerTopic(
            "wifi",
            "Campus Wi-Fi & IT Helpdesk:\n"
                + "- Network: 'Campus-Secure' (log in with your Student Roll No. & portal password).\n"
                + "- Password resets or device registration: IT Helpdesk, Lab 1 (9 AM - 5 PM) or ithelp@campus.edu.",
            "internet", "password", "portal", "login", "it"
        );

        registerTopic(
            "transport",
            "College Bus & Transport:\n"
                + "- Morning buses depart main city stops between 7:15 AM and 7:45 AM.\n"
                + "- Evening return buses leave Gate 2 at 4:30 PM and 5:45 PM. | transport@campus.edu.",
            "bus", "buses", "shuttle", "parking"
        );

        registerTopic(
            "placement",
            "Training & Placement Cell:\n"
                + "- Located in Block C, 2nd Floor (Mon - Fri, 10:00 AM - 5:00 PM).\n"
                + "- Resume reviews, internship NOCs, and company drives are posted on the Placement Portal.\n"
                + "- Contact: placements@campus.edu |",
            "placements", "internship", "internships", "job", "jobs", "career"
        );

        registerTopic(
            "attendance",
            "Attendance Policy:\n"
                + "- Minimum 75% attendance is required in both theory and lab courses to sit for finals.\n"
                + "- Medical leave applications must be submitted to your HOD within 5 working days.",
            "leave", "hod", "principal", "dean"
        );

        registerTopic(
            "clubs",
            "Student Clubs & Sports:\n"
                + "- Tech, Coding, Robotics, Music, Drama, and Photography clubs meet every Wednesday 3:30 - 5:30 PM.\n"
                + "- Sports Complex & Gym: Open 6:00 AM - 8:30 AM and 4:00 PM - 8:00 PM.",
            "club", "sports", "gym", "events", "fest"
        );

        registerTopic(
            "ai",
            "How I Work vs. Real AI Chatbots:\n"
                + "- Me (Rule-Based): I look up your keywords in a Java HashMap and use Levenshtein edit distance to catch typos like 'libary'. I never guess or invent facts, but I can only answer topics in my rules!\n"
                + "- Real AI (LLMs): Trained on billions of words using neural networks to understand full context, follow multi-step reasoning, and generate new text -- though they can occasionally hallucinate.",
            "chatbot", "differ", "difference", "llm", "rule", "rules"
        );

        registerTopic(
            "help",
            "Here is what you can ask me about:\n"
                + "- Library timings & borrowing rules\n"
                + "- Exam dates & hall tickets\n"
                + "- Canteen menu & hours\n"
                + "- Who to contact (Admin, Accounts, IT, Hostel, Exam Cell, Clinic)\n"
                + "- Fees, scholarships, Wi-Fi, bus transport, placements, attendance & clubs\n"
                + "- Ask 'how do you differ from AI?' to see the tech behind this bot!",
            "topics", "commands", "options", "start"
        );

        registerTopic(
            "hello",
            "Hi! I'm the Campus Help Chatbot. Ask me about library timings, exam dates, the canteen menu, or who to contact on campus!",
            "hi", "hey", "greetings", "morning", "afternoon", "evening"
        );

        registerTopic(
            "thanks",
            "You're welcome! Let me know if you have any other campus questions.",
            "thank", "thankyou", "bye", "goodbye"
        );
    }

    /**
     * Registers a canonical keyword with its answer and optional alias keywords.
     */
    public final void registerTopic(String canonicalKeyword, String answer, String... aliases) {
        String canonical = canonicalKeyword.toLowerCase();
        keywordToAnswer.put(canonical, answer);
        aliasToCanonical.put(canonical, canonical);
        if (aliases != null) {
            for (String alias : aliases) {
                if (alias != null && !alias.trim().isEmpty()) {
                    aliasToCanonical.put(alias.toLowerCase().trim(), canonical);
                }
            }
        }
    }

    public String getAnswerForCanonical(String canonicalKeyword) {
        return keywordToAnswer.get(canonicalKeyword);
    }

    public String resolveCanonical(String keywordOrAlias) {
        return aliasToCanonical.get(keywordOrAlias.toLowerCase());
    }

    public Set<String> getAllSearchableKeywords() {
        return Collections.unmodifiableSet(aliasToCanonical.keySet());
    }

    public Map<String, String> getCanonicalTopics() {
        return Collections.unmodifiableMap(keywordToAnswer);
    }
}
