import java.util.Scanner;
import java.util.regex.Pattern;


public class LoginConsole {

    // Store the registered user's information
    static String storedFirstName = "";
    static String storedLastName = "";
    static String storedUsername = "";
    static String storedPassword = "";
    static String storedCellnumber = "";
    static boolean isRegistered = false;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int option;
        
        do {
            // Display menu
            System.out.println("\n#===========================================#");
            System.out.println("# ------<3 Tea Time Chat! menu ------<3  #");
            System.out.println("#===========================================# ");
            System.out.println(" 1. Register ");
            System.out.println(" 2. Login ");
            System.out.println(" 3. Exit ");
            System.out.print("Choose option (1, 2, 3): ");
            
            option = scanner.nextInt();
            scanner.nextLine();
            
            if (option == 1) {
                registerNewUser(scanner);
            } else if (option == 2) {
                loginExistingUser(scanner);
            } else if (option == 3) {
                System.out.println("\n Thanks for using Tea Time Chat! ");
            } else {
                System.out.println("\n Invalid option (Please select 1, 2, or 3)");
            }
            
        } while (option != 3);
        
        scanner.close();
    }

    //  Check Username 
    public static boolean checkUserName(String username) {
        boolean hasUnderscore = username.contains("_");
        boolean isValidLength = username.length() <= 5;
        return hasUnderscore && isValidLength;
    }

    // Check Password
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

    // Check Cell Number 
    public static boolean checkCellPhoneNumber(String cellNumber) {
        String saPhoneRegex = "^\\+27[0-9]{9}$";
        return Pattern.matches(saPhoneRegex, cellNumber);
    }

    // Register User
    public static String registerUser(String firstName, String lastName, 
                                      String username, String password, 
                                      String cellNumber) {
        if (!checkUserName(username)) {
            return "Username is not correctly formatted; please ensure that your username contains an underscore and is no more than five characters in length.";
        }
        
        if (!checkPasswordComplexity(password)) {
            return "Password is not correctly formatted; please ensure that the password contains at least eight characters, a capital letter, a number, and a special character.";
        }
        
        if (!checkCellPhoneNumber(cellNumber)) {
            return "Cell phone number incorrectly formatted or does not contain international code.";
        }
        
        storedFirstName = firstName;
        storedLastName = lastName;
        storedUsername = username;
        storedPassword = password;
        storedCellnumber = cellNumber;
        isRegistered = true;
        
        return "Username successfully captured.\nPassword successfully captured.\nCell phone number successfully added.\n\nRegistration successful! You can now log in.";
    }

    //  Login User 
    public static boolean loginUser(String username, String password) {
        if (!isRegistered) {
            return false;
        }
        return storedUsername.equals(username) && storedPassword.equals(password);
    }

    // Return Login Status 
    public static String returnLoginStatus(String username, String password) {
        if (loginUser(username, password)) {
            return "Welcome " + storedFirstName + " " + storedLastName + ", it is great to see you again.";
        } else {
            return "Username or password incorrect, please try again.";
        }
    }

    // Handle Registration 
    private static void registerNewUser(Scanner scanner) {
        System.out.println("\n#===========================================#");
        System.out.println("# ------<3 Tea Time Chat! Registration ------<3  #");
        System.out.println("#===============================================#");    
        System.out.println(" * Welcome to Tea Time Chat! * ");
        System.out.println(" Register to continue.\n");
        
        System.out.print("Enter your first name: ");
        String firstName = scanner.nextLine();
        
        System.out.print("Enter your last name: ");
        String lastName = scanner.nextLine();
        
        String username = "";
        while (true) {
            System.out.print("Create a username (5 max chars, must contain _): ");
            username = scanner.nextLine();
            if (checkUserName(username)) {
                break;
            } else {
                System.out.println("Invalid format! Username must have _ and be 5 chars or less.");
            }
        }
        
        String password = "";
        while (true) {
            System.out.print("Create password (8+ chars, 1 capital, 1 number, 1 special): ");
            password = scanner.nextLine();
            if (checkPasswordComplexity(password)) {
                break;
            } else {
                System.out.println("Password too weak! Must have 8+ chars, 1 capital, 1 number, 1 special.");
            }
        }
        
        String cellNumber = "";
        while (true) {
            System.out.print("Enter cell number (+27 then 9 digits, e.g., +27831234567): ");
            cellNumber = scanner.nextLine();
            if (checkCellPhoneNumber(cellNumber)) {
                break;
            } else {
                System.out.println("Invalid cell number! Must start with +27 and have 9 digits.");
            }
        }
        
        // Save the registration
        storedFirstName = firstName;
        storedLastName = lastName;
        storedUsername = username;
        storedPassword = password;
        storedCellnumber = cellNumber;
        isRegistered = true;
        
        System.out.println("\n Username successfully captured!");
        System.out.println(" Password successfully captured!");
        System.out.println(" Cell phone number successfully added!");
        System.out.println("\n Registration successful! You can now log in.");
    }

    // Handle Login 
    private static void loginExistingUser(Scanner scanner) {
        System.out.println("\n#===========================================#");
        System.out.println("# ------<3 Tea Time Chat! Login ------<3  #");
        System.out.println("#===========================================#");
        
        if (!isRegistered) {
            System.out.println("\nNo user registered yet! Please register first.");
            return;
        }
        
        System.out.print("\nEnter your username: ");
        String username = scanner.nextLine();
        
        System.out.print("Enter your password: ");
        String password = scanner.nextLine();
        
        if (loginUser(username, password)) {
            System.out.println("\n Welcome " + storedFirstName + " " + storedLastName + ", it is great to see you again.");
        } else {
            System.out.println("\n Username or password incorrect, please try again.");
        }
    }
    
}



