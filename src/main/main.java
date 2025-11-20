package main;

import config.config;
import java.util.*;

public class main {

    private static int adminUserId;

    // ===================== LOGIN MENU =====================
    public static void loginMenu(config db) {
        Scanner sc = new Scanner(System.in);
        char cont;

        do {
            int roleChoice = 0;
            String role = "";

            do {
                System.out.println("\n=== LOGIN AS ===");
                System.out.println("1. Super Admin");
                System.out.println("2. Admin");
                System.out.println("3. Client");
                System.out.println("4. Back to Main Menu");
                System.out.print("Enter choice: ");

                try {
                    roleChoice = Integer.parseInt(sc.nextLine());
                } catch (Exception e) {
                    roleChoice = 0;
                }

                if (roleChoice == 4) return;

                switch (roleChoice) {
                    case 1: role = "Super Admin"; break;
                    case 2: role = "Admin"; break;
                    case 3: role = "Client"; break;
                    default:
                        System.out.println("❌ Invalid choice! Try again.");
                }
            } while (roleChoice < 1 || roleChoice > 3);

            if (role.equals("Client")) {
                System.out.print("Email: ");
                String email = sc.nextLine();
                System.out.print("Password: ");
                String pass = sc.nextLine();
                String hashedPass = config.hashPassword(pass);

                List<Map<String, Object>> result = db.fetchRecords(
                        "SELECT * FROM PetOwner WHERE email = ? AND password = ?", email, hashedPass);

                if (result.isEmpty()) {
                    System.out.println("❌ Invalid client credentials!");
                } else {
                    String status = result.get(0).get("status").toString();
                    if (status.equalsIgnoreCase("Pending")) {
                        System.out.println("❌ Your account is still pending approval.");
                    } else {
                        System.out.println("✅ Client login successful!");
                        int petOwnerId = (int) result.get(0).get("pet_owner_id");
                        clientPetMenu(db, petOwnerId);
                    }
                }
            } else if (role.equals("Super Admin")) {
                System.out.print("Username: ");
                String uname = sc.nextLine();
                System.out.print("Password: ");
                String pass = sc.nextLine();
                String hashedPass = config.hashPassword(pass);

                List<Map<String, Object>> result = db.fetchRecords(
                        "SELECT * FROM tbl_user WHERE username = ? AND password = ? AND user_role = 'Super Admin'",
                        uname, hashedPass);

                if (result.isEmpty()) {
                    System.out.println("❌ Invalid Super Admin credentials!");
                } else {
                    System.out.println("✅ Super Admin login successful!");
                    superAdminMenu(db);
                }
            } else if (role.equals("Admin")) {
                System.out.print("Username: ");
                String uname = sc.nextLine();
                System.out.print("Password: ");
                String pass = sc.nextLine();
                String hashedPass = config.hashPassword(pass);

                List<Map<String, Object>> result = db.fetchRecords(
                        "SELECT * FROM tbl_user WHERE username = ? AND password = ? AND user_role = 'Admin'",
                        uname, hashedPass);

                if (result.isEmpty()) {
                    System.out.println("❌ Invalid Admin credentials!");
                } else {
                    String status = result.get(0).get("status").toString();
                    if (status.equalsIgnoreCase("Pending")) {
                        System.out.println("❌ Admin account still pending approval.");
                    } else {
                        System.out.println("✅ Admin login successful!");
                        adminUserId = (int) result.get(0).get("user_id");
                       adminMenu(db);
                    }
                }
            }

            System.out.print("\nContinue login? (y/n): ");
            cont = sc.nextLine().toLowerCase().charAt(0);

        } while (cont == 'y');
    }

    // ===================== REGISTER MENU =====================
    public static void registerMenu(config db) {
        Scanner sc = new Scanner(System.in);
        char cont;

        do {
            int roleChoice = 0;
            String role = "";

            do {
                System.out.println("\n=== REGISTER AS ===");
                System.out.println("1. Super Admin");
                System.out.println("2. Admin");
                System.out.println("3. Client");
                System.out.println("4. Back to Main Menu");
                System.out.print("Choice: ");
                try { roleChoice = Integer.parseInt(sc.nextLine()); } catch (Exception e) { roleChoice = 0; }
                if (roleChoice == 4) return;

                switch (roleChoice) {
                    case 1: role = "Super Admin"; break;
                    case 2: role = "Admin"; break;
                    case 3: role = "Client"; break;
                    default: System.out.println("❌ Invalid choice!");
                }
            } while (roleChoice < 1 || roleChoice > 3);

            System.out.println("\n=== REGISTER ACCOUNT ===");

            if (role.equals("Client")) {
                System.out.print("Full Name: "); String name = sc.nextLine();
                System.out.print("Email: "); String email = sc.nextLine();
                System.out.print("Phone Number: "); String phone = sc.nextLine();
                System.out.print("Password: "); String pass = sc.nextLine();
                String hashedPass = config.hashPassword(pass);

                db.addRecord(
                    "INSERT INTO PetOwner(name, email, phone_number, password, status) VALUES (?, ?, ?, ?, 'Pending')",
                    name, email, phone, hashedPass
                );

                System.out.println("✅ Client registered. Status: Pending");
            } else {
                System.out.print("Name: "); String name = sc.nextLine();
                System.out.print("Username: "); String uname = sc.nextLine();
                System.out.print("Password: "); String pass = sc.nextLine();
                String hashedPass = config.hashPassword(pass);
                String status = role.equals("Admin") ? "Pending" : "Approved";

                db.addRecord(
                    "INSERT INTO tbl_user(name, username, password, user_role, status) VALUES (?, ?, ?, ?, ?)",
                    name, uname, hashedPass, role, status
                );

                System.out.println("✅ " + role + " registered. Status: " + status);
            }

            System.out.print("\nRegister another? (y/n): ");
            cont = sc.nextLine().toLowerCase().charAt(0);

        } while (cont == 'y');
    }

    // ===================== SUPER ADMIN MENU =====================
public static void superAdminMenu(config db) {
    Scanner sc = new Scanner(System.in);
    int choice;

    do {
        System.out.println("\n=== SUPER ADMIN MENU ===");
        System.out.println("1. Approve Admins");
        System.out.println("2. Logout"); // Removed Manage Pets
        System.out.print("Choice: ");
        try { choice = Integer.parseInt(sc.nextLine()); } catch (Exception e) { choice = 0; }

        switch (choice) {
            case 1: approveAdminMenu(db); break;
            case 2: System.out.println("👋 Logging out..."); break;
            default: System.out.println("❌ Invalid choice!");
        }
    } while (choice != 2);
}


    public static void approveAdminMenu(config db) {
    Scanner sc = new Scanner(System.in);

    // Fetch all pending admins
    List<Map<String,Object>> pending = db.fetchRecords(
        "SELECT user_id AS user_id, name, username FROM tbl_user WHERE user_role = 'Admin' AND status = 'Pending'"
    );

    if (pending.isEmpty()) {
        System.out.println("No pending admins.");
        return;
    }

    System.out.println("\n=== Pending Admins ===");
    System.out.printf("%-5s %-15s %-15s%n", "ID", "Name", "Username");
    System.out.println("----------------------------------");

    for (Map<String,Object> a : pending) {
        Object id = a.get("user_id");  // make sure key matches SELECT alias
        String name = a.get("name").toString();
        String username = a.get("username").toString();

        System.out.printf("%-5s %-15s %-15s%n",
                id != null ? id.toString() : "-", name, username);
    }

    System.out.print("\nEnter Admin ID to approve: ");
    int idToApprove;
    try {
        idToApprove = Integer.parseInt(sc.nextLine());
    } catch (Exception e) {
        System.out.println("❌ Invalid ID.");
        return;
    }

    // Update admin status
    db.updateRecord("UPDATE tbl_user SET status='Approved' WHERE user_id = ?", idToApprove);
    System.out.println("✅ Admin approved successfully!");
}
public static void adminMenu(config db) {
    Scanner sc = new Scanner(System.in);
    int choice;
    do {
        System.out.println("\n=== ADMIN MENU ===");
        System.out.println("1. Approve Clients");     // ⭐ New first option
        System.out.println("2. Manage Clients");
        System.out.println("3. Manage Services");
        System.out.println("4. Manage Plots");
        System.out.println("5. Logout");
        System.out.print("Choice: ");
        try { choice = Integer.parseInt(sc.nextLine()); } catch (Exception e) { choice = 0; }

        switch (choice) {
            case 1: approveClients(db); break;    // ⭐ Calls new approve method
            case 2: manageClients(db); break;
            case 3: adminServiceMenu(db); break; 
            case 4: managePlots(db); break;
            case 5: System.out.println("👋 Logging out..."); break;
            default: System.out.println("❌ Invalid choice!");
        }
    } while (choice != 5);
}
// ===================== APPROVE CLIENTS =====================
private static void approveClients(config db) {
    Scanner sc = new Scanner(System.in);

    // Fetch all pending clients
    List<Map<String,Object>> pendingClients = db.fetchRecords(
        "SELECT * FROM PetOwner WHERE status='Pending' ORDER BY pet_owner_id"
    );

    if (pendingClients.isEmpty()) {
        System.out.println("✅ No pending clients to approve.");
        return;
    }

    System.out.println("\n=== PENDING CLIENTS ===");
    System.out.printf("%-5s %-20s %-25s %-15s%n", "ID", "Name", "Email", "Phone");
    System.out.println("----------------------------------------------------------");

    for (Map<String,Object> c : pendingClients) {
        System.out.printf("%-5s %-20s %-25s %-15s%n",
            c.get("pet_owner_id"),
            c.get("name"),
            c.get("email"),
            c.get("phone_number")
        );
    }

    System.out.print("\nEnter Client ID to approve (or 0 to cancel): ");
    int clientId = Integer.parseInt(sc.nextLine());
    if (clientId == 0) return;

    // Update status to Approved
    db.updateRecord("UPDATE PetOwner SET status='Approved' WHERE pet_owner_id=?", clientId);
    System.out.println("✅ Client approved successfully!");
}

// ===================== MANAGE CLIENTS =====================
private static void manageClients(config db) {
    Scanner sc = new Scanner(System.in);
    int choice;
    do {
        System.out.println("\n=== CLIENT MANAGEMENT ===");
        System.out.println("1. View Clients");
        System.out.println("2. Add Client");
        System.out.println("3. Update Client");
        System.out.println("4. Delete Client");
        System.out.println("5. Back to Admin Menu");
        System.out.print("Choice: ");
        try { choice = Integer.parseInt(sc.nextLine()); } catch (Exception e) { choice = 0; }

        switch (choice) {
            case 1: viewAllClients(db); break;
            case 2: addClient(db); break;
            case 3: updateClient(db); break;
            case 4: deleteClient(db); break;
            case 5: System.out.println("🔙 Returning to Admin Menu..."); break;
            default: System.out.println("❌ Invalid choice!");
        }
    } while (choice != 5);
}

// VIEW ALL CLIENTS
private static void viewAllClients(config db) {
    List<Map<String,Object>> clients = db.fetchRecords("SELECT * FROM PetOwner ORDER BY pet_owner_id");
    if (clients.isEmpty()) { System.out.println("No clients found."); return; }

    System.out.println("\n=== CLIENT LIST ===");
    System.out.printf("%-5s %-20s %-25s %-15s %-10s%n", "ID", "Name", "Email", "Phone", "Status");
    System.out.println("---------------------------------------------------------------");

    for (Map<String,Object> c : clients) {
        System.out.printf("%-5s %-20s %-25s %-15s %-10s%n",
            c.get("pet_owner_id"),
            c.get("name"),
            c.get("email"),
            c.get("phone_number"),
            c.get("status")
        );
    }
}

// ADD CLIENT
private static void addClient(config db) {
    Scanner sc = new Scanner(System.in);
    System.out.print("Full Name: "); String name = sc.nextLine();
    System.out.print("Email: "); String email = sc.nextLine();
    System.out.print("Phone Number: "); String phone = sc.nextLine();
    System.out.print("Password: "); String pass = sc.nextLine();
    String hashedPass = config.hashPassword(pass);

    db.addRecord("INSERT INTO PetOwner(name, email, phone_number, password, status) VALUES (?, ?, ?, ?, 'Approved')",
        name, email, phone, hashedPass);

    System.out.println("✅ Client added successfully!");
}

// UPDATE CLIENT
private static void updateClient(config db) {
    Scanner sc = new Scanner(System.in);
    viewAllClients(db);
    System.out.print("Enter Client ID to update: ");
    int clientId = Integer.parseInt(sc.nextLine());

    List<Map<String,Object>> client = db.fetchRecords("SELECT * FROM PetOwner WHERE pet_owner_id=?", clientId);
    if (client.isEmpty()) { System.out.println("❌ Client not found!"); return; }

    System.out.print("New Name: "); String name = sc.nextLine();
    System.out.print("New Email: "); String email = sc.nextLine();
    System.out.print("New Phone Number: "); String phone = sc.nextLine();
    System.out.print("New Status (Approved/Pending): "); String status = sc.nextLine();

    db.updateRecord("UPDATE PetOwner SET name=?, email=?, phone_number=?, status=? WHERE pet_owner_id=?",
        name, email, phone, status, clientId);

    System.out.println("✅ Client updated successfully!");
}

// DELETE CLIENT
private static void deleteClient(config db) {
    Scanner sc = new Scanner(System.in);
    viewAllClients(db);
    System.out.print("Enter Client ID to delete: ");
    int clientId = Integer.parseInt(sc.nextLine());

    System.out.print("Confirm delete? (y/n): ");
    if (!sc.nextLine().equalsIgnoreCase("y")) return;

    db.deleteRecord("DELETE FROM PetOwner WHERE pet_owner_id=?", clientId);
    System.out.println("✅ Client deleted successfully!");
}

// ===================== MANAGE PLOTS =====================
private static void managePlots(config db) {
    Scanner sc = new Scanner(System.in);
    int choice;
    do {
        System.out.println("\n=== PLOT MANAGEMENT ===");
        System.out.println("1. View All Plots");
        System.out.println("2. Update Plot");
        System.out.println("3. Delete Plot");
        System.out.println("4. Back to Admin Menu");
        System.out.print("Choice: ");
        try { choice = Integer.parseInt(sc.nextLine()); } catch(Exception e){ choice=0; }

        switch(choice) {
            case 1: viewAllPlots(db); break;
            case 2: adminUpdatePlot(db, sc); break;
            case 3: adminDeletePlot(db, sc); break;
            case 4: System.out.println("🔙 Returning to Admin Menu..."); break;
            default: System.out.println("❌ Invalid choice!");
        }
    } while(choice != 4);
}

// VIEW ALL PLOTS
private static void viewAllPlots(config db) {
    List<Map<String,Object>> plots = db.fetchRecords(
        "SELECT p.plot_id, p.section, p.row, p.plot_number, p.status, po.name AS owner_name, pet.name AS pet_name, s.service_type " +
        "FROM Plot p " +
        "LEFT JOIN PetOwner po ON p.pet_owner_id = po.pet_owner_id " +
        "LEFT JOIN Pet pet ON p.pet_id = pet.pet_id " +
        "LEFT JOIN Service s ON p.service_id = s.service_id " +
        "ORDER BY p.section, p.row, p.plot_number"
    );

    if (plots.isEmpty()) { System.out.println("No plots found."); return; }

    System.out.println("\n=== ALL PLOTS ===");
    System.out.printf("%-5s %-15s %-12s %-12s %-10s %-20s %-20s %-15s%n",
        "ID","Section","Row","Number","Status","Owner","Pet","Service");
    System.out.println("-------------------------------------------------------------------------------");

    for (Map<String,Object> p : plots) {
        System.out.printf("%-5s %-15s %-12s %-12s %-10s %-20s %-20s %-15s%n",
            p.get("plot_id"),
            p.get("section"),
            p.get("row"),
            p.get("plot_number"),
            p.get("status"),
            p.get("owner_name") != null ? p.get("owner_name") : "-",
            p.get("pet_name") != null ? p.get("pet_name") : "-",
            p.get("service_type") != null ? p.get("service_type") : "-"
        );
    }
}

// ADMIN UPDATE PLOT (reuse update logic but without owner restriction)
private static void adminUpdatePlot(config db, Scanner sc) {
    viewAllPlots(db);
    System.out.print("Enter Plot ID to update: ");
    int plotId = Integer.parseInt(sc.nextLine());

    List<Map<String,Object>> plot = db.fetchRecords("SELECT * FROM Plot WHERE plot_id=?", plotId);
    if (plot.isEmpty()) { System.out.println("❌ Plot not found!"); return; }

    System.out.print("New Status (Available/Occupied): "); String status = sc.nextLine();
    db.updateRecord("UPDATE Plot SET status=? WHERE plot_id=?", status, plotId);

    System.out.println("✅ Plot updated successfully!");
}

// ADMIN DELETE PLOT
private static void adminDeletePlot(config db, Scanner sc) {
    viewAllPlots(db);
    System.out.print("Enter Plot ID to delete: ");
    int plotId = Integer.parseInt(sc.nextLine());

    System.out.print("Confirm delete? (y/n): ");
    if (!sc.nextLine().equalsIgnoreCase("y")) return;

    db.deleteRecord("DELETE FROM Plot WHERE plot_id=?", plotId);
    System.out.println("✅ Plot deleted successfully!");
}

    

// ===================== ADMIN SERVICE MENU =====================
private static void adminServiceMenu(config db) {
    Scanner sc = new Scanner(System.in);
    int choice;
    do {
        System.out.println("\n=== SERVICE MANAGEMENT ===");
        System.out.println("1. Add Service");
        System.out.println("2. View Services");
        System.out.println("3. Update Service");
        System.out.println("4. Delete Service");
        System.out.println("5. Back to Admin Menu");
        System.out.print("Choice: ");
        try { choice = Integer.parseInt(sc.nextLine()); } catch (Exception e) { choice = 0; }

        switch(choice) {
            case 1: adminAddService(db); break;
            case 2: adminViewServices(db); break;
            case 3: adminUpdateService(db); break;
            case 4: adminDeleteService(db); break;
            case 5: System.out.println("🔙 Returning to Admin Menu..."); break;
            default: System.out.println("❌ Invalid choice!");
        }
    } while(choice != 5);
}

// ===================== ADD SERVICE =====================
private static void adminAddService(config db) {
    Scanner sc = new Scanner(System.in);
    System.out.println("\n=== ADD SERVICE ===");

    // Select client first
    List<Map<String,Object>> clients = db.fetchRecords("SELECT * FROM PetOwner WHERE status='Approved'");
    if (clients.isEmpty()) { System.out.println("❌ No clients found."); return; }

    System.out.println("\nClients:");
    for (Map<String,Object> c : clients) {
        System.out.printf("%-5s %-20s %-25s%n", c.get("pet_owner_id"), c.get("name"), c.get("email"));
    }
    System.out.print("Enter Client ID for this service: ");
    int clientId = Integer.parseInt(sc.nextLine());

    // Select pet
    List<Map<String,Object>> pets = db.fetchRecords("SELECT * FROM Pet WHERE pet_owner_id=?", clientId);
    if (pets.isEmpty()) { System.out.println("❌ Client has no pets."); return; }

    System.out.println("\nPets:");
    for (Map<String,Object> p : pets) {
        System.out.printf("%-5s %-15s %-12s %-15s%n", p.get("pet_id"), p.get("name"), p.get("species"), p.get("breed"));
    }
    System.out.print("Enter Pet ID for this service: ");
    int petId = Integer.parseInt(sc.nextLine());

    // Choose service type
    System.out.println("\nSelect Service Type:");
    System.out.println("1. Burial (₱700.00)");
    System.out.println("2. Cremation (₱1,200.00)");
    System.out.print("Choice: ");
    int typeChoice = Integer.parseInt(sc.nextLine());
    String serviceType = ""; double cost = 0;
    switch(typeChoice) {
        case 1: serviceType = "Burial"; cost = 700; break;
        case 2: serviceType = "Cremation"; cost = 1200; break;
        default: System.out.println("❌ Invalid choice!"); return;
    }

    System.out.print("Date of Service (YYYY-MM-DD): ");
    String date = sc.nextLine();

    db.addRecord(
        "INSERT INTO Service(service_type, date_of_service, cost, pet_id, pet_owner_id) VALUES (?, ?, ?, ?, ?)",
        serviceType, date, cost, petId, clientId
    );

    System.out.println("✅ Service added successfully!");
}

// ===================== VIEW SERVICES =====================
private static void adminViewServices(config db) {
    List<Map<String,Object>> services = db.fetchRecords(
        "SELECT s.*, p.name AS pet_name, o.name AS owner_name " +
        "FROM Service s " +
        "LEFT JOIN Pet p ON s.pet_id = p.pet_id " +
        "LEFT JOIN PetOwner o ON s.pet_owner_id = o.pet_owner_id " +
        "ORDER BY s.service_id"
    );

    if (services.isEmpty()) { System.out.println("No services found."); return; }

    System.out.println("\n=== ALL SERVICES ===");
    System.out.printf("%-5s %-15s %-12s %-8s %-15s %-20s%n", "ID", "Type", "Date", "Cost", "Pet Name", "Owner Name");
    System.out.println("-----------------------------------------------------------------------");

    for (Map<String,Object> s : services) {
        System.out.printf("%-5s %-15s %-12s %-8s %-15s %-20s%n",
                s.get("service_id"),
                s.get("service_type"),
                s.get("date_of_service"),
                s.get("cost"),
                s.get("pet_name"),
                s.get("owner_name")
        );
    }
}

// ===================== UPDATE SERVICE =====================
private static void adminUpdateService(config db) {
    Scanner sc = new Scanner(System.in);
    adminViewServices(db);
    System.out.print("\nEnter Service ID to update: ");
    int serviceId = Integer.parseInt(sc.nextLine());

    List<Map<String,Object>> service = db.fetchRecords("SELECT * FROM Service WHERE service_id=?", serviceId);
    if (service.isEmpty()) { System.out.println("❌ Service not found!"); return; }

    System.out.println("\nSelect New Service Type:");
    System.out.println("1. Burial (₱700.00)");
    System.out.println("2. Cremation (₱1,200.00)");
    System.out.print("Choice: ");
    int typeChoice = Integer.parseInt(sc.nextLine());
    String serviceType = ""; double cost = 0;
    switch(typeChoice) {
        case 1: serviceType = "Burial"; cost = 700; break;
        case 2: serviceType = "Cremation"; cost = 1200; break;
        default: System.out.println("❌ Invalid choice!"); return;
    }

    System.out.print("New Date of Service (YYYY-MM-DD): ");
    String date = sc.nextLine();

    db.updateRecord(
        "UPDATE Service SET service_type=?, cost=?, date_of_service=? WHERE service_id=?",
        serviceType, cost, date, serviceId
    );

    System.out.println("✅ Service updated successfully!");
}

// ===================== DELETE SERVICE =====================
private static void adminDeleteService(config db) {
    Scanner sc = new Scanner(System.in);
    adminViewServices(db);
    System.out.print("\nEnter Service ID to delete: ");
    int serviceId = Integer.parseInt(sc.nextLine());

    System.out.print("Confirm delete? (y/n): ");
    if (!sc.nextLine().equalsIgnoreCase("y")) return;

    db.deleteRecord("DELETE FROM Service WHERE service_id=?", serviceId);
    System.out.println("✅ Service deleted successfully!");
}


  // ===================== CLIENT MENU (Pets + Services + Plots) =====================
public static void clientPetMenu(config db, int petOwnerId) {
    Scanner sc = new Scanner(System.in);
    int choice;
    do {
        System.out.println("\n=== CLIENT MENU ===");
        System.out.println("1. Pet Management");
        System.out.println("2. Service Management");
        System.out.println("3. Plot Management"); // Plot option
        System.out.println("4. Back to Login");
        System.out.print("Choice: ");
        try { 
            choice = Integer.parseInt(sc.nextLine()); 
        } catch (Exception e) { 
            choice = 0; 
        }

        switch (choice) {
            case 1:
                clientPetSubMenu(db, petOwnerId); // Call Pet CRUD submenu
                break;
            case 2:
                clientServiceSubMenu(db, petOwnerId); // Call Service CRUD submenu
                break;
            case 3:
                clientPlotMenu(db, petOwnerId); // Call Plot CRUD submenu
                break;
            case 4:
                System.out.println("🔙 Returning to login...");
                break;
            default:
                System.out.println("❌ Invalid choice!");
        }
    } while (choice != 4);
}

// ===================== CLIENT PET SUBMENU =====================
public static void clientPetSubMenu(config db, int petOwnerId) {
    Scanner sc = new Scanner(System.in);
    int choice;
    do {
        System.out.println("\n=== PET MENU ===");
        System.out.println("1. Add Pet");
        System.out.println("2. View Pets");
        System.out.println("3. Update Pet");
        System.out.println("4. Delete Pet");
        System.out.println("5. Back to Client Menu");
        System.out.print("Choice: ");
        try { choice = Integer.parseInt(sc.nextLine()); } catch (Exception e) { choice = 0; }

        switch (choice) {
            case 1: addPet(db, petOwnerId); break;
            case 2: viewPets(db, petOwnerId); break;
            case 3: updatePet(db, petOwnerId); break;
            case 4: deletePet(db, petOwnerId); break;
            case 5: System.out.println("🔙 Returning to Client Menu..."); break;
            default: System.out.println("❌ Invalid choice!");
        }
    } while (choice != 5);
}

// ===================== CLIENT SERVICE SUBMENU =====================
public static void clientServiceSubMenu(config db, int petOwnerId) {
    Scanner sc = new Scanner(System.in);
    int choice;
    do {
        System.out.println("\n=== SERVICE MENU ===");
        System.out.println("1. Add Service");
        System.out.println("2. View Services");
        System.out.println("3. Update Service");
        System.out.println("4. Delete Service");
        System.out.println("5. Back to Client Menu");
        System.out.print("Choice: ");
        try { choice = Integer.parseInt(sc.nextLine()); } catch (Exception e) { choice = 0; }

        switch (choice) {
            case 1: addService(db, petOwnerId); break;
            case 2: viewServicesByOwner(db, petOwnerId); break;
            case 3: updateService(db, petOwnerId); break;
            case 4: deleteService(db, petOwnerId); break;
            case 5: System.out.println("🔙 Returning to Client Menu..."); break;
            default: System.out.println("❌ Invalid choice!");
        }
    } while (choice != 5);
}


// CLIENT PLOT MENU
public static void clientPlotMenu(config db,  int petOwnerId) {
    Scanner sc = new Scanner(System.in);
    int choice;

    do {
        System.out.println("\n=== PLOT MANAGEMENT ===");
        System.out.println("1. Add Plot");
        System.out.println("2. View Plots");
        System.out.println("3. Update Plot");
        System.out.println("4. Delete Plot");
        System.out.println("5. Back to Client Menu");
        System.out.print("Choice: ");
        try {
            choice = Integer.parseInt(sc.nextLine()); // FIXED: Use nextLine()
        } catch (Exception e) {
            choice = 0;
        }

        switch (choice) {
            case 1: addPlot(db, sc, petOwnerId); break;
            case 2: viewPlots(db, petOwnerId); break;
            case 3: updatePlot(db, sc, petOwnerId); break;
            case 4: deletePlot(db, sc, petOwnerId); break;
            case 5: System.out.println("Returning to Client Menu..."); break;
            default: System.out.println("Invalid choice. Please try again.");
        }

    } while (choice != 5);
}



/// =======================================================
//                 PLOT MANAGEMENT MODULE
//          Fully Fixed – No Duplicates – No Errors
// =======================================================


// ===================== ADD PLOT =====================
public static void addPlot(config db, Scanner sc, int petOwnerId) {
    System.out.println("\n=== ADD PLOT ===");

    // SECTION & ROW
    String section = chooseSection(sc);
    String row = chooseRow(sc);

    // Fetch existing plots
    List<Map<String, Object>> plots = db.fetchRecords(
        "SELECT plot_number, status FROM Plot WHERE section=? AND row=?",
        section, row
    );

    // Compute available plots 1–15
    List<Integer> available = new ArrayList<>();
    for (int i = 1; i <= 15; i++) {
        boolean taken = false;
        for (Map<String,Object> p : plots) {
            int num = Integer.parseInt(p.get("plot_number").toString());
            if (num == i && p.get("status").toString().equals("Occupied")) {
                taken = true;
                break;
            }
        }
        if (!taken) available.add(i);
    }

    System.out.println("\nAvailable Plots: " + available);

    if (available.isEmpty()) {
        System.out.println("❌ No available plots in this area!");
        return;
    }

    // User chooses available plot only
    int chosenPlot;
    while (true) {
        System.out.print("Enter Plot Number: ");
        chosenPlot = Integer.parseInt(sc.nextLine());
        if (available.contains(chosenPlot)) break;
        System.out.println("❌ Plot is taken or invalid.");
    }

    // Select Pet
    showPetList(db, petOwnerId);
    System.out.print("Enter Pet ID: ");
    int petId = Integer.parseInt(sc.nextLine());

    // Select Service
    showServiceList(db, petOwnerId);
    System.out.print("Enter Service ID: ");
    int serviceId = Integer.parseInt(sc.nextLine());

    // Cremation Niche
    System.out.print("Is Cremation Niche? (true/false): ");
    boolean isNiche = Boolean.parseBoolean(sc.nextLine());

    // Insert plot if missing
    List<Map<String,Object>> exists = db.fetchRecords(
        "SELECT plot_id FROM Plot WHERE section=? AND row=? AND plot_number=?",
        section, row, chosenPlot
    );

    if (exists.isEmpty()) {
        db.addRecord(
            "INSERT INTO Plot(section, row, plot_number, status, is_cremation_niche) VALUES (?, ?, ?, 'Available', 0)",
            section, row, chosenPlot
        );
    }

    // Assign plot now
    db.updateRecord(
        "UPDATE Plot SET status='Occupied', pet_owner_id=?, pet_id=?, service_id=?, is_cremation_niche=? WHERE section=? AND row=? AND plot_number=?",
        petOwnerId, petId, serviceId, isNiche ? 1 : 0, section, row, chosenPlot
    );

    System.out.println("✅ Plot assigned successfully!");
}



// ===================== VIEW PLOTS =====================
public static void viewPlots(config db, int petOwnerId) {
    String sql = "SELECT plot_id, section, row, plot_number, status, is_cremation_niche, " +
                 "pet.name AS pet_name, service.service_type AS service_name " +
                 "FROM Plot " +
                 "LEFT JOIN pet ON Plot.pet_id = pet.pet_id " +
                 "LEFT JOIN service ON Plot.service_id = service.service_id " +
                 "WHERE Plot.pet_owner_id=? " +
                 "ORDER BY section, row, plot_number";

    List<Map<String,Object>> plots = db.fetchRecords(sql, petOwnerId);

    if (plots.isEmpty()) {
        System.out.println("\n⚠ You have no plots.");
        return;
    }

    System.out.println("\n=== YOUR PLOTS ===");
    System.out.printf("%-5s %-15s %-12s %-12s %-10s %-12s %-20s %-20s%n",
        "ID","Section","Row","Plot Number","Status","Cremation","Pet","Service"
    );

    for (Map<String,Object> p : plots) {
        System.out.printf("%-5s %-15s %-12s %-12s %-10s %-12s %-20s %-20s%n",
            p.get("plot_id"),
            p.get("section"),
            p.get("row"),
            p.get("plot_number"),
            p.get("status"),
            (p.get("is_cremation_niche") != null && p.get("is_cremation_niche").toString().equals("1") ? "Yes" : "No"),
            (p.get("pet_name") != null ? p.get("pet_name") : "-"),
            (p.get("service_name") != null ? p.get("service_name") : "-")
        );
    }
}



// ===================== UPDATE PLOT =====================
public static void updatePlot(config db, Scanner sc, int petOwnerId) {
    viewPlots(db, petOwnerId);

    System.out.print("\nEnter Plot ID: ");
    int plotId = Integer.parseInt(sc.nextLine());

    List<Map<String,Object>> current = db.fetchRecords(
        "SELECT * FROM Plot WHERE plot_id=? AND pet_owner_id=?",
        plotId, petOwnerId
    );

    if (current.isEmpty()) {
        System.out.println("❌ Plot not found or not yours.");
        return;
    }

    // Choose new area
    String section = chooseSection(sc);
    String row = chooseRow(sc);

    // Fetch plots
    List<Map<String,Object>> plots = db.fetchRecords(
        "SELECT plot_number, status FROM Plot WHERE section=? AND row=?",
        section, row
    );

    int newNum = -1;

    // Find first available
    for (int i = 1; i <= 15; i++) {
        boolean taken = false;
        for (Map<String,Object> p : plots) {
            int num = Integer.parseInt(p.get("plot_number").toString());
            if (num == i && p.get("status").toString().equals("Occupied")) {
                taken = true;
                break;
            }
        }
        if (!taken) { newNum = i; break; }
    }

    if (newNum == -1) {
        System.out.println("❌ No available plots here.");
        return;
    }

    System.out.println("Assigned new plot number: " + newNum);

    // Cremation niche
    System.out.print("Is Cremation Niche? (true/false): ");
    boolean niche = Boolean.parseBoolean(sc.nextLine());

    // Pet
    showPetList(db, petOwnerId);
    System.out.print("New Pet ID: ");
    int petId = Integer.parseInt(sc.nextLine());

    // Service
    showServiceList(db, petOwnerId);
    System.out.print("New Service ID: ");
    int serviceId = Integer.parseInt(sc.nextLine());

    // Update now
    db.updateRecord(
        "UPDATE Plot SET section=?, row=?, plot_number=?, is_cremation_niche=?, pet_id=?, service_id=? WHERE plot_id=?",
        section, row, newNum, niche ? 1 : 0, petId, serviceId, plotId
    );

    System.out.println("✅ Plot updated!");
}



// ===================== DELETE PLOT =====================
public static void deletePlot(config db, Scanner sc, int petOwnerId) {
    viewPlots(db, petOwnerId);

    System.out.print("\nEnter Plot ID: ");
    int plotId = Integer.parseInt(sc.nextLine());

    List<Map<String,Object>> owned = db.fetchRecords(
        "SELECT * FROM Plot WHERE plot_id=? AND pet_owner_id=?",
        plotId, petOwnerId
    );

    if (owned.isEmpty()) {
        System.out.println("❌ Not your plot!");
        return;
    }

    System.out.print("Confirm delete? (y/n): ");
    if (!sc.nextLine().equalsIgnoreCase("y")) return;

    db.updateRecord(
        "UPDATE Plot SET status='Available', pet_owner_id=NULL, pet_id=NULL, service_id=NULL, is_cremation_niche=0 WHERE plot_id=?",
        plotId
    );

    System.out.println("✅ Plot is now Available.");
}



// ===================== SECTION PICKER =====================
private static String chooseSection(Scanner sc) {
    int choice;
    do {
        System.out.println("\n=== SECTION ===");
        System.out.println("1. North Section");
        System.out.println("2. South Section");
        System.out.println("3. East Section");
        System.out.println("4. West Section");
        System.out.print("Choose: ");
        try { choice = Integer.parseInt(sc.nextLine()); } catch(Exception e){ choice=0; }
    } while(choice < 1 || choice > 4);

    switch(choice) {
        case 1: return "North Section";
        case 2: return "South Section";
        case 3: return "East Section";
        default: return "West Section";
    }
}



// ===================== ROW PICKER =====================
private static String chooseRow(Scanner sc) {
    int choice;
    do {
        System.out.println("\n=== ROW ===");
        System.out.println("1. Front Zone");
        System.out.println("2. Middle Zone");
        System.out.println("3. Back Zone");
        System.out.print("Choose: ");
        try { choice = Integer.parseInt(sc.nextLine()); } catch(Exception e){ choice=0; }
    } while(choice < 1 || choice > 3);

    switch(choice) {
        case 1: return "Front Zone";
        case 2: return "Middle Zone";
        default: return "Back Zone";
    }
}

public static int generatePlotNumber(config db, String section, String row) {

    String query = "SELECT MAX(plot_number) AS max_num FROM plot WHERE section = ? AND row = ?";

    List<Map<String, Object>> result = db.fetchRecords(query, new Object[]{section, row});

    if (result != null && !result.isEmpty() && result.get(0).get("max_num") != null) {
        return ((Number) result.get(0).get("max_num")).intValue() + 1;
    }

    return 1; // if no plot exists yet → start at 1
}


    // ===================== PET CRUD =====================
    public static void addPet(config db, int petOwnerId) {
        Scanner sc = new Scanner(System.in);
        System.out.print("Pet Name: "); String name = sc.nextLine();
        System.out.print("Species: "); String species = sc.nextLine();
        System.out.print("Breed: "); String breed = sc.nextLine();
        System.out.print("Date of Death (YYYY-MM-DD or N/A): "); String dod = sc.nextLine();

        db.addRecord(
            "INSERT INTO Pet(name, species, breed, date_of_death, pet_owner_id) VALUES (?, ?, ?, ?, ?)",
            name, species, breed, dod, petOwnerId
        );
        System.out.println("✅ Pet added!");
    }

   public static void viewPets(config db, int petOwnerId) {
    List<Map<String,Object>> pets = db.fetchRecords(
        "SELECT * FROM Pet WHERE pet_owner_id = ?", petOwnerId
    );
    if (pets.isEmpty()) { 
        System.out.println("No pets found."); 
        return; 
    }

    System.out.println("\n=== YOUR PETS ===");
    System.out.printf("%-5s %-15s %-10s %-15s %-15s%n", "ID", "Name", "Species", "Breed", "Date of Death");
    System.out.println("---------------------------------------------------------------");

    for (Map<String,Object> p : pets) {
        String dod = p.get("date_of_death") == null ? "N/A" : p.get("date_of_death").toString();
        System.out.printf("%-5s %-15s %-10s %-15s %-15s%n",
                p.get("pet_id"),
                p.get("name"),
                p.get("species"),
                p.get("breed"),
                dod
        );
    }
}

    public static void updatePet(config db, int petOwnerId) {
        Scanner sc = new Scanner(System.in);
        viewPets(db, petOwnerId);
        System.out.print("\nEnter Pet ID to update: ");
        int petId = Integer.parseInt(sc.nextLine());

        System.out.print("New Name: "); String name = sc.nextLine();
        System.out.print("New Species: "); String species = sc.nextLine();
        System.out.print("New Breed: "); String breed = sc.nextLine();
        System.out.print("New Date of Death: "); String dod = sc.nextLine();

        db.updateRecord(
            "UPDATE Pet SET name = ?, species = ?, breed = ?, date_of_death = ? WHERE pet_id = ? AND pet_owner_id = ?",
            name, species, breed, dod, petId, petOwnerId
        );
        System.out.println("✅ Pet updated!");
    }

    public static void deletePet(config db, int petOwnerId) {
        Scanner sc = new Scanner(System.in);
        viewPets(db, petOwnerId);
        System.out.print("\nEnter Pet ID to delete: ");
        int petId = Integer.parseInt(sc.nextLine());

        db.deleteRecord("DELETE FROM Pet WHERE pet_id = ? AND pet_owner_id = ?", petId, petOwnerId);
        System.out.println("✅ Pet deleted!");
    }
 


  // ===================== SERVICE CRUD METHODS =====================
// SERVICE MENU PLACEHOLDER
private static void serviceMenu(config db) {
    Scanner sc = new Scanner(System.in);
    int choice;
    do {
        System.out.println("\n=== SERVICE MANAGEMENT ===");
        System.out.println("1. Add Service");
        System.out.println("2. View Services");
        System.out.println("3. Update Service");
        System.out.println("4. Delete Service");
        System.out.println("5. Back to Admin Menu");
        System.out.print("Choice: ");
        try { choice = Integer.parseInt(sc.nextLine()); } catch (Exception e) { choice = 0; }

        switch (choice) {
            case 1: System.out.println("Add Service called"); break;
            case 2: System.out.println("View Services called"); break;
            case 3: System.out.println("Update Service called"); break;
            case 4: System.out.println("Delete Service called"); break;
            case 5: System.out.println("Returning to Admin Menu..."); break;
            default: System.out.println("❌ Invalid choice!");
        }
    } while (choice != 5);
}
// ADD SERVICE
public static void addService(config db, int petOwnerId) {
    Scanner sc = new Scanner(System.in);
    
    System.out.println("\n=== ADD SERVICE ===");

    // List pets for the owner first
    List<Map<String,Object>> pets = db.fetchRecords("SELECT * FROM Pet WHERE pet_owner_id = ?", petOwnerId);
    if (pets.isEmpty()) {
        System.out.println("❌ No pets found. Add a pet first.");
        return;
    }

    // Display pets in a table
    System.out.println("\nYour Pets:");
    System.out.printf("%-5s %-15s %-12s %-15s %-15s%n", "ID", "Name", "Species", "Breed", "Date of Death");
    System.out.println("--------------------------------------------------------------------");
    for (Map<String,Object> p : pets) {
        String dod = p.get("date_of_death") == null ? "N/A" : p.get("date_of_death").toString();
        System.out.printf("%-5s %-15s %-12s %-15s %-15s%n",
                p.get("pet_id"),
                p.get("name"),
                p.get("species"),
                p.get("breed"),
                dod
        );
    }

    System.out.print("\nEnter Pet ID for this service: ");
    int petId = Integer.parseInt(sc.nextLine());

    // Choose service type
    System.out.println("\nSelect Service Type:");
    System.out.println("1. Burial (₱700.00)");
    System.out.println("2. Cremation (₱1,200.00)");
    System.out.print("Choice: ");
    int typeChoice = Integer.parseInt(sc.nextLine());

    String serviceType = "";
    double cost = 0;
    switch(typeChoice) {
        case 1: serviceType = "Burial"; cost = 700; break;
        case 2: serviceType = "Cremation"; cost = 1200; break;
        default:
            System.out.println("❌ Invalid choice!");
            return;
    }

    System.out.print("Date of Service (YYYY-MM-DD): ");
    String dateOfService = sc.nextLine();

    db.addRecord(
        "INSERT INTO Service(service_type, date_of_service, cost, pet_id, pet_owner_id) VALUES (?, ?, ?, ?, ?)",
        serviceType, dateOfService, cost, petId, petOwnerId
    );

    System.out.println("✅ Service added successfully!");
}


// VIEW SERVICES (formatted table)
public static void viewServicesByOwner(config db, int petOwnerId) {
    List<Map<String,Object>> services = db.fetchRecords(
        "SELECT s.*, p.name AS pet_name FROM Service s " +
        "LEFT JOIN Pet p ON s.pet_id = p.pet_id " +
        "WHERE s.pet_owner_id = ? ORDER BY s.service_id", petOwnerId
    );

    if (services.isEmpty()) {
        System.out.println("No services found.");
        return;
    }

    System.out.println("\n=== YOUR SERVICES ===");
    System.out.printf("%-5s %-15s %-12s %-8s %-15s\n", "ID", "Service Type", "Date", "Cost", "Pet Name");
    System.out.println("---------------------------------------------------------");
    for (Map<String,Object> s : services) {
        System.out.printf("%-5s %-15s %-12s %-8s %-15s\n",
            s.get("service_id"),
            s.get("service_type"),
            s.get("date_of_service"),
            s.get("cost"),
            s.get("pet_name")
        );
    }
}

// ===================== UPDATE SERVICE =====================
public static void updateService(config db, int petOwnerId) {
    Scanner sc = new Scanner(System.in);
    viewServicesByOwner(db, petOwnerId);

    System.out.print("\nEnter Service ID to update: ");
    int serviceId = Integer.parseInt(sc.nextLine());

    List<Map<String,Object>> service = db.fetchRecords(
        "SELECT * FROM Service WHERE service_id = ? AND pet_owner_id = ?", 
        serviceId, petOwnerId
    );

    if (service.isEmpty()) {
        System.out.println("❌ Service not found!");
        return;
    }

    // Choose new service type
    System.out.println("\nSelect New Service Type:");
    System.out.println("1. Burial (₱700.00)");
    System.out.println("2. Cremation (₱1,200.00)");
    System.out.print("Choice: ");
    int typeChoice = Integer.parseInt(sc.nextLine());

    String serviceType = "";
    double cost = 0;
    switch(typeChoice) {
        case 1: serviceType = "Burial"; cost = 700; break;
        case 2: serviceType = "Cremation"; cost = 1200; break;
        default:
            System.out.println("❌ Invalid choice!");
            return;
    }

    System.out.print("New Date of Service (YYYY-MM-DD): ");
    String date = sc.nextLine();

    // Correct closing of db.updateRecord()
    db.updateRecord(
        "UPDATE Service SET service_type = ?, cost = ?, date_of_service = ? WHERE service_id = ? AND pet_owner_id = ?",
        serviceType, cost, date, serviceId, petOwnerId
    );

    System.out.println("✅ Service updated successfully!");
}
// DELETE SERVICE PLACEHOLDER
private static void deleteService(config db, int petOwnerId) {
    System.out.println("Delete Service called (placeholder).");
}

    private static void petCRUDMenu() {
        System.out.println("Super Admin pet management coming soon.");
    }


    // ===================== MAIN =====================
    public static void main(String[] args) {
        config db = new config();
       Scanner sc = new Scanner(System.in);
     
       
        int choice;
        do {
            System.out.println("\n=== MAIN MENU ===");
            System.out.println("1. Login");
            System.out.println("2. Register");
            System.out.println("3. Exit");
            System.out.print("Choice: ");
            try { choice = Integer.parseInt(sc.nextLine()); } catch (Exception e) { choice = 0; }

            switch (choice) {
                case 1: loginMenu(db); break;
                case 2: registerMenu(db); break;
                case 3: System.out.println("👋 Goodbye!"); break;
                default: System.out.println("❌ Invalid choice!");
            }
        } while (choice != 3);
    }

    private static void showPetList(config db, int petOwnerId) {
    List<Map<String,Object>> pets = db.fetchRecords(
        "SELECT * FROM Pet WHERE pet_owner_id = ?", petOwnerId
    );
    if (pets.isEmpty()) {
        System.out.println("❌ No pets found. Add a pet first.");
        return;
    }

    System.out.println("\n=== YOUR PETS ===");
    System.out.printf("%-5s %-15s %-12s %-15s %-15s%n", "ID", "Name", "Species", "Breed", "Date of Death");
    System.out.println("-------------------------------------------------------------");

    for (Map<String,Object> p : pets) {
        String dod = (p.get("date_of_death") != null) ? p.get("date_of_death").toString() : "N/A";
        System.out.printf("%-5s %-15s %-12s %-15s %-15s%n",
                p.get("pet_id"),
                p.get("name"),
                p.get("species"),
                p.get("breed"),
                dod
        );
    }
}


   private static void showServiceList(config db, int petOwnerId) {
    List<Map<String,Object>> services = db.fetchRecords(
        "SELECT s.service_id, s.service_type, s.date_of_service, s.cost, p.name AS pet_name " +
        "FROM Service s LEFT JOIN Pet p ON s.pet_id = p.pet_id " +
        "WHERE s.pet_owner_id = ?", petOwnerId
    );

    if (services.isEmpty()) {
        System.out.println("❌ No services found. Add a service first.");
        return;
    }

    System.out.println("\n=== YOUR SERVICES ===");
    System.out.printf("%-5s %-15s %-12s %-8s %-15s%n", "ID", "Type", "Date", "Cost", "Pet Name");
    System.out.println("---------------------------------------------------");

    for (Map<String,Object> s : services) {
        System.out.printf("%-5s %-15s %-12s %-8s %-15s%n",
                s.get("service_id"),
                s.get("service_type"),
                s.get("date_of_service"),
                s.get("cost"),
                s.get("pet_name")
        );
    }
}


    
}

