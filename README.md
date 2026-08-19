
# 🏠 HomeMatch — Smart Accommodation Finder

![Java](https://img.shields.io/badge/Java-17%2B-ED8B00?style=for-the-badge&logo=java&logoColor=white)
![SQLite](https://img.shields.io/badge/SQLite-003B57?style=for-the-badge&logo=sqlite&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)
![Design Patterns](https://img.shields.io/badge/Architecture-Design_Patterns-4B32C3?style=for-the-badge)

A Java-based smart accommodation discovery and matching system built as a **Design Patterns mini-project**. It utilizes SQLite for persistent data storage and practically demonstrates six core software design concepts: **Singleton, Proxy, Abstract Factory, Bridge, Observer, and Role-Based Authorization.**

Instead of building a conventional CRUD-based application, HomeMatch focuses on applying structural, creational, and behavioral design patterns to solve real architectural problems.

---

## 📑 Table of Contents
- [🎯 Objectives](#-objectives)
- [🏗️ System Architecture](#-system-architecture)
- [🧩 Design Patterns Implemented](#-design-patterns-implemented)
- [🗄️ Database & Entities](#-database--entities)
- [🔐 User Roles & Authorization](#-user-roles--authorization)
- [🚀 How to Run](#-how-to-run)
- [🔮 Part 2 (Roadmap)](#-part-2-roadmap)
- [👨‍💻 Contributors](#-contributors)

---

## 🎯 Objectives
* **Build a practical application** around software design patterns.
* **Demonstrate multiple patterns** working cohesively in a single system.
* **Implement persistent storage** using an embedded SQLite database.
* **Enforce role-based authorization** for critical actions.
* **Provide an extensible matching mechanism** for searching properties.
* **Maintain separation of concerns** (Business Logic, Database, Authorization).

---

## 🏗️ System Architecture
The application follows a layered architecture, carefully separating responsibilities so each design pattern has a distinct and meaningful purpose.

```text
                         ┌───────────────────────┐
                         │      Presentation     │
                         │       Layer / UI      │
                         └───────────┬───────────┘
                                     │
                                     ▼
                         ┌───────────────────────┐
                         │    Service Layer      │
                         │ Search / Property /   │
                         │ Matching / User       │
                         └───────────┬───────────┘
                                     │
                    ┌────────────────┼────────────────┐
                    │                │                │
                    ▼                ▼                ▼
               Authorization      Proxy           Observer
                    │                │                │
                    └────────────────┼────────────────┘
                                     │
                                     ▼
                         ┌───────────────────────┐
                         │    Domain Layer       │
                         │ Property / User /     │
                         │ Preferences / Match   │
                         └───────────┬───────────┘
                                     │
                                     ▼
                         ┌───────────────────────┐
                         │     Data Layer        │
                         │   SQLite + Singleton  │
                         └───────────────────────┘
```

---

## 🧩 Design Patterns Implemented

### 1. Singleton Pattern
* **Problem:** Multiple components need access to the SQLite database. Creating a new connection every time wastes resources and causes file-locking issues.
* **Solution:** `DatabaseManager` is implemented as a thread-safe Singleton, providing a single, centralized access point to SQLite.

### 2. Proxy Pattern & Authorization
* **Problem:** Not every user should be able to add or modify properties (e.g., Tenants shouldn't post listings, Owners should).
* **Solution:** `PropertyServiceProxy` intercepts requests, checks the user's `Role`, and either forwards the request to the real service or denies access.

### 3. Abstract Factory Pattern
* **Problem:** HomeMatch supports different types of accommodations (Apartments, PGs, Houses), each requiring different configurations.
* **Solution:** `AccommodationFactory` abstracts the creation process, allowing the system to instantiate different property families without tight coupling.

### 4. Bridge Pattern
* **Problem:** Combining "What the user wants" (Criteria) with "How the system calculates the match" (Algorithm) via inheritance leads to an explosion of classes.
* **Solution:** The Bridge separates the Abstraction (`MatchingCriteria`) from the Implementation (`MatchingAlgorithm`), allowing us to independently mix and match user criteria with different scoring algorithms.

### 5. Observer Pattern
* **Problem:** Users need to know when a property matching their saved preferences becomes available.
* **Solution:** The property system acts as the `Subject`. Notification mechanisms (like `UserNotifier`) act as `Observers`. When a property is added, observers are automatically triggered.

### 📌 Pattern Summary
| Pattern | Implementation | Main Purpose |
|---------|---------------|--------------|
| **Singleton** | `DatabaseManager` | Centralized, thread-safe SQLite access |
| **Proxy** | `PropertyServiceProxy` | Controlled service access |
| **Abstract Factory** | `AccommodationFactory` | Flexible accommodation creation |
| **Bridge** | `Matching Criteria + Algorithm` | Independent matching dimensions |
| **Observer** | `Notification System` | Event-based push notifications |
| **Authorization** | `Role/Permission system` | RBAC Access control |

---

## 🗄️ Database & Entities
HomeMatch uses **SQLite** for relational, persistent storage. The database schema handles:
* **Users** (Roles, Preferences)
* **Properties** (Type, Amenities, Owner)
* **Matches** (Users ↔ Properties)
* **Notifications**

---

## 🔐 User Roles & Authorization

| Operation | 👤 Tenant | 🏠 Owner | 🛡️ Admin |
|-----------|:---:|:---:|:---:|
| Search properties | ✅ | ✅ | ✅ |
| View property | ✅ | ✅ | ✅ |
| Create listing | ❌ | ✅ | ✅ |
| Delete own listing | ❌ | ✅ | ✅ |
| Manage any listing/user | ❌ | ❌ | ✅ |

---

## 🚀 How to Run

### Prerequisites
* **Java JDK 17** or later
* **Maven** (Handles SQLite dependencies automatically)
* **Git**

### Installation & Execution
1. **Clone the repository:**
   ```bash
   git clone https://github.com/haze1166/HomeMatch.git
   cd HomeMatch
   ```

2. **Compile and Run via Maven:**
   ```bash
   mvn clean compile exec:java -Dexec.mainClass="homematch.Main"
   ```

### 💡 Expected Output
When run successfully, you will see the patterns in action:
```text
🏠 Welcome to HomeMatch - Smart Accommodation Finder

>> Initializing Database (Singleton)...
Database Initialized successfully.

>> Generating properties using Abstract Factory...

Tenant Bob tries to add a property:
❌ ACCESS DENIED: Tenants cannot add properties.

Owner Alice tries to add properties:
🔐 Authorization passed for user: Alice
✅ [Database] Property saved: Sunrise Apartments
🔔 Notification for Bob: New property matching your criteria added! -> Sunrise Apartments

>> Testing Matching System (Bridge Pattern)...
Bob's Preferences: Max Budget $30000.0, 2 BHK min.
Evaluating 'Sunrise Apartments' -> Match Score: 100.0%
Evaluating 'Luxury Villa' -> Match Score: 0.0%
```
## 📊 UML Class Diagram
```mermaid
classDiagram
    %% ==========================================
    %% Domain Models & Authorization
    %% ==========================================
    class Role {
        <<enumeration>>
        TENANT
        OWNER
        ADMIN
    }

    class User {
        -int id
        -String name
        -Role role
        +getId() int
        +getName() String
        +getRole() Role
    }
    User --> Role : has

    class Property {
        -String title
        -String type
        -double price
        -int bedrooms
        +getTitle() String
        +getType() String
        +getPrice() double
        +getBedrooms() int
    }

    class Preference {
        -double maxBudget
        -int requiredBedrooms
        +getMaxBudget() double
        +getRequiredBedrooms() int
    }

    %% ==========================================
    %% 1. Singleton Pattern (Database)
    %% ==========================================
    class DatabaseManager {
        <<Singleton>>
        -static DatabaseManager instance
        -Connection connection
        -String url
        -DatabaseManager()
        +static getInstance() DatabaseManager
        +getConnection() Connection
        -initializeDatabase()
    }

    %% ==========================================
    %% 2. Abstract Factory Pattern
    %% ==========================================
    class AccommodationFactory {
        <<interface>>
        +createAccommodation(title, price, bedrooms) Property
    }
    class ApartmentFactory {
        +createAccommodation(title, price, bedrooms) Property
    }
    class PGFactory {
        +createAccommodation(title, price, bedrooms) Property
    }
    ApartmentFactory ..|> AccommodationFactory
    PGFactory ..|> AccommodationFactory
    AccommodationFactory --> Property : Creates

    %% ==========================================
    %% 3. Observer Pattern (Notifications)
    %% ==========================================
    class Observer {
        <<interface>>
        +update(property: Property)
    }
    class UserNotifier {
        -User user
        +update(property: Property)
    }
    class PropertySubject {
        -List~Observer~ observers
        +addObserver(o: Observer)
        +removeObserver(o: Observer)
        +notifyObservers(p: Property)
    }
    UserNotifier ..|> Observer
    UserNotifier --> User : Notifies
    PropertySubject o--> Observer : Manages

    %% ==========================================
    %% 4. Proxy Pattern (Authorization/RBAC)
    %% ==========================================
    class PropertyService {
        <<interface>>
        +addProperty(p: Property)
        +viewProperties()
    }
    class PropertyServiceImpl {
        -PropertySubject subject
        +addProperty(p: Property)
        +viewProperties()
    }
    class PropertyServiceProxy {
        -PropertyServiceImpl realService
        -User currentUser
        +addProperty(p: Property)
        +viewProperties()
    }
    
    PropertyServiceImpl ..|> PropertyService
    PropertyServiceProxy ..|> PropertyService
    PropertyServiceProxy o--> PropertyServiceImpl : Wraps (Proxy)
    PropertyServiceProxy --> User : Checks Auth
    PropertyServiceImpl --> PropertySubject : Triggers Event
    PropertyServiceImpl --> DatabaseManager : Persists to DB

    %% ==========================================
    %% 5. Bridge Pattern (Matching System)
    %% ==========================================
    class MatchingAlgorithm {
        <<interface>>
        +calculateScore(p: Property, pref: Preference) double
    }
    class BudgetAlgorithm {
        +calculateScore(p: Property, pref: Preference) double
    }
    class MatchingCriteria {
        <<abstract>>
        #MatchingAlgorithm algorithm
        +MatchingCriteria(algo: MatchingAlgorithm)
        +evaluateAndPrint(p: Property, pref: Preference)*
    }
    class StrictCriteria {
        +evaluateAndPrint(p: Property, pref: Preference)
    }
    
    BudgetAlgorithm ..|> MatchingAlgorithm
    StrictCriteria --|> MatchingCriteria
    MatchingCriteria o--> MatchingAlgorithm : Bridge (Has-A)
    MatchingAlgorithm --> Property : Evaluates
    MatchingAlgorithm --> Preference : Compares against
```
---

## 🔮 Part 2 (Roadmap)
This project is designed to be extensible. Future planned features include:
- [ ] Advanced Weighted Matching Engine (Location, Amenities, Distance).
- [ ] Personalized user recommendations.
- [ ] Saved searches and search history.
- [ ] Property comparison and user reviews.

The current **Bridge pattern** architecture allows these advanced matching algorithms to be added without modifying the core criteria logic.

---

## 🎓 Academic Context
This project was developed as a Design Patterns mini-project to demonstrate the practical application of software design principles, focusing on Creational, Structural, and Behavioral patterns combined with robust access-control architecture.

## 👨‍💻 Contributors
**Adityaraj Jaiswal**  
*ID: A5-B4-59*  
*GitHub: [@haze1166](https://github.com/haze1166)*

---
*Developed for academic and educational purposes.*
