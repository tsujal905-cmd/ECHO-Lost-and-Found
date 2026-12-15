package com.echo;

import com.echo.dao.*;
import com.echo.model.*;
import com.echo.util.Input;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Scanner sc = new Scanner(System.in);
    private static final StudentDAO studentDAO = new StudentDAO();
    private static final ItemDAO itemDAO = new ItemDAO();
    private static final ClaimDAO claimDAO = new ClaimDAO();
    private static final AdminDAO adminDAO = new AdminDAO();

    public static void main(String[] args) {
        System.out.println("======================================");
        System.out.println(" ECHO - CAMPUS LOST & FOUND SYSTEM");
        System.out.println("======================================");
        while (true) {
            System.out.println("\n1. Student Register\n2. Student Login\n3. Admin Login\n0. Exit");
            int choice = Input.readInt(sc, "Choose: ");
            try {
                switch (choice) {
                    case 1 -> register();
                    case 2 -> studentLogin();
                    case 3 -> adminLogin();
                    case 0 -> { System.out.println("Goodbye!"); return; }
                    default -> System.out.println("Invalid choice.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private static void register() throws Exception {
        String name = Input.readLine(sc, "Full name: ");
        String email = Input.readLine(sc, "College email: ");
        String password = Input.readLine(sc, "Password: ");
        studentDAO.register(name, email, password);
        System.out.println("Registration successful. You can now log in.");
    }

    private static void studentLogin() throws Exception {
        String email = Input.readLine(sc, "Email: ");
        String password = Input.readLine(sc, "Password: ");
        Student student = studentDAO.login(email, password);
        if (student == null) { System.out.println("Invalid email or password."); return; }
        System.out.println("Welcome, " + student.getName() + "!");
        studentMenu(student);
    }

    private static void studentMenu(Student student) throws Exception {
        while (true) {
            System.out.println("\n--- STUDENT MENU ---");
            System.out.println("1. Report lost item\n2. Report found item\n3. Browse/search open items");
            System.out.println("4. Submit claim\n5. View my reports\n6. View my claims\n0. Logout");
            int c = Input.readInt(sc, "Choose: ");
            switch (c) {
                case 1 -> createItem(student, "LOST");
                case 2 -> createItem(student, "FOUND");
                case 3 -> browseItems();
                case 4 -> submitClaim(student);
                case 5 -> printItems(itemDAO.findByStudent(student.getId()));
                case 6 -> printClaims(claimDAO.findByStudent(student.getId()));
                case 0 -> { return; }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private static void createItem(Student s, String type) throws Exception {
        String name = Input.readLine(sc, "Item name: ");
        String description = Input.readLine(sc, "Description: ");
        String category = Input.readLine(sc, "Category: ");
        String location = Input.readLine(sc, "Last seen/found location: ");
        itemDAO.create(s.getId(), name, description, category, location, type);
        System.out.println(type + " report submitted.");
    }

    private static void browseItems() throws Exception {
        String keyword = Input.readLine(sc, "Search keyword (press Enter for all): ");
        printItems(itemDAO.searchOpen(keyword));
    }

    private static void submitClaim(Student s) throws Exception {
        int itemId = Input.readInt(sc, "Found item ID to claim: ");
        String reason = Input.readLine(sc, "Explain why this item belongs to you: ");
        claimDAO.submit(itemId, s.getId(), reason);
        System.out.println("Claim submitted. Wait for admin review.");
    }

    private static void adminLogin() throws Exception {
        String username = Input.readLine(sc, "Admin username: ");
        String password = Input.readLine(sc, "Admin password: ");
        if (!adminDAO.login(username, password)) { System.out.println("Invalid admin credentials."); return; }
        adminMenu();
    }

    private static void adminMenu() throws Exception {
        while (true) {
            System.out.println("\n--- ADMIN MENU ---");
            System.out.println("1. View all students\n2. View all item reports\n3. View pending claims");
            System.out.println("4. Review a claim\n5. View item statistics (Streams)\n0. Logout");
            int c = Input.readInt(sc, "Choose: ");
            switch (c) {
                case 1 -> printStudents(studentDAO.findAll());
                case 2 -> printItems(itemDAO.findAll());
                case 3 -> printClaims(claimDAO.findPending());
                case 4 -> {
                    int id = Input.readInt(sc, "Claim ID: ");
                    String decision = Input.readLine(sc, "Approve or reject (A/R): ");
                    if (decision.equalsIgnoreCase("A")) claimDAO.review(id, true);
                    else if (decision.equalsIgnoreCase("R")) claimDAO.review(id, false);
                    else { System.out.println("Enter A or R."); continue; }
                    System.out.println("Claim reviewed.");
                }
                case 5 -> printItemStatistics(itemDAO.findAll());
                case 0 -> { return; }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private static void printItems(List<Item> items) {
        if (items.isEmpty()) { System.out.println("No item reports found."); return; }
        System.out.printf("%-5s %-20s %-8s %-15s %-18s %-15s%n", "ID", "ITEM", "TYPE", "CATEGORY", "LOCATION", "STATUS");
        for (Item i : items)
            System.out.printf("%-5d %-20s %-8s %-15s %-18s %-15s%n",
                i.getId(), cut(i.getName()), i.getType(), cut(i.getCategory()), cut(i.getLocation()), i.getStatus());
    }

    private static void printClaims(List<Claim> claims) {
        if (claims.isEmpty()) { System.out.println("No claims found."); return; }
        for (Claim c : claims)
            System.out.printf("Claim #%d | Item #%d | Claimant #%d | %s | %s%n",
                c.getId(), c.getItemId(), c.getClaimantId(), c.getStatus(), c.getReason());
    }


    // Uses Java Streams and lambda expressions to summarize item reports.
    private static void printItemStatistics(List<Item> items) {
        long lost = items.stream().filter(i -> "LOST".equals(i.getType())).count();
        long found = items.stream().filter(i -> "FOUND".equals(i.getType())).count();
        long open = items.stream().filter(i -> "OPEN".equals(i.getStatus())).count();
        long pending = items.stream().filter(i -> "CLAIM_PENDING".equals(i.getStatus())).count();
        long resolved = items.stream().filter(i -> "RESOLVED".equals(i.getStatus())).count();

        System.out.println("\n--- ITEM STATISTICS (Java Streams) ---");
        System.out.println("Total reports : " + items.size());
        System.out.println("Lost reports  : " + lost);
        System.out.println("Found reports : " + found);
        System.out.println("Open          : " + open);
        System.out.println("Claim pending : " + pending);
        System.out.println("Resolved      : " + resolved);
    }

    private static void printStudents(List<Student> students) {
        if (students.isEmpty()) { System.out.println("No students found."); return; }
        for (Student s : students) System.out.printf("#%d | %s | %s%n", s.getId(), s.getName(), s.getEmail());
    }

    private static String cut(String s) { return s.length() > 17 ? s.substring(0, 14) + "..." : s; }
}
