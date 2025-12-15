import java.util.*;

public class DiceGame {

    // GAME CONSTANTS
    private static final int COL_START = 2;
    private static final int COL_END = 12;
    private static final int COL_COUNT = COL_END - COL_START + 1;
    private static final int ROUNDS = 11;
    private static final int PLAYERS = 3;

    private static final int NAME_W = 12;
    private static final int CELL_W = 6;
    private static final int SCORE_W = 8;

    // PLAYER CLASS
    private static final class Player {
        private final String name;
        private final int[] cells;
        private int score;

        Player(String name) {
            this.name = name;
            this.cells = new int[COL_COUNT];
            Arrays.fill(this.cells, -1);
            this.score = 0;
        }

        String getName() { return name; }
        int getScore() { return score; }
        void addScore(int pts) { score += pts; }
        boolean hasUsed(int colIndex) { return cells[colIndex] != -1; }
        void place(int colIndex, int value) { cells[colIndex] = value; }
        int cellValue(int colIndex) { return cells[colIndex]; }
    }

    // GAME LOGIC
    private static final class Game {
        private final Player[] players;
        private final boolean[] decided;
        private final int[] winnerIdx;
        private final Random rng = new Random();
        private final Scanner sc = new Scanner(System.in);

        Game() {
            players = new Player[] {
                new Player("Player 1"),
                new Player("Player 2"),
                new Player("Player 3")
            };
            decided = new boolean[COL_COUNT];
            winnerIdx = new int[COL_COUNT];
            Arrays.fill(winnerIdx, -1);
        }

        void run() {
            printIntro();

            for (int round = 1; round <= ROUNDS; round++) {
                printRoundBanner(round);
                printTable();

                Set<Integer> round1Taken = new HashSet<>();

                for (int p = 0; p < PLAYERS; p++) {
                    Player current = players[p];

                    System.out.println(current.getName() + " to throw");
                    waitForThrow();

                    int d1 = rollDie();
                    int d2 = rollDie();
                    int total = d1 + d2;
                    System.out.println("You rolled: " + d1 + " and " + d2 + " = " + total);
                    System.out.println();

                    int colIndex;
                    while (true) {
                        System.out.print("Choose a column to place this score (2–12): ");
                        String s = sc.nextLine().trim();
                        try {
                            int header = Integer.parseInt(s);
                            colIndex = header - COL_START;

                            if (header < COL_START || header > COL_END) {
                                System.out.println("Invalid column number!");
                                continue;
                            }
                            if (round == 1 && round1Taken.contains(colIndex)) {
                                System.out.println("For round 1 you must select a different column to other players");
                                continue;
                            }
                            if (decided[colIndex]) {
                                System.out.println("Column already taken");
                                continue;
                            }
                            if (current.hasUsed(colIndex)) {
                                System.out.println("You have already used this column");
                                continue;
                            }
                            break;
                        } catch (NumberFormatException e) {
                            System.out.println("Please enter a valid number.");
                        }
                    }

                    if (round == 1) round1Taken.add(colIndex);

                    current.place(colIndex, total);

                    if (isColumnFull(colIndex)) {
                        decideColumn(colIndex);
                    }

                    printTable();
                }
            }

            System.out.println();
            System.out.println("The game is now completed.\n");
            announceWinner();

            System.out.println();
            System.out.println("Game Analysis");
            for (int c = 0; c < COL_COUNT; c++) {
                int header = c + COL_START;
                if (!decided[c]) {
                    System.out.println("Column " + header + " not completed");
                } else if (winnerIdx[c] == -1) {
                    System.out.println("Column " + header + " was tied");
                } else {
                    System.out.println("Column " + header + " won by " + players[winnerIdx[c]].getName());
                }
            }
        }

        // INPUT / THROW
        private void waitForThrow() {
            while (true) {
                System.out.print("Enter 't' to take your throw > ");
                String s = sc.nextLine().trim();
                if (s.equals("t")) break;
            }
            System.out.println();
        }

        private int rollDie() { return rng.nextInt(6) + 1; }

        // ===== GAME RULES =====
        private boolean isColumnFull(int colIndex) {
            for (Player p : players)
                if (p.cellValue(colIndex) == -1) return false;
            return true;
        }

        private void decideColumn(int colIndex) {
            int header = colIndex + COL_START;
            int max = Integer.MIN_VALUE;
            for (Player p : players) max = Math.max(max, p.cellValue(colIndex));

            int countMax = 0, wIdx = -1;
            for (int i = 0; i < PLAYERS; i++) {
                if (players[i].cellValue(colIndex) == max) {
                    countMax++;
                    wIdx = i;
                }
            }

            decided[colIndex] = true;
            if (countMax == 1) {
                winnerIdx[colIndex] = wIdx;
                players[wIdx].addScore(header);
                System.out.println("Column " + header + " complete. "
                        + players[wIdx].getName() + " earns " + header + " points.");
            } else {
                winnerIdx[colIndex] = -1;
                System.out.println("Column " + header + " complete, but tied. No points awarded.");
            }
            System.out.println();
        }

        // PRINTING
        private void printIntro() {
            System.out.println("******************************");
            System.out.println("***   Strategic Dice Game  ***");
            System.out.println("******************************");
            System.out.println();
            System.out.println("Three players take turns throwing two dice over 11 rounds.");
            System.out.println("In each round, players throw and choose a column (2–12) to place the score.");
            System.out.println("Round 1 requires all players to choose different columns.");
            System.out.println("If a column is full, the player with the highest number wins that column’s points.");
            System.out.println("Ties result in no points. Let's play!");
            System.out.println();
        }

        private void printRoundBanner(int round) {
            String dash = repeat('-', tableRowLength());
            System.out.println(dash);
            System.out.println("****** Round " + round + " ******");
            System.out.println(dash);
            System.out.println();
        }

        private void printTable() {
            String border = repeat('-', tableRowLength());
            System.out.println(border);

            StringBuilder header = new StringBuilder();
            header.append(cellLeft("Player", NAME_W));
            for (int h = COL_START; h <= COL_END; h++) {
                header.append(cellRight(String.valueOf(h), CELL_W));
            }
            header.append(cellRight("Scores", SCORE_W)).append("|");
            System.out.println(header);
            System.out.println(border);

            for (int i = 0; i < PLAYERS; i++) {
                StringBuilder row = new StringBuilder();
                row.append(cellLeft(players[i].getName(), NAME_W));

                for (int c = 0; c < COL_COUNT; c++) {
                    String content;
                    int v = players[i].cellValue(c);
                    if (v == -1) content = "";
                    else if (decided[c]) {
                        int w = winnerIdx[c];
                        if (w == -1 || w == i) content = String.valueOf(v);
                        else content = "*";
                    } else content = String.valueOf(v);
                    row.append(cellRight(content, CELL_W));
                }

                row.append(cellRight(String.valueOf(players[i].getScore()), SCORE_W)).append("|");
                System.out.println(row);
                System.out.println(border);
            }
            System.out.println();
        }

        // ALIGNMENT HELPERS
        private String cellLeft(String text, int width) {
            return "|" + String.format(" %-" + (width - 1) + "s", text);
        }

        private String cellRight(String text, int width) {
            return "|" + String.format("%" + (width - 1) + "s ", text);
        }

        private String repeat(char ch, int n) {
            char[] arr = new char[n];
            Arrays.fill(arr, ch);
            return new String(arr);
        }

        private int tableRowLength() {
            int len = 1 + (NAME_W + 1);
            len += COL_COUNT * (1 + (CELL_W + 1));
            len += 1 + (SCORE_W + 1);
            len += 1;
            return len;
        }

        private void announceWinner() {
            int best = Integer.MIN_VALUE;
            List<Integer> winners = new ArrayList<>();
            for (int i = 0; i < PLAYERS; i++) {
                int s = players[i].getScore();
                if (s > best) {
                    best = s;
                    winners.clear();
                    winners.add(i);
                } else if (s == best) {
                    winners.add(i);
                }
            }

            if (winners.size() == 1)
                System.out.println(players[winners.get(0)].getName() + " wins.");
            else {
                System.out.print("Players ");
                for (int k = 0; k < winners.size(); k++) {
                    System.out.print(players[winners.get(k)].getName());
                    if (k < winners.size() - 1) System.out.print(" and ");
                }
                System.out.println(" win.");
            }
        }
    }

    // MAIN METHOD
    public static void main(String[] args) {
        new Game().run();
    }
}