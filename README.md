# To-Do List Application

**Student:** Cole Shoemaker

## Description
A JavaFX desktop application that helps users manage tasks. Users can add, view, edit, mark complete, and delete tasks. Tasks are stored locally in SQLite.

## Features
- Add tasks with a title and optional description
- View saved tasks
- Edit selected tasks
- Mark tasks as completed
- Delete tasks with confirmation
- Prevent blank task titles
- SQLite persistence and database error handling

## Technologies
Java 17, JavaFX 21, SQLite, JDBC, and Maven.

## Requirements
Install a Java 17 (or newer) JDK and Apache Maven.

## Run
Open a terminal in the folder containing `pom.xml` and run:
```bash
mvn clean javafx:run
```
Maven downloads dependencies automatically. The app creates `tasks.db` in its working directory.

## Structure
```text
ToDoListProject/
├── pom.xml
├── README.md
└── src/main/java/com/cole/todolist/
    ├── Main.java
    ├── Task.java
    ├── Database.java
    └── TaskRepository.java
```


