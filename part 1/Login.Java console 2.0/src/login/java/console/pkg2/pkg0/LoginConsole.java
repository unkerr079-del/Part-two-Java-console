package login.java.console.pkg2.pkg0;

import java.util.Scanner;
import java.util.regex.Pattern;
import java.util.ArrayList;
import java.io.FileWriter;
import java.io.IOException;
import java.io.File;
import java.io.BufferedReader;
import java.io.FileReader;

public class LoginConsole {

    // Store user information
    static String storedFirstName = "";
    static String storedLastName = "";
    static String storedUsername = "";
    static String storedPassword = "";
    static String storedCellnumber = "";
    static boolean isRegistered = false;
    
    // Store messages list for the current session
    static ArrayList<Message> sessionMessages = new ArrayList<>();

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int option;
        
        do {
            System.out.println("\n===========================================");
            System.out.println("      Miso Tea Time! Main Menu");
            System.out.println("===========================================");
            System.out.println(" 1. Register ");
            System.out.println(" 2. Login ");
            System.out.println(" 3. Exit ");
            System.out.print("Enter choice: ");
            
            option = scanner.nextInt();
            scanner.nextLine();
            
            if (option == 1) {
                registerNewUser(scanner);
            } else if (option == 2) {
                loginExistingUser(scanner);
            } else if (option == 3) {
                System.out.println("\nThanks for using Miso Tea Time!");
            } else {
                System.out.println("\nInvalid option! Please select 1, 2, or 3");
            }
            
        } while (option != 3);
        
        scanner.close();
    }

    // ==================== MESSAGE CLASS ====================
    static class Message {
        // Properties
        private String messageId;
        private String recipientCell;
        private String messageHash;
        private String messageContent;
        private String sender;
        private boolean isStored;
        
        // Constructor
        Message(String messageId, String recipientCell, String messageContent, String sender) {
            this.messageId = messageId;
            this.recipientCell = recipientCell;
            this.messageContent = messageContent;
            this.sender = sender;
            this.isStored = false;
            this.messageHash = createMessageHash();
        }
        
        // ===== METHOD 1: checkMessageID =====
        // Ensures message ID has no spaces and is no more than 10 characters
        public boolean checkMessageID() {
            // Check if ID contains any spaces
            boolean hasNoSpaces = !messageId.contains(" ");
            // Check if length is 10 characters or less
            boolean isValidLength = messageId.length() <= 10;
            
            if (!hasNoSpaces) {
                System.out.println(" Message ID cannot contain spaces!");
                return false;
            }
            if (!isValidLength) {
                System.out.println(" Message ID cannot be longer than 10 characters!");
                return false;
            }
            return true;
        }
        
        // ===== METHOD 2: checkRecipientCell =====
        // Ensures cell number is no longer than 10 digits and starts with valid SA code
        public boolean checkRecipientCell() {
            // Remove any spaces or special characters for checking
            String cleanCell = recipientCell.replaceAll("[^0-9+]", "");
            
            // Check if starts with +27 (SA code) or 0 (local format)
            boolean validStart = cleanCell.startsWith("+27") || cleanCell.startsWith("0");
            
            // Check length (should be around 9-12 digits depending on format)
            int digitCount = 0;
            for (char c : cleanCell.toCharArray()) {
                if (c >= '0' && c <= '9') digitCount++;
            }
            
            boolean validLength = false;
            if (cleanCell.startsWith("+27") && digitCount == 11) { // +27 + 9 digits = 11 digits total
                validLength = true;
            } else if (cleanCell.startsWith("0") && digitCount == 10) { // 0 + 9 digits = 10 digits total
                validLength = true;
            }
            
            if (!validStart) {
                System.out.println(" Cell number must start with +27 or 0!");
                return false;
            }
            if (!validLength) {
                System.out.println(" Cell number must have exactly 9 digits after the code!");
                return false;
            }
            
            return true;
        }
        
        // ===== METHOD 3: createMessageHash =====
        // Creates and returns a unique hash for the message
        public String createMessageHash() {
            // Combine message content, sender, and timestamp to create a unique hash
            String hashInput = messageContent + sender + System.currentTimeMillis();
            int hash = 0;
            for (int i = 0; i < hashInput.length(); i++) {
                hash += hashInput.charAt(i);
            }
            return "MSG-HASH-" + Math.abs(hash % 1000000);
        }
        
        // ===== METHOD 4: sentMessage =====
        // Allows user to choose: send, store, or disregard the message
        public boolean sentMessage(Scanner scanner) {
            System.out.println("\n What would you like to do with this message?");
            System.out.println("   1. Send and Store (Save and mark as sent)");
            System.out.println("   2. Store Only (Save without sending)");
            System.out.println("   3. Disregard (Delete this message)");
            System.out.print("   Enter choice (1, 2, or 3): ");
            
            int choice = scanner.nextInt();
            scanner.nextLine();
            
            if (choice == 1) {
                System.out.println("    Message sent and stored!");
                isStored = true;
                return true;
            } else if (choice == 2) {
                System.out.println("    Message stored (not sent yet)!");
                isStored = true;
                return false;
            } else {
                System.out.println("    Message disregarded and deleted.");
                return false;
            }
        }
        
        // ===== METHOD 5: printMessages =====
        // Returns formatted string of all sent messages
        public static String printMessages(ArrayList<Message> messages) {
            if (messages.isEmpty()) {
                return "\n No messages to display.\n";
            }
            
            StringBuilder output = new StringBuilder();
            output.append("\n ========== ALL MESSAGES ========== \n");
            output.append(String.format("%-12s %-15s %-20s %-30s\n", "Message ID", "Recipient Cell", "Message Hash", "Message Preview"));
            output.append("----------------------------------------------------------------------------------------\n");
            
            for (Message msg : messages) {
                String preview = msg.messageContent.length() > 27 ? 
                                msg.messageContent.substring(0, 24) + "..." : 
                                msg.messageContent;
                output.append(String.format("%-12s %-15s %-20s %-30s\n", 
                    msg.messageId, 
                    msg.recipientCell, 
                    msg.messageHash.substring(0, Math.min(15, msg.messageHash.length())) + "...",
                    preview));
            }
            output.append("----------------------------------------------------------------------------------------\n");
            output.append("Total Messages: " + messages.size() + "\n");
            return output.toString();
        }
        
        // ===== METHOD 6: returnTotalMessages =====
        // Returns the total number of messages
        public static int returnTotalMessages(ArrayList<Message> messages) {
            return messages.size();
        }
        
        // Getters for displaying message details
        public String getMessageId() { return messageId; }
        public String getRecipientCell() { return recipientCell; }
        public String getMessageHash() { return messageHash; }
        public String getMessageContent() { return messageContent; }
        public boolean isStored() { return isStored; }
    }

    // ========== Save message to text file ==========
    public static void saveMessageToFile(Message msg) {
        try {
            File directory = new File("messages");
            if (!directory.exists()) {
                directory.mkdir();
            }
            
            String filename = "messages/" + storedUsername + "_messages.txt";
            
            try (FileWriter writer = new FileWriter(filename, true)) {
                writer.write("========================================\n");
                writer.write("Message ID: " + msg.getMessageId() + "\n");
                writer.write("From: " + storedUsername + "\n");
                writer.write("To: " + msg.getRecipientCell() + "\n");
                writer.write("Message: " + msg.getMessageContent() + "\n");
                writer.write("Hash: " + msg.getMessageHash() + "\n");
                writer.write("Stored: " + (msg.isStored() ? "Yes" : "No") + "\n");
                writer.write("Timestamp: " + java.time.LocalDateTime.now() + "\n");
                writer.write("========================================\n\n");
            }
            
        } catch (IOException e) {
            System.out.println(" Error saving message: " + e.getMessage());
        }
    }
    
    // ========== Load messages from file ==========
    public static void loadMessagesFromFile() {
        String filename = "messages/" + storedUsername + "_messages.txt";
        try {
            File file = new File(filename);
            if (file.exists()) {
                BufferedReader reader = new BufferedReader(new FileReader(file));
                String line;
                while ((line = reader.readLine()) != null) {
                    // Just reading to acknowledge - actual parsing would be more complex
                }
                reader.close();
            }
        } catch (IOException e) {
            // No existing messages - that's fine
        }
    }

    // ========== METHOD 1: Check Username ==========
    public static boolean checkUserName(String username) {
        return username.contains("_") && username.length() <= 5;
    }

    // ========== METHOD 2: Check Password ==========
    public static boolean checkPasswordComplexity(String password) {
        if (password.length() < 8) return false;
        
        boolean hasCapital = false;
        boolean hasNumber = false;
        boolean hasSpecial = false;
        
        for (int i = 0; i < password.length(); i++) {
            char c = password.charAt(i);
            if (c >= 'A' && c <= 'Z') hasCapital = true;
            if (c >= '0' && c <= '9') hasNumber = true;
            if (!(c >= 'A' && c <= 'Z') && !(c >= 'a' && c <= 'z') && !(c >= '0' && c <= '9')) {
                hasSpecial = true;
            }
        }
        
        return hasCapital && hasNumber && hasSpecial;
    }

    // ========== METHOD 3: Check Cell Number ==========
    public static boolean checkCellPhoneNumber(String cellNumber) {
        String saPhoneRegex = "^\\+27[0-9]{9}$";
        return Pattern.matches(saPhoneRegex, cellNumber);
    }

    // ========== METHOD 4: Register User ==========
    public static String registerUser(String firstName, String lastName, 
                                      String username, String password, 
                                      String cellNumber) {
        if (!checkUserName(username)) {
            return "Username invalid - must have _ and be 5 chars or less";
        }
        
        if (!checkPasswordComplexity(password)) {
            return "Password invalid - must have 8+ chars, 1 capital, 1 number, 1 special";
        }
        
        if (!checkCellPhoneNumber(cellNumber)) {
            return "Cell number invalid - must start with +27 and have 9 digits";
        }
        
        storedFirstName = firstName;
        storedLastName = lastName;
        storedUsername = username;
        storedPassword = password;
        storedCellnumber = cellNumber;
        isRegistered = true;
        
        return "Registration successful! You can now log in.";
    }

    // ========== METHOD 5: Login User ==========
    public static boolean loginUser(String username, String password) {
        if (!isRegistered) {
            return false;
        }
        return storedUsername.equals(username) && storedPassword.equals(password);
    }

    // ========== METHOD 6: Return Login Status ==========
    public static String returnLoginStatus(String username, String password) {
        if (loginUser(username, password)) {
            return "Welcome " + storedFirstName + " " + storedLastName + ", it is great to see you again!";
        } else {
            return "Username or password incorrect, please try again.";
        }
    }

    // ========== Send Multiple Messages ==========
    public static void sendMultipleMessages(Scanner scanner) {
        System.out.println("\n===========================================");
        System.out.println("           Send Messages");
        System.out.println("===========================================");
        
        System.out.print("How many messages do you want to create? ");
        int numberOfMessages = scanner.nextInt();
        scanner.nextLine();
        
        if (numberOfMessages <= 0) {
            System.out.println(" Please enter a valid number greater than 0.");
            return;
        }
        
        System.out.println("\nYou will create " + numberOfMessages + " message(s).\n");
        
        for (int i = 1; i <= numberOfMessages; i++) {
            System.out.println("--- Message " + i + " of " + numberOfMessages + " ---");
            
            // Get Message ID with validation
            String messageId = "";
            while (true) {
                System.out.print("Enter Message ID (no spaces, max 10 chars): ");
                messageId = scanner.nextLine();
                Message tempMsg = new Message(messageId, "", "", "");
                if (tempMsg.checkMessageID()) {
                    break;
                }
            }
            
            // Get Recipient Cell with validation
            String recipientCell = "";
            while (true) {
                System.out.print("Enter recipient cell number (+27... or 0...): ");
                recipientCell = scanner.nextLine();
                Message tempMsg = new Message("", recipientCell, "", "");
                if (tempMsg.checkRecipientCell()) {
                    break;
                }
            }
            
            // Get Message Content with length validation
            String messageContent = "";
            while (true) {
                System.out.print("Enter your message (max 250 characters): ");
                messageContent = scanner.nextLine();
                if (messageContent.length() <= 250) {
                    System.out.println(" Message length valid!");
                    break;
                } else {
                    System.out.println(" Please enter message of less than 250 characters");
                }
            }
            
            // Create the message
            Message newMessage = new Message(messageId, recipientCell, messageContent, storedUsername);
            
            // Display message hash
            System.out.println(" Message Hash created: " + newMessage.getMessageHash());
            
            // Ask user what to do with the message
            boolean wasSent = newMessage.sentMessage(scanner);
            
            // Store in session list
            sessionMessages.add(newMessage);
            
            // Save to file
            saveMessageToFile(newMessage);
            
            System.out.println("\n Message Summary:");
            System.out.println("   Message ID: " + newMessage.getMessageId());
            System.out.println("   Recipient: " + newMessage.getRecipientCell());
            System.out.println("   Hash: " + newMessage.getMessageHash());
            System.out.println("   Sent: " + (wasSent ? "Yes" : "No"));
            System.out.println("   Stored: Yes\n");
        }
        
        System.out.println(" All " + numberOfMessages + " message(s) have been saved!");
        System.out.println(" Total messages in this session: " + Message.returnTotalMessages(sessionMessages));
        
        // Ask if user wants to see all messages
        System.out.print("\nWould you like to see all messages? (yes/no): ");
        String viewChoice = scanner.nextLine();
        if (viewChoice.equalsIgnoreCase("yes")) {
            System.out.println(Message.printMessages(sessionMessages));
        }
    }
    
    // ========== Show Messages (Coming Soon) ==========
    public static void showRecentMessages() {
        System.out.println("\n===========================================");
        System.out.println("         Recent Messages");
        System.out.println("===========================================");
        
        System.out.println("\n COMING SOON! ");
        System.out.println("This feature is currently under development.\n");
        
        System.out.println("In the final version, you will be able to:");
        System.out.println("  • View all sent messages");
        System.out.println("  • See received messages");
        System.out.println("  • Check message status");
        System.out.println("  • Search through conversations");
        System.out.println("  • Delete messages");
        
        System.out.println("\nThank you for your patience! ");
    }

    // ========== Registration Handler ==========
    private static void registerNewUser(Scanner scanner) {
        System.out.println("\n===========================================");
        System.out.println("           Registration");
        System.out.println("===========================================");
        
        System.out.print("Enter your first name: ");
        String firstName = scanner.nextLine();
        
        System.out.print("Enter your last name: ");
        String lastName = scanner.nextLine();
        
        String username = "";
        while (true) {
            System.out.print("Create username (must have _ and be ≤5 chars): ");
            username = scanner.nextLine();
            if (checkUserName(username)) {
                break;
            } else {
                System.out.println(" Invalid! Username needs _ and max 5 characters.");
            }
        }
        
        String password = "";
        while (true) {
            System.out.print("Create password (8+ chars, 1 capital, 1 number, 1 special): ");
            password = scanner.nextLine();
            if (checkPasswordComplexity(password)) {
                break;
            } else {
                System.out.println(" Password too weak! Needs 8+ chars, 1 capital, 1 number, 1 special.");
            }
        }
        
        String cellNumber = "";
        while (true) {
            System.out.print("Enter cell number (+27 followed by 9 digits): ");
            cellNumber = scanner.nextLine();
            if (checkCellPhoneNumber(cellNumber)) {
                break;
            } else {
                System.out.println(" Invalid! Must start with +27 and have 9 digits.");
            }
        }
        
        storedFirstName = firstName;
        storedLastName = lastName;
        storedUsername = username;
        storedPassword = password;
        storedCellnumber = cellNumber;
        isRegistered = true;
        
        System.out.println("\n Registration Successful!");
        System.out.println(" You can now login with your credentials.");
    }

    // ========== Login Handler ==========
    private static void loginExistingUser(Scanner scanner) {
        System.out.println("\n===========================================");
        System.out.println("              Login");
        System.out.println("===========================================");
        
        if (!isRegistered) {
            System.out.println("\n No user registered! Please register first.");
            return;
        }
        
        System.out.print("Enter username: ");
        String username = scanner.nextLine();
        
        System.out.print("Enter password: ");
        String password = scanner.nextLine();
        
        if (loginUser(username, password)) {
            System.out.println("\n " + returnLoginStatus(username, password));
            System.out.println("\n Welcome to Miso Tea Time! ");
            
            // Load previous messages
            loadMessagesFromFile();
            
            showChatMenu(scanner);
        } else {
            System.out.println("\n" + returnLoginStatus(username, password));
        }
    }
    
    // ========== Chat Menu Handler ==========
    private static void showChatMenu(Scanner scanner) {
        int choice;
        
        do {
            System.out.println("\n===========================================");
            System.out.println("         Miso Tea Time Dashboard");
            System.out.println("===========================================");
            System.out.println(" 1. Send Messages");
            System.out.println(" 2. Show Recently Sent Messages (Coming Soon)");
            System.out.println(" 3. View All Session Messages");
            System.out.println(" 4. Quit to Main Menu");
            System.out.print("Enter choice: ");
            
            choice = scanner.nextInt();
            scanner.nextLine();
            
            if (choice == 1) {
                sendMultipleMessages(scanner);
            } else if (choice == 2) {
                showRecentMessages();
                System.out.print("\nPress Enter to continue...");
                scanner.nextLine();
            } else if (choice == 3) {
                System.out.println(Message.printMessages(sessionMessages));
                System.out.print("\nPress Enter to continue...");
                scanner.nextLine();
            } else if (choice == 4) {
                System.out.println("\nReturning to main menu...");
            } else {
                System.out.println("\n Invalid choice! Please select 1, 2, 3, or 4.");
            }
            
        } while (choice != 4);
    }
}


