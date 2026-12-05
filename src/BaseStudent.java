public class BaseStudent {
    private String studentName;
    private String rollNumber;

    public BaseStudent(String studentName, String rollNumber) {
        this.studentName = studentName;
        this.rollNumber = rollNumber;
    }

    public String getName() {
        return studentName;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getRollNumber() {
        return rollNumber;
    }

    public void setRollNumber(String rollNumber) {
        this.rollNumber = rollNumber;
    }

    public String getBasicDetails() {
        return studentName + " (" + rollNumber + ")";
    }
}
