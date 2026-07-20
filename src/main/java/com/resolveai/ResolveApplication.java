package com.resolveai;

import com.resolveai.model.Complaint;
import com.resolveai.model.ComplaintCategory;
import com.resolveai.model.ComplaintPriority;
import com.resolveai.model.Role;
import com.resolveai.model.User;
import com.resolveai.service.ComplaintService;
import com.resolveai.service.UserService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class ResolveApplication {

    public static void main(String[] args) {
        SpringApplication.run(ResolveApplication.class, args);
    }

    @Bean
    public CommandLineRunner seedData(UserService userService, ComplaintService complaintService) {
        return args -> {
            System.out.println("ResolveAI System: Seeding Database Accounts...");

            // 1. Seed Accounts
            User admin = userService.register("System Admin", "admin@example.com", "admin", Role.ADMIN);
            User student = userService.register("Alex Mercer", "user@example.com", "user", Role.USER);
            User secondaryAdmin = userService.register("Tech Support Officer", "support@example.com", "support", Role.ADMIN);

            System.out.println("ResolveAI System: Accounts seeded successfully.");
            System.out.println("  Admin: admin@example.com / admin");
            System.out.println("  Student: user@example.com / user");
            System.out.println("  Support Admin: support@example.com / support");

            // 2. Seed Sample Tickets
            System.out.println("ResolveAI System: Seeding sample complaints...");
            
            // Ticket 1: Wi-Fi Issues
            Complaint ticket1 = complaintService.createComplaint(
                    student.getId(),
                    "Hostel C Wing Wi-Fi latency spikes",
                    "The Wi-Fi in the west wing of Hostel C is dropping connection every 10 minutes. Latency spikes exceed 1500ms during exam registration hours, which is urgent.",
                    ComplaintCategory.Other, // Let AI auto-detect Category (will map to IT) and elevate priority to High/Critical
                    ComplaintPriority.Low
            );

            // Add comments to Ticket 1
            complaintService.addComment(
                    ticket1.getId(),
                    student.getId(),
                    student.getName(),
                    Role.USER,
                    "Please check if this is an issue with the access point router on the second floor."
            );

            // Assign Ticket 1 to Admin
            complaintService.assignComplaint(ticket1.getId(), admin.getId());

            complaintService.addComment(
                    ticket1.getId(),
                    admin.getId(),
                    admin.getName(),
                    Role.ADMIN,
                    "Acknowledged. A network technician has been dispatched to check the AP power levels."
            );

            // Ticket 2: Broken water valve
            Complaint ticket2 = complaintService.createComplaint(
                    student.getId(),
                    "Main laundry room washroom pipe leak",
                    "There is a steady water leak from the pipe behind wash basin #2 in the ground floor laundry facility room. Water is pooling on the floor and creating a slipping hazard.",
                    ComplaintCategory.Facility,
                    ComplaintPriority.Medium
            );

            System.out.println("ResolveAI System: Seed complaints created.");
            System.out.println("  Ticket #1001: IT latency spikes (Status: IN_PROGRESS)");
            System.out.println("  Ticket #1002: Facility water leak (Status: OPEN)");
        };
    }
}
