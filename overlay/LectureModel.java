package org.schabi.newpipe;

import java.util.Locale;
import java.util.regex.Pattern;

/** Binary-feature linear classifier. A veto is stronger than any score. */
public final class LectureModel {

  private static Pattern words(String terms) {
    return Pattern.compile("\\b(?:" + terms + ")\\b");
  }

  private static final Pattern EXCLUDE = words(
    "mark ?rober|nile ?(?:red|blue|science)|veritasium|mrbeast|experiments?|documentar(?:y|ies)|vlogs?|challenges?|podcasts?|shorts?|memes?|trailer|pranks?|motivation(?:al)?|strategy|toppers?|rankers?|timetable|giveaway|news|results?|announcements?|orientation|admissions?|cut ?off|secrets?|scam|exposed|how i|reaction video|stand up|funny|movies?|songs?|comedy|gaming|battle|interviews?|unboxing|study with me|edits?|tips|hacks|roadmap|updates?|crack jee|courses? launch"
  );
  private static final Pattern EXAM = words(
    "iit|jee|neet|ncert|cbse|icse|keam|gate|cuet|upsc|class ?(?:[6-9]|1[012]|xi|xii)(?:th)?|plus (?:one|two)|board exams?"
  );
  private static final Pattern SUBJECT = words(
    "law|geography|sociology|psychology|philosophy|literature|accountancy|history|medicine|engineering|physics|chemistry|biology|maths?|mathematics|botany|zoology|economics|accounts?|calculus|algebra|trigonometry|geometry|statistics|mechanics|thermodynamics|kinematics|electrostatics|magnetism|electricity|optics|vectors?|matrices|limits|derivatives?|integration|differentiation|genetics|cells?|mole concept|chemical bonding|organic|equations?|probability|python|programming|data structures|algorithms?|computer science|linear algebra|anatomy|grammar|calculus|circuits|semiconductors|gravitation|newton s laws|motion|units and dimensions|quadratic|equilibrium|hydrocarbons|complex numbers|permutations|pointers|photosynthesis|respiration|polynomials|fractions|logarithms|machine learning"
  );
  private static final Pattern LESSON = words(
    "one ?shots?|lectures? ?\\d*|lec ?\\d+|chapter ?\\d*|ch ?\\d+|pyqs?|previous year questions?|revision|problem solving|solved examples|practice questions|full course|tutorials?|crash course|lessons?|exercise ?\\d*|part ?\\d+|introduction to|class ?\\d+|marathon|numericals|complete syllabus|solutions?|problems?"
  );

  private static String clean(String s) {
    return s == null
      ? ""
      : s.toLowerCase(Locale.ROOT).replaceAll("[^\\p{L}\\p{N}]+", " ");
  }

  public static int score(String title, String summary, long seconds) {
    String t = clean(title),
      d = clean(summary);
    if (seconds < 60 || EXCLUDE.matcher(t).find()) return 0;
    boolean exam = EXAM.matcher(t).find(),
      subject = SUBJECT.matcher(t).find();
    boolean lesson =
      LESSON.matcher(t).find() ||
      t.matches(".*(?:पाठ|अध्याय|ക്ലാസ്|പാഠം|வகுப்பு).*");
    int score =
      (exam ? 3 : 0) +
      (subject ? 3 : 0) +
      (lesson ? 4 : 0) +
      (seconds >= 900 ? 1 : 0) +
      (EXAM.matcher(d).find() || SUBJECT.matcher(d).find() ? 2 : 0) +
      (LESSON.matcher(d).find() ? 2 : 0);
    return score >= 6 && (lesson || exam || subject) ? score : 0;
  }
}
