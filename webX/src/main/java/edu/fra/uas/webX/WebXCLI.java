package edu.fra.uas.webX;

// Uses the CommandLineRunner to start the CLI after all Spring services are started

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.boot.CommandLineRunner;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.HttpEntity;
import java.util.Scanner;
import java.util.List;
import java.util.Arrays;
import java.util.Map;

/**
 * Command Line Interface (CLI) for the WebX application.
 * Provides interactive menu for user management and program selection.
 */
@Component
public class WebXCLI implements CommandLineRunner {

    private final Scanner scanner = new Scanner(System.in);
    private final RestTemplate restTemplate = new RestTemplate();

    // API Gateway URL - All requests go through the gateway
    private final String gatewayUrl = "http://localhost:8081";
    
    // Service endpoints via gateway
    private final String userServiceUrl = gatewayUrl + "/api/users";
    private final String tenantServiceUrl = gatewayUrl + "/api/tenants";
    private final String gradeCalculationUrl = gatewayUrl + "/api/grades/calculate";
    private final String gradeCaptureUrl = gatewayUrl + "/api/grades";

    // Temporary storage for OAuth flow to avoid copy-pasting
    private String lastState;
    private String lastCodeVerifier;

    // Stored tokens from login
    private String accessToken;
    private String refreshToken;

    @Override
    public void run(String... args) throws Exception {
        // Only start interactive CLI if stdin is available
        if (System.console() == null && System.in.available() == 0) {
            System.out.println("[INFO] CLI not started (no interactive terminal detected)");
            System.out.println("[INFO] To use the CLI, run: java -jar webX.jar --webx.cli=true");
            return;
        }
        
        System.out.println("╔════════════════════════════════════════════════════════╗");
        System.out.println("║   Willkommen zum WebX Universitäts-Management-System  ║");
        System.out.println("║        Alle Dienste über das API Gateway (8081)       ║");
        System.out.println("╚════════════════════════════════════════════════════════╝");
        
        // Pre-flight: check gateway/service availability (prints debug messages only)
        checkConnectivity();

        boolean running = true;
        while (running) {
            displayMainMenu();
            String input = scanner.nextLine().trim();
            if (input.equals("0")) {
                running = false;
                System.out.println("\n👋 Auf Wiedersehen! Danke für die Nutzung von WebX.");
            } else {
                handleMainMenuInput(input);
            }
        }
        scanner.close();
    }

    /**
     * Connectivity checks: Gateway and key service endpoints.
     * Only prints debug messages; CLI remains usable even if services are down.
     */
    private void checkConnectivity() {
        System.out.println("\n[DEBUG] Connectivity check:");
        // Check API Gateway health
        try {
            ResponseEntity<String> gw = restTemplate.getForEntity(gatewayUrl + "/actuator/health", String.class);
            System.out.println("  - api-gateway: " + gw.getStatusCode());
        } catch (Exception e) {
            System.out.println("  - api-gateway: UNREACHABLE (" + e.getMessage() + ")");
        }

        // Check User Management through gateway
        try {
            ResponseEntity<UserDTO[]> users = restTemplate.getForEntity(userServiceUrl, UserDTO[].class);
            System.out.println("  - user-management-service: " + users.getStatusCode());
        } catch (Exception e) {
            System.out.println("  - user-management-service: UNREACHABLE via gateway (" + e.getMessage() + ")");
        }

        // Check Tenant Service through gateway
        try {
            ResponseEntity<String> tenants = restTemplate.getForEntity(tenantServiceUrl, String.class);
            System.out.println("  - tenant-service: " + tenants.getStatusCode());
        } catch (Exception e) {
            System.out.println("  - tenant-service: UNREACHABLE via gateway (" + e.getMessage() + ")");
        }

        // Check Grade Capture through gateway (may require path; we check base for reachability)
        try {
            ResponseEntity<String> grades = restTemplate.getForEntity(gradeCaptureUrl, String.class);
            System.out.println("  - grade-capture-service: " + grades.getStatusCode());
        } catch (Exception e) {
            System.out.println("  - grade-capture-service: UNREACHABLE via gateway (" + e.getMessage() + ")");
        }

        // Grade calculation is typically POST; we only display planned route
        System.out.println("  - grade-calculation: using route " + gradeCalculationUrl + " (POST endpoints)");
        System.out.println("[DEBUG] CLI remains usable; unreachable services will show errors when called.");
    }

    private void displayMainMenu() {
        System.out.println("\n┌─────────────── HAUPTMENÜ ───────────────┐");
        System.out.println("│  1 → Benutzerverwaltung                 │");
        System.out.println("│  2 → Programme & Tenants                │");
        System.out.println("│  3 → Notenverwaltung                    │");
        System.out.println("│  4 → Authentifizierung (Google OAuth)   │");
        System.out.println("│  5 → Service-Status                     │");
        System.out.println("│  0 → Beenden                            │");
        System.out.println("└─────────────────────────────────────────┘");
        System.out.print("Option wählen: ");
    }

    private void handleMainMenuInput(String input) {
        switch (input) {
            case "1":
                userManagementMenu();
                break;
            case "2":
                programManagementMenu();
                break;
            case "3":
                gradeManagementMenu();
                break;
            case "4":
                authenticationMenu();
                break;
            case "5":
                showServiceStatus();
                break;
            default:
                System.out.println("❌ Ungültige Option. Bitte erneut versuchen.");
        }
    }

    private void showServiceStatus() {
        System.out.println("\n┌─────── SERVICE-STATUS ───────┐");
        checkConnectivity();
        System.out.println("└────────────────────────────────┘");
    }

    // ==================== USER MANAGEMENT MENU ====================
    
    private void userManagementMenu() {
        boolean inMenu = true;
        while (inMenu) {
            System.out.println("\n┌─────── BENUTZERVERWALTUNG ───────┐");
            System.out.println("│  1 → Neuen Benutzer anlegen     │");
            System.out.println("│  2 → Alle Benutzer anzeigen     │");
            System.out.println("│  3 → Benutzer nach ID anzeigen  │");
            System.out.println("│  4 → Benutzer nach Rolle        │");
            System.out.println("│  5 → Benutzer aktualisieren     │");
            System.out.println("│  6 → Benutzer löschen           │");
            System.out.println("│  0 → Zurück zum Hauptmenü       │");
            System.out.println("└───────────────────────────────┘");
            System.out.print("Option wählen: ");
            
            String input = scanner.nextLine().trim();
            switch (input) {
                case "1":
                    createNewUser();
                    break;
                case "2":
                    viewAllUsers();
                    break;
                case "3":
                    viewUserById();
                    break;
                case "4":
                    viewUsersByRole();
                    break;
                case "5":
                    updateUser();
                    break;
                case "6":
                    deleteUser();
                    break;
                case "0":
                    inMenu = false;
                    break;
                default:
                    System.out.println("❌ Ungültige Option.");
            }
        }
    }

    private void createNewUser() {
        try {
            System.out.println("\n--- Create New User ---");
            System.out.print("Enter first name: ");
            String firstname = scanner.nextLine().trim();

            System.out.print("Enter last name: ");
            String lastname = scanner.nextLine().trim();

            System.out.print("Enter email: ");
            String email = scanner.nextLine().trim();

            System.out.print("Enter role (STUDENT/LECTURER/EXAMINER/ADMIN): ");
            String role = scanner.nextLine().trim().toUpperCase();

            // Create user DTO
            UserDTO newUser = new UserDTO();
            newUser.setFirstname(firstname);
            newUser.setLastname(lastname);
            newUser.setEmail(email);
            newUser.setRole(role);
            
            // Send REST-POST request via Gateway
            ResponseEntity<UserDTO> response =
                restTemplate.postForEntity(userServiceUrl, getAuthEntity(newUser), UserDTO.class);
            
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                UserDTO created = response.getBody();
                System.out.println("✅ User created successfully!");
                System.out.println("   ID: " + created.getId());
                System.out.println("   Name: " + created.getFirstname() + " " + created.getLastname());
                System.out.println("   Email: " + created.getEmail());
                System.out.println("   Role: " + created.getRole());
            } else {
                System.out.println("❌ Failed to create user.");
            }
        } catch (Exception e) {
            System.out.println("❌ Error creating user: " + e.getMessage());
        }
    }

    private void viewAllUsers() {
        try {
            System.out.println("\n--- All Users ---");
            ResponseEntity<UserDTO[]> response =
                restTemplate.exchange(userServiceUrl, HttpMethod.GET, new HttpEntity<>(getAuthHeaders()), UserDTO[].class);
            
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                UserDTO[] users = response.getBody();
                if (users.length == 0) {
                    System.out.println("📭 No users found.");
                } else {
                    System.out.println("┌──────┬─────────────────┬─────────────────┬──────────────────────────┬────────────┐");
                    System.out.println("│  ID  │   First Name    │    Last Name    │          Email           │    Role    │");
                    System.out.println("├──────┼─────────────────┼─────────────────┼──────────────────────────┼────────────┤");
                    for (UserDTO user : users) {
                        System.out.printf("│ %-4d │ %-15s │ %-15s │ %-24s │ %-10s │%n",
                            user.getId(),
                            truncate(user.getFirstname(), 15),
                            truncate(user.getLastname(), 15),
                            truncate(user.getEmail(), 24),
                            truncate(user.getRole(), 10));
                    }
                    System.out.println("└──────┴─────────────────┴─────────────────┴──────────────────────────┴────────────┘");
                    System.out.println("Total users: " + users.length);
                }
            }
        } catch (Exception e) {
            System.out.println("❌ Error fetching users: " + e.getMessage());
        }
    }

    private void viewUserById() {
        try {
            System.out.print("\nEnter user ID: ");
            Long id = Long.parseLong(scanner.nextLine().trim());
            
            ResponseEntity<UserDTO> response =
                restTemplate.exchange(userServiceUrl + "/" + id, HttpMethod.GET, new HttpEntity<>(getAuthHeaders()), UserDTO.class);
            
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                UserDTO user = response.getBody();
                System.out.println("\n✅ User Found:");
                System.out.println("   ID: " + user.getId());
                System.out.println("   Name: " + user.getFirstname() + " " + user.getLastname());
                System.out.println("   Email: " + user.getEmail());
                System.out.println("   Role: " + user.getRole());
            }
        } catch (NumberFormatException e) {
            System.out.println("❌ Invalid ID format.");
        } catch (Exception e) {
            System.out.println("❌ User not found or error occurred: " + e.getMessage());
        }
    }

    private void viewUsersByRole() {
        try {
            System.out.print("\nEnter role (STUDENT/LECTURER/EXAMINER/ADMIN): ");
            String role = scanner.nextLine().trim().toUpperCase();
            
            ResponseEntity<UserDTO[]> response =
                restTemplate.exchange(userServiceUrl + "/role/" + role, HttpMethod.GET, new HttpEntity<>(getAuthHeaders()), UserDTO[].class);
            
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                UserDTO[] users = response.getBody();
                System.out.println("\n✅ Found " + users.length + " user(s) with role: " + role);
                for (UserDTO user : users) {
                    System.out.println("   [" + user.getId() + "] " + user.getFirstname() + " " + 
                                     user.getLastname() + " (" + user.getEmail() + ")");
                }
            }
        } catch (Exception e) {
            System.out.println("❌ Error fetching users by role: " + e.getMessage());
        }
    }

    private void updateUser() {
        try {
            System.out.print("\nEnter user ID to update: ");
            Long id = Long.parseLong(scanner.nextLine().trim());
            
            System.out.print("Enter new first name: ");
            String firstname = scanner.nextLine().trim();
            
            System.out.print("Enter new last name: ");
            String lastname = scanner.nextLine().trim();
            
            System.out.print("Enter new email: ");
            String email = scanner.nextLine().trim();
            
            System.out.print("Enter new role: ");
            String role = scanner.nextLine().trim().toUpperCase();
            
            UserDTO updatedUser = new UserDTO();
            updatedUser.setFirstname(firstname);
            updatedUser.setLastname(lastname);
            updatedUser.setEmail(email);
            updatedUser.setRole(role);
            
            restTemplate.exchange(userServiceUrl + "/" + id, HttpMethod.PUT, getAuthEntity(updatedUser), Void.class);
            System.out.println("✅ User updated successfully!");
            
        } catch (NumberFormatException e) {
            System.out.println("❌ Invalid ID format.");
        } catch (Exception e) {
            System.out.println("❌ Error updating user: " + e.getMessage());
        }
    }

    private void deleteUser() {
        try {
            System.out.print("\nEnter user ID to delete: ");
            Long id = Long.parseLong(scanner.nextLine().trim());
            
            System.out.print("Are you sure? (yes/no): ");
            String confirmation = scanner.nextLine().trim().toLowerCase();
            
            if (confirmation.equals("yes")) {
                restTemplate.exchange(userServiceUrl + "/" + id, HttpMethod.DELETE, new HttpEntity<>(getAuthHeaders()), Void.class);
                System.out.println("✅ User deleted successfully!");
            } else {
                System.out.println("❌ Deletion cancelled.");
            }
            
        } catch (NumberFormatException e) {
            System.out.println("❌ Invalid ID format.");
        } catch (Exception e) {
            System.out.println("❌ Error deleting user: " + e.getMessage());
        }
    }

    // ==================== PROGRAM MANAGEMENT MENU ====================
    
    private void programManagementMenu() {
        boolean inMenu = true;
        while (inMenu) {
            System.out.println("\n┌───── PROGRAMME & MANDANTEN ─────┐");
            System.out.println("│  1 → Alle Programme anzeigen   │");
            System.out.println("│  2 → Programm nach ID anzeigen │");
            System.out.println("│  3 → PO-Versionen anzeigen     │");
            System.out.println("│  4 → Programm zu Nutzer        │");
            System.out.println("│  0 → Zurück zum Hauptmenü      │");
            System.out.println("└─────────────────────────────────┘");
            System.out.print("Option wählen: ");
            
            String input = scanner.nextLine().trim();
            switch (input) {
                case "1":
                    viewAllPrograms();
                    break;
                case "2":
                    viewProgramById();
                    break;
                case "3":
                    viewPoVersions();
                    break;
                case "4":
                    assignProgramToUser();
                    break;
                case "0":
                    inMenu = false;
                    break;
                default:
                    System.out.println("❌ Ungültige Option.");
            }
        }
    }

    private void viewAllPrograms() {
        try {
            System.out.println("\n--- Alle Programme ---");
            ResponseEntity<String> response =
                restTemplate.exchange(tenantServiceUrl, HttpMethod.GET, new HttpEntity<>(getAuthHeaders()), String.class);
            
            if (response.getStatusCode().is2xxSuccessful()) {
                System.out.println("✅ Programme über Gateway abgerufen:");
                System.out.println(response.getBody());
            }
        } catch (Exception e) {
            System.out.println("❌ Fehler beim Abrufen von Programmen: " + e.getMessage());
        }
    }

    private void viewProgramById() {
        try {
            System.out.print("\nProgramm-ID eingeben: ");
            String id = scanner.nextLine().trim();
            
            ResponseEntity<String> response =
                restTemplate.exchange(tenantServiceUrl + "/" + id, HttpMethod.GET, new HttpEntity<>(getAuthHeaders()), String.class);
            
            if (response.getStatusCode().is2xxSuccessful()) {
                System.out.println("✅ Programmdetails:");
                System.out.println(response.getBody());
            }
        } catch (Exception e) {
            System.out.println("❌ Programm nicht gefunden oder Fehler: " + e.getMessage());
        }
    }

    private void viewPoVersions() {
        try {
            System.out.println("\n--- PO-Versionen ---");
            ResponseEntity<String> response =
                restTemplate.exchange(gatewayUrl + "/api/po-versions", HttpMethod.GET, new HttpEntity<>(getAuthHeaders()), String.class);
            
            if (response.getStatusCode().is2xxSuccessful()) {
                System.out.println("✅ PO-Versionen:");
                System.out.println(response.getBody());
            }
        } catch (Exception e) {
            System.out.println("❌ Fehler beim Abrufen von PO-Versionen: " + e.getMessage());
        }
    }

    private void assignProgramToUser() {
        System.out.println("\n⚠️  Noch nicht implementiert - erfordert Endpunkt für Benutzer-Programm-Zuordnung.");
    }

    // ==================== NOTENVERWALTUNG ===================="
    
    private void gradeManagementMenu() {
        boolean inMenu = true;
        while (inMenu) {
            System.out.println("\n┌─────── NOTENVERWALTUNG ────────┐");
            System.out.println("│  1 → Note erfassen/eingeben    │");
            System.out.println("│  2 → Noten für Nutzer anzeigen │");
            System.out.println("│  3 → Architektur berechnen     │");
            System.out.println("│  4 → Suchttherapie berechnen   │");
            System.out.println("│  5 → Noten simulieren          │");
            System.out.println("│  0 → Zurück zum Hauptmenü      │");
            System.out.println("└────────────────────────────────┘");
            System.out.print("Option wählen: ");
            
            String input = scanner.nextLine().trim();
            switch (input) {
                case "1":
                    captureGrade();
                    break;
                case "2":
                    viewGradesForUser();
                    break;
                case "3":
                    calculateArchitectureGrade();
                    break;
                case "4":
                    calculateSuchttherapieGrade();
                    break;
                case "5":
                    simulateGrades();
                    break;
                case "0":
                    inMenu = false;
                    break;
                default:
                    System.out.println("❌ Ungültige Option.");
            }
        }
    }

    private void captureGrade() {
        try {
            System.out.println("\n--- Note erfassen ---");
            System.out.print("Nutzer-ID eingeben: ");
            Long userId = Long.parseLong(scanner.nextLine().trim());
            
            System.out.print("Modulname eingeben: ");
            String moduleName = scanner.nextLine().trim();
            
            System.out.print("Note eingeben (1.0 - 5.0): ");
            Double grade = Double.parseDouble(scanner.nextLine().trim());
            
            System.out.print("Gewichtung/ECTS eingeben: ");
            Double weight = Double.parseDouble(scanner.nextLine().trim());
            
            System.out.print("Ist Masterarbeit? (ja/nein): ");
            boolean isMasterThesis = scanner.nextLine().trim().equalsIgnoreCase("ja");
            
            // Create grade capture request
            GradeDTO gradeDTO = new GradeDTO();
            gradeDTO.setUserId(userId);
            gradeDTO.setModuleName(moduleName);
            gradeDTO.setNote(grade);
            gradeDTO.setGewichtung(weight);
            gradeDTO.setMasterThesis(isMasterThesis);
            
            ResponseEntity<String> response =
                restTemplate.postForEntity(gradeCaptureUrl, getAuthEntity(gradeDTO), String.class);
            
            if (response.getStatusCode().is2xxSuccessful()) {
                System.out.println("✅ Note erfolgreich erfasst!");
            }
        } catch (NumberFormatException e) {
            System.out.println("❌ Ungültiges Zahlenformat.");
        } catch (Exception e) {
            System.out.println("❌ Fehler beim Erfassen der Note: " + e.getMessage());
        }
    }

    private void viewGradesForUser() {
        try {
            System.out.print("\nNutzer-ID eingeben: ");
            Long userId = Long.parseLong(scanner.nextLine().trim());
            
            ResponseEntity<String> response =
                restTemplate.exchange(gradeCaptureUrl + "/user/" + userId, HttpMethod.GET, new HttpEntity<>(getAuthHeaders()), String.class);
            
            if (response.getStatusCode().is2xxSuccessful()) {
                System.out.println("✅ Noten für Nutzer " + userId + ":");
                System.out.println(response.getBody());
            }
        } catch (NumberFormatException e) {
            System.out.println("❌ Ungültiges ID-Format.");
        } catch (Exception e) {
            System.out.println("❌ Fehler beim Abrufen der Noten: " + e.getMessage());
        }
    }

    private void calculateArchitectureGrade() {
        try {
            System.out.println("\n--- Architektur-Note berechnen ---");
            System.out.print("Wie viele Module eingeben? ");
            int count = Integer.parseInt(scanner.nextLine().trim());
            
            ModuleGradeDTO[] modules = new ModuleGradeDTO[count];
            
            for (int i = 0; i < count; i++) {
                System.out.println("\nModul " + (i + 1) + ":");
                System.out.print("  Modulname: ");
                String moduleName = scanner.nextLine().trim();
                
                System.out.print("  Note (1.0 - 5.0): ");
                Double note = Double.parseDouble(scanner.nextLine().trim());
                
                System.out.print("  Gewichtung/ECTS: ");
                Double gewichtung = Double.parseDouble(scanner.nextLine().trim());
                
                System.out.print("  Ist Masterarbeit? (ja/nein): ");
                boolean isMasterThesis = scanner.nextLine().trim().equalsIgnoreCase("ja");
                
                ModuleGradeDTO module = new ModuleGradeDTO();
                module.setModuleName(moduleName);
                module.setNote(note);
                module.setGewichtung(gewichtung);
                module.setMasterThesis(isMasterThesis);
                module.setDescription("Architektur-Modul");
                
                modules[i] = module;
            }
            
            ResponseEntity<String> response =
                restTemplate.postForEntity(gradeCalculationUrl + "/architecture", getAuthEntity(modules), String.class);
            
            if (response.getStatusCode().is2xxSuccessful()) {
                System.out.println("\n✅ Berechnungsergebnis:");
                System.out.println(response.getBody());
            }
        } catch (NumberFormatException e) {
            System.out.println("❌ Ungültiges Zahlenformat.");
        } catch (Exception e) {
            System.out.println("❌ Fehler beim Berechnen der Note: " + e.getMessage());
        }
    }

    private void calculateSuchttherapieGrade() {
        try {
            System.out.println("\n--- Suchttherapie-Note berechnen ---");
            System.out.print("Wie viele Module eingeben? ");
            int count = Integer.parseInt(scanner.nextLine().trim());
            
            ModuleGradeDTO[] modules = new ModuleGradeDTO[count];
            
            for (int i = 0; i < count; i++) {
                System.out.println("\nModul " + (i + 1) + ":");
                System.out.print("  Modulname: ");
                String moduleName = scanner.nextLine().trim();
                
                System.out.print("  Note (1.0 - 5.0): ");
                Double note = Double.parseDouble(scanner.nextLine().trim());
                
                System.out.print("  Gewichtung/ECTS: ");
                Double gewichtung = Double.parseDouble(scanner.nextLine().trim());
                
                System.out.print("  Ist Masterarbeit? (ja/nein): ");
                boolean isMasterThesis = scanner.nextLine().trim().equalsIgnoreCase("ja");
                
                ModuleGradeDTO module = new ModuleGradeDTO();
                module.setModuleName(moduleName);
                module.setNote(note);
                module.setGewichtung(gewichtung);
                module.setMasterThesis(isMasterThesis);
                module.setDescription("Suchttherapie-Modul");
                
                modules[i] = module;
            }
            
            ResponseEntity<String> response =
                restTemplate.postForEntity(gradeCalculationUrl + "/suchttherapie", getAuthEntity(modules), String.class);
            
            if (response.getStatusCode().is2xxSuccessful()) {
                System.out.println("\n✅ Berechnungsergebnis:");
                System.out.println(response.getBody());
            }
        } catch (NumberFormatException e) {
            System.out.println("❌ Ungültiges Zahlenformat.");
        } catch (Exception e) {
            System.out.println("❌ Fehler beim Berechnen der Note: " + e.getMessage());
        }
    }

    private void simulateGrades() {
        try {
            System.out.println("\n--- Noten simulieren ---");
            System.out.print("Programmtyp eingeben (architektur/suchttherapie): ");
            String programType = scanner.nextLine().trim().toLowerCase();
            
            System.out.print("Anzahl der Simulationen eingeben: ");
            int simulations = Integer.parseInt(scanner.nextLine().trim());
            
            String url = gradeCalculationUrl + "/simulate?program=" + programType + "&count=" + simulations;
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, new HttpEntity<>(getAuthHeaders()), String.class);
            
            if (response.getStatusCode().is2xxSuccessful()) {
                System.out.println("\n✅ Simulationsergebnisse:");
                System.out.println(response.getBody());
            }
        } catch (NumberFormatException e) {
            System.out.println("❌ Ungültiges Zahlenformat.");
        } catch (Exception e) {
            System.out.println("❌ Fehler beim Simulieren der Noten: " + e.getMessage());
        }
    }

    // ==================== AUTHENTIFIZIERUNG ==================== 
    
    private void authenticationMenu() {
        boolean inMenu = true;
        while (inMenu) {
            System.out.println("\n┌──── AUTHENTIFIZIERUNG (Google OAuth) ───┐");
            System.out.println("│  1 → Google-Login-URL abrufen           │");
            System.out.println("│  2 → Autorisierungscode austauschen     │");
            System.out.println("│  3 → Zugriffstoken aktualisieren        │");
            System.out.println("│  4 → Token validieren                   │");
            System.out.println("│  5 → Aktuellen Nutzer anzeigen (WhoAmI) │");
            System.out.println("│  0 → Zurück zum Hauptmenü               │");
            System.out.println("└─────────────────────────────────────────┘");
            System.out.print("Option wählen: ");
            
            String input = scanner.nextLine().trim();
            switch (input) {
                case "1":
                    getGoogleLoginUrl();
                    break;
                case "2":
                    exchangeAuthCode();
                    break;
                case "3":
                    refreshAccessToken();
                    break;
                case "4":
                    validateToken();
                    break;
                case "5":
                    getCurrentUserInfo();
                    break;
                case "0":
                    inMenu = false;
                    break;
                default:
                    System.out.println("❌ Ungültige Option.");
            }
        }
    }

    private void getGoogleLoginUrl() {
        try {
            System.out.println("\n--- Google-Login-URL ---");
            System.out.print("Umleitungs-URI eingeben (Standard: http://localhost:8081/callback): ");
            String callbackUrl = scanner.nextLine().trim();
            if (callbackUrl.isEmpty()) {
                callbackUrl = "http://localhost:8081/callback";
            }

            String authUrl = gatewayUrl + "/api/auth/login?redirect_uri=" + callbackUrl;
            ResponseEntity<Map> response = restTemplate.getForEntity(authUrl, Map.class);
            
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                Map body = response.getBody();
                String url = (String) body.get("authorizationUrl");
                String state = (String) body.get("state");
                String verifier = (String) body.get("codeVerifier");

                // Store for Step 2
                this.lastState = state;
                this.lastCodeVerifier = verifier;

                System.out.println("✅ Login-URL abgerufen:");
                System.out.println(url);
                System.out.println("\n🔑 State (wichtig für Schritt 2): " + state);
                System.out.println("\n🔑 Code Verifier (wichtig für Schritt 2): " + verifier);
                System.out.println("ℹ️  Redirect URI für Schritt 2: " + callbackUrl);
                System.out.println("\n📋 Diese URL kopieren und im Browser öffnen.");
            }
        } catch (Exception e) {
            System.out.println("❌ Fehler beim Abrufen der Login-URL: " + e.getMessage());
        }
    }

    private void exchangeAuthCode() {
        try {
            System.out.println("\n--- Autorisierungscode austauschen ---");
            System.out.print("Autorisierungscode eingeben: ");
            String rawCode = scanner.nextLine().trim();
            
            // Clean up code: URL decode and remove extra parameters if pasted from browser URL
            String code = java.net.URLDecoder.decode(rawCode, java.nio.charset.StandardCharsets.UTF_8);
            if (code.contains("&")) {
                code = code.substring(0, code.indexOf("&"));
            }

            String statePrompt = "State eingeben (aus Schritt 1)";
            if (lastState != null) statePrompt += " [Enter für Auto-Wert]";
            System.out.print(statePrompt + ": ");
            String state = scanner.nextLine().trim();
            if (state.isEmpty() && lastState != null) {
                state = lastState;
                System.out.println("   -> Nutze gespeicherten State: " + state);
            }

            String verifierPrompt = "Code Verifier eingeben (aus Schritt 1)";
            if (lastCodeVerifier != null) verifierPrompt += " [Enter für Auto-Wert]";
            System.out.print(verifierPrompt + ": ");
            String codeVerifier = scanner.nextLine().trim();
            if (codeVerifier.isEmpty() && lastCodeVerifier != null) {
                codeVerifier = lastCodeVerifier;
                System.out.println("   -> Nutze gespeicherten Code Verifier: " + codeVerifier);
            }
            
            System.out.print("Umleitungs-URI eingeben (Standard: http://localhost:8081/callback): ");
            String redirectUri = scanner.nextLine().trim();
            if (redirectUri.isEmpty()) {
                redirectUri = "http://localhost:8081/callback";
            }
            
            String authUrl = gatewayUrl + "/api/auth/token";
            String requestBody = String.format(
                "{\"code\":\"%s\",\"redirectUri\":\"%s\",\"state\":\"%s\",\"codeVerifier\":\"%s\"}",
                code, redirectUri, state, codeVerifier
            );

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<String> entity = new HttpEntity<>(requestBody, headers);

            ResponseEntity<Map> response = restTemplate.postForEntity(authUrl, entity, Map.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                Map body = response.getBody();
                this.accessToken = (String) body.get("accessToken");
                this.refreshToken = (String) body.get("refreshToken");

                System.out.println("✅ Token-Austausch erfolgreich:");
                System.out.println("   Access Token und Refresh Token wurden gespeichert.");
            }
        } catch (Exception e) {
            System.out.println("❌ Fehler beim Austauschen des Codes: " + e.getMessage());
        }
    }

    private void refreshAccessToken() {
        try {
            System.out.println("\n--- Zugriffstoken aktualisieren ---");
            
            String tokenToUse = "";
            if (this.refreshToken != null) {
                System.out.println("ℹ️  Gespeicherten Refresh Token verwenden? (Enter für Ja, oder Token eingeben)");
                String input = scanner.nextLine().trim();
                if (input.isEmpty()) tokenToUse = this.refreshToken;
                else tokenToUse = input;
            } else {
                System.out.print("Aktualisierungstoken eingeben: ");
                tokenToUse = scanner.nextLine().trim();
            }
            
            String authUrl = gatewayUrl + "/api/auth/refresh";
            String requestBody = "{\"refreshToken\":\"" + tokenToUse + "\"}";

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<String> entity = new HttpEntity<>(requestBody, headers);
            
            ResponseEntity<Map> response = restTemplate.postForEntity(authUrl, entity, Map.class);
            
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                Map body = response.getBody();
                if (body.containsKey("accessToken")) {
                    this.accessToken = (String) body.get("accessToken");
                }
                System.out.println("✅ Token aktualisiert:");
                System.out.println("   Neuer Access Token gespeichert.");
            }
        } catch (Exception e) {
            System.out.println("❌ Fehler beim Aktualisieren des Tokens: " + e.getMessage());
        }
    }

    private void validateToken() {
        try {
            System.out.println("\n--- Token validieren ---");
            
            String tokenToUse = "";
            if (this.accessToken != null) {
                System.out.println("ℹ️  Gespeicherten Access Token verwenden? (Enter für Ja, oder Token eingeben)");
                String input = scanner.nextLine().trim();
                if (input.isEmpty()) tokenToUse = this.accessToken;
                else tokenToUse = input;
            } else {
                System.out.print("Zugriffstoken eingeben: ");
                tokenToUse = scanner.nextLine().trim();
            }
            
            String authUrl = gatewayUrl + "/api/auth/validate";
            String requestBody = "{\"token\":\"" + tokenToUse + "\"}";

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<String> entity = new HttpEntity<>(requestBody, headers);
            
            ResponseEntity<String> response = restTemplate.postForEntity(authUrl, entity, String.class);
            
            if (response.getStatusCode().is2xxSuccessful()) {
                System.out.println("✅ Token-Validierungsergebnis:");
                System.out.println(response.getBody());
            }
        } catch (Exception e) {
            System.out.println("❌ Token-Validierung fehlgeschlagen: " + e.getMessage());
        }
    }

    private void getCurrentUserInfo() {
        if (this.accessToken == null) {
            System.out.println("❌ Kein Access Token gespeichert. Bitte erst einloggen.");
            return;
        }

        try {
            System.out.println("\n--- Aktueller Nutzer (WhoAmI) ---");
            String authUrl = gatewayUrl + "/api/auth/me";

            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(this.accessToken);
            HttpEntity<Void> entity = new HttpEntity<>(headers);

            ResponseEntity<String> response = restTemplate.exchange(authUrl, HttpMethod.GET, entity, String.class);

            if (response.getStatusCode().is2xxSuccessful()) {
                System.out.println("✅ Nutzerdaten:");
                System.out.println(response.getBody());
            }
        } catch (Exception e) {
            System.out.println("❌ Fehler beim Abrufen der Nutzerdaten: " + e.getMessage());
        }
    }

    // ==================== UTILITY METHODS ====================
    
    private HttpHeaders getAuthHeaders() {
        HttpHeaders headers = new HttpHeaders();
        if (this.accessToken != null) {
            headers.setBearerAuth(this.accessToken);
        }
        return headers;
    }

    private <T> HttpEntity<T> getAuthEntity(T body) {
        HttpHeaders headers = getAuthHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        return new HttpEntity<>(body, headers);
    }

    private String truncate(String str, int maxLength) {
        if (str == null) return "";
        return str.length() > maxLength ? str.substring(0, maxLength - 2) + ".." : str;
    }

    /**
     * Simple DTO for User data transfer to the User Service
     */
    public static class UserDTO {
        private Long id;
        private String firstname;
        private String lastname;
        private String email;
        private String role;

        // Constructors
        public UserDTO() {}

        // Getters and Setters
        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getFirstname() {
            return firstname;
        }

        public void setFirstname(String firstname) {
            this.firstname = firstname;
        }

        public String getLastname() {
            return lastname;
        }

        public void setLastname(String lastname) {
            this.lastname = lastname;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getRole() {
            return role;
        }

        public void setRole(String role) {
            this.role = role;
        }

        @Override
        public String toString() {
            return "UserDTO{" +
                    "id=" + id +
                    ", firstname='" + firstname + '\'' +
                    ", lastname='" + lastname + '\'' +
                    ", email='" + email + '\'' +
                    ", role='" + role + '\'' +
                    '}';
        }
    }

    /**
     * DTO for Grade Capture Service
     */
    public static class GradeDTO {
        private Long userId;
        private String moduleName;
        private Double note;
        private Double gewichtung;
        private boolean isMasterThesis;

        public GradeDTO() {}

        public Long getUserId() {
            return userId;
        }

        public void setUserId(Long userId) {
            this.userId = userId;
        }

        public String getModuleName() {
            return moduleName;
        }

        public void setModuleName(String moduleName) {
            this.moduleName = moduleName;
        }

        public Double getNote() {
            return note;
        }

        public void setNote(Double note) {
            this.note = note;
        }

        public Double getGewichtung() {
            return gewichtung;
        }

        public void setGewichtung(Double gewichtung) {
            this.gewichtung = gewichtung;
        }

        public boolean isMasterThesis() {
            return isMasterThesis;
        }

        public void setMasterThesis(boolean masterThesis) {
            isMasterThesis = masterThesis;
        }
    }

    /**
     * DTO for Grade Calculation Service (Module Grade)
     */
    public static class ModuleGradeDTO {
        private String moduleName;
        private Double note;
        private Double gewichtung;
        private boolean isMasterThesis;
        private String description;

        public ModuleGradeDTO() {}

        public String getModuleName() {
            return moduleName;
        }

        public void setModuleName(String moduleName) {
            this.moduleName = moduleName;
        }

        public Double getNote() {
            return note;
        }

        public void setNote(Double note) {
            this.note = note;
        }

        public Double getGewichtung() {
            return gewichtung;
        }

        public void setGewichtung(Double gewichtung) {
            this.gewichtung = gewichtung;
        }

        public boolean isMasterThesis() {
            return isMasterThesis;
        }

        public void setMasterThesis(boolean masterThesis) {
            isMasterThesis = masterThesis;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }
    }
}
