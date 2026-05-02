package com.bookstore.model;

import jakarta.persistence.*;

/**
 * INHERITANCE: Admin extends the abstract User base class.
 */
@Entity
@Table(name = "admins")
public class Admin extends User {

    @Column(name = "department")
    private String department;

    @Column(name = "access_level")
    private int accessLevel;

    // --- Constructors ---
    public Admin() {}

    public Admin(String name, String email, String password, String department, int accessLevel) {
        super(name, email, password);
        this.department = department;
        this.accessLevel = accessLevel;
    }

    public void manageInventory(ProductCatalog catalog) {
        System.out.println("Admin [" + getName() + "] is managing catalog with "
                + catalog.getBooks().size() + " books.");
    }

    public void generateSalesReport() {
        System.out.println("Admin [" + getName() + "] generated a sales report.");
    }

    @Override
    public String getRole() {
        return "ADMIN";
    }

    // --- Getters & Setters ---
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public int getAccessLevel() { return accessLevel; }
    public void setAccessLevel(int accessLevel) { this.accessLevel = accessLevel; }
}