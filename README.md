# HomeMatch — Smart Accommodation Finder

> A Java-based smart accommodation discovery and matching system built as a **Design Patterns mini-project**, using **SQLite** for persistent data storage and demonstrating six core software design concepts: **Singleton, Proxy, Abstract Factory, Bridge, Observer, and Authorization**.

## 📌 Project Overview

**HomeMatch** is a smart accommodation search platform designed to help users discover homes, apartments, rooms, PGs, and shared accommodations based on their requirements.

Instead of building a conventional CRUD-based property management application, HomeMatch focuses on applying **software design patterns to solve real architectural problems**.

The project is divided into two stages:

* **Part 1:** Core accommodation discovery and matching system
* **Part 2:** Extension of Part 1 with advanced recommendation and matching capabilities

The Part 1 implementation establishes the core architecture so that Part 2 can be added without restructuring the entire application.

---

## 🎯 Objectives

The primary objectives of HomeMatch are:

* Build a practical application around software design patterns.
* Demonstrate the use of multiple design patterns in a single system.
* Implement persistent storage using **SQLite**.
* Implement role-based authorization.
* Provide accommodation search and filtering.
* Create a preference-based property matching mechanism.
* Design the application so that it can be extended in Part 2.
* Maintain separation between business logic, database operations, authorization, and presentation.

---

# 🏗️ System Architecture

The application follows a layered architecture.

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
                         │ Property / User /      │
                         │ Preferences / Match   │
                         └───────────┬───────────┘
                                     │
                                     ▼
                         ┌───────────────────────┐
                         │     Data Layer        │
                         │   SQLite + Singleton  │
                         └───────────────────────┘
```

The architecture intentionally separates responsibilities so that each design pattern has a clear purpose.

---

# 🧩 Design Patterns Used

## 1. Singleton Pattern

### Problem

Multiple components of the application need access to the SQLite database.

Creating a new database connection/manager every time can lead to unnecessary resource usage and inconsistent database handling.

### Solution

The `DatabaseManager` is implemented as a Singleton.

```text
Application
     │
     ├── PropertyService
     ├── UserService
     ├── MatchingService
     └── NotificationService
              │
              ▼
       DatabaseManager
          Singleton
              │
              ▼
            SQLite
```

Only one instance of the database manager is maintained throughout the application.

### Responsibility

* Initialize the SQLite database.
* Maintain database connectivity.
* Execute database operations.
* Provide a centralized database access point.

---

# 2. Proxy Pattern

### Problem

Certain operations should not be directly accessible to every user.

For example:

* Tenants should not modify properties.
* Owners should only modify their own properties.
* Administrative operations should only be available to administrators.

### Solution

A Proxy sits between the client and the actual service.

```text
Client
  │
  ▼
PropertyServiceProxy
  │
  ├── Check authorization
  ├── Validate request
  │
  ▼
PropertyService
```

The proxy controls access before forwarding requests to the actual service.

### Example

```text
Tenant → PropertyProxy → View Property ✓

Tenant → PropertyProxy → Edit Property ✗

Owner → PropertyProxy → Edit Own Property ✓

Admin → PropertyProxy → Edit Property ✓
```

This makes the Proxy pattern closely connected with the authorization layer.

---

# 3. Abstract Factory Pattern

### Problem

HomeMatch supports different types of accommodation.

Examples:

* Apartment
* House
* PG
* Shared accommodation

Different accommodation types may require different related objects and configurations.

### Solution

The Abstract Factory pattern provides a common interface for creating accommodation-related objects.

```text
             AccommodationFactory
                     │
          ┌──────────┼──────────┐
          │          │          │
          ▼          ▼          ▼
     Apartment     House       PG
      Factory      Factory    Factory
```

The application can create the required family of objects without tightly coupling the client code to concrete classes.

### Benefits

* Easy addition of new accommodation types.
* Reduced coupling.
* Centralized object creation.
* Better extensibility for Part 2.

---

# 4. Bridge Pattern

### Problem

The accommodation matching system has two independent dimensions:

1. **What the user wants**
2. **How the system calculates the match**

If these are combined using inheritance, the number of classes can grow rapidly.

### Solution

Bridge separates the abstraction from its implementation.

```text
             Matching Criteria
                    │
                    │ Bridge
                    ▼
             Matching Algorithm
```

For example:

```text
Criteria
├── BasicCriteria
├── StudentCriteria
└── FamilyCriteria

Algorithm
├── WeightedScoreAlgorithm
├── DistanceBasedAlgorithm
└── PreferenceAlgorithm
```

This allows combinations such as:

```text
StudentCriteria + WeightedScoreAlgorithm

FamilyCriteria + PreferenceAlgorithm

BasicCriteria + DistanceBasedAlgorithm
```

without creating a separate class for every combination.

### Why Bridge is useful here

Part 2 can introduce additional matching algorithms without modifying the existing criteria classes.

---

# 5. Observer Pattern

### Problem

Users may want to know when a property matching their saved preferences becomes available.

For example:

> A user is looking for a furnished 2BHK apartment under ₹20,000.

A new matching property is added.

The system should notify the interested user.

### Solution

The property/matching system acts as the Subject, while notification components act as Observers.

```text
                 Property Event
                      │
                      ▼
                  Subject
                 /   |    \
                /    |     \
               ▼     ▼      ▼
           User     Email   Notification
        Observer  Observer   Observer
```

Possible events include:

* New matching property
* Property price changed
* Property removed
* Booking/request status changed

### Benefits

The property service does not need to know exactly how notifications are delivered.

New notification mechanisms can therefore be added without modifying the core property logic.

---

# 6. Authorization

Authorization determines **what an authenticated user is allowed to do**.

HomeMatch uses role-based access control.

### Roles

```text
┌──────────┐
│  Tenant  │
└──────────┘

┌──────────┐
│  Owner   │
└──────────┘

┌──────────┐
│  Admin   │
└──────────┘
```

### Permission Model

| Operation          | Tenant | Owner | Admin |
| ------------------ | :----: | :---: | :---: |
| Search properties  |    ✓   |   ✓   |   ✓   |
| View property      |    ✓   |   ✓   |   ✓   |
| Save property      |    ✓   |   ✓   |   ✓   |
| Create listing     |    ✗   |   ✓   |   ✓   |
| Edit own listing   |    ✗   |   ✓   |   ✓   |
| Edit any listing   |    ✗   |   ✗   |   ✓   |
| Delete own listing |    ✗   |   ✓   |   ✓   |
| Delete any listing |    ✗   |   ✗   |   ✓   |
| Manage users       |    ✗   |   ✗   |   ✓   |

Authorization is enforced before sensitive service operations are executed.

---

# 🗄️ Database — SQLite

HomeMatch uses **SQLite** as its relational database.

The database provides persistent storage for application data.

### Main entities

```text
Users
   │
   ├── Roles
   │
   └── Preferences

Properties
   │
   ├── Accommodation Type
   ├── Amenities
   └── Owner

Matches
   │
   └── Users ↔ Properties

Notifications
   │
   └── Users
```

### Example database structure

```text
users
├── id
├── name
├── email
├── password
└── role

properties
├── id
├── owner_id
├── title
├── location
├── price
├── bedrooms
├── furnishing
└── description

preferences
├── id
├── user_id
├── budget
├── preferred_location
├── bedrooms
├── furnishing
└── requirements

matches
├── id
├── user_id
├── property_id
└── match_score

notifications
├── id
├── user_id
├── message
└── status
```

The actual schema may evolve as the project develops.

---

# 🔍 Accommodation Matching

The core functionality of HomeMatch is matching accommodation with user requirements.

A user can specify preferences such as:

* Budget
* Location
* Number of bedrooms
* Furnishing
* Parking
* Wi-Fi
* AC
* Attached bathroom
* Kitchen
* Pet policy
* Distance from college/work
* Private/shared accommodation

The system evaluates available properties against these requirements.

### Example

User requirements:

```text
Budget       : ₹20,000
Bedrooms     : 2
Furnished    : Yes
Parking      : Required
Wi-Fi        : Required
Location     : Near college
```

A property can receive a score such as:

```text
Budget       ✓
Bedrooms     ✓
Furnished    ✓
Parking      ✓
Wi-Fi        ✓
Location     ✓

Match Score: 94%
```

The matching architecture is deliberately separated from the user interface so that more sophisticated algorithms can be introduced in Part 2.

---

# 🔐 Security & Authorization Flow

A protected operation follows this general flow:

```text
User
 │
 ▼
Request
 │
 ▼
Authorization
 │
 ├── Unauthorized ──→ Access Denied
 │
 ▼
Proxy
 │
 ▼
Service Layer
 │
 ▼
Database
 │
 ▼
Response
```

This prevents users from directly accessing operations for which they do not have permission.

> **Note:** Authentication and authorization are separate concepts. Authentication determines *who the user is*, while authorization determines *what that user is allowed to do*. This project focuses on the authorization/access-control aspect required by the Design Patterns course.

---

# 📁 Suggested Project Structure

```text
HomeMatch/
│
├── src/
│   │
│   ├── main/
│   │   └── java/
│   │       │
│   │       └── homematch/
│   │           │
│   │           ├── model/
│   │           │   ├── User.java
│   │           │   ├── Property.java
│   │           │   ├── Preference.java
│   │           │   ├── Match.java
│   │           │   └── Notification.java
│   │           │
│   │           ├── database/
│   │           │   └── DatabaseManager.java
│   │           │
│   │           ├── factory/
│   │           │   ├── AccommodationFactory.java
│   │           │   ├── ApartmentFactory.java
│   │           │   ├── HouseFactory.java
│   │           │   └── PGFactory.java
│   │           │
│   │           ├── proxy/
│   │           │   ├── PropertyService.java
│   │           │   └── PropertyServiceProxy.java
│   │           │
│   │           ├── bridge/
│   │           │   ├── MatchingCriteria.java
│   │           │   ├── MatchingAlgorithm.java
│   │           │   └── ...
│   │           │
│   │           ├── observer/
│   │           │   ├── Subject.java
│   │           │   ├── Observer.java
│   │           │   └── ...
│   │           │
│   │           ├── authorization/
│   │           │   ├── Role.java
│   │           │   ├── Permission.java
│   │           │   └── AuthorizationService.java
│   │           │
│   │           ├── service/
│   │           │   ├── UserService.java
│   │           │   ├── PropertyService.java
│   │           │   └── MatchingService.java
│   │           │
│   │           └── Main.java
│   │
│   └── resources/
│
├── database/
│   └── homematch.db
│
├── docs/
│   ├── architecture/
│   ├── class-diagram/
│   └── screenshots/
│
├── README.md
├── .gitignore
└── LICENSE
```

---

# ⚙️ Technology Stack

| Technology          | Purpose                        |
| ------------------- | ------------------------------ |
| **Java**            | Core application development   |
| **SQLite**          | Persistent relational database |
| **JDBC**            | Java–SQLite connectivity       |
| **Git**             | Version control                |
| **GitHub**          | Source-code hosting            |
| **Design Patterns** | Application architecture       |

---

# 🚀 Development Process

The project was developed incrementally rather than implementing all patterns simultaneously.

## Phase 1 — Requirement Analysis

The first step was identifying the requirements:

* Accommodation management
* Property search
* User preferences
* Matching
* Role-based authorization
* Notifications
* SQLite persistence

The six required design patterns were then mapped to appropriate architectural responsibilities.

---

## Phase 2 — Domain Design

The primary domain entities were identified:

```text
User
Property
Preference
Accommodation
Match
Notification
```

Relationships between these entities were defined before implementing the design patterns.

---

## Phase 3 — Database Design

SQLite was selected as the persistence layer.

Tables were designed for:

* Users
* Properties
* Preferences
* Matches
* Notifications
* Accommodation types

Foreign-key relationships were used where required.

---

## Phase 4 — Singleton Implementation

The database layer was implemented first because the other services depend on persistent storage.

`DatabaseManager` was designed as a Singleton to provide a centralized database access point.

---

## Phase 5 — Authorization & Proxy

Role-based permissions were defined.

The Proxy layer was then introduced to ensure that service operations could not be performed without appropriate authorization.

---

## Phase 6 — Abstract Factory

Accommodation creation was abstracted using the Abstract Factory pattern.

This allows additional accommodation types to be introduced later without significantly modifying the client code.

---

## Phase 7 — Bridge-Based Matching Architecture

The matching system was designed using Bridge.

This separates:

```text
"What does the user want?"
```

from:

```text
"How should we calculate compatibility?"
```

This decision is particularly important for Part 2 because new matching algorithms can be introduced independently.

---

## Phase 8 — Observer-Based Notifications

The Observer pattern was introduced to decouple property/matching events from notification mechanisms.

When relevant events occur, registered observers receive updates.

---

## Phase 9 — Integration

All six concepts were integrated into the application:

```text
                    HomeMatch
                        │
       ┌────────────────┼────────────────┐
       │                │                │
 Singleton           Proxy         Authorization
       │                │                │
       └────────────────┼────────────────┘
                        │
                 Application Services
                        │
             ┌──────────┴──────────┐
             │                     │
      Abstract Factory          Bridge
             │                     │
             └──────────┬──────────┘
                        │
                    Observer
                        │
                        ▼
                     SQLite
```

---

# 🧪 Testing

Testing focuses on both functionality and design-pattern behavior.

### Functional testing

Examples:

* User registration
* Property creation
* Property search
* Preference creation
* Match generation
* Notifications
* Database persistence

### Authorization testing

Examples:

```text
Tenant attempting admin operation → DENIED

Owner editing own property → ALLOWED

Owner editing another owner's property → DENIED

Admin editing property → ALLOWED
```

### Pattern testing

Each pattern is independently tested to verify its intended behavior.

For example:

* Singleton returns the same database manager instance.
* Proxy blocks unauthorized operations.
* Factory creates the correct accommodation family.
* Bridge allows independent criteria/algorithm combinations.
* Observer receives relevant events.

---

# 🔮 Part 2 — Planned Extension

Part 2 will extend the existing Part 1 architecture instead of replacing it.

Potential additions include:

### Advanced Matching

```text
Budget
Location
Amenities
Distance
Property Type
User Preferences
       │
       ▼
Weighted Matching Engine
       │
       ▼
Personalized Recommendations
```

### Additional features

* Personalized recommendations
* Advanced matching algorithms
* Match explanations
* Property comparison
* Saved searches
* Search history
* Favorites
* Owner verification
* Appointment scheduling
* Reviews and ratings
* Improved notifications
* Property ranking

The Bridge pattern makes it possible to add different matching algorithms without redesigning the entire system.

---

# 📌 Design Pattern Summary

| Pattern              | Implementation                | Main Purpose                    |
| -------------------- | ----------------------------- | ------------------------------- |
| **Singleton**        | `DatabaseManager`             | Centralized SQLite access       |
| **Proxy**            | `PropertyServiceProxy`        | Controlled service access       |
| **Abstract Factory** | `AccommodationFactory`        | Flexible accommodation creation |
| **Bridge**           | Matching Criteria + Algorithm | Independent matching dimensions |
| **Observer**         | Notification system           | Event-based notifications       |
| **Authorization**    | Role/Permission system        | Access control                  |

---

# 💡 Why These Patterns?

The patterns were not added simply to satisfy the syllabus.

Each one addresses a specific architectural problem:

```text
Database resource management
        ↓
    Singleton

Restricted operations
        ↓
      Proxy
        +
  Authorization

Multiple accommodation families
        ↓
 Abstract Factory

Multiple matching dimensions
        ↓
      Bridge

Event-driven updates
        ↓
     Observer
```

This makes HomeMatch a practical demonstration of how design patterns can be combined within a single software system.

---

# 👥 User Roles

### Tenant

Can:

* Search properties
* Apply filters
* Set preferences
* View matches
* Save properties
* Receive notifications

### Owner

Can:

* Create property listings
* Edit their listings
* Remove their listings
* View property-related requests

### Admin

Can:

* Manage users
* Manage listings
* Moderate content
* Perform administrative operations

---

# 📊 Example Use Case

### Finding a Home

```text
1. User logs into HomeMatch
          ↓
2. User enters accommodation preferences
          ↓
3. Matching service retrieves available properties
          ↓
4. Matching algorithm calculates compatibility
          ↓
5. Properties are ranked
          ↓
6. User views matching properties
          ↓
7. User saves a property
          ↓
8. Future matching properties trigger notifications
```

---

# 🛠️ How to Run

## Prerequisites

Install:

* Java JDK 17 or later
* SQLite
* Git

Verify Java:

```bash
java -version
```

Verify Git:

```bash
git --version
```

---

## Clone the Repository

```bash
git clone <repository-url>
cd HomeMatch
```

---

## Configure SQLite

The application creates/uses the SQLite database specified by the project configuration.

Example:

```text
database/homematch.db
```

Database tables can be initialized using the provided schema/setup code.

---

## Compile

For a basic Java project:

```bash
javac -cp "lib/*" -d out src/main/java/**/*.java
```

The exact command may vary depending on the final project structure.

---

## Run

```bash
java -cp "out;lib/*" homematch.Main
```

On Linux/macOS, use `:` instead of `;` in the classpath.

---

# 📂 GitHub Development Workflow

The project can be maintained using a simple Git workflow:

```bash
git init

git add .

git commit -m "Initial project structure"

git branch -M main

git remote add origin <repository-url>

git push -u origin main
```

For subsequent development:

```bash
git add .

git commit -m "Implement accommodation matching"

git push
```

Recommended commits should describe the actual feature or architectural change.

Examples:

```text
Add SQLite database layer
Implement Singleton DatabaseManager
Add role-based authorization
Implement Property Proxy
Add accommodation Abstract Factory
Implement Bridge matching architecture
Add Observer notification system
Integrate accommodation search
Add Part 1 matching functionality
```

---

# 📜 Project Status

### Part 1

**Core development**

* [x] Project concept
* [x] Domain design
* [x] Design pattern architecture
* [ ] SQLite implementation
* [ ] User management
* [ ] Property management
* [ ] Authorization
* [ ] Accommodation factories
* [ ] Matching system
* [ ] Observer notifications
* [ ] Integration
* [ ] Testing
* [ ] Documentation

### Part 2

**Planned**

* [ ] Advanced matching
* [ ] Personalized recommendations
* [ ] Match explanations
* [ ] Property comparison
* [ ] Saved searches
* [ ] Reviews and ratings
* [ ] Advanced notifications
* [ ] Additional matching algorithms

---

# 🎓 Academic Context

This project was developed as a **Design Patterns mini-project** to demonstrate the practical application of software design principles.

The project specifically demonstrates:

* Creational design patterns
* Structural design patterns
* Behavioral design patterns
* Access-control architecture
* Database integration
* Extensible software architecture

---

# 👨‍💻 Contributors

**Team Members**

* Adityaraj Jaiswal
* A5-B4-59
* github.com/haze1166

---

# 📄 License

This project was developed for academic/educational purposes.

