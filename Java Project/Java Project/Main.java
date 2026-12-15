import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        AccountDAO accountDAO = new AccountDAO();

        while (true) {
            UserAccount account = startSession(scanner, accountDAO);
            if (account == null) break;
            runCommunityConsole(scanner, account);
        }

        scanner.close();
        System.out.println("NestLink console closed.");
    }

    private static UserAccount startSession(Scanner scanner, AccountDAO accountDAO) {
        while (true) {
            System.out.println("\n=== NestLink Account Console ===");
            System.out.println("1. Register a resident account");
            System.out.println("2. Login");
            System.out.println("0. Exit");
            int choice = readChoice(scanner, "Choose an option: ", 0, 2);
            if (choice == 0) return null;

            try {
                UserAccount account = choice == 1 ? register(scanner, accountDAO) : login(scanner, accountDAO);
                if (account != null) return account;
            } catch (SQLException | ClassNotFoundException exception) {
                System.out.println("Account operation failed: " + exception.getMessage());
            } catch (InvalidInputException exception) {
                System.out.println("Please check the input: " + exception.getMessage());
            }
        }
    }

    private static UserAccount register(Scanner scanner, AccountDAO accountDAO)
        throws SQLException, ClassNotFoundException {
        System.out.println("\n--- Create account --- (B = back, C = cancel)");
        String[] labels = {"Full name", "House number", "10-digit mobile number", "Password (min 4 characters)"};
        String[] answers = new String[labels.length];
        int step = 0;
        while (step < labels.length) {
            String input = ask(scanner, labels[step]);
            if (input.equalsIgnoreCase("C")) return null;
            if (input.equalsIgnoreCase("B")) {
                if (step == 0) return null;
                step--;
                continue;
            }
            if (isValidAnswer(step, input)) answers[step++] = input;
        }

        while (true) {
            System.out.println("\nCheck your details:");
            for (int index = 0; index < labels.length; index++) {
                System.out.println((index + 1) + ". " + labels[index] + ": "
                    + (index == 3 ? "****" : answers[index]));
            }
            String choice = ask(scanner, "Press Enter to continue, 1-4 to edit, or C to cancel");
            if (choice.equalsIgnoreCase("C")) return null;
            if (choice.matches("[1-4]")) {
                int edit = Integer.parseInt(choice) - 1;
                String input = ask(scanner, "New " + labels[edit] + " (B = keep old value)");
                if (!input.equalsIgnoreCase("B") && isValidAnswer(edit, input)) answers[edit] = input;
                continue;
            }
            if (!choice.isEmpty()) continue;
            if (!ask(scanner, "Confirm password").equals(answers[3])) {
                System.out.println("Passwords do not match.");
                continue;
            }

            try {
                UserAccount account = accountDAO.register(answers[0], answers[1], answers[2], answers[3]);
                System.out.println("Account created. You are now logged in as " + account.getFullName() + ".");
                return account;
            } catch (InvalidInputException exception) {
                System.out.println(exception.getMessage() + " Edit the wrong field and try again.");
            } catch (SQLIntegrityConstraintViolationException exception) {
                System.out.println("That house number is already registered. Edit it and try again.");
            }
        }
    }

    private static boolean isValidAnswer(int step, String value) {
        String error = null;
        if (value.isEmpty()) error = "This value is required.";
        else if (step == 0 && value.length() < 2) error = "Name must have at least 2 characters.";
        else if (step == 2 && !value.matches("\\d{10}")) error = "Mobile number must contain exactly 10 digits.";
        else if (step == 3 && value.length() < 4) error = "Password must have at least 4 characters.";
        if (error != null) System.out.println(error);
        return error == null;
    }

    private static UserAccount login(Scanner scanner, AccountDAO accountDAO)
        throws SQLException, ClassNotFoundException {
        System.out.println("\n--- Login --- (B = back, C = cancel)");
        String mobile = null;
        while (true) {
            if (mobile == null) {
                String input = ask(scanner, "Mobile number");
                if (input.equalsIgnoreCase("B") || input.equalsIgnoreCase("C")) return null;
                if (input.matches("\\d{10}")) mobile = input;
                else System.out.println("Mobile number must contain exactly 10 digits.");
                continue;
            }
            String password = ask(scanner, "Password");
            if (password.equalsIgnoreCase("C")) return null;
            if (password.equalsIgnoreCase("B")) {
                mobile = null;
                continue;
            }
            if (password.isEmpty()) continue;
            UserAccount account = accountDAO.login(mobile, password);
            if (account != null) {
                System.out.println("Welcome back, " + account.getFullName() + "!");
                return account;
            }
            System.out.println("Incorrect mobile number or password. Try again, or B to change the number.");
        }
    }

    private static String ask(Scanner scanner, String label) {
        System.out.print(label + ": ");
        return scanner.hasNextLine() ? scanner.nextLine().trim() : "C";
    }

    private static void runCommunityConsole(Scanner scanner, UserAccount account) {
        ModuleMenu menu = new ModuleMenu(scanner, account);
        while (true) {
            printMainMenu(account);
            int choice = readMainChoice(scanner);
            if (choice == 0) {
                System.out.println("Logged out.");
                return;
            }
            if (choice == 13) {
                printProfile(account);
                continue;
            }
            if (choice == 14) {
                runReports(scanner);
                continue;
            }
            menu.run(getGroupName(choice), getModules(choice));
        }
    }

    private static void printMainMenu(UserAccount account) {
        System.out.println("\n=== NestLink Community Database ===");
        System.out.println("Signed in: " + account.getFullName() + " (" + account.getHouseNumber() + ")");
        System.out.println("1. Residents");
        System.out.println("2. Notices");
        System.out.println("3. Maintenance Requests");
        System.out.println("4. Events");
        System.out.println("5. Polls");
        System.out.println("6. Local Services");
        System.out.println("7. Visitors and Deliveries");
        System.out.println("8. Lost and Found");
        System.out.println("9. Marketplace");
        System.out.println("10. Community Help");
        System.out.println("11. Pet Community");
        System.out.println("12. Safety Reports");
        System.out.println("13. My Profile");
        System.out.println("14. Reports");
        System.out.println("0. Log out");
    }

    private static int readMainChoice(Scanner scanner) {
        while (true) {
            System.out.print("Choose a module: ");
            if (!scanner.hasNextLine()) return 0;
            String input = scanner.nextLine().trim();
            try {
                int choice = Integer.parseInt(input);
                if (choice >= 0 && choice <= 14) return choice;
            } catch (NumberFormatException exception) {
                System.out.println("Enter a number from 0 to 14.");
                continue;
            }
            System.out.println("Enter a number from 0 to 14.");
        }
    }

    private static int readChoice(Scanner scanner, String prompt, int minimum, int maximum) {
        while (true) {
            System.out.print(prompt);
            if (!scanner.hasNextLine()) return 0;
            try {
                int choice = Integer.parseInt(scanner.nextLine().trim());
                if (choice >= minimum && choice <= maximum) return choice;
            } catch (NumberFormatException exception) {
            }
            System.out.println("Enter a number from " + minimum + " to " + maximum + ".");
        }
    }

    private static void runReports(Scanner scanner) {
        ReportService reports = new ReportService();
        while (true) {
            System.out.println("\n=== Reports ===");
            System.out.println("1. Pending requests (most urgent first)");
            System.out.println("2. Status vs priority table");
            System.out.println("3. Latest requests and category count");
            System.out.println("0. Back");
            int choice = readChoice(scanner, "Choose an option: ", 0, 3);
            if (choice == 0) return;

            try {
                if (choice == 1) reports.printPendingByUrgency();
                else if (choice == 2) reports.printSummaryTable();
                else reports.printLatestAndCategories();
            } catch (SQLException | ClassNotFoundException exception) {
                System.out.println("Database operation failed: " + exception.getMessage());
            }
        }
    }

    private static void printProfile(UserAccount account) {
        System.out.println("\n--- My Profile ---");
        System.out.println("Resident ID: " + account.getResidentId());
        System.out.println("Name: " + account.getFullName());
        System.out.println("House: " + account.getHouseNumber());
        System.out.println("Mobile: " + account.getMobile());
    }

    private static String getGroupName(int choice) {
        switch (choice) {
            case 1: return "Residents";
            case 2: return "Notices";
            case 3: return "Maintenance Requests";
            case 4: return "Events";
            case 5: return "Polls";
            case 6: return "Local Services";
            case 7: return "Visitors and Deliveries";
            case 8: return "Lost and Found";
            case 9: return "Marketplace";
            case 10: return "Community Help";
            case 11: return "Pet Community";
            default: return "Safety Reports";
        }
    }

    private static ModuleConfig[] getModules(int choice) {
        switch (choice) {
            case 1:
                return new ModuleConfig[] { residents() };
            case 2:
                return new ModuleConfig[] { notices() };
            case 3:
                return new ModuleConfig[] { maintenanceRequests() };
            case 4:
                return new ModuleConfig[] { events(), eventAttendees() };
            case 5:
                return new ModuleConfig[] { polls(), pollOptions(), pollVotes() };
            case 6:
                return new ModuleConfig[] { serviceProviders(), localServices() };
            case 7:
                return new ModuleConfig[] { visitors(), deliveries() };
            case 8:
                return new ModuleConfig[] { lostFoundItems() };
            case 9:
                return new ModuleConfig[] { marketplaceListings() };
            case 10:
                return new ModuleConfig[] { communityHelpRequests() };
            case 11:
                return new ModuleConfig[] { pets(), petPosts() };
            default:
                return new ModuleConfig[] { safetyReports() };
        }
    }

    private static ModuleField text(String column, String label) {
        return new ModuleField(column, label, "TEXT", false);
    }

    private static ModuleField choice(String column, String label, String... options) {
        return new ModuleField(column, label + " (" + String.join("/", options) + ")", "TEXT", false, false, options);
    }

    private static ModuleField mobile(String column, String label) {
        return new ModuleField(column, label, "MOBILE", false);
    }

    private static ModuleField optionalText(String column, String label) {
        return new ModuleField(column, label, "TEXT", true);
    }

    private static ModuleField number(String column, String label) {
        return new ModuleField(column, label, "INTEGER", false);
    }

    private static ModuleField optionalNumber(String column, String label) {
        return new ModuleField(column, label, "INTEGER", true);
    }

    private static ModuleField decimal(String column, String label) {
        return new ModuleField(column, label, "DECIMAL", false);
    }

    private static ModuleField dateTime(String column, String label) {
        return new ModuleField(column, label, "DATETIME", false);
    }

    private static ModuleField optionalDateTime(String column, String label) {
        return new ModuleField(column, label, "DATETIME", true);
    }

    private static ModuleConfig residents() {
        return new ModuleConfig("Residents", "residents", autoId("resident_id"), new ModuleField[] {
            text("full_name", "Full name"), text("house_number", "House number"),
            mobile("phone", "Phone number")
        }, "resident_id");
    }

    private static ModuleConfig notices() {
        return new ModuleConfig("Notices", "notices", autoId("notice_id"), new ModuleField[] {
            optionalNumber("created_by", "Author resident ID"), text("title", "Title"),
            text("body", "Notice text"), text("category", "Category"),
            optionalDateTime("expires_at", "Expiry (YYYY-MM-DD HH:MM:SS)"), choice("status", "Status", "ACTIVE", "ARCHIVED")
        }, "created_by");
    }

    private static ModuleConfig maintenanceRequests() {
        return new ModuleConfig("Maintenance Requests", "maintenance_requests", autoId("request_id"), new ModuleField[] {
            number("resident_id", "Resident ID"), text("title", "Title"), text("description", "Description"),
            choice("category", "Category", "PLUMBING", "ELECTRICAL", "GENERAL"),
            choice("priority", "Priority", "LOW", "NORMAL", "HIGH", "URGENT"),
            choice("status", "Status", "OPEN", "ASSIGNED", "IN_PROGRESS", "COMPLETED"),
            text("location", "Location"), optionalText("assigned_team", "Assigned team")
        }, "resident_id");
    }

    private static ModuleConfig events() {
        return new ModuleConfig("Events", "events", autoId("event_id"), new ModuleField[] {
            optionalNumber("created_by", "Organizer resident ID"), text("title", "Title"),
            text("description", "Description"), text("location", "Location"),
            dateTime("starts_at", "Start time (YYYY-MM-DD HH:MM:SS)"),
            optionalDateTime("ends_at", "End time (YYYY-MM-DD HH:MM:SS)"),
            optionalNumber("capacity", "Capacity"), choice("status", "Status", "SCHEDULED", "CANCELLED", "COMPLETED")
        }, "created_by");
    }

    private static ModuleConfig eventAttendees() {
        return new ModuleConfig("Event RSVPs", "event_attendees", keys(
            number("event_id", "Event ID"), number("resident_id", "Resident ID")), new ModuleField[] {
            choice("rsvp_status", "RSVP status", "GOING", "MAYBE", "NOT_GOING")
        }, "resident_id");
    }

    private static ModuleConfig polls() {
        return new ModuleConfig("Polls", "polls", autoId("poll_id"), new ModuleField[] {
            optionalNumber("created_by", "Author resident ID"), text("question", "Question"),
            optionalDateTime("closes_at", "Closing time (YYYY-MM-DD HH:MM:SS)"),
            choice("status", "Status", "OPEN", "CLOSED")
        }, "created_by");
    }

    private static ModuleConfig pollOptions() {
        return new ModuleConfig("Poll Options", "poll_options", keys(
            number("poll_id", "Poll ID"), number("option_number", "Option number")), new ModuleField[] {
            text("option_text", "Option text")
        });
    }

    private static ModuleConfig pollVotes() {
        return new ModuleConfig("Poll Votes", "poll_votes", keys(
            number("poll_id", "Poll ID"), number("resident_id", "Resident ID")), new ModuleField[] {
            number("option_number", "Option number")
        }, "resident_id");
    }

    private static ModuleConfig serviceProviders() {
        return new ModuleConfig("Service Providers", "service_providers", autoId("provider_id"), new ModuleField[] {
            optionalNumber("resident_id", "Provider resident ID"), text("provider_name", "Provider name"),
            text("phone", "Phone number")
        }, "resident_id");
    }

    private static ModuleConfig localServices() {
        return new ModuleConfig("Local Services", "local_services", autoId("service_id"), new ModuleField[] {
            number("provider_id", "Provider ID"), text("service_name", "Service name"),
            text("category", "Category"), optionalText("description", "Description"),
            optionalText("service_area", "Service area")
        });
    }

    private static ModuleConfig visitors() {
        return new ModuleConfig("Visitors", "visitors", autoId("visitor_id"), new ModuleField[] {
            number("resident_id", "Resident ID"), text("visitor_name", "Visitor name"),
            text("purpose", "Purpose"), dateTime("expected_at", "Expected at (YYYY-MM-DD HH:MM:SS)"),
            optionalDateTime("checked_in_at", "Checked in at (YYYY-MM-DD HH:MM:SS)"),
            optionalDateTime("checked_out_at", "Checked out at (YYYY-MM-DD HH:MM:SS)"),
            choice("status", "Status", "EXPECTED", "CHECKED_IN", "CHECKED_OUT", "CANCELLED")
        }, "resident_id");
    }

    private static ModuleConfig deliveries() {
        return new ModuleConfig("Deliveries", "deliveries", autoId("delivery_id"), new ModuleField[] {
            number("resident_id", "Resident ID"), text("courier_name", "Courier name"),
            optionalText("tracking_number", "Tracking number"), optionalText("description", "Description"),
            optionalDateTime("received_at", "Received at (YYYY-MM-DD HH:MM:SS)"),
            optionalDateTime("collected_at", "Collected at (YYYY-MM-DD HH:MM:SS)"),
            choice("status", "Status", "EXPECTED", "RECEIVED", "COLLECTED")
        }, "resident_id");
    }

    private static ModuleConfig lostFoundItems() {
        return new ModuleConfig("Lost and Found Items", "lost_found_items", autoId("item_id"), new ModuleField[] {
            optionalNumber("reported_by", "Reporter resident ID"), optionalNumber("claimed_by", "Claimant resident ID"),
            choice("item_type", "Type", "LOST", "FOUND"), text("item_name", "Item name"),
            optionalText("description", "Description"), text("location", "Location"),
            choice("status", "Status", "OPEN", "CLAIMED", "RETURNED", "CLOSED")
        }, "reported_by");
    }

    private static ModuleConfig marketplaceListings() {
        return new ModuleConfig("Marketplace Listings", "marketplace_listings", autoId("listing_id"), new ModuleField[] {
            optionalNumber("seller_id", "Seller resident ID"), text("title", "Title"),
            text("description", "Description"), text("category", "Category"), decimal("price", "Price"),
            choice("status", "Status", "AVAILABLE", "RESERVED", "SOLD", "CANCELLED")
        }, "seller_id");
    }

    private static ModuleConfig communityHelpRequests() {
        return new ModuleConfig("Community Help Requests", "community_help_requests", autoId("help_request_id"), new ModuleField[] {
            number("requester_id", "Requester resident ID"), optionalNumber("volunteer_id", "Volunteer resident ID"),
            text("title", "Title"), text("description", "Description"), text("category", "Category"),
            optionalDateTime("needed_by", "Needed by (YYYY-MM-DD HH:MM:SS)"),
            choice("status", "Status", "OPEN", "ASSIGNED", "COMPLETED", "CANCELLED")
        }, "requester_id");
    }

    private static ModuleConfig pets() {
        return new ModuleConfig("Pets", "pets", autoId("pet_id"), new ModuleField[] {
            number("owner_id", "Owner resident ID"), text("pet_name", "Pet name"),
            text("species", "Species"), optionalText("breed", "Breed"), optionalText("notes", "Notes")
        }, "owner_id");
    }

    private static ModuleConfig petPosts() {
        return new ModuleConfig("Pet Community Posts", "pet_posts", autoId("post_id"), new ModuleField[] {
            optionalNumber("author_id", "Author resident ID"), optionalNumber("pet_id", "Pet ID"),
            text("post_text", "Post text")
        }, "author_id");
    }

    private static ModuleConfig safetyReports() {
        return new ModuleConfig("Safety Reports", "safety_reports", autoId("report_id"), new ModuleField[] {
            optionalNumber("resident_id", "Reporter resident ID"), text("category", "Category"),
            text("description", "Description"), text("location", "Location"),
            choice("priority", "Priority", "LOW", "NORMAL", "HIGH", "URGENT"),
            choice("status", "Status", "OPEN", "INVESTIGATING", "RESOLVED", "CLOSED"),
            optionalDateTime("resolved_at", "Resolved at (YYYY-MM-DD HH:MM:SS)")
        }, "resident_id");
    }

    private static ModuleField[] autoId(String columnName) {
        return new ModuleField[] { new ModuleField(columnName, "ID", "INTEGER", false, true) };
    }

    private static ModuleField[] keys(ModuleField... fields) {
        return fields;
    }
}
