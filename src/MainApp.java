import java.io.*;
import java.util.*;

public class MainApp {
    private static final String ORIGINAL_DATASET_PATH = "data/StressLevelDataset.csv";
    private static final String PROJECT_DATASET_PATH = "data/project_training_dataset.csv";
    private static final String MODEL_PATH = "models/naive_bayes.model";
    private static final String ARFF_PATH = "data/project_training_data.arff";
    private static final String STUDENT_INPUT_FILE = "output/student_inputs.txt";
    private static final String PREDICTION_FILE = "output/prediction_history.csv";
    private static final String LEGACY_TASK_FILE = "output/tasks.csv";
    private static final String STUDENT_TASK_FOLDER = "output/student_tasks";

    private static final String[] QUESTION_NAMES = {
            "Anxiety Level",
            "Self Esteem",
            "Depression",
            "Sleep Quality",
            "Academic Performance",
            "Study Load",
            "Social Support",
            "Peer Pressure"
    };

    private static final String[] QUESTION_EXPLANATIONS = {
            "This shows how anxious or worried the student usually feels.",
            "This shows how confident and positive the student feels about themselves.",
            "This shows how sad, low, or emotionally down the student usually feels.",
            "This shows how good or restful the student's sleep usually is.",
            "This shows how well the student is doing in studies overall.",
            "This shows how heavy or stressful the student's study work feels.",
            "This shows how much help and support the student feels from other people.",
            "This shows how much pressure the student feels from classmates or friends."
    };

    private static final String[] QUESTION_VALUE_GUIDES = {
            "1 = very calm, 10 = extremely anxious.",
            "1 = very low confidence, 10 = very strong confidence.",
            "1 = not feeling low, 10 = feeling very low.",
            "1 = very poor sleep, 10 = very good sleep.",
            "1 = doing very poorly, 10 = doing very well.",
            "1 = very light study load, 10 = very heavy study load.",
            "1 = almost no support, 10 = very strong support.",
            "1 = no pressure, 10 = very high pressure."
    };

    private Scanner scanner;
    private FileManager fileManager;
    private StudentTaskManager studentTaskManager;
    private TaskOperations taskOperations;

    public MainApp() {
        scanner = new Scanner(System.in);
        fileManager = new FileManager();
        studentTaskManager = new StudentTaskManager(scanner, fileManager, STUDENT_INPUT_FILE, PREDICTION_FILE,
                LEGACY_TASK_FILE, STUDENT_TASK_FOLDER, MODEL_PATH, ARFF_PATH);
        taskOperations = studentTaskManager;
    }

    public void start() {
        int choice = 0;

        while (choice != 4) {
            showMenu();
            choice = readMenuChoice();

            switch (choice) {
                case 1:
                    trainModel();
                    break;
                case 2:
                    predictRisk();
                    break;
                case 3:
                    openTaskMenu();
                    break;
                case 4:
                    System.out.println("Program closed.");
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    private void showMenu() {
        System.out.println("\nStudent Burnout / Mental Health Risk Predictor");
        System.out.println("1. Train NaiveBayes Model");
        System.out.println("2. Predict Student Risk");
        System.out.println("3. Task Management");
        System.out.println("4. Exit");
        System.out.print("Enter your choice: ");
    }

    private int readMenuChoice() {
        try {
            return Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private void trainModel() {
        ModelTrainer trainer = new ModelTrainer();

        try {
            double accuracy = trainer.trainModel(ORIGINAL_DATASET_PATH, PROJECT_DATASET_PATH, MODEL_PATH, ARFF_PATH);
            System.out.println("Model trained successfully.");
            trainer.showSelectedFeatures();
            System.out.println("Accuracy: " + String.format("%.2f", accuracy) + "%");
            System.out.println("Project dataset created in " + PROJECT_DATASET_PATH);
        } catch (IOException e) {
            System.out.println("Training failed: " + e.getMessage());
        } catch (ProjectFileException e) {
            System.out.println("Training failed: " + e.getMessage());
        } catch (ModelLoadException e) {
            System.out.println("Training failed: " + e.getMessage());
        }
    }

    private void predictRisk() {
        if (!isModelReady()) {
            System.out.println("Model not found. Please train the model first.");
            return;
        }

        try {
            StudentData studentData = takeStudentInput();
            studentTaskManager.setCurrentStudent(studentData.getName(), studentData.getRollNumber());

            Task[] currentTasks = studentTaskManager.takeTasksForPrediction(studentData.getName(),
                    studentData.getRollNumber());
            studentTaskManager.updateTaskSummary(studentData, currentTasks);

            ModelPredictor predictor = new ModelPredictor(MODEL_PATH, ARFF_PATH);
            PredictionResult result = predictor.predict(studentData);
            result.setTaskSummary(studentData.getPendingTaskCount(), studentData.getTotalPendingHours(),
                    studentData.getAverageTaskDifficulty());

            System.out.println(result.toDisplayString());
            fileManager.saveStudentData(studentData, STUDENT_INPUT_FILE);
            fileManager.savePredictionResult(studentData, result, PREDICTION_FILE);
            System.out.println("Student data, task data, and prediction saved in files.");
        } catch (IOException e) {
            System.out.println("File Error: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Prediction Error: " + e.getMessage());
        }
    }

    private StudentData takeStudentInput() {
        System.out.println("\nEnter Student Details");

        String studentName = readRequiredText("Enter student name: ", "Name");
        String rollNumber = readRequiredText("Enter roll number: ", "Roll number");

        System.out.println("\nStudent Questionnaire");
        System.out.println("Please answer each question using a whole number from 1 to 10.");

        int[] answers = new int[QUESTION_NAMES.length];
        for (int questionIndex = 0; questionIndex < QUESTION_NAMES.length; questionIndex++) {
            answers[questionIndex] = readPredictionAnswer(questionIndex, 1, 10);
        }

        return new StudentData(studentName, rollNumber, answers[0], answers[1], answers[2], answers[3], answers[4],
                answers[5], answers[6], answers[7]);
    }

    private int readPredictionAnswer(int questionIndex, int minimumValue, int maximumValue) {
        showPredictionQuestionHelp(QUESTION_NAMES[questionIndex], QUESTION_EXPLANATIONS[questionIndex],
                QUESTION_VALUE_GUIDES[questionIndex], minimumValue, maximumValue);

        return readValidatedNumber("Enter value: ", QUESTION_NAMES[questionIndex], minimumValue, maximumValue);
    }

    private void showPredictionQuestionHelp(String questionName, String explanation, String valueGuide, int minimumValue,
            int maximumValue) {
        System.out.println();
        System.out.println(questionName + ":");
        System.out.println(explanation);
        System.out.println("Enter a whole number from " + minimumValue + " to " + maximumValue + ".");
        System.out.println(valueGuide);
    }

    private void openTaskMenu() {
        if (!studentTaskManager.hasCurrentStudentSelected()) {
            studentTaskManager.selectCurrentStudentForTasks();
        }

        int choice = 0;

        while (choice != 8) {
            showTaskMenu();
            choice = readMenuChoice();

            switch (choice) {
                case 1:
                    studentTaskManager.selectCurrentStudentForTasks();
                    break;
                case 2:
                    taskOperations.addTask();
                    break;
                case 3:
                    taskOperations.viewTasks();
                    break;
                case 4:
                    taskOperations.searchTasks();
                    break;
                case 5:
                    taskOperations.showPendingTaskSummary();
                    break;
                case 6:
                    taskOperations.markTaskAsCompleted();
                    break;
                case 7:
                    taskOperations.recalculateRiskForCurrentStudent();
                    break;
                case 8:
                    System.out.println("Returning to main menu.");
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    private void showTaskMenu() {
        System.out.println("\nTask Management");
        if (studentTaskManager.hasCurrentStudentSelected()) {
            System.out.println("Current Student: " + studentTaskManager.getCurrentStudentName() + " ("
                    + studentTaskManager.getCurrentStudentRollNumber() + ")");
        } else {
            System.out.println("Current Student: Not selected");
        }
        System.out.println("1. Select Current Student");
        System.out.println("2. Add Task");
        System.out.println("3. View Current Student Tasks");
        System.out.println("4. Search Tasks");
        System.out.println("5. Pending Task Summary");
        System.out.println("6. Mark Task As Completed");
        System.out.println("7. Recalculate Risk For Current Student");
        System.out.println("8. Back");
        System.out.print("Enter your choice: ");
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

    private int readValidatedNumber(String message, String fieldName, int minimumValue, int maximumValue) {
        while (true) {
            System.out.print(message);
            String input = scanner.nextLine();

            try {
                int value = Integer.parseInt(input);
                if (isIntInRange(value, minimumValue, maximumValue)) {
                    return value;
                }
                System.out.println(fieldName + " must be between " + minimumValue + " and " + maximumValue + ".");
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid integer number.");
            }
        }
    }

    private boolean hasText(String text) {
        return text != null && text.trim().length() > 0;
    }

    private boolean isIntInRange(int value, int minimumValue, int maximumValue) {
        return value >= minimumValue && value <= maximumValue;
    }

    private boolean isModelReady() {
        return new File(MODEL_PATH).exists() && new File(ARFF_PATH).exists();
    }

    public static void main(String[] args) {
        MainApp app = new MainApp();
        app.start();
    }
}
