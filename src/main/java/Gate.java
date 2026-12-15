package in.studytube.focus;
import java.util.regex.Pattern;
import java.util.Locale;

final class Gate {
    static final Pattern CHANNEL=Pattern.compile("physics wallah(?: - alakh pandey)?|jee wallah|neet wallah|competition wallah|pw foundation|pw english medium|unacademy jee|vedantu jee|vedantu jee english|vedantu neet english|vedantu neet made ejee|mohit tyagi|eduniti - physics by mohit goenka|mathongo|jee maths unplugged|bounce back|khan academy(?: india - english)?|the organic chemistry tutor|professor leonard|mit opencourseware|nptel(?:hrd)?|magnet brains|chetchemistry|learnohub - class 11, 12|next toppers|apni kaksha|class 10 by physics wallah|freecodecamp\\.org|neso academy|gate smashers|cs50|dr\\. gajendra purohit");
    static final Pattern BLOCK=Pattern.compile("experiment|documentar|history|historical|story|challenge|vlog|reaction video|motivation|strategy|roadmap|podcast|funny|prank|interview|topper|trailer|announcement|result|rank boost|timetable|secret|marathon party|giveaway|news|shorts|clickbait|how i |how to crack|admission|orientation|scam|drama|exposed");
    static final Pattern COURSE=Pattern.compile("\\b(jee|neet|ncert|cbse|class *[6-9]|class *1[012]|calculus|algebra|trigonometry|physics|chemistry|biology|maths?|mechanics|economics|geometry|python|programming|thermodynamics|electrostatics|matrices|statistics|computer science|differential equations)\\b");
    static final Pattern LESSON=Pattern.compile("one[ -]?shot|lecture|lec[ .-]*[0-9]|chapter|pyq|problem solving|revision|full course|tutorial|class *[0-9]|part *[0-9]|introduction to|practice questions|crash course");
    static boolean allow(String channel,String title,long seconds){
        if(seconds<600 || channel==null || title==null)return false;
        String text=title.toLowerCase(Locale.ROOT);
        return CHANNEL.matcher(channel.trim().toLowerCase(Locale.ROOT)).matches() && !BLOCK.matcher(text).find() && COURSE.matcher(text).find() && LESSON.matcher(text).find();
    }
}
