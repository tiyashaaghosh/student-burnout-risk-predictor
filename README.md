# Student Burnout Risk Predictor and Task Manager

## Problem Statement
Students can experience academic burnout because of anxiety, study load, poor sleep, peer pressure, and pending work. This project tries to estimate a student's risk level using questionnaire values and task-related information, while also giving a simple way to manage student tasks in the same application.

## Core OOP Concepts Used
- **Classes and objects**: the project is divided into multiple classes such as `MainApp`, `StudentData`, `Task`, `FileManager`, `ModelTrainer`, and `ModelPredictor`
- **Constructors**: all main data and manager classes are initialized through constructors
- **Inheritance**: `StudentData` extends `BaseStudent`
- **Interface implementation**: `StudentTaskManager` implements the `TaskOperations` interface
- **Encapsulation**: data fields are kept private and accessed using getters, setters, and helper methods
- **Custom exception classes**: `ProjectFileException`, `ModelLoadException`, and `InvalidInputException` are present
- **File handling**: the program reads datasets and writes student inputs, prediction history, and task CSV files
- **Limited polymorphism**: `MainApp` uses a `TaskOperations` reference to call task-management behavior through the interface

## Class Design / Program Structure
- `MainApp`:
  the entry point of the program, shows the menu, collects user input, and connects training, prediction, and task features
- `BaseStudent`:
  stores basic student details such as name and roll number
- `StudentData`:
  extends `BaseStudent` and adds questionnaire values and task summary values used for prediction
- `Task`:
  stores one academic task for a student and handles CSV conversion and display formatting
- `TaskOperations`:
  interface that defines task-related operations
- `StudentTaskManager`:
  implements `TaskOperations` and manages adding, viewing, searching, completing, and summarizing tasks
- `FileManager`:
  handles file creation, searching, loading, and saving for students, predictions, and task CSV files
- `ModelTrainer`:
  prepares the training dataset, trains the Naive Bayes model, evaluates it, and saves the model and ARFF file
- `ModelPredictor`:
  loads the trained model and predicts a risk class for a student
- `PredictionResult`:
  stores predicted output and formats display/CSV output
- `ProjectFileException` and `ModelLoadException`:
  custom exceptions used in the model training flow

The project also includes a UML class diagram in [docs/uml-class-diagram.png](docs/uml-class-diagram.png).

## Key Features
- Train a Naive Bayes model from the provided dataset
- Collect student questionnaire data from the console
- Predict burnout / stress risk level
- Add, view, search, and mark student tasks as completed
- Recalculate risk for the currently selected student
- Save student input history to text files
- Save prediction history to CSV
- Save student-wise task records in separate CSV files

## Tech Stack
- Language: Java
- External library: Weka (`lib/weka.jar`)
- Data formats: CSV and ARFF
- Interface style: console-based application
- Verified environment: OpenJDK 25 in this workspace

## Project Structure
```text
student-burnout-risk-predictor-java/
├── data/
│   ├── StressLevelDataset.csv
│   ├── project_training_data.arff
│   └── project_training_dataset.csv
├── docs/
│   └── uml-class-diagram.png
├── examples/
│   ├── sample_console_prediction.txt
│   ├── sample_console_training.txt
│   ├── sample_prediction_history.csv
│   ├── sample_student_inputs.txt
│   └── student_tasks/
├── lib/
│   └── weka.jar
├── models/
│   └── naive_bayes.model
├── src/
│   ├── BaseStudent.java
│   ├── FileManager.java
│   ├── InvalidInputException.java
│   ├── MainApp.java
│   ├── ModelLoadException.java
│   ├── ModelPredictor.java
│   ├── ModelTrainer.java
│   ├── PredictionResult.java
│   ├── ProjectFileException.java
│   ├── StudentData.java
│   ├── StudentTaskManager.java
│   ├── Task.java
│   └── TaskOperations.java
├── .gitignore
└── README.md
```

## How to Compile and Run
Run all commands from the project root.

### Compile
```bash
javac -cp "lib/weka.jar" src/*.java
```

### Run
```bash
java -cp "src:lib/weka.jar" MainApp
```

### Compatibility note for newer Java versions
In this environment, Weka required an extra JVM flag on OpenJDK 25. If you see reflective-access errors, run:
```bash
java --add-opens java.base/java.lang=ALL-UNNAMED -cp "src:lib/weka.jar" MainApp
```

## Input / Output Flow
### Main menu options
1. Train NaiveBayes Model
2. Predict Student Risk
3. Task Management
4. Exit


## Sample Run
Verified training sample excerpt:
```text
Student Burnout / Mental Health Risk Predictor
1. Train NaiveBayes Model
2. Predict Student Risk
3. Task Management
4. Exit
Enter your choice: Model trained successfully.
Features used in model:
1. anxiety_level
2. self_esteem
3. depression
...
Accuracy: 87.45%
Project dataset created in data/project_training_dataset.csv
```

Verified prediction sample excerpt:
```text
Prediction Result
-----------------
Student Name : Neha Shah
Roll Number  : 102
Predicted Risk Level : LOW
```

Full verified console transcripts are included in:
- [examples/sample_console_training.txt](examples/sample_console_training.txt)
- [examples/sample_console_prediction.txt](examples/sample_console_prediction.txt)

