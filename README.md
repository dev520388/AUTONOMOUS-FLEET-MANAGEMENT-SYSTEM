# Autonomous Vehicle Fleet Management System

A Java Swing-based **Autonomous Vehicle Fleet Management System** designed for academic, project, and demonstration purposes. This project simulates core functionalities of a real fleet management platform including **fleet monitoring**, **route optimization**, **vehicle control**, and **maintenance scheduling**.

This repository is fully GUVI-friendly and works as a **single-file Java project**.

---

## 🚗 Project Overview

This system helps manage a fleet of autonomous vehicles. It provides separate dashboards for three different user types:

### 1. **Fleet Manager**

* View full fleet status
* Generate fleet performance reports
* Simulate route optimization
* View vehicle alerts (health/battery)

### 2. **Vehicle Operator**

* View vehicle status
* Send commands: **Start**, **Stop**, **Reroute**
* Monitor vehicle movement and updates

### 3. **Maintenance Technician**

* Schedule maintenance for vehicles
* Mark vehicles as repaired
* Track maintenance dates and health

---

## 🛠️ Tech Stack

* **Language:** Java (JDK 8+)
* **GUI Library:** Swing (No external dependencies)
* **Data Storage:** In-memory (modifiable to DB)
* **Project Type:** Single-file executable (Main.java)

---

## 📁 Project Structure

```
Autonomous-Fleet-Management/
│
├── Main.java                 # Full GUI application (all logic inside)
├── README.md                 # Documentation file
```

---

## ▶️ How to Run

### **Step 1: Compile**

```
javac Main.java
```

### **Step 2: Run**

```
java Main
```

No libraries or installations required.

---

## 🧩 Features Breakdown

### **Fleet Manager Dashboard**

* Monitors entire fleet
* Simulated route optimization
* Generates performance reports
* Shows alerts (low battery, low health)

### **Vehicle Operator Dashboard**

* Shows vehicle details: battery, health, location, status
* Send commands:

  * **Start** (set status to enroute)
  * **Stop** (idle)
  * **Reroute** (random new location)

### **Maintenance Technician Dashboard**

* Schedule maintenance using date picker
* Update repair status
* Auto-improves health after repair

---

## 🖼️ Screenshots (to be added)

You can capture:

* Fleet dashboard
* Vehicle operator interface
* Maintenance scheduler dialog

Add images like:

```
![Fleet Manager](images/fleet_manager.png)
```

---

## 🚀 Future Enhancements

You can extend this project by adding:

* Database connectivity (SQLite / MySQL)
* Real map-based routing (Graph + Dijkstra)
* Authentication for user roles
* REST APIs for real-time vehicle telemetry
* Web version using Spring Boot + React

---

## 💡 Contribution

Feel free to fork this repository and submit pull requests.

---

## 📜 License

This project is open-source under the **MIT License**.

---

## 📞 Support

For any help or modifications, you can contact the developer or raise an issue in the repository.
