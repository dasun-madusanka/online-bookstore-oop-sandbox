Online Bookstore Backend

System Overview

The Online Bookstore platform is a Java Spring Boot backend designed to manage users, books, and customer orders. The system enforces strict Object-Oriented principles for its business logic.

Functional Requirements & Business Logic

1. User Management:

The system contains a generalized User profile.

A Customer is a type of User who interacts with the storefront.

An Admin is a type of User who manages the backend operations.

2. Catalog & Inventory:

An Admin manages the Product Catalog.

The Product Catalog holds multiple Books.

Books exist independently in the database; if a Product Catalog is deleted, the Books remain in the system.

3. Ordering System:

A Customer places an Order.

Every Order strictly contains multiple Order Items.

Order Items cannot exist without an Order; if an Order is destroyed, all its associated Order Items must be destroyed simultaneously.

Each Order Item references a specific Book and tracks the purchase quantity.