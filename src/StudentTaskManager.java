import java.io.*;
import java.util.*;

public class StudentTaskManager implements TaskOperations {
    private Scanner scanner;
    private FileManager fileManager;
    private String studentInputFilePath;
    private String predictionFilePath;
    private String legacyTaskFilePath;
    private String studentTaskFolderPath;
    private String modelPath;
    private String arffPath;
    private String currentTaskStudentName;
    private String currentTaskStudentRollNumber;

    public StudentTaskManager(Scanner scanner, FileManager fileManager, String studentInputFilePath,
            String predictionFilePath, String legacyTaskFilePath, String studentTaskFolderPath, String modelPath,
            String arffPath) {
        this.scanner = scanner;
        this.fileManager = fileManager;
        this.studentInputFilePath = studentInputFilePath;
        this.predictionFilePath = predictionFilePath;
        this.legacyTaskFilePath = legacyTaskFilePath;
        this.studentTaskFolderPath = studentTaskFolderPath;
        this.modelPath = modelPath;
        this.arffPath = arffPath;
        this.currentTaskStudentName = "";
        this.currentTaskStudentRollNumber = "";
    }

    public void setCurrentStudent(String studentName, String rollNumber) {
        currentTaskStudentName = studentName;
        currentTaskStudentRollNumber = rollNumber;
    }

    public boolean hasCurrentStudentSelected() {
        return hasText(currentTaskStudentRollNumber);
    }

    public String getCurrentStudentName() {
        return currentTaskStudentName;
    }

    public String getCurrentStudentRollNumber() {
        return currentTaskStudentRollNumber;
    }

    public boolean selectCurrentStudentForTasks() {
        try {
            String enteredStudentName = readRequiredText("Enter student name: ", "Name");
            BaseStudent student = fileManager.findStudentByName(enteredStudentName,
                    studentInputFilePath, studentTaskFolderPath, legacyTaskFilePath);

            if (student == null) {
                System.out.println("This student name does not exist. Try searching with roll number.");

                String enteredRollNumber = readRequiredText("Enter roll number: ", "Roll number");
                student = fileManager.findStudentByRollNumber(enteredRollNumber,
                        studentInputFilePath, studentTaskFolderPath, legacyTaskFilePath);
            }

            if (student == null) {
                System.out.println("This student does not exist.");
                return false;
            }

            setCurrentStudent(student.getName(), student.getRollNumber());
            getCurrentStudentTaskFilePath();
            System.out.println("Current student selected successfully.");
            return true;
        } catch (IOException e) {
            System.out.println("File Error: " + e.getMessage());
            return false;
        }
    }

    public Task[] takeTasksForPrediction(String studentName, String rollNumber) throws IOException {
        setCurrentStudent(studentName, rollNumber);
        System.out.println("\nEnter Academic Tasks For Prediction");
        String studentTaskFilePath = getStudentTaskFilePath(studentName, rollNumber);
        int taskCount = readValidatedNumber("How many tasks do you want to enter? (0 to 20): ", "Task Count", 0, 20);
        Task[] taskList = new Task[taskCount];

        for (int taskIndex = 0; taskIndex < taskCount; taskIndex++) {
            System.out.println("\nTask " + (taskIndex + 1));
            taskList[taskIndex] = takeOneTaskInput(studentName, rollNumber);
            fileManager.saveTaskForStudent(taskList[taskIndex], studentTaskFilePath);
        }

        printPredictionTaskSummary(taskList);
        return taskList;
    }

    public void updateTaskSummary(StudentData studentData, Task[] taskList) {
        studentData.setTaskSummary(getPendingTaskCount(taskList), getTotalPendingHours(taskList),
                getAverageTaskDifficulty(taskList));
    }

    @Override
    public void addTask() {
        if (!ensureCurrentStudentSelected()) {
            return;
        }

        try {
            String currentStudentTaskFilePath = getCurrentStudentTaskFilePath();
            Task task = takeOneTaskInput(currentTaskStudentName, currentTaskStudentRollNumber);
            fileManager.saveTaskForStudent(task, currentStudentTaskFilePath);
            System.out.println("Task saved successfully.");
        } catch (IOException e) {
            System.out.println("File Error: " + e.getMessage());
        }
    }

    @Override
    public void viewTasks() {
        if (!ensureCurrentStudentSelected()) {
            return;
        }

        try {
            String currentStudentTaskFilePath = getCurrentStudentTaskFilePath();
            Task[] taskList = fileManager.loadTasksFromStudentFile(currentStudentTaskFilePath);

            if (taskList.length == 0) {
                System.out.println("No tasks found for current student.");
                return;
            }

            System.out.println("\nTasks for " + currentTaskStudentName + " (" + currentTaskStudentRollNumber + ")");
            printTaskList(taskList);
        } catch (IOException e) {
            System.out.println("File Error: " + e.getMessage());
        }
    }

    @Override
    public void searchTasks() {
        String searchText = readRequiredText("Enter task title or student name or roll number to search: ",
                "Search text");

        try {
            Task[] taskList = fileManager.searchTasksInStudentFiles(searchText, studentTaskFolderPath);

            if (taskList.length == 0) {
                System.out.println("No matching tasks found.");
                return;
            }

            System.out.println("\nSearch Results");
            for (int taskIndex = 0; taskIndex < taskList.length; taskIndex++) {
                System.out.println("Student Name   : " + taskList[taskIndex].getStudentName());
                System.out.println("Roll Number    : " + taskList[taskIndex].getStudentRollNumber());
                System.out.println(taskList[taskIndex].toDisplayString(taskIndex + 1));
            }
        } catch (IOException e) {
            System.out.println("File Error: " + e.getMessage());
        }
    }

    @Override
    public void showPendingTaskSummary() {
        if (!ensureCurrentStudentSelected()) {
            return;
        }

        try {
            String currentStudentTaskFilePath = getCurrentStudentTaskFilePath();
            Task[] taskList = fileManager.loadTasksFromStudentFile(currentStudentTaskFilePath);

            int totalTasks = taskList.length;
            int completedTasks = totalTasks - getPendingTaskCount(taskList);
            int pendingTasks = getPendingTaskCount(taskList);
            double totalPendingHours = getTotalPendingHours(taskList);
            double averageTaskDifficulty = getAverageTaskDifficulty(taskList);

            System.out.println("\nPending Task Summary");
            System.out.println("Student Name         : " + currentTaskStudentName);
            System.out.println("Roll Number          : " + currentTaskStudentRollNumber);
            System.out.println("Total Tasks          : " + totalTasks);
            System.out.println("Completed Tasks      : " + completedTasks);
            System.out.println("Pending Tasks        : " + pendingTasks);
            System.out.println("Total Pending Hours  : " + totalPendingHours);
            System.out.println("Average Difficulty   : " + averageTaskDifficulty);
        } catch (IOException e) {
            System.out.println("File Error: " + e.getMessage());
        }
    }

    @Override
    public void markTaskAsCompleted() {
        if (!ensureCurrentStudentSelected()) {
            return;
        }

        try {
            String currentStudentTaskFilePath = getCurrentStudentTaskFilePath();
            Task[] taskList = fileManager.loadTasksFromStudentFile(currentStudentTaskFilePath);

            if (taskList.length == 0) {
                System.out.println("No tasks found for current student.");
                return;
            }

            System.out.println("\nTasks for " + currentTaskStudentName + " (" + currentTaskStudentRollNumber + ")");
            printTaskList(taskList);

            int taskNumber = readValidatedNumber("Enter task number to mark as completed: ", "Task Number", 1,
                    taskList.length);

            int result = fileManager.markTaskAsCompletedForStudent(taskNumber, currentStudentTaskFilePath);

            if (result == 1) {
                System.out.println("Task marked as completed successfully.");
            } else if (result == 0) {
                System.out.println("This task is already completed.");
            } else {
                System.out.println("Task not found.");
            }
        } catch (IOException e) {
            System.out.println("File Error: " + e.getMessage());
        }
    }

    @Override
    public void recalculateRiskForCurrentStudent() {
        if (!ensureCurrentStudentSelected()) {
            return;
        }

        if (!isModelReady()) {
            System.out.println("Model not found. Please train the model first.");
            return;
        }

        try {
            StudentData studentData = fileManager.loadLatestStudentData(currentTaskStudentName,
                    currentTaskStudentRollNumber, studentInputFilePath);

            if (studentData == null) {
                System.out.println("Saved questionnaire values not found for current student.");
                System.out.println("Please run Predict Student Risk first for this student.");
                return;
            }

            String currentStudentTaskFilePath = getCurrentStudentTaskFilePath();
            Task[] taskList = fileManager.loadTasksFromStudentFile(currentStudentTaskFilePath);
            updateTaskSummary(studentData, taskList);

            ModelPredictor predictor = new ModelPredictor(modelPath, arffPath);
            PredictionResult result = predictor.predict(studentData);
            result.setTaskSummary(studentData.getPendingTaskCount(), studentData.getTotalPendingHours(),
                    studentData.getAverageTaskDifficulty());

            System.out.println("\nUpdated Risk For Current Student");
            System.out.println(result.toDisplayString());

            fileManager.savePredictionResult(studentData, result, predictionFilePath);
            System.out.println("Updated prediction saved in file.");
        } catch (IOException e) {
            System.out.println("File Error: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Prediction Error: " + e.getMessage());
        }
    }

    private boolean ensureCurrentStudentSelected() {
        if (!hasText(currentTaskStudentRollNumber)) {
            System.out.println("No current student selected.");
            return selectCurrentStudentForTasks();
        }

        try {
            String studentTaskFilePath = fileManager.getStudentTaskFilePath(currentTaskStudentName,
                    currentTaskStudentRollNumber, studentTaskFolderPath);
            fileManager.createStudentTaskFileIfMissing(studentTaskFilePath);
            fileManager.importLegacyTasksForStudentIfNeeded(currentTaskStudentName, currentTaskStudentRollNumber,
                    studentTaskFilePath, legacyTaskFilePath);
        } catch (IOException e) {
            System.out.println("File Error: " + e.getMessage());
            return false;
        }

        return hasText(currentTaskStudentRollNumber);
    }

    private String getCurrentStudentTaskFilePath() throws IOException {
        return getStudentTaskFilePath(currentTaskStudentName, currentTaskStudentRollNumber);
    }

    private String getStudentTaskFilePath(String studentName, String rollNumber) throws IOException {
        String studentTaskFilePath = fileManager.getStudentTaskFilePath(studentName, rollNumber, studentTaskFolderPath);
        fileManager.createStudentTaskFileIfMissing(studentTaskFilePath);
        fileManager.importLegacyTasksForStudentIfNeeded(studentName, rollNumber, studentTaskFilePath,
                legacyTaskFilePath);
        System.out.println("Using task file: " + studentTaskFilePath);
        return studentTaskFilePath;
    }

    private Task takeOneTaskInput(String studentName, String rollNumber) {
        System.out.println("\nEnter Task Details");

        String taskTitle = readRequiredText("Enter Task Title: ", "Task title");
        int taskDifficulty = readValidatedNumber("Enter Task Difficulty (1 to 10): ", "Task Difficulty", 1, 10);
        double estimatedHours = readValidatedDouble("Enter Estimated Hours: ", "Estimated Hours", 0.0, 200.0);
        int dueInDays = readValidatedNumber("Enter Due In Days: ", "Due In Days", 0, 365);
        boolean isCompleted = readCompletedStatus();

        return new Task(studentName, rollNumber, taskTitle, taskDifficulty, estimatedHours, dueInDays, isCompleted);
    }

    private int getPendingTaskCount(Task[] taskList) {
        int pendingTaskCount = 0;

        for (int taskIndex = 0; taskIndex < taskList.length; taskIndex++) {
            if (!taskList[taskIndex].isCompleted()) {
                pendingTaskCount++;
            }
        }

        return pendingTaskCount;
    }

    private double getTotalPendingHours(Task[] taskList) {
        double totalPendingHours = 0;

        for (int taskIndex = 0; taskIndex < taskList.length; taskIndex++) {
            if (!taskList[taskIndex].isCompleted()) {
                totalPendingHours = totalPendingHours + taskList[taskIndex].getEstimatedHours();
            }
        }

        return roundOneDecimal(totalPendingHours);
    }

    private double getAverageTaskDifficulty(Task[] taskList) {
        int pendingTaskCount = 0;
        double totalDifficulty = 0;

        for (int taskIndex = 0; taskIndex < taskList.length; taskIndex++) {
            if (!taskList[taskIndex].isCompleted()) {
                pendingTaskCount++;
                totalDifficulty = totalDifficulty + taskList[taskIndex].getTaskDifficulty();
            }
        }

        if (pendingTaskCount == 0) {
            return 0;
        }

        return roundOneDecimal(totalDifficulty / pendingTaskCount);
    }

    private double roundOneDecimal(double value) {
        return Math.round(value * 10.0) / 10.0;
    }

    private void printPredictionTaskSummary(Task[] taskList) {
        System.out.println("\nTask Values Used For Prediction");
        System.out.println("Pending Tasks          : " + getPendingTaskCount(taskList));
        System.out.println("Total Pending Hours    : " + getTotalPendingHours(taskList));
        System.out.println("Average Task Difficulty: " + getAverageTaskDifficulty(taskList));
    }

    private void printTaskList(Task[] taskList) {
        for (int taskIndex = 0; taskIndex < taskList.length; taskIndex++) {
            System.out.println(taskList[taskIndex].toDisplayString(taskIndex + 1));
        }
    }

    private String readRequiredText(String message, String fieldName) {
        while (true) {
            System.out.print(message);
            String input = scanner.nextLine();

            if (hasText(input)) {
                return input.trim();
            }

            System.out.println(fieldName + " cannot be empty.");
        }
    }

    private int readValidatedNumber(String message, String fieldName, int min, int max) {
        while (true) {
            System.out.print(message);
            String input = scanner.nextLine();

            try {
                int value = Integer.parseInt(input);
                if (isIntInRange(value, min, max)) {
                    return value;
                }
                System.out.println(fieldName + " must be between " + min + " and " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid integer number.");
            }
        }
    }

    private double readValidatedDouble(String message, String fieldName, double min, double max) {
        while (true) {
            System.out.print(message);
            String input = scanner.nextLine();

            try {
                double value = Double.parseDouble(input);
                if (isDoubleInRange(value, min, max)) {
                    return value;
                }
                System.out.println(fieldName + " must be between " + min + " and " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid numeric value.");
            }
        }
    }

    private boolean hasText(String text) {
        return text != null && text.trim().length() > 0;
    }

    private boolean isIntInRange(int value, int min, int max) {
        return value >= min && value <= max;
    }

    private boolean isDoubleInRange(double value, double min, double max) {
        return value >= min && value <= max;
    }

    private boolean readCompletedStatus() {
        while (true) {
            System.out.print("Is Task Completed? (yes/no): ");
            String answer = scanner.nextLine();

            if (answer.equalsIgnoreCase("yes") || answer.equalsIgnoreCase("y")) {
                return true;
            }

            if (answer.equalsIgnoreCase("no") || answer.equalsIgnoreCase("n")) {
                return false;
            }

            System.out.println("Please enter yes or no.");
        }
    }

    private boolean isModelReady() {
        return new File(modelPath).exists() && new File(arffPath).exists();
    }
}
