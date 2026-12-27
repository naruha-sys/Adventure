/*
 * File: Adventure.java
 * --------------------
 * This program plays the Adventure game from Assignment #4.
 */

import java.awt.BorderLayout;
import java.awt.Image;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Scanner;

import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/* Class: Adventure */
/**
 * This class is the main program class for the Adventure game.
 */
public class Adventure {

    // Use this scanner for any console input
    private static Scanner scan = new Scanner(System.in);

    /**
     * This method is used only to test the program
     */
    public static void setScanner(Scanner theScanner) {
        scan = theScanner;
    }

    /**
     * Runs the adventure program
     */
    public static void main(String[] args) {
        System.out.print("What will be your adventure today?");
        Adventure adventure = new Adventure();
        adventure.run();
    }

    /* Method: executeMotionCommand(direction) */
    /**
     * Executes a motion command. This method is called from the
     * AdvMotionCommand class to move to a new room.
     *
     * @param direction
     *            The string indicating the direction of motion
     */
    public void executeMotionCommand(String direction) {
        if (currentRoom == null) {
            return;
        }

        AdvMotionTableEntry[] advMotionEntry = currentRoom.getMotionTable();
        if (advMotionEntry == null) {
            return;
        }

        String targetDir = direction;
        if (synonymsMap.containsKey(direction)) {
            targetDir = synonymsMap.get(direction);
        }

        for (int i = 0; i < advMotionEntry.length; i++) {
            AdvMotionTableEntry entry = advMotionEntry[i];
            if (entry.getDirection().equals(targetDir)) {
                String requiredKey = entry.getKeyName();

                if (requiredKey != null) {
                    boolean hasKey = false;
                    for (AdvObject item : inventory) {
                        if (item.getName().equalsIgnoreCase(requiredKey)) {
                            hasKey = true;
                            break;
                        }
                    }

                    if (!hasKey) {
                        continue;
                    }
                }

                currentRoom.setVisited(true);
                currentRoom = roomHash.get(advMotionEntry[i].getDestinationRoom());
                outputDescription();

                AdvMotionTableEntry[] table = currentRoom.getMotionTable();
                if (table != null && table.length > 0 && table[0].getDirection().equals("FORCED")) {
                    int nextRoomNum = table[0].getDestinationRoom();
                    if (nextRoomNum == 0) {
                        System.out.println("The game is over.");
                        playing = false;
                        return;
                    }
                    currentRoom = roomHash.get(nextRoomNum);
                    outputDescription();
                }
                return;
            }
        }
        System.out.println("Unavailable direction.");
    }

    /* Method: executeQuitCommand() */
    /**
     * Implements the QUIT command. This command should ask the user to confirm
     * the quit request and, if so, should exit from the play method. If not,
     * the program should continue as usual.
     */
    public void executeQuitCommand() {
        System.out.print("Are you sure (Y/N)?");
        String response = scan.nextLine().trim().toLowerCase();
        if (response.startsWith("y")) {
            playing = false;
        }
    }

    /* Method: executeHelpCommand() */
    /**
     * Implements the HELP command. Your code must include some help text for
     * the user.
     */
    public void executeHelpCommand() {
        System.out.println("--- ADVENTURE HELP ---");
        System.out.println("You can move by typing directions like NORTH, SOUTH, EAST, WEST, UP, DOWN, and IN.");
        System.out.println("Other commands:");
        System.out.println("  LOOK (L)      - Examine the room and its contents.");
        System.out.println("  INVENTORY (I) - See what items you are carrying.");
        System.out.println("  TAKE          - Pick up an object.");
        System.out.println("  DROP          - Drop an object.");
        System.out.println("  QUIT (Q)      - Quit the game.");
        System.out.println("----------------------");
    }

    /* Method: executeLookCommand() */
    /**
     * Implements the LOOK command. This method should give the full description
     * of the room and its contents.
     */
    public void executeLookCommand() {
        if (currentRoom == null) {
            return;
        }
        for (String line : currentRoom.getDescription()) {
            System.out.println(line);
        }

        for (int i = 0; i < currentRoom.getObjectCount(); i++) {
            System.out.println("There is " + currentRoom.getObject(i).getDescription() + ".");
        }

        if (currentRoom != null) {
            updateRoomImage(currentRoom.getImageFile());
        }
    }

    /* Method: executeInventoryCommand() */
    /**
     * Implements the INVENTORY command. This method should display a list of
     * what the user is carrying.
     */
    public void executeInventoryCommand() {
        if (inventory.isEmpty()) {
            System.out.println("You are empty-handed.");
        } else {
            System.out.println("Here is the list of the objects that you carry:");
            for (AdvObject item : inventory) {
                System.out.println(item.getName() + ": " + item.getDescription());
            }
        }
    }

    /* Method: executeTakeCommand(obj) */
    /**
     * Implements the TAKE command. This method should check that the object is
     * in the room and deliver a suitable message if not.
     *
     * @param obj
     *            The AdvObject you want to take
     */
    public void executeTakeCommand(AdvObject obj) {
        if (obj == null) {
            System.out.println("Take what?");
            return;
        }

        for (int i = 0; i < currentRoom.getObjectCount(); i++) {
            if (currentRoom.getObject(i).equals(obj)) {
                currentRoom.removeObject(obj);
                inventory.add(obj);
                System.out.println("Taken.");
                return;
            }
        }
        System.out.println("I see no " + obj.getName() + " here.");
    }

    /* Method: executeDropCommand(obj) */
    /**
     * Implements the DROP command. This method should check that the user is
     * carrying the object and deliver a suitable message if not.
     *
     * @param obj
     *            The AdvObject you want to drop
     */
    public void executeDropCommand(AdvObject obj) {
        if (obj == null) {
            System.out.println("Drop what?");
            return;
        }

        for (int i = 0; i < inventory.size(); i++) {
            if (inventory.get(i).equals(obj)) {
                currentRoom.addObject(obj);
                inventory.remove(obj);
                System.out.println("Dropped.");
                return;
            }
        }
        System.out.println("You're not carrying that.");
    }


    /**
     * Reads each files and inputs, and commits the adventure program
     */
    private void run() {
        setupImageWindow();

        String input = scan.nextLine().toLowerCase();

        File roomFile = new File(input + "Rooms.txt");

        try (Scanner roomScan = new Scanner(roomFile)) {
            while (roomScan.hasNextLine()) {
                AdvRoom advRoom = AdvRoom.readFromFile(roomScan);
                roomHash.put(advRoom.getRoomNumber(), advRoom);
            }
            currentRoom = roomHash.get(1);
            outputDescription();

        } catch (FileNotFoundException e) {
            System.err.println("Error: Can't find any files");
            e.printStackTrace();
            return;
        }

        if (!input.equals("tiny")) {
            File objectFile = new File(input + "Objects.txt");
            File synonymFile = new File(input + "Synonyms.txt");

            try (Scanner objectScan = new Scanner(objectFile)) {
                while (objectScan.hasNextLine()) {
                    AdvObject advObject = AdvObject.readFromFile(objectScan);
                    objectHash.put(advObject.getName(), advObject);
                    roomHash.get(advObject.getInitialLocation()).addObject(advObject);
                }
            } catch (FileNotFoundException e) {
                System.err.println("Error: Can't find any files");
                e.printStackTrace();
                return;
            }

            try (Scanner synonymScan = new Scanner(synonymFile)) {
                while (synonymScan.hasNextLine()) {
                    String line = synonymScan.nextLine().trim();
                    if (line.isEmpty()) {
                        continue;
                    }

                    String[] parts = line.split("=");
                    if (parts.length == 2) {
                        synonymsMap.put(parts[0].trim(), parts[1].trim());
                    }
                }
            } catch (FileNotFoundException e) {
                System.err.println("Error: Can't find any files");
                e.printStackTrace();
                return;
            }
        }

        while (playing && scan.hasNextLine()) {
            String line = scan.nextLine().trim().toUpperCase();
            if (line.isEmpty()) {
                continue;
            }

            AdvCommand command = null;
            AdvObject obj = null;

            if (line.contains(" ")) {
                String[] words = line.split("[\\s　]+");
                line = words[0];
                if (words.length > 1) {
                    obj = objectHash.get(words[1]);
                }
            }

            if (synonymsMap.containsKey(line)) {
                line = synonymsMap.get(line);
            }

            switch (line) {
                case "QUIT":
                    command = AdvCommand.QUIT;
                    break;
                case "LOOK":
                    command = AdvCommand.LOOK;
                    break;
                case "INVENTORY":
                    command = AdvCommand.INVENTORY;
                    break;
                case "HELP":
                    command = AdvCommand.HELP;
                    break;
                case "TAKE":
                    command = AdvCommand.TAKE;
                    break;
                case "DROP":
                    command = AdvCommand.DROP;
                    break;
            }

            if (command == null && currentRoom != null) {
                for (AdvRoom advRoom : roomHash.values()) {
                    for (AdvMotionTableEntry value : advRoom.getMotionTable()) {
                        if (value.getDirection().equals(line)) {
                            command = new AdvMotionCommand(line);
                            break;
                        }
                    }
                }
            }

            if (command == null) {
                System.out.println("I don't understand that command.");
                continue;
            }

            if (command != null) {
                command.execute(this, obj);
            }
        }
    }

    /**
     * Outputs the description for a room
     */
    private void outputDescription() {
        if (currentRoom.hasBeenVisited()) {
            System.out.println(currentRoom.getName());
        } else {
            for (String descLine : currentRoom.getDescription()) {
                System.out.println(descLine);
            }
        }

        for (int i = 0; i < currentRoom.getObjectCount(); i++) {
            System.out.println("There is " + currentRoom.getObject(i).getDescription() + ".");
        }

        if (currentRoom != null) {
            updateRoomImage(currentRoom.getImageFile());
        }
    }

    /**
     * Setup the image window to show the room view
     */
    private void setupImageWindow() {
        if (imageFrame == null) {
            imageFrame = new JFrame("Adventure Game: Room View");
            imageFrame.setSize(500, 500);
            imageFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            JPanel panel = new JPanel(new BorderLayout());
            imageLabel = new JLabel();
            if (imageLabel != null) {
                imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
            }
            panel.add(imageLabel, BorderLayout.CENTER);
            imageFrame.add(panel);
            imageFrame.setVisible(true);
        }
    }

    /**
     * Updates the room image that is shown on the image window
     *
     * @param imageFile
     */
    private void updateRoomImage(File imageFile) {
        if (imageFrame == null || imageLabel == null) {
            return;
        }

        if (imageFile != null && imageFile.exists()) {
            ImageIcon icon = new ImageIcon(imageFile.getAbsolutePath());
            Image img = icon.getImage().getScaledInstance(450, 450, Image.SCALE_SMOOTH);
            imageLabel.setIcon(new ImageIcon(img));
        } else {
            imageLabel.setIcon(null);
            imageLabel.setText("No Image");
        }
    }

    /* Private instance variables */
    // Add your own instance variables here
    private HashMap<Integer, AdvRoom> roomHash = new HashMap<>();
    private HashMap<String, AdvObject> objectHash = new HashMap<>();
    private HashMap<String, String> synonymsMap = new HashMap<>();
    private AdvRoom currentRoom;
    private ArrayList<AdvObject> inventory = new ArrayList<>();
    private boolean playing = true;
    private JFrame imageFrame;
    private JLabel imageLabel;
}
