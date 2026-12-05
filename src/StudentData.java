import java.util.Date;

public class StudentData extends BaseStudent {
    private int anxietyLevel;
    private int selfEsteem;
    private int depression;
    private int sleepQuality;
    private int academicPerformance;
    private int studyLoad;
    private int socialSupport;
    private int peerPressure;
    private int pendingTaskCount;
    private double totalPendingHours;
    private double averageTaskDifficulty;
    private Date entryDate;

    public StudentData(String studentName, String rollNumber, int anxietyLevel, int selfEsteem, int depression,
            int sleepQuality, int academicPerformance, int studyLoad, int socialSupport, int peerPressure) {
        super(studentName, rollNumber);
        this.anxietyLevel = anxietyLevel;
        this.selfEsteem = selfEsteem;
        this.depression = depression;
        this.sleepQuality = sleepQuality;
        this.academicPerformance = academicPerformance;
        this.studyLoad = studyLoad;
        this.socialSupport = socialSupport;
        this.peerPressure = peerPressure;
        this.pendingTaskCount = 0;
        this.totalPendingHours = 0;
        this.averageTaskDifficulty = 0;
        this.entryDate = new Date();
    }

    public int getAnxietyLevel() {
        return anxietyLevel;
    }

    public int getSelfEsteem() {
        return selfEsteem;
    }

    public int getDepression() {
        return depression;
    }

    public int getSleepQuality() {
        return sleepQuality;
    }

    public int getAcademicPerformance() {
        return academicPerformance;
    }

    public int getStudyLoad() {
        return studyLoad;
    }

    public int getSocialSupport() {
        return socialSupport;
    }

    public int getPeerPressure() {
        return peerPressure;
    }

    public int getPendingTaskCount() {
        return pendingTaskCount;
    }

    public double getTotalPendingHours() {
        return totalPendingHours;
    }

    public double getAverageTaskDifficulty() {
        return averageTaskDifficulty;
    }

    public Date getEntryDate() {
        return entryDate;
    }

    public double[] getModelInputValues() {
        return new double[] {
                anxietyLevel,
                selfEsteem,
                depression,
                sleepQuality,
                academicPerformance,
                studyLoad,
                socialSupport,
                peerPressure,
                pendingTaskCount,
                totalPendingHours,
                averageTaskDifficulty
        };
    }

    public void setTaskSummary(int pendingTaskCount, double totalPendingHours, double averageTaskDifficulty) {
        this.pendingTaskCount = pendingTaskCount;
        this.totalPendingHours = totalPendingHours;
        this.averageTaskDifficulty = averageTaskDifficulty;
    }

    public String toInputLine() {
        StringBuilder builder = new StringBuilder();
        builder.append("Date: ").append(entryDate).append("\n");
        builder.append("Name: ").append(getName()).append("\n");
        builder.append("Roll Number: ").append(getRollNumber()).append("\n");
        builder.append("Anxiety Level: ").append(anxietyLevel).append("\n");
        builder.append("Self Esteem: ").append(selfEsteem).append("\n");
        builder.append("Depression: ").append(depression).append("\n");
        builder.append("Sleep Quality: ").append(sleepQuality).append("\n");
        builder.append("Academic Performance: ").append(academicPerformance).append("\n");
        builder.append("Study Load: ").append(studyLoad).append("\n");
        builder.append("Social Support: ").append(socialSupport).append("\n");
        builder.append("Peer Pressure: ").append(peerPressure).append("\n");
        builder.append("Pending Task Count: ").append(pendingTaskCount).append("\n");
        builder.append("Total Pending Hours: ").append(totalPendingHours).append("\n");
        builder.append("Average Task Difficulty: ").append(averageTaskDifficulty).append("\n");
        return builder.toString();
    }

    public String toCsvValues() {
        return getName() + "," + getRollNumber() + "," + anxietyLevel + "," + selfEsteem + "," + depression + ","
                + sleepQuality + "," + academicPerformance + "," + studyLoad + "," + socialSupport + ","
                + peerPressure + "," + pendingTaskCount + "," + totalPendingHours + "," + averageTaskDifficulty;
    }
}
