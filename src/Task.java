import java.lang.*;
import java.io.*;
import java.util.*;

public class Task {
    private String studentName;
    private String studentRollNumber;
    private String taskTitle;
    private int taskDifficulty;
    private double estimatedHours;
    private int dueInDays;
    private boolean isCompleted;

    public Task(String studentName, String studentRollNumber, String taskTitle, int taskDifficulty, double estimatedHours,
            int dueInDays, boolean isCompleted) {
        this.studentName = studentName;
        this.studentRollNumber = studentRollNumber;
        this.taskTitle = taskTitle;
        this.taskDifficulty = taskDifficulty;
        this.estimatedHours = estimatedHours;
        this.dueInDays = dueInDays;
        this.isCompleted = isCompleted;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getStudentRollNumber() {
        return studentRollNumber;
    }

    public String getTaskTitle() {
        return taskTitle;
    }

    public int getTaskDifficulty() {
        return taskDifficulty;
    }

    public double getEstimatedHours() {
        return estimatedHours;
    }

    public int getDueInDays() {
        return dueInDays;
    }

    public boolean isCompleted() {
        return isCompleted;
    }

    public void setCompleted(boolean completed) {
        isCompleted = completed;
    }

    public String getCompletedText() {
        if (isCompleted) {
            return "Yes";
        } else {
            return "No";
        }
    }

    public boolean belongsToStudent(String studentName, String studentRollNumber) {
        if (studentRollNumber != null && studentRollNumber.trim().length() > 0) {
            return this.studentRollNumber.equalsIgnoreCase(studentRollNumber.trim());
        } else {
            return this.studentName.equalsIgnoreCase(studentName.trim());
        }
    }

    public boolean matchesSearch(String searchText) {
        String text = searchText.toLowerCase();

        if (studentName.toLowerCase().contains(text)) {
            return true;
        }

        if (studentRollNumber.toLowerCase().contains(text)) {
            return true;
        }

        if (taskTitle.toLowerCase().contains(text)) {
            return true;
        }

        return false;
    }

    public String toCsvRow() {
        return cleanText(studentName) + "," + cleanText(studentRollNumber) + "," + cleanText(taskTitle) + "," + taskDifficulty
                + "," + estimatedHours + "," + dueInDays + "," + getCompletedText();
    }

    public String toDisplayString(int number) {
        StringBuilder builder = new StringBuilder();
        builder.append("\nTask ").append(number).append("\n");
        builder.append("Title          : ").append(taskTitle).append("\n");
        builder.append("Difficulty     : ").append(taskDifficulty).append("\n");
        builder.append("Estimated Hours: ").append(estimatedHours).append("\n");
        builder.append("Due In Days    : ").append(dueInDays).append("\n");
        builder.append("Completed      : ").append(getCompletedText()).append("\n");
        return builder.toString();
    }

    public static Task fromCsvLine(String line) {
        String[] parts = line.split(",", -1);

        if (parts.length < 7) {
            return null;
        }

        try {
            String studentName = parts[0];
            String studentRollNumber = parts[1];
            String taskTitle = parts[2];
            int taskDifficulty = Integer.parseInt(parts[3]);
            double estimatedHours = Double.parseDouble(parts[4]);
            int dueInDays = Integer.parseInt(parts[5]);
            boolean isCompleted = false;

            if (parts[6].equalsIgnoreCase("yes") || parts[6].equalsIgnoreCase("true")) {
                isCompleted = true;
            }

            return new Task(studentName, studentRollNumber, taskTitle, taskDifficulty, estimatedHours, dueInDays,
                    isCompleted);
        } catch (Exception e) {
            return null;
        }
    }

    private String cleanText(String text) {
        return text.replace(",", " ").trim();
    }
}
