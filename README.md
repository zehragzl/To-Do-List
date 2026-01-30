# 📋 To-Do List Application

A modern, feature-rich desktop To-Do List application built with **Java Swing**.

![Java](https://img.shields.io/badge/Java-17%2B-orange?style=flat-square&logo=openjdk)
![Platform](https://img.shields.io/badge/Platform-Windows%20%7C%20macOS%20%7C%20Linux-blue?style=flat-square)
![License](https://img.shields.io/badge/License-MIT-green?style=flat-square)

## ✨ Features

- 🌌 **Midnight Aurora Theme** - Premium dark theme with deep purple gradient and glassmorphism
- 📥 **Daily Export** - Save your tasks to a text file with one click
- 🫧 **Bubble Priority Selector** - Quick and intuitive priority selection
- 📅 **Dynamic Date Display** - Shows current day and date
- 🎨 **Premium Glass Design** - Modern UI with glassmorphism effects
- 🖱️ **Custom Scrollbars** - Sleek, semi-transparent scrollbars
- 🎯 **Visual Priority Bars** - Color-coded bars (Neon Red/Amber/Green) for tasks
- 🔍 **Live Search** - Filter tasks instantly as you type
- 📊 **Progress Tracking** - Visual completion percentage
- 💾 **Persistent Storage** - Auto-save functionality

## 🛠️ Technologies Used

- **Language:** Java 17+
- **GUI Framework:** Java Swing
- **Build Tool:** Make / JAR
- **Design Pattern:** MVC-inspired architecture

## 📁 Project Structure

```
To-Do-List/
├── src/
│   ├── Main/
│   │   └── Main.java          # Application entry point
│   └── Tasks/
│       ├── Task.java          # Task model with Priority enum
│       └── TaskManager.java   # Task operations & persistence
├── GUI/
│   └── ToDoGUI.java           # Modern Swing interface
├── ToDoApp.jar                # Executable JAR
├── makefile                   # Build automation
└── tasks.txt                  # Task storage file
```

## 🚀 Getting Started

### Prerequisites
- Java JDK 17 or higher
- Make (optional, for build automation)

### Run the Application

**Option 1: Using JAR file**
```bash
java -jar ToDoApp.jar
```

**Option 2: Build from source**
```bash
# Compile
make build

# Run
make run
```

**Option 3: Manual compilation**
```bash
# Compile all Java files
javac -d build src/Main/Main.java src/Tasks/*.java GUI/ToDoGUI.java

# Run
java -cp build Main.Main
```

## 📚 What I Learned

- **Object-Oriented Design** - Encapsulation, inheritance, interfaces
- **Java Swing** - Building responsive desktop GUIs
- **File I/O** - Persistent data storage with BufferedReader/Writer
- **Comparable Interface** - Custom sorting based on priority
- **Event-Driven Programming** - ActionListeners, MouseListeners
- **Custom Rendering** - JList cell renderers for styled components

## 🔮 Future Improvements

- [ ] Due dates and reminders
- [ ] Categories/Tags for tasks
- [ ] Dark mode toggle
- [ ] Export to CSV/JSON

## 👤 Author

**Zehra Güzel**

- GitHub: [@zehragzl](https://github.com/zehragzl)

## 📄 License

This project is open source and available under the [MIT License](LICENSE).

---

⭐ If you found this project helpful, please give it a star!
