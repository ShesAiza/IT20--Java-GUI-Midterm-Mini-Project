
package roomreservationrecorder;

public class RoomReservationRecorder {

    // ==========================================
    // MANUALLY IMPLEMENTED ROOM ARRAY
    // ==========================================

    private final Room[] rooms = new Room[100];
    private int roomCount = 0;

    // ==========================================
    // MANUALLY IMPLEMENTED CIRCULAR QUEUE
    // ==========================================

    private final Booking[] bookingQueue = new Booking[100];

    private int front = 0;
    private int rear = -1;
    private int queueCount = 0;

    // ==========================================
    // FILE STORAGE LOCATION
    // ==========================================

    private static final java.nio.file.Path DATA_FILE =
        java.nio.file.Paths.get(
            System.getProperty("user.home"),
            "Documents",
            "FILE HANDLINGS DATU&LIBAGO",
            "reservation&bookings.txt"
        );

    // ==========================================
    // ROOM RECORD
    // ==========================================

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

    // ==========================================
    // BOOKING RECORD
    // ==========================================

    public static class Booking {

        public int roomNumber;
        public String guestName;

        public Booking(int number, String guest) {

            roomNumber = number;
            guestName = guest;
        }
    }

    // ==========================================
    // TEMPORARY SORTED BOOKING RECORD
    // ==========================================

    private static class SavedBooking {

        Booking booking;
        int queuePosition;

        SavedBooking(Booking booking, int queuePosition) {

            this.booking = booking;
            this.queuePosition = queuePosition;
        }
    }

    // ==========================================
    // ADD ROOM
    // ==========================================

    public boolean addRoom(int number, String type, double price) {

        if (number <= 0 ||
            price <= 0 ||
            type == null ||
            type.trim().isEmpty() ||
            roomCount >= rooms.length) {

            return false;
        }

        // CHECK DUPLICATE ROOM NUMBER
        if (searchRoom(number) != -1) {
            return false;
        }

        rooms[roomCount] = new Room(
            number, type.trim(), price
        );

        roomCount++;

        saveToFile();

        return true;
    }

    // ==========================================
    // EDIT ROOM
    // ==========================================

    public boolean updateRoom(int oldNumber, int newNumber,
                              String newType, double newPrice) {

        int index = searchRoom(oldNumber);

        if (index == -1 ||
            newNumber <= 0 ||
            newPrice <= 0 ||
            newType == null ||
            newType.trim().isEmpty()) {

            return false;
        }

        // PREVENT DUPLICATE ROOM NUMBERS
        int duplicateIndex = searchRoom(newNumber);

        if (duplicateIndex != -1 &&
            duplicateIndex != index) {

            return false;
        }

        // UPDATE PENDING BOOKINGS
        if (oldNumber != newNumber) {

            for (int i = 0; i < queueCount; i++) {

                int position =
                    (front + i) % bookingQueue.length;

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

    // ==========================================
    // DELETE ROOM
    // ==========================================

    
    // DELETE ROOM AND ITS PENDING BOOKINGS
    public boolean deleteRoom(int number) {

    int index = searchRoom(number);

    // CHECK IF ROOM EXISTS
    if (index == -1) {
        return false;
    }

    // DO NOT DELETE OCCUPIED ROOMS
    if (rooms[index].status.equalsIgnoreCase("Occupied")) {
        return false;
    }

    // TEMPORARY ARRAY TO KEEP OTHER BOOKINGS
    Booking[] remainingBookings =
        new Booking[bookingQueue.length];

    int newCount = 0;

    // KEEP BOOKINGS THAT DO NOT BELONG TO THIS ROOM
    for (int i = 0; i < queueCount; i++) {

        int position =
            (front + i) % bookingQueue.length;

        Booking booking = bookingQueue[position];

        if (booking.roomNumber != number) {

            remainingBookings[newCount] = booking;
            newCount++;
        }
    }

    // CLEAR OLD BOOKING QUEUE
    for (int i = 0; i < bookingQueue.length; i++) {
        bookingQueue[i] = null;
    }

    // RESTORE REMAINING BOOKINGS IN ORIGINAL FIFO ORDER
    front = 0;
    rear = newCount - 1;
    queueCount = newCount;

    for (int i = 0; i < newCount; i++) {
        bookingQueue[i] = remainingBookings[i];
    }

    // SHIFT REMAINING ROOMS
    for (int i = index; i < roomCount - 1; i++) {
        rooms[i] = rooms[i + 1];
    }

    rooms[roomCount - 1] = null;

    roomCount--;

    // SAVE UPDATED ROOMS AND BOOKINGS
    saveToFile();

    return true;
    }


    // ==========================================
    // MANUAL INSERTION SORT
    // SORT ROOMS BY ROOM NUMBER
    // ==========================================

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

    // ==========================================
    // MANUAL LINEAR SEARCH
    // ==========================================

    public int searchRoom(int number) {

        for (int i = 0; i < roomCount; i++) {

            if (rooms[i].roomNumber == number) {
                return i;
            }
        }

        return -1;
    }

    // ==========================================
    // GET ROOM
    // ==========================================

    public Room getRoomAt(int index) {

        if (index < 0 || index >= roomCount) {
            return null;
        }

        return rooms[index];
    }

    // ==========================================
    // GET TOTAL ROOMS
    // ==========================================

    public int getSize() {
        return roomCount;
    }

    // ==========================================
    // ASSIGN ROOM
    // ==========================================

    public boolean assignRoom(int roomNumber, String guestName) {

        int index = searchRoom(roomNumber);

        if (index == -1 ||
            guestName == null ||
            guestName.trim().isEmpty()) {

            return false;
        }

        Room room = rooms[index];

        // ROOM ALREADY OCCUPIED
        if (room.status.equalsIgnoreCase("Occupied")) {
            return false;
        }

        guestName = guestName.trim();

        // CHECK FIRST BOOKING FOR THIS ROOM
        for (int i = 0; i < queueCount; i++) {

            int position =
                (front + i) % bookingQueue.length;

            Booking booking = bookingQueue[position];

            if (booking.roomNumber == roomNumber) {

                // FIRST BOOKER HAS PRIORITY
                if (!booking.guestName.equalsIgnoreCase(guestName)) {
                    return false;
                }

                break;
            }
        }

        // ASSIGN ROOM
        room.guestName = guestName;
        room.status = "Occupied";

        saveToFile();

        return true;
    }

    // ==========================================
    // VACATE ROOM
    // ==========================================

    public boolean vacateRoom(int roomNumber) {

        int index = searchRoom(roomNumber);

        if (index == -1) {
            return false;
        }

        Room room = rooms[index];

        room.guestName = "";
        room.status = "Available";

        saveToFile();

        return true;
    }

    // ==========================================
    // COUNT AVAILABLE ROOMS
    // ==========================================

    public int countAvailableRooms() {

        int count = 0;

        for (int i = 0; i < roomCount; i++) {

            if (rooms[i].status.equals("Available")) {
                count++;
            }
        }

        return count;
    }

    // ==========================================
    // COUNT OCCUPIED ROOMS
    // ==========================================

    public int countOccupiedRooms() {

        int count = 0;

        for (int i = 0; i < roomCount; i++) {

            if (rooms[i].status.equals("Occupied")) {
                count++;
            }
        }

        return count;
    }

    // ==========================================
    // ADD BOOKING TO CIRCULAR QUEUE
    // ==========================================

    public boolean enqueueBooking(int number, String guest) {

        int index = searchRoom(number);

        if (index == -1 ||
            guest == null ||
            guest.trim().isEmpty() ||
            queueCount >= bookingQueue.length ||
            !rooms[index].status.equals("Available")) {

            return false;
        }

        // ADD TO REAR OF QUEUE
        rear = (rear + 1) % bookingQueue.length;

        bookingQueue[rear] =
            new Booking(number, guest.trim());

        queueCount++;

        saveToFile();

        return true;
    }

    // ==========================================
    // PROCESS NEXT BOOKING - FIFO
    // ==========================================

    public Booking dequeueBooking() {

        if (queueCount == 0) {
            return null;
        }

        Booking next = bookingQueue[front];

        int index = searchRoom(next.roomNumber);

        // DO NOT REMOVE BOOKING IF ROOM IS UNAVAILABLE
        if (index == -1 ||
            !rooms[index].status.equals("Available")) {

            return null;
        }

        // ASSIGN ROOM TO FIRST PERSON IN QUEUE
        rooms[index].guestName = next.guestName;
        rooms[index].status = "Occupied";

        // REMOVE FIRST BOOKING
        bookingQueue[front] = null;

        front = (front + 1) % bookingQueue.length;

        queueCount--;

        saveToFile();

        return next;
    }

    // ==========================================
    // VIEW NEXT BOOKING
    // ==========================================

    public Booking peekBooking() {

        if (queueCount == 0) {
            return null;
        }

        return bookingQueue[front];
    }

    // ==========================================
    // QUEUE COUNT
    // ==========================================

    public int getQueueCount() {
        return queueCount;
    }

    // ==========================================
    // GET BOOKING AT POSITION
    // ==========================================

    public Booking getBookingAt(int position) {

        if (position < 0 || position >= queueCount) {
            return null;
        }

        int actualPosition =
            (front + position) % bookingQueue.length;

        return bookingQueue[actualPosition];
    }

    // ==========================================
    // SAVE SORTED ROOMS AND BOOKINGS
    // ==========================================

    public void saveToFile() {

        try {

            // CREATE DOCUMENTS FOLDER
            java.nio.file.Files.createDirectories(
                DATA_FILE.getParent()
            );

            // ==================================
            // COPY ROOMS
            // ==================================

            Room[] sortedRooms = new Room[roomCount];

            for (int i = 0; i < roomCount; i++) {
                sortedRooms[i] = rooms[i];
            }

            // ==================================
            // INSERTION SORT ROOMS
            // ==================================

            for (int i = 1; i < sortedRooms.length; i++) {

                Room key = sortedRooms[i];
                int j = i - 1;

                while (j >= 0 &&
                    sortedRooms[j].roomNumber > key.roomNumber) {

                    sortedRooms[j + 1] = sortedRooms[j];
                    j--;
                }

                sortedRooms[j + 1] = key;
            }

            // ==================================
            // COPY BOOKINGS WITH FIFO POSITIONS
            // ==================================

            SavedBooking[] sortedBookings =
                new SavedBooking[queueCount];

            for (int i = 0; i < queueCount; i++) {

                int position =
                    (front + i) % bookingQueue.length;

                sortedBookings[i] = new SavedBooking(
                    bookingQueue[position],
                    i + 1
                );
            }

            // ==================================
            // INSERTION SORT BOOKINGS
            // ==================================

            for (int i = 1; i < sortedBookings.length; i++) {

                SavedBooking key = sortedBookings[i];
                int j = i - 1;

                while (j >= 0 &&
                    (sortedBookings[j].booking.roomNumber >
                        key.booking.roomNumber ||

                    (sortedBookings[j].booking.roomNumber ==
                        key.booking.roomNumber &&
                     sortedBookings[j].queuePosition >
                        key.queuePosition))) {

                    sortedBookings[j + 1] = sortedBookings[j];
                    j--;
                }

                sortedBookings[j + 1] = key;
            }

            // ==================================
            // WRITE TO FILE
            // ==================================

            try (java.io.BufferedWriter writer =
                java.nio.file.Files.newBufferedWriter(
                    DATA_FILE,
                    java.nio.charset.StandardCharsets.UTF_8,
                    java.nio.file.StandardOpenOption.CREATE,
                    java.nio.file.StandardOpenOption.TRUNCATE_EXISTING,
                    java.nio.file.StandardOpenOption.WRITE
                )) {

                // ROOM SECTION
                writer.write("              ROOM RECORDS");
                writer.newLine();

                writer.write(
                    "=========================================="
                );
                writer.newLine();
                writer.newLine();

                for (int i = 0; i < sortedRooms.length; i++) {

                    Room room = sortedRooms[i];

                    writer.write(
                        (i + 1) + ". ROOM : " +
                        room.roomNumber +
                        " / TYPE: " +
                        escapeField(room.roomType) +
                        " / PRICE: PHP " +
                        room.price +
                        " / STATUS: " +
                        escapeField(room.status) +
                        " / GUEST: " +
                        escapeField(room.guestName)
                    );

                    writer.newLine();
                }

                writer.newLine();

                writer.write(
                    "TOTAL ROOMS: " + roomCount
                );

                writer.newLine();
                writer.newLine();

                writer.write(
                    "=========================================="
                );

                writer.newLine();
                writer.newLine();

                // BOOKING SECTION
                writer.write("             BOOKING RECORDS");
                writer.newLine();

                writer.write(
                    "=========================================="
                );

                writer.newLine();
                writer.newLine();

                for (int i = 0; i < sortedBookings.length; i++) {

                    SavedBooking saved = sortedBookings[i];

                    writer.write(
                        (i + 1) +
                        ". BOOK : ROOM " +
                        saved.booking.roomNumber +
                        " : " +
                        escapeField(saved.booking.guestName) +
                        " / QUEUE POSITION: " +
                        saved.queuePosition
                    );

                    writer.newLine();
                }

                writer.newLine();

                writer.write(
                    "TOTAL PENDING BOOKINGS: " + queueCount
                );

                writer.newLine();

                writer.write(
                    "=========================================="
                );

                writer.newLine();
            }

        } catch (java.io.IOException e) {

            javax.swing.JOptionPane.showMessageDialog(
                null,
                "Unable to save reservation records:\n"
                + e.getMessage()
            );
        }
    }

    // ==========================================
    // ESCAPE SPECIAL CHARACTERS
    // ==========================================

    private static String escapeField(String value) {

        if (value == null) {
            return "";
        }

        return value
            .replace("%", "%25")
            .replace("/", "%2F")
            .replace("\n", "%0A")
            .replace("\r", "%0D");
    }

    // ==========================================
    // RESTORE SPECIAL CHARACTERS
    // ==========================================

    private static String unescapeField(String value) {

        return value
            .replace("%2F", "/")
            .replace("%0A", "\n")
            .replace("%0D", "\r")
            .replace("%25", "%");
    }

    // ==========================================
    // OLD FILE FORMAT SUPPORT
    // ==========================================

    private static String encodeText(String value) {

        if (value == null) {
            value = "";
        }

        return java.util.Base64.getEncoder().encodeToString(
            value.getBytes(
                java.nio.charset.StandardCharsets.UTF_8
            )
        );
    }

    private static String decodeText(String value) {

        return new String(
            java.util.Base64.getDecoder().decode(value),
            java.nio.charset.StandardCharsets.UTF_8
        );
    }

    // ==========================================
    // LOAD SAVED ROOMS AND BOOKINGS
    // ==========================================

    public void loadFromFile() {

        if (!java.nio.file.Files.exists(DATA_FILE)) {
            return;
        }

        // CLEAR ROOM ARRAY
        for (int i = 0; i < rooms.length; i++) {
            rooms[i] = null;
        }

        // CLEAR BOOKING QUEUE
        for (int i = 0; i < bookingQueue.length; i++) {
            bookingQueue[i] = null;
        }

        roomCount = 0;
        front = 0;
        rear = -1;
        queueCount = 0;

        // TEMPORARY BOOKING STORAGE
        Booking[] loadedBookings =
            new Booking[bookingQueue.length];

        boolean[] usedPositions =
            new boolean[bookingQueue.length];

        int legacyPosition = 0;

        try (java.io.BufferedReader reader =
            java.nio.file.Files.newBufferedReader(
                DATA_FILE,
                java.nio.charset.StandardCharsets.UTF_8
            )) {

            String line;

            while ((line = reader.readLine()) != null) {

                try {

                    // ==================================
                    // NEW FORMAT: ROOM RECORD
                    // ==================================

                    String roomMarker = ". ROOM : ";

                    int roomIndex = line.indexOf(roomMarker);

                    if (roomIndex >= 0) {

                        String record = line.substring(
                            roomIndex + roomMarker.length()
                        );

                        String[] parts =
                            record.split(" / ", -1);

                        if (parts.length != 5 ||
                            roomCount >= rooms.length) {
                            continue;
                        }

                        if (!parts[1].startsWith("TYPE: ") ||
                            !parts[2].startsWith("PRICE: PHP ") ||
                            !parts[3].startsWith("STATUS: ") ||
                            !parts[4].startsWith("GUEST: ")) {

                            continue;
                        }

                        int number = Integer.parseInt(
                            parts[0].trim()
                        );

                        String type = unescapeField(
                            parts[1].substring(6)
                        );

                        double price = Double.parseDouble(
                            parts[2].substring(11).trim()
                        );

                        String status = unescapeField(
                            parts[3].substring(8)
                        );

                        String guest = unescapeField(
                            parts[4].substring(7)
                        );

                        if (number <= 0 ||
                            price <= 0 ||
                            type.trim().isEmpty() ||
                            searchRoom(number) != -1 ||
                            !(status.equals("Available") ||
                              status.equals("Occupied"))) {

                            continue;
                        }

                        Room room = new Room(
                            number, type, price
                        );

                        room.status = status;
                        room.guestName = guest;

                        rooms[roomCount] = room;
                        roomCount++;

                        continue;
                    }

                    // ==================================
                    // NEW FORMAT: BOOKING RECORD
                    // ==================================

                    String bookingMarker = ". BOOK : ";

                    int bookingIndex =
                        line.indexOf(bookingMarker);

                    if (bookingIndex >= 0) {

                        String record = line.substring(
                            bookingIndex + bookingMarker.length()
                        );

                        String queueMarker =
                            " / QUEUE POSITION: ";

                        int queueIndex =
                            record.lastIndexOf(queueMarker);

                        if (queueIndex < 0) {
                            continue;
                        }

                        String bookingPart =
                            record.substring(0, queueIndex);

                        String positionPart =
                            record.substring(
                                queueIndex + queueMarker.length()
                            );

                        if (!bookingPart.startsWith("ROOM ")) {
                            continue;
                        }

                        int separator =
                            bookingPart.indexOf(" : ", 5);

                        if (separator < 0) {
                            continue;
                        }

                        int number = Integer.parseInt(
                            bookingPart.substring(5, separator).trim()
                        );

                        String guest = unescapeField(
                            bookingPart.substring(separator + 3)
                        );

                        int position =
                            Integer.parseInt(positionPart.trim()) - 1;

                        if (position < 0 ||
                            position >= bookingQueue.length ||
                            usedPositions[position] ||
                            searchRoom(number) == -1 ||
                            guest.trim().isEmpty()) {

                            continue;
                        }

                        loadedBookings[position] =
                            new Booking(number, guest);

                        usedPositions[position] = true;

                        continue;
                    }

                    // ==================================
                    // OLD FORMAT: ROOM RECORD
                    // ==================================

                    if (line.startsWith("ROOM|")) {

                        String[] parts =
                            line.split("\\|", -1);

                        if (parts.length == 6 &&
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

                            if (number > 0 &&
                                price > 0 &&
                                !type.trim().isEmpty() &&
                                searchRoom(number) == -1 &&
                                (status.equals("Available") ||
                                 status.equals("Occupied"))) {

                                Room room = new Room(
                                    number, type, price
                                );

                                room.status = status;
                                room.guestName = guest;

                                rooms[roomCount] = room;
                                roomCount++;
                            }
                        }

                        continue;
                    }

                    // ==================================
                    // OLD FORMAT: BOOKING RECORD
                    // ==================================

                    if (line.startsWith("BOOKING|")) {

                        String[] parts =
                            line.split("\\|", -1);

                        if (parts.length == 3 &&
                            legacyPosition < bookingQueue.length) {

                            int number =
                                Integer.parseInt(parts[1]);

                            String guest =
                                decodeText(parts[2]);

                            // FIND NEXT AVAILABLE FIFO POSITION
                            while (legacyPosition < bookingQueue.length &&
                                usedPositions[legacyPosition]) {

                                legacyPosition++;
                            }

                            if (legacyPosition < bookingQueue.length &&
                                searchRoom(number) != -1 &&
                                !guest.trim().isEmpty()) {

                                loadedBookings[legacyPosition] =
                                    new Booking(number, guest);

                                usedPositions[legacyPosition] = true;

                                legacyPosition++;
                            }
                        }
                    }

                } catch (RuntimeException invalidRecord) {

                    System.err.println(
                        "Skipping invalid saved record: " + line
                    );
                }
            }

            // ==================================
            // RESTORE ORIGINAL FIFO QUEUE
            // ==================================

            for (int i = 0; i < loadedBookings.length; i++) {

                if (loadedBookings[i] != null) {

                    rear = (rear + 1) % bookingQueue.length;

                    bookingQueue[rear] =
                        loadedBookings[i];

                    queueCount++;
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

    // ==========================================
    // MAIN METHOD
    // ==========================================

    public static void main(String[] args) {

        javax.swing.SwingUtilities.invokeLater(() -> {

            AdminLogin login = new AdminLogin();
            login.setVisible(true);
        });
    }
}
