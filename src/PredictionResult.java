import java.lang.*;
import java.util.*;

public class PredictionResult {
    private String studentName;
    private String rollNumber;
    private String riskLabel;
    private String originalClassValue;
    private Date predictionDate;
    private int pendingTasks;
    private double totalPendingHours;
    private double averageTaskDifficulty;

    public PredictionResult(String studentName, String rollNumber, String riskLabel, String originalClassValue) {
        this.studentName = studentName;
        this.rollNumber = rollNumber;
        this.riskLabel = riskLabel;
        this.originalClassValue = originalClassValue;
        this.predictionDate = new Date();
        this.pendingTasks = 0;
        this.totalPendingHours = 0;
        this.averageTaskDifficulty = 0;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getRollNumber() {
        return rollNumber;
    }

    public String getRiskLabel() {
        return riskLabel;
    }

    public String getOriginalClassValue() {
        return originalClassValue;
    }

    public Date getPredictionDate() {
        return predictionDate;
    }

    public void setTaskSummary(int pendingTasks, double totalPendingHours, double averageTaskDifficulty) {
        this.pendingTasks = pendingTasks;
        this.totalPendingHours = totalPendingHours;
        this.averageTaskDifficulty = averageTaskDifficulty;
    }

    public String toDisplayString() {
        StringBuilder builder = new StringBuilder();
        builder.append("\nPrediction Result\n");
        builder.append("-----------------\n");
        builder.append("Student Name : ").append(studentName).append("\n");
        builder.append("Roll Number  : ").append(rollNumber).append("\n");
        builder.append("Predicted Risk Level : ").append(riskLabel).append("\n");
        builder.append("Date         : ").append(predictionDate).append("\n");
        builder.append("\nTask Summary\n");
        builder.append("------------\n");
        builder.append("Pending Tasks          : ").append(pendingTasks).append("\n");
        builder.append("Total Pending Hours    : ").append(totalPendingHours).append("\n");
        builder.append("Average Task Difficulty: ").append(averageTaskDifficulty).append("\n");
        return builder.toString();
    }

    public String toCsvRow(StudentData data) {
        return predictionDate + "," + data.toCsvValues() + "," + originalClassValue + "," + riskLabel;
    }
}
