
import swiftbot.*;

import java.util.*;
import java.util.concurrent.*;

public class SimonSwift {

    static SwiftBotAPI swiftBot;
    static Scanner scanner = new Scanner(System.in);
    static Random random = new Random();
    static BlockingQueue<Button> buttonQueue = new LinkedBlockingQueue<>();

    static final int[][] COLOURS = {
        {255, 0, 0},
        {0, 255, 0},
        {0, 0, 255},
        {255, 255, 0}
    };

    static final Underlight[] LEDS = {
        Underlight.FRONT_LEFT,
        Underlight.MIDDLE_LEFT,
        Underlight.MIDDLE_RIGHT,
        Underlight.FRONT_RIGHT
    };

    static final Button[] BUTTONS = {
        Button.A,
        Button.B,
        Button.X,
        Button.Y
    };

    static final int MOVE_30CM_MS = 1500;
    static final int TURN_45_MS = 400;
    static final int TURN_90_MS = 800;

    public static void main(String[] args) throws InterruptedException {

        try {
            swiftBot = SwiftBotAPI.INSTANCE;
        } catch (Exception e) {
            System.out.println("Unable to connect to SwiftBot.");
            return;
        }

        ArrayList<Integer> sequence = new ArrayList<>();
        int score = 0;
        int round = 1;
        boolean playing = true;

        System.out.println("================================");
        System.out.println("         SIMON SWIFT");
        System.out.println("================================");
        System.out.println("Button A = RED");
        System.out.println("Button B = GREEN");
        System.out.println("Button X = BLUE");
        System.out.println("Button Y = YELLOW");
        System.out.println("Press the correct buttons to repeat the sequence.");

        while (playing) {

            System.out.println("\nRound: " + round);
            System.out.println("Score: " + score);

            sequence.add(random.nextInt(4));

            displaySequence(sequence);

            boolean correct = false;

            while (!correct) {

                System.out.println("Repeat the sequence using buttons A, B, X and Y.");

                correct = checkSequence(sequence);

                if (!correct) {

                    System.out.println("\nGame Over!");
                    System.out.println("Final score: " + score);
                    System.out.println("Last completed round: " + (round - 1));

                    if (score >= 5) {
                        celebrationDive(score);
                    }

                    System.out.println("\nDo you want to start a new game? (Y/N)");

                    String answer = scanner.nextLine().trim();

                    while (!answer.equalsIgnoreCase("Y") && !answer.equalsIgnoreCase("N")) {
                        System.out.println("Please enter Y or N:");
                        answer = scanner.nextLine().trim();
                    }

                    if (answer.equalsIgnoreCase("Y")) {
                        sequence.clear();
                        score = 0;
                        round = 1;
                        correct = true;
                    } else {
                        playing = false;
                    }

                    break;
                }
            }

            if (!playing) {
                break;
            }

            if (!correct) {
                continue;
            }

            score++;

            System.out.println("Correct!");
            System.out.println("Current score: " + score);

            if (round % 5 == 0) {

                System.out.println("\nYou completed round " + round + "!");
                System.out.println("Do you want to continue? (Y/N)");

                String answer = scanner.nextLine().trim();

                while (!answer.equalsIgnoreCase("Y") &&
                       !answer.equalsIgnoreCase("N")) {
                    System.out.println("Please enter Y or N.");
                    answer = scanner.nextLine().trim();
                }

                if (answer.equalsIgnoreCase("N")) {
                    playing = false;
                }
            }

            round++;
        }

        System.out.println("\nSee you again champ!");
        System.out.println("Final score: " + score);
        System.out.println("Last completed round: " + (round - 1));

        if (score >= 5) {
            System.out.println("Congratulations! Celebration time!");
            celebrationDive(score);
        }

        swiftBot.disableAllButtons();
        swiftBot.disableUnderlights();
        scanner.close();

        System.out.println("Game finished.");
    }

    public static void displaySequence(ArrayList<Integer> sequence)
            throws InterruptedException {

        Thread.sleep(700);

        for (int colour : sequence) {
            swiftBot.setUnderlight(LEDS[colour], COLOURS[colour]);
            Thread.sleep(700);
            swiftBot.setUnderlight(LEDS[colour], new int[]{0, 0, 0});
            Thread.sleep(300);
        }
    }

    public static boolean checkSequence(ArrayList<Integer> sequence)
            throws InterruptedException {

        for (int expected : sequence) {

            Button pressed = getButtonPress();
            int actual = getColourFromButton(pressed);

            if (actual != expected) {
                return false;
            }

            swiftBot.setUnderlight(LEDS[actual], COLOURS[actual]);
            Thread.sleep(300);
            swiftBot.setUnderlight(LEDS[actual], new int[]{0, 0, 0});
        }

        return true;
    }

    public static Button getButtonPress() throws InterruptedException {

        buttonQueue.clear();

        swiftBot.enableButton(Button.A,
                () -> buttonQueue.offer(Button.A));

        swiftBot.enableButton(Button.B,
                () -> buttonQueue.offer(Button.B));

        swiftBot.enableButton(Button.X,
                () -> buttonQueue.offer(Button.X));

        swiftBot.enableButton(Button.Y,
                () -> buttonQueue.offer(Button.Y));

        Button pressed = buttonQueue.take();

        swiftBot.disableAllButtons();

        System.out.println("You pressed: " + pressed);

        return pressed;
    }

    public static int getColourFromButton(Button button) {

        switch (button) {
            case A:
                return 0;
            case B:
                return 1;
            case X:
                return 2;
            case Y:
                return 3;
            default:
                return -1;
        }
    }

    public static void celebrationDive(int score)
            throws InterruptedException {

        int speed;

        if (score < 5) {
            speed = 40;
        } else if (score >= 10) {
            speed = 100;
        } else {
            speed = score * 10;
        }

        System.out.println("Celebration speed: " + speed);

        Random celebrationRandom = new Random();

        for (int i = 0; i < 2; i++) {
            int colour = celebrationRandom.nextInt(4);
            swiftBot.setUnderlight(LEDS[colour], COLOURS[colour]);
            Thread.sleep(400);
            swiftBot.disableUnderlights();
        }

        swiftBot.move(-speed, speed, TURN_45_MS);
        swiftBot.move(speed, speed, MOVE_30CM_MS);
        swiftBot.move(speed, -speed, TURN_90_MS);
        swiftBot.move(speed, speed, MOVE_30CM_MS);
        swiftBot.move(-speed, speed, TURN_45_MS);

        for (int i = 0; i < 2; i++) {
            int colour = celebrationRandom.nextInt(4);
            swiftBot.setUnderlight(LEDS[colour], COLOURS[colour]);
            Thread.sleep(400);
            swiftBot.disableUnderlights();
        }

        System.out.println("Celebration completed!");
    }
}
