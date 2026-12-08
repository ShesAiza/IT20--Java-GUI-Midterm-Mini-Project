
package roomreservationrecorder;

public class RoomReservationRecorder {

    
    
        
    // MANUALLY IMPLEMENTED ARRAY
    private final Room[] rooms = new Room[100];
    private int roomCount = 0;

    // MANUALLY IMPLEMENTED CIRCULAR QUEUE
    private final Booking[] bookingQueue = new Booking[100];
    private int front = 0;
    private int rear = -1;
    private int queueCount = 0;

    // FILE STORAGE LOCATION
    private static final java.nio.file.Path DATA_FILE =
    java.nio.file.Paths.get(
        System.getProperty("user.home"),
        "Documents",
        "FILE HANDLINGS DATU&LIBAGO",
        "reservation&bookings.txt"
    );
    
    
    // ROOM RECORD
    public static class Room {
        public int roomNumber;
        public String roomType;
        public double price;
        public String status;
        public String guestName;

        public Room(int number, String type, double price) {
            this.roomNumber = number;
            this.roomType = type;
            this.price = price;
            this.status = "Available";
            this.guestName = "";
        }
    }

    
    
    // BOOKING RECORD
    public static class Booking {
        public int roomNumber;
        public String guestName;

        public Booking(int number, String guest) {
            roomNumber = number;
            guestName = guest;
        }
    }

    // ADD ROOM
    public boolean addRoom(int number, String type, double price) {

        if (number <= 0 || price <= 0 ||
            type == null || type.trim().isEmpty() ||
            roomCount == rooms.length) {
            return false;
        }

        if (searchRoom(number) != -1) {
            return false;
        }

       rooms[roomCount] = new Room(number, type, price);
    roomCount++;

    saveToFile();

    return true;
    }

    
    // EDIT ROOM
    public boolean updateRoom(int oldNumber, int newNumber,
                          String newType, double newPrice) {

    int index = searchRoom(oldNumber);

    if (index == -1 || newNumber <= 0 ||
        newPrice <= 0 || newType == null ||
        newType.trim().isEmpty()) {
        return false;
    }

    // Prevent duplicate room numbers
    int duplicateIndex = searchRoom(newNumber);

    if (duplicateIndex != -1 && duplicateIndex != index) {
        return false;
    }

    // Update pending bookings if room number changes
    if (oldNumber != newNumber) {
        for (int i = 0; i < queueCount; i++) {
            int position = (front + i) % bookingQueue.length;

            if (bookingQueue[position].roomNumber == oldNumber) {
                bookingQueue[position].roomNumber = newNumber;
            }
        }
    }

    rooms[index].roomNumber = newNumber;
    rooms[index].roomType = newType.trim();
    rooms[index].price = newPrice;
    
    saveToFile();

    return true;
    }

    // DELETE ROOM
    public boolean deleteRoom(int number) {

    int index = searchRoom(number);

    if (index == -1) {
        return false;
    }

    // Do not delete occupied rooms
    if (rooms[index].status.equals("Occupied")) {
        return false;
    }

    // Do not delete rooms with pending bookings
    for (int i = 0; i < queueCount; i++) {
        int position = (front + i) % bookingQueue.length;

        if (bookingQueue[position].roomNumber == number) {
            return false;
        }
    }

    // Shift remaining rooms to the left
    for (int i = index; i < roomCount - 1; i++) {
        rooms[i] = rooms[i + 1];
    }

    rooms[roomCount - 1] = null;
    roomCount--;

    saveToFile();
    
    return true;
    }

     // MANUAL INSERTION SORT 
  public void sortRoomsByNumber() {

        for (int i = 1; i < roomCount; i++) {

            Room key = rooms[i];
            int j = i - 1;

               while (j >= 0 &&
                   rooms[j].roomNumber > key.roomNumber) {

                rooms[j + 1] = rooms[j];
                j--;
            }

            rooms[j + 1] = key;
        }
    }

  
    // MANUAL LINEAR SEARCH
    public int searchRoom(int number) {

        for (int i = 0; i < roomCount; i++) {
            if (rooms[i].roomNumber == number) {
                return i;
            }
        }

        return -1;
    }

    // GET ROOM
    public Room getRoomAt(int index) {

        if (index < 0 || index >= roomCount) {
            return null;
        }

        return rooms[index];
    }

    // GET TOTAL ROOMS
    public int getSize() {
        return roomCount;
    }

    // ASSIGN ROOM
    public boolean assignRoom(int roomNumber, String guestName) {

    int index = searchRoom(roomNumber);

    if (index == -1 ||
        guestName == null ||
        guestName.trim().isEmpty()) {
        return false;
    }

    Room room = rooms[index];

    // Room is already occupied
    if (room.status.equalsIgnoreCase("Occupied")) {
        return false;
    }

    guestName = guestName.trim();

    // Check pending bookings for this room
    // The FIRST person who booked gets priority.
    for (int i = 0; i < queueCount; i++) {

        int position = (front + i) % bookingQueue.length;

        Booking booking = bookingQueue[position];

        if (booking.roomNumber == roomNumber) {

            // Someone else booked this room first
            if (!booking.guestName.equalsIgnoreCase(guestName)) {
                return false;
            }

            // This is the first booking for this room
            break;
        }
    }

    // Assign room
    room.guestName = guestName;
    room.status = "Occupied";

    saveToFile();
    
    return true;
    }

    // VACATE ROOM
    public boolean vacateRoom(int roomNumber) {

    int index = searchRoom(roomNumber);

    if (index == -1) {
        return false;
    }

    Room room = rooms[index];

    // Remove guest
    room.guestName = "";
    room.status = "Available";

    saveToFile();
    
    return true;
    }

    // COUNT AVAILABLE ROOMS
    public int countAvailableRooms() {

        int count = 0;

        for (int i = 0; i < roomCount; i++) {
            if (rooms[i].status.equals("Available")) {
                count++;
            }
        }

        return count;
    }

    // COUNT OCCUPIED ROOMS
    public int countOccupiedRooms() {

        int count = 0;

        for (int i = 0; i < roomCount; i++) {
            if (rooms[i].status.equals("Occupied")) {
                count++;
            }
        }

        return count;
    }

   // ADD BOOKING TO QUEUE
    public boolean enqueueBooking(int number, String guest) {

    int index = searchRoom(number);

    if (index == -1 ||
        guest == null ||
        guest.trim().isEmpty() ||
        queueCount == bookingQueue.length ||
        !rooms[index].status.equals("Available")) {
        return false;
    }

    rear = (rear + 1) % bookingQueue.length;

    bookingQueue[rear] =
            new Booking(number, guest.trim());

    queueCount++;

    saveToFile();
    
    return true;
    }

    // PROCESS NEXT BOOKING - FIFO
    public Booking dequeueBooking() {

    if (queueCount == 0) {
        return null;
    }

    Booking next = bookingQueue[front];

    int index = searchRoom(next.roomNumber);

    // Do not remove the first booking if
    // the room cannot be assigned yet.
    if (index == -1 ||
        !rooms[index].status.equals("Available")) {
        return null;
    }

    // Assign the room to the first person in the queue
    rooms[index].guestName = next.guestName;
    rooms[index].status = "Occupied";

    // Remove the processed booking
    bookingQueue[front] = null;

    front = (front + 1) % bookingQueue.length;
    queueCount--;

    saveToFile();
    
    return next;
    }

    // VIEW NEXT BOOKING
    public Booking peekBooking() {

        if (queueCount == 0) {
            return null;
        }

        return bookingQueue[front];
    }

    // QUEUE COUNT
    public int getQueueCount() {
        return queueCount;
    }
    
    
    // SAVE ROOMS AND BOOKINGS
    public void saveToFile() {

    try {

        // CREATE FOLDER IF IT DOES NOT EXIST
        java.nio.file.Files.createDirectories(
            DATA_FILE.getParent()
        );

        // OVERWRITE FILE WITH CURRENT RECORDS
        try (java.io.BufferedWriter writer =
            java.nio.file.Files.newBufferedWriter(
                DATA_FILE,
                java.nio.charset.StandardCharsets.UTF_8,
                java.nio.file.StandardOpenOption.CREATE,
                java.nio.file.StandardOpenOption.TRUNCATE_EXISTING,
                java.nio.file.StandardOpenOption.WRITE
            )) {

            // SAVE ALL ROOM RECORDS
            for (int i = 0; i < roomCount; i++) {

                Room room = rooms[i];

                writer.write(
                    "ROOM|" +
                    room.roomNumber + "|" +
                    encodeText(room.roomType) + "|" +
                    room.price + "|" +
                    encodeText(room.status) + "|" +
                    encodeText(room.guestName)
                );

                writer.newLine();
            }

            // SAVE PENDING BOOKINGS IN FIFO ORDER
            for (int i = 0; i < queueCount; i++) {

                int position =
                    (front + i) % bookingQueue.length;

                Booking booking = bookingQueue[position];

                writer.write(
                    "BOOKING|" +
                    booking.roomNumber + "|" +
                    encodeText(booking.guestName)
                );

                writer.newLine();
            }
        }

    } catch (java.io.IOException e) {

        javax.swing.JOptionPane.showMessageDialog(
            null,
            "Unable to save reservation records:\n"
            + e.getMessage()
        );
    }
    }

    // CONVERT TEXT INTO FILE-SAFE FORMAT
    private static String encodeText(String value) {

    if (value == null) {
        value = "";
    }

    return java.util.Base64.getEncoder().encodeToString(
        value.getBytes(java.nio.charset.StandardCharsets.UTF_8)
    );
}

// CONVERT FILE TEXT BACK TO NORMAL TEXT
private static String decodeText(String value) {

    return new String(
        java.util.Base64.getDecoder().decode(value),
        java.nio.charset.StandardCharsets.UTF_8
    );
}


// LOAD ROOMS AND BOOKINGS FROM FILE
public void loadFromFile() {

    // CHECK IF FILE EXISTS
    if (!java.nio.file.Files.exists(DATA_FILE)) {
        return;
    }

    // CLEAR CURRENT ROOM ARRAY
    for (int i = 0; i < rooms.length; i++) {
        rooms[i] = null;
    }

    // CLEAR CURRENT BOOKING QUEUE
    for (int i = 0; i < bookingQueue.length; i++) {
        bookingQueue[i] = null;
    }

    roomCount = 0;
    front = 0;
    rear = -1;
    queueCount = 0;

    try (java.io.BufferedReader reader =
        java.nio.file.Files.newBufferedReader(
            DATA_FILE,
            java.nio.charset.StandardCharsets.UTF_8
        )) {

        String line;

        while ((line = reader.readLine()) != null) {

            try {

                String[] parts = line.split("\\|", -1);

                // RESTORE ROOM RECORD
                if (parts[0].equals("ROOM") &&
                    parts.length == 6 &&
                    roomCount < rooms.length) {

                    int number =
                        Integer.parseInt(parts[1]);

                    String type =
                        decodeText(parts[2]);

                    double price =
                        Double.parseDouble(parts[3]);

                    String status =
                        decodeText(parts[4]);

                    String guest =
                        decodeText(parts[5]);

                    Room room = new Room(
                        number, type, price
                    );

                    room.status = status;
                    room.guestName = guest;

                    rooms[roomCount] = room;
                    roomCount++;
                }

                // RESTORE PENDING BOOKING
                else if (parts[0].equals("BOOKING") &&
                         parts.length == 3 &&
                         queueCount < bookingQueue.length) {

                    int number =
                        Integer.parseInt(parts[1]);

                    String guest =
                        decodeText(parts[2]);

                    // DO NOT RESTORE BOOKING FOR MISSING ROOM
                    if (searchRoom(number) != -1) {

                        rear = (rear + 1)
                            % bookingQueue.length;

                        bookingQueue[rear] =
                            new Booking(number, guest);

                        queueCount++;
                    }
                }

            } catch (RuntimeException invalidLine) {

                System.err.println(
                    "Skipping invalid record: " + line
                );
            }
        }

    } catch (java.io.IOException e) {

        javax.swing.JOptionPane.showMessageDialog(
            null,
            "Unable to load reservation records:\n"
            + e.getMessage()
        );
    }
    }


    // MAIN METHOD
    public static void main(String[] args) {

        javax.swing.SwingUtilities.invokeLater(() -> {
        AdminLogin login = new AdminLogin();
        login.setVisible(true);
    });
    }
    public Booking getBookingAt(int position) {
    if (position < 0 || position >= queueCount) {
        return null;
    }

    int actualPosition = (front + position) % bookingQueue.length;
    return bookingQueue[actualPosition];
    }
    
    
}



    