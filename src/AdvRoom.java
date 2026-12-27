/*
 * File: AdvRoom.java
 * ------------------
 * This file defines a class that models a single room in the
 * Adventure game.
 */

import java.io.File;
import java.util.ArrayList;
import java.util.Scanner;

/* Class: AdvRoom */
/**
 * This class defines a single room in the Adventure game. A room is
 * characterized by the following properties:
 *
 * <ul>
 * <li>A room number, which must be greater than zero
 * <li>Its name, which is a one-line string identifying the room
 * <li>Its description, which is a multiline array describing the room
 * <li>A list of objects contained in the room
 * <li>A flag indicating whether the room has been visited
 * <li>A motion table specifying the exits and where they lead </li>
 *
 * The external format of the room data file is described in the assignment
 * handout. The comments on the methods exported by this class show how to use
 * the initialized data structure.
 */
public class AdvRoom {

    public AdvRoom(int roomNumber, String name, String[] description, AdvMotionTableEntry[] motionTable) {
        this.roomNumber = roomNumber;
        this.name = name;
        this.description = description;
        this.motionTable = motionTable;
    }

    /* Method: getRoomNumber() */
    /**
     * Returns the room number.
     *
     * @usage int roomNumber = room.getRoomNumber();
     * @return The room number
     */
    public int getRoomNumber() {
        return this.roomNumber;
    }

    /* Method: getName() */
    /**
     * Returns the room name, which is its one-line description.
     *
     * @usage String name = room.getName();
     * @return The room name
     */
    public String getName() {
        return this.name;
    }

    /* Method: getDescription() */
    /**
     * Returns an array of strings that correspond to the long description of
     * the room (including the list of the objects in the room).
     *
     * @usage String[] description = room.getDescription();
     * @return An array of strings giving the long description of the room
     */
    public String[] getDescription() {
        return this.description;
    }

    /* Method: addObject(obj) */
    /**
     * Adds an object to the list of objects in the room.
     *
     * @usage room.addObject(obj);
     * @param The
     *            AdvObject to be added
     */
    public void addObject(AdvObject obj) {
        advObjects.add(obj);
    }

    /* Method: removeObject(obj) */
    /**
     * Removes an object from the list of objects in the room.
     *
     * @usage room.removeObject(obj);
     * @param The
     *            AdvObject to be removed
     */
    public void removeObject(AdvObject obj) {
        advObjects.remove(obj);
    }

    /* Method: containsObject(obj) */
    /**
     * Checks whether the specified object is in the room.
     *
     * @usage if (room.containsObject(obj)) . . .
     * @param The
     *            AdvObject being tested
     * @return true if the object is in the room, and false otherwise
     */
    public boolean containsObject(AdvObject obj) {
        return advObjects.contains(obj);
    }

    /* Method: getObjectCount() */
    /**
     * Returns the number of objects in the room.
     *
     * @usage int nObjects = room.getObjectCount();
     * @return The number of objects in the room
     */
    public int getObjectCount() {
        return advObjects.size();
    }

    /* Method: getObject(index) */
    /**
     * Returns the specified element from the list of objects in the room.
     *
     * @usage AdvObject obj = room.getObject(index);
     * @return The AdvObject at the specified index position
     */
    public AdvObject getObject(int index) {
        return advObjects.get(index);
    }

    /* Method: setVisited(flag) */
    /**
     * Sets the flag indicating that this room has been visited according to the
     * value of the parameter. Calling setVisited(true) means that the room has
     * been visited; calling setVisited(false) restores its initial unvisited
     * state.
     *
     * @usage room.setVisited(flag);
     * @param flag
     *            The new state of the "visited" flag
     */
    public void setVisited(boolean flag) {
        this.visited = flag;
    }

    /* Method: hasBeenVisited() */
    /**
     * Returns true if the room has previously been visited.
     *
     * @usage if (room.hasBeenVisited()) . . .
     * @return true if the room has been visited; false otherwise
     */
    public boolean hasBeenVisited() {
        return this.visited;
    }

    /* Method: getMotionTable() */
    /**
     * Returns the motion table associated with this room, which is an array of
     * directions, room numbers, and enabling objects stored in a
     * AdvMotionTableEntry.
     *
     * @usage AdvMotionTableEntry[] motionTable = room.getMotionTable();
     * @return The array of motion table entries associated with this room
     */
    public AdvMotionTableEntry[] getMotionTable() {
        return this.motionTable;
    }

    /**
     * Returns a directory path of the image file of this room
     *
     * @return a directory path of the image file of this room
     */
    public File getImageFile() {
        return this.imageFile;
    }

    /* Method: readFromFile(rd) */
    /**
     * Reads the data for this room from the Scanner scan, which must have been
     * opened by the caller. This method returns a room if the room
     * initialization is successful; if there are no more rooms to read,
     * readFromFile returns null.
     *
     * @usage AdvRoom room = AdvRoom.readFromFile(scan);
     * @param scan
     *            A scanner open on the rooms data file
     * @return a room if successfully read; null if at end of file
     * @throws Exception
     */
    public static AdvRoom readFromFile(Scanner scan) {

        if (!scan.hasNextLine()) {
            return null;
        }

        int roomNumber = Integer.parseInt(scan.nextLine());
        String name = scan.nextLine();

        ArrayList<String> descList = new ArrayList<>();
        while (scan.hasNextLine()) {
            String line = scan.nextLine();
            if (line.equals("-----")) {
                break;
            }
            descList.add(line);
        }

        String[] description = descList.toArray(new String[0]);

        ArrayList<AdvMotionTableEntry> list = new ArrayList<>();
        while (scan.hasNextLine()) {
            String line = scan.nextLine().trim();
            if (line.isEmpty()) {
                break;
            }

            String[] parts = line.split("\\s+");
            String dir = parts[0];
            String roomPart = parts[1];

            int destinationRoom;
            String keyName = null;

            if (roomPart.contains("/")) {
                String[] subParts = roomPart.split("/");
                destinationRoom = Integer.parseInt(subParts[0]);
                keyName = subParts[1];
            } else {
                destinationRoom = Integer.parseInt(roomPart);
            }

            list.add(new AdvMotionTableEntry(dir, destinationRoom, keyName));
        }

        AdvMotionTableEntry[] motionTable = list.toArray(new AdvMotionTableEntry[0]);
        AdvRoom advRoom = new AdvRoom(roomNumber, name, description, motionTable);

        try {
            advRoom.imageFile = ImageGenerator.getImage(advRoom);
        } catch (Exception e) {
            System.err.println("Warning: Failed to generate image for " + advRoom.getName());
            e.printStackTrace();
            advRoom.imageFile = null;
        }
        return advRoom;
    }

    /* Private instance variables */
    // Add your own instance variables here
    private int roomNumber;
    private String name;
    private String[] description;
    private ArrayList<AdvObject> advObjects = new ArrayList<AdvObject>();
    private boolean visited = false;
    private AdvMotionTableEntry[] motionTable;
    private File imageFile;
}
