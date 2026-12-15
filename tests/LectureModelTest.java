import org.schabi.newpipe.LectureModel;

public class LectureModelTest {

  static void check(
    boolean expected,
    String title,
    String channel,
    long duration
  ) {
    if (
      LectureModel.score(title, null, duration) > 0 != expected
    ) throw new AssertionError(title);
  }

  public static void main(String[] args) {
    check(true, "History lecture 10", "Independent", 1200);
    check(false, "History documentary lecture", "Teacher", 1200);
    check(false, "NEET motivation class 12", "Teacher", 1100);
    check(true, "Electrostatics One-Shot", "Independent tutor", 3600);
    check(true, "JEE Advanced PYQs", "Regional Classes", 640);
    check(true, "Class 12 Malayalam | Chapter 3", "My Teacher", 420);
    check(true, "Limits and derivatives lecture 1", "New channel", 1500);
    check(true, "Plus Two Chemistry", "Local teacher", 1500);
    check(false, "Physics experiment lecture", "Independent tutor", 3600);
    check(true, "Physics One Shot", "Mark Rober", 1500);
    check(true, "Chemistry Lecture", "NileRed", 1800);
    check(false, "Class 10 History documentary", "School", 1500);
    check(false, "JEE topper strategy lecture", "JEE Wallah", 1800);
    check(false, "JEE PYQ", "Academy", 50);
    check(false, "Gaming livestream", "PW", 4200);
    check(false, "Class 12 chemistry lecture", "PW", -1);
  }
}
