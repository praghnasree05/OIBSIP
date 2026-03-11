import java.util.*;

// =============================================================================
//  GUESS THE NUMBER GAME  —  Complete Single-File Java Program
//  All 10 classes in one file, DisplayHelper replaced by UI (instance-based,
//  every method returns String — NO static void methods anywhere)
//
//  Classes:
//    1.  GameConfig        – difficulty constants & settings
//    2.  ScoreCalculator   – scoring formula & star rating
//    3.  PlayerRecord      – result data for one round
//    4.  ScoreBoard        – cumulative session statistics
//    5.  NumberGenerator   – random number & smart hints
//    6.  InputHandler      – validated Scanner-based input
//    7.  UI                – instance-based display (returns String, no void)
//    8.  GameRound         – single round game loop
//    9.  GameSession       – multi-round session manager
//   10.  GuessTheNumber    – main entry point
// =============================================================================


// =============================================================================
// 1. GameConfig — all difficulty constants in one place
// =============================================================================
class GameConfig {

    // Difficulty identifiers
    static final int EASY   = 1;
    static final int MEDIUM = 2;
    static final int HARD   = 3;

    // Minimum number in range (same for all difficulties)
    static int getMin(int d) {
        return 1;
    }

    // Maximum number per difficulty
    static int getMax(int d) {
        if (d == EASY)  return 50;
        if (d == HARD)  return 200;
        return 100;
    }

    // Attempt limit per difficulty
    static int getAttempts(int d) {
        if (d == EASY)  return 10;
        if (d == HARD)  return 5;
        return 7;
    }

    // Score multiplier per difficulty
    static int getMultiplier(int d) {
        if (d == EASY)  return 1;
        if (d == HARD)  return 3;
        return 2;
    }

    // Short name for display
    static String getName(int d) {
        if (d == EASY)  return "EASY";
        if (d == HARD)  return "HARD";
        return "MEDIUM";
    }

    // Full menu label
    static String getLabel(int d) {
        if (d == EASY)  return "EASY   [ 1 -  50 | 10 attempts ]";
        if (d == HARD)  return "HARD   [ 1 - 200 |  5 attempts ]";
        return                 "MEDIUM [ 1 - 100 |  7 attempts ]";
    }
}


// =============================================================================
// 2. ScoreCalculator — score and star logic
// =============================================================================
class ScoreCalculator {

    private static final int BASE = 100;

    // Returns total score for a round (0 if lost)
    static int score(boolean won, int attemptsUsed, int difficulty) {
        if (!won) return 0;
        int raw = BASE - (attemptsUsed - 1) * 10;
        if (raw < 10) raw = 10;
        return raw * GameConfig.getMultiplier(difficulty);
    }

    // Returns 0-5 star rating based on speed
    static int stars(boolean won, int attemptsUsed, int maxAttempts) {
        if (!won) return 0;
        double ratio = (double) attemptsUsed / maxAttempts;
        if (ratio <= 0.20) return 5;
        if (ratio <= 0.40) return 4;
        if (ratio <= 0.60) return 3;
        if (ratio <= 0.80) return 2;
        return 1;
    }
}


// =============================================================================
// 3. PlayerRecord — immutable record of one completed round
// =============================================================================
class PlayerRecord {

    final int     roundNum;
    final int     difficulty;
    final int     target;
    final int     attemptsUsed;
    final int     maxAttempts;
    final boolean won;
    final int     score;
    final int     stars;

    PlayerRecord(int roundNum, int difficulty, int target,
                 int attemptsUsed, int maxAttempts, boolean won) {
        this.roundNum     = roundNum;
        this.difficulty   = difficulty;
        this.target       = target;
        this.attemptsUsed = attemptsUsed;
        this.maxAttempts  = maxAttempts;
        this.won          = won;
        this.score        = ScoreCalculator.score(won, attemptsUsed, difficulty);
        this.stars        = ScoreCalculator.stars(won, attemptsUsed, maxAttempts);
    }
}


// =============================================================================
// 4. ScoreBoard — tracks all rounds in the session
// =============================================================================
class ScoreBoard {

    private final List<PlayerRecord> records = new ArrayList<>();

    void add(PlayerRecord r) {
        records.add(r);
    }

    List<PlayerRecord> all() {
        return Collections.unmodifiableList(records);
    }

    int totalScore() {
        int t = 0;
        for (PlayerRecord r : records) t += r.score;
        return t;
    }

    int roundsPlayed() {
        return records.size();
    }

    int roundsWon() {
        int c = 0;
        for (PlayerRecord r : records) if (r.won) c++;
        return c;
    }

    int bestScore() {
        int b = 0;
        for (PlayerRecord r : records) if (r.score > b) b = r.score;
        return b;
    }

    double avgAttempts() {
        int total = 0, count = 0;
        for (PlayerRecord r : records) {
            if (r.won) { total += r.attemptsUsed; count++; }
        }
        return (count == 0) ? 0.0 : (double) total / count;
    }
}


// =============================================================================
// 5. NumberGenerator — random numbers and hint messages
// =============================================================================
class NumberGenerator {

    private static final Random RNG = new Random();

    // Generates a random integer between min and max inclusive
    static int generate(int min, int max) {
        return min + RNG.nextInt(max - min + 1);
    }

    // Returns a hint string based on guess proximity and game progress
    static String hint(int guess, int target, int attemptsUsed, int maxAttempts) {
        int diff       = Math.abs(target - guess);
        boolean late   = attemptsUsed >= maxAttempts / 2;

        if (late) {
            if (diff <= 3)  return "BURNING HOT! Extremely close!";
            if (diff <= 7)  return "Very warm — nearly there!";
            if (diff <= 15) return "Getting warmer...";
            return                 "Still cold — far away.";
        }

        if (guess < target) return "Too LOW  — try a HIGHER number.";
        return                     "Too HIGH — try a LOWER number.";
    }
}


// =============================================================================
// 6. InputHandler — all validated console input
// =============================================================================
class InputHandler {

    private final Scanner sc;

    InputHandler(Scanner sc) {
        this.sc = sc;
    }

    // Reads an integer in [min, max]; loops until valid
    int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String line = sc.nextLine().trim();
            try {
                int v = Integer.parseInt(line);
                if (v >= min && v <= max) return v;
                System.out.printf("  Please enter a number between %d and %d.%n", min, max);
            } catch (NumberFormatException ex) {
                System.out.println("  Invalid — enter a whole number only.");
            }
        }
    }

    // Reads y/n; returns true for yes
    boolean readYesNo(String prompt) {
        while (true) {
            System.out.print(prompt + " (y/n): ");
            String s = sc.nextLine().trim().toLowerCase();
            if (s.equals("y") || s.equals("yes")) return true;
            if (s.equals("n") || s.equals("no"))  return false;
            System.out.println("  Type 'y' or 'n'.");
        }
    }

    // Reads a non-empty name
    String readName(String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = sc.nextLine().trim();
            if (!s.isEmpty()) return s;
            System.out.println("  Name cannot be blank.");
        }
    }
}


// =============================================================================
// 7. UI  — instance-based display class
//          EVERY method returns a String.
//          There are NO static void methods in this class.
//          Callers use:  System.out.println(ui.someMethod());
// =============================================================================
class UI {

    private static final int W = 62; // console width

    // ── Internal helpers (return String) ─────────────────────────────────────

    private String rep(char ch, int n) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) sb.append(ch);
        return sb.toString();
    }

    private String center(String text) {
        int pad = Math.max(0, (W - text.length()) / 2);
        return rep(' ', pad) + text;
    }

    // ── Public String-returning methods ──────────────────────────────────────

    // A full-width line of ch
    String line(char ch) {
        return rep(ch, W);
    }

    // A boxed header block
    String header(String title) {
        return line('=') + "\n" + center(title) + "\n" + line('=');
    }

    // A short divider line
    String divider() {
        return line('-');
    }

    // Converts 0-5 to star string, e.g. "***--"
    String starStr(int count) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 5; i++) sb.append(i < count ? "*" : "-");
        return sb.toString();
    }

    // Progress bar showing remaining attempts
    String attemptsBar(int used, int max) {
        int left = max - used;
        StringBuilder bar = new StringBuilder("  Attempts left: [");
        for (int i = 0; i < max; i++) bar.append(i < left ? "#" : ".");
        bar.append("] ").append(left).append("/").append(max);
        return bar.toString();
    }

    // Opening splash screen
    String splash() {
        return "\n" +
               line('=') + "\n" +
               center("G U E S S   T H E   N U M B E R") + "\n" +
               center("Complete Java Console Game") + "\n" +
               line('=') + "\n";
    }

    // Welcome banner with player name
    String welcomeBanner(String name) {
        return "\n" +
               line('=') + "\n" +
               center("Welcome, " + name + "!") + "\n" +
               center("Let the guessing begin!") + "\n" +
               line('=');
    }

    // Difficulty selection menu
    String difficultyMenu() {
        return "\n" +
               divider() + "\n" +
               "  SELECT DIFFICULTY:\n" +
               divider() + "\n" +
               "    1.  " + GameConfig.getLabel(GameConfig.EASY)   + "\n" +
               "    2.  " + GameConfig.getLabel(GameConfig.MEDIUM) + "\n" +
               "    3.  " + GameConfig.getLabel(GameConfig.HARD)   + "\n" +
               divider();
    }

    // Round start header
    String roundHeader(int round, int diff, int min, int max, int maxAtt) {
        return "\n" +
               header("ROUND " + round + "  |  " + GameConfig.getName(diff)) + "\n" +
               String.format("  Range      :  %d  to  %d%n", min, max) +
               String.format("  Attempts   :  %d  allowed", maxAtt) + "\n" +
               divider();
    }

    // Hint line after a wrong guess
    String hintLine(String hintText) {
        return "  >> " + hintText;
    }

    // Win result block
    String winBlock(int target, int attemptsUsed, int sc, int starCount) {
        return "\n" +
               line('*') + "\n" +
               center("CORRECT!  You guessed it!") + "\n" +
               center("The number was: " + target) + "\n" +
               divider() + "\n" +
               center("Attempts used : " + attemptsUsed) + "\n" +
               center("Score earned  : " + sc + " pts") + "\n" +
               center("Rating        : " + starStr(starCount)) + "\n" +
               line('*');
    }

    // Lose result block
    String loseBlock(int target) {
        return "\n" +
               divider() + "\n" +
               "  [OUT]  Out of attempts!  The number was:  " + target + "\n" +
               divider();
    }

    // Round summary table
    String roundSummary(PlayerRecord rec) {
        return "\n" +
               header("ROUND " + rec.roundNum + " SUMMARY") + "\n" +
               String.format("  Result      :  %s%n",     rec.won ? "WON" : "LOST") +
               String.format("  Number was  :  %d%n",     rec.target) +
               String.format("  Attempts    :  %d / %d%n", rec.attemptsUsed, rec.maxAttempts) +
               String.format("  Score       :  %d pts%n",  rec.score) +
               String.format("  Stars       :  %s",        starStr(rec.stars)) + "\n" +
               line('=');
    }

    // Full session scoreboard
    String scoreBoard(ScoreBoard board, String playerName) {
        StringBuilder sb = new StringBuilder();
        sb.append("\n");
        sb.append(header("SESSION SCOREBOARD  —  " + playerName)).append("\n");
        sb.append(String.format("  %-6s %-8s %-8s %-10s %-8s %-7s%n",
                  "Round", "Diff", "Target", "Attempts", "Score", "Stars"));
        sb.append(divider()).append("\n");

        for (PlayerRecord r : board.all()) {
            sb.append(String.format("  %-6d %-8s %-8d %-10s %-8d %s%n",
                r.roundNum,
                GameConfig.getName(r.difficulty),
                r.target,
                r.attemptsUsed + "/" + r.maxAttempts,
                r.score,
                starStr(r.stars)
            ));
        }

        sb.append(divider()).append("\n");
        sb.append(String.format("  Rounds Played  :  %d%n",     board.roundsPlayed()));
        sb.append(String.format("  Rounds Won     :  %d%n",     board.roundsWon()));
        sb.append(String.format("  Total Score    :  %d pts%n", board.totalScore()));
        sb.append(String.format("  Best Round     :  %d pts%n", board.bestScore()));
        sb.append(String.format("  Avg Attempts   :  %.1f%n",   board.avgAttempts()));
        sb.append(line('='));
        return sb.toString();
    }

    // Goodbye banner
    String goodbyeBanner(String name, int total) {
        return "\n" +
               line('=') + "\n" +
               center("Thanks for playing, " + name + "!") + "\n" +
               center("Final Score:  " + total + " pts") + "\n" +
               center("See you next time!") + "\n" +
               line('=') + "\n";
    }
}


// =============================================================================
// 8. GameRound — one complete guessing round
// =============================================================================
class GameRound {

    private final int          roundNumber;
    private final int          difficulty;
    private final InputHandler input;
    private final UI           ui;

    GameRound(int roundNumber, int difficulty, InputHandler input, UI ui) {
        this.roundNumber = roundNumber;
        this.difficulty  = difficulty;
        this.input       = input;
        this.ui          = ui;
    }

    // Runs the round and returns a completed PlayerRecord
    PlayerRecord play() {

        int min         = GameConfig.getMin(difficulty);
        int max         = GameConfig.getMax(difficulty);
        int maxAttempts = GameConfig.getAttempts(difficulty);
        int target      = NumberGenerator.generate(min, max);

        int  attemptsUsed = 0;
        boolean won       = false;

        // Print round header
        System.out.println(ui.roundHeader(roundNumber, difficulty, min, max, maxAttempts));

        // Main guess loop
        while (attemptsUsed < maxAttempts) {

            System.out.println(ui.attemptsBar(attemptsUsed, maxAttempts));

            String prompt = String.format(
                "  Guess #%d  (%d-%d): ", attemptsUsed + 1, min, max);
            int guess = input.readInt(prompt, min, max);
            attemptsUsed++;

            if (guess == target) {
                won = true;
                break;
            }

            String hintText = NumberGenerator.hint(guess, target, attemptsUsed, maxAttempts);
            System.out.println(ui.hintLine(hintText));
            System.out.println();
        }

        // Show outcome
        if (won) {
            int sc = ScoreCalculator.score(true, attemptsUsed, difficulty);
            int st = ScoreCalculator.stars(true, attemptsUsed, maxAttempts);
            System.out.println(ui.winBlock(target, attemptsUsed, sc, st));
        } else {
            System.out.println(ui.loseBlock(target));
        }

        // Build and display record
        PlayerRecord record = new PlayerRecord(
            roundNumber, difficulty, target, attemptsUsed, maxAttempts, won);

        System.out.println(ui.roundSummary(record));
        return record;
    }
}


// =============================================================================
// 9. GameSession — multi-round session manager
// =============================================================================
class GameSession {

    private final String       playerName;
    private final InputHandler input;
    private final UI           ui;
    private final ScoreBoard   board;

    GameSession(String playerName, InputHandler input, UI ui) {
        this.playerName = playerName;
        this.input      = input;
        this.ui         = ui;
        this.board      = new ScoreBoard();
    }

    // Runs all rounds until the player chooses to quit
    void start() {

        System.out.println(ui.welcomeBanner(playerName));

        int  roundNumber = 1;
        boolean playing  = true;

        while (playing) {

            // Choose difficulty
            System.out.println(ui.difficultyMenu());
            int diff = input.readInt("  Enter choice (1-3): ", 1, 3);

            // Play the round
            GameRound    round  = new GameRound(roundNumber, diff, input, ui);
            PlayerRecord record = round.play();
            board.add(record);

            // Continue?
            System.out.println();
            playing = input.readYesNo("  Play another round?");
            roundNumber++;
        }

        // Final output
        System.out.println(ui.scoreBoard(board, playerName));
        System.out.println(ui.goodbyeBanner(playerName, board.totalScore()));
    }
}


// =============================================================================
// 10. GuessTheNumber — main class and program entry point
// =============================================================================
public class GuessTheNumber {

    public static void main(String[] args) {

        Scanner      sc    = new Scanner(System.in);
        InputHandler input = new InputHandler(sc);
        UI           ui    = new UI();

        // Show opening splash
        System.out.println(ui.splash());

        // Get player name
        String name = input.readName("  Enter your name: ");

        // Create and run the session
        GameSession session = new GameSession(name, input, ui);
        session.start();

        sc.close();
    }
}

