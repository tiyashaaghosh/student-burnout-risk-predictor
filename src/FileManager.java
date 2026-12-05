import java.lang.*;
import java.io.*;

public class FileManager {
    private static final String RECORD_SEPARATOR = "------------------------------";
    private static final String PREDICTION_HEADER =
            "date,name,roll_number,anxiety_level,self_esteem,depression,sleep_quality,academic_performance,study_load,social_support,peer_pressure,pending_task_count,total_pending_hours,average_task_difficulty,class_value,risk_label";
    private static final String TASK_HEADER =
            "student_name,roll_number,task_title,task_difficulty,estimated_hours,due_in_days,is_completed";

    public void saveStudentData(StudentData studentData, String filePath) throws IOException {
        File file = new File(filePath);
        ensureParentFolder(file);

        FileWriter writer = new FileWriter(file, true);
        writer.write(studentData.toInputLine());
        writer.write(RECORD_SEPARATOR);
        writer.write("\n");
        writer.close();
    }

    public void savePredictionResult(StudentData studentData, PredictionResult result, String filePath) throws IOException {
        File file = new File(filePath);
        ensureParentFolder(file);

        boolean writeHeader = !file.exists() || file.length() == 0;
        FileWriter writer = new FileWriter(file, true);

        if (writeHeader) {
            writer.write(PREDICTION_HEADER);
            writer.write("\n");
        }

        writer.write(result.toCsvRow(studentData));
        writer.write("\n");
        writer.close();
    }

    public void saveTask(Task task, String filePath) throws IOException {
        File file = new File(filePath);
        ensureParentFolder(file);

        boolean writeHeader = !file.exists() || file.length() == 0;
        FileWriter writer = new FileWriter(file, true);

        if (writeHeader) {
            writer.write(TASK_HEADER);
            writer.write("\n");
        }

        writer.write(task.toCsvRow());
        writer.write("\n");
        writer.close();
    }

    public void saveTaskForStudent(Task task, String studentTaskFilePath) throws IOException {
        saveTask(task, studentTaskFilePath);
    }

    public BaseStudent findStudentByName(String studentName, String studentInputFilePath,
            String studentTaskFolderPath, String legacyTaskFilePath) throws IOException {
        return findStudent(studentName, true, studentInputFilePath, studentTaskFolderPath, legacyTaskFilePath);
    }

    public BaseStudent findStudentByRollNumber(String rollNumber, String studentInputFilePath,
            String studentTaskFolderPath, String legacyTaskFilePath) throws IOException {
        return findStudent(rollNumber, false, studentInputFilePath, studentTaskFolderPath, legacyTaskFilePath);
    }

    public String getStudentTaskFilePath(String studentName, String rollNumber, String studentTaskFolderPath) {
        String fileName = rollNumber.trim() + "_" + studentName.trim() + "_Task.csv";
        File studentTaskFile = new File(studentTaskFolderPath, fileName);

        String oldFileName = studentName.trim().replace(" ", "_") + "_Tasks.csv";
        File oldStudentTaskFile = new File(studentTaskFolderPath, oldFileName);

        if (!studentTaskFile.exists() && oldStudentTaskFile.exists()) {
            oldStudentTaskFile.renameTo(studentTaskFile);
        }

        return studentTaskFile.getPath();
    }

    public void createStudentTaskFileIfMissing(String studentTaskFilePath) throws IOException {
        File file = new File(studentTaskFilePath);
        ensureParentFolder(file);

        if (!file.exists() || file.length() == 0) {
            FileWriter writer = new FileWriter(file);
            writer.write(TASK_HEADER);
            writer.write("\n");
            writer.close();
        }
    }

    public void importLegacyTasksForStudentIfNeeded(String studentName, String rollNumber, String studentTaskFilePath,
            String legacyTaskFilePath) throws IOException {
        Task[] studentTasks = loadTasksFromStudentFile(studentTaskFilePath);

        if (studentTasks.length > 0) {
            return;
        }

        Task[] legacyTasks = loadTasksForStudent(studentName, rollNumber, legacyTaskFilePath);

        if (legacyTasks.length > 0) {
            saveTasksForStudent(legacyTasks, studentTaskFilePath);
        }
    }

    public Task[] loadTasksForStudent(String studentName, String rollNumber, String filePath) throws IOException {
        Task[] allTasks = loadAllTasks(filePath);
        int studentTaskCount = 0;

        for (int taskIndex = 0; taskIndex < allTasks.length; taskIndex++) {
            if (allTasks[taskIndex].belongsToStudent(studentName, rollNumber)) {
                studentTaskCount++;
            }
        }

        Task[] studentTasks = new Task[studentTaskCount];
        int studentTaskIndex = 0;

        for (int taskIndex = 0; taskIndex < allTasks.length; taskIndex++) {
            if (allTasks[taskIndex].belongsToStudent(studentName, rollNumber)) {
                studentTasks[studentTaskIndex] = allTasks[taskIndex];
                studentTaskIndex++;
            }
        }

        return studentTasks;
    }

    public Task[] loadTasksFromStudentFile(String studentTaskFilePath) throws IOException {
        return loadAllTasks(studentTaskFilePath);
    }

    public void saveTasksForStudent(Task[] taskList, String studentTaskFilePath) throws IOException {
        rewriteTaskFile(taskList, studentTaskFilePath);
    }

    public Task[] searchTasks(String searchText, String filePath) throws IOException {
        Task[] allTasks = loadAllTasks(filePath);
        int matchingTaskCount = 0;

        for (int taskIndex = 0; taskIndex < allTasks.length; taskIndex++) {
            if (allTasks[taskIndex].matchesSearch(searchText)) {
                matchingTaskCount++;
            }
        }

        Task[] matchingTasks = new Task[matchingTaskCount];
        int matchingTaskIndex = 0;

        for (int taskIndex = 0; taskIndex < allTasks.length; taskIndex++) {
            if (allTasks[taskIndex].matchesSearch(searchText)) {
                matchingTasks[matchingTaskIndex] = allTasks[taskIndex];
                matchingTaskIndex++;
            }
        }

        return matchingTasks;
    }

    public Task[] searchTasksInStudentFiles(String searchText, String studentTaskFolderPath) throws IOException {
        File folder = new File(studentTaskFolderPath);

        if (!folder.exists() || !folder.isDirectory()) {
            return new Task[0];
        }

        File[] fileList = folder.listFiles();

        if (fileList == null) {
            return new Task[0];
        }

        int matchingTaskCount = 0;

        for (int fileIndex = 0; fileIndex < fileList.length; fileIndex++) {
            if (fileList[fileIndex].isFile() && fileList[fileIndex].getName().toLowerCase().endsWith(".csv")) {
                Task[] taskList = loadAllTasks(fileList[fileIndex].getPath());

                for (int taskIndex = 0; taskIndex < taskList.length; taskIndex++) {
                    if (taskList[taskIndex].matchesSearch(searchText)) {
                        matchingTaskCount++;
                    }
                }
            }
        }

        Task[] matchingTasks = new Task[matchingTaskCount];
        int matchingTaskIndex = 0;

        for (int fileIndex = 0; fileIndex < fileList.length; fileIndex++) {
            if (fileList[fileIndex].isFile() && fileList[fileIndex].getName().toLowerCase().endsWith(".csv")) {
                Task[] taskList = loadAllTasks(fileList[fileIndex].getPath());

                for (int taskIndex = 0; taskIndex < taskList.length; taskIndex++) {
                    if (taskList[taskIndex].matchesSearch(searchText)) {
                        matchingTasks[matchingTaskIndex] = taskList[taskIndex];
                        matchingTaskIndex++;
                    }
                }
            }
        }

        return matchingTasks;
    }

    public int markTaskAsCompletedForStudent(int taskNumber, String studentTaskFilePath) throws IOException {
        Task[] taskList = loadTasksFromStudentFile(studentTaskFilePath);

        if (taskNumber < 1 || taskNumber > taskList.length) {
            return -1;
        }

        if (taskList[taskNumber - 1].isCompleted()) {
            return 0;
        }

        taskList[taskNumber - 1].setCompleted(true);
        saveTasksForStudent(taskList, studentTaskFilePath);
        return 1;
    }

    public StudentData loadLatestStudentData(String studentName, String rollNumber, String filePath) throws IOException {
        File file = new File(filePath);

        if (!file.exists()) {
            return null;
        }

        StudentData latestStudentData = null;
        String savedName = "";
        String savedRollNumber = "";
        int anxietyLevel = 0;
        int selfEsteem = 0;
        int depression = 0;
        int sleepQuality = 0;
        int academicPerformance = 0;
        int studyLoad = 0;
        int socialSupport = 0;
        int peerPressure = 0;

        try {
            BufferedReader reader = new BufferedReader(new FileReader(file));
            String line;

            while ((line = reader.readLine()) != null) {
                if (line.startsWith("Name: ")) {
                    savedName = line.substring(6).trim();
                } else if (line.startsWith("Roll Number: ")) {
                    savedRollNumber = line.substring(13).trim();
                } else if (line.startsWith("Anxiety Level: ")) {
                    anxietyLevel = Integer.parseInt(line.substring(15).trim());
                } else if (line.startsWith("Self Esteem: ")) {
                    selfEsteem = Integer.parseInt(line.substring(13).trim());
                } else if (line.startsWith("Depression: ")) {
                    depression = Integer.parseInt(line.substring(12).trim());
                } else if (line.startsWith("Sleep Quality: ")) {
                    sleepQuality = Integer.parseInt(line.substring(15).trim());
                } else if (line.startsWith("Academic Performance: ")) {
                    academicPerformance = Integer.parseInt(line.substring(22).trim());
                } else if (line.startsWith("Study Load: ")) {
                    studyLoad = Integer.parseInt(line.substring(12).trim());
                } else if (line.startsWith("Social Support: ")) {
                    socialSupport = Integer.parseInt(line.substring(16).trim());
                } else if (line.startsWith("Peer Pressure: ")) {
                    peerPressure = Integer.parseInt(line.substring(15).trim());
                } else if (line.equals(RECORD_SEPARATOR)) {
                    if (savedName.equalsIgnoreCase(studentName.trim())
                            && savedRollNumber.equalsIgnoreCase(rollNumber.trim())) {
                        latestStudentData = new StudentData(savedName, savedRollNumber, anxietyLevel, selfEsteem,
                                depression, sleepQuality, academicPerformance, studyLoad, socialSupport, peerPressure);
                    }

                    savedName = "";
                    savedRollNumber = "";
                    anxietyLevel = 0;
                    selfEsteem = 0;
                    depression = 0;
                    sleepQuality = 0;
                    academicPerformance = 0;
                    studyLoad = 0;
                    socialSupport = 0;
                    peerPressure = 0;
                }
            }

            reader.close();
        } catch (NumberFormatException e) {
            throw new IOException("Saved questionnaire data is not valid.");
        }

        return latestStudentData;
    }

    private BaseStudent findStudent(String searchText, boolean searchByName, String studentInputFilePath,
            String studentTaskFolderPath, String legacyTaskFilePath) throws IOException {
        if (searchText == null || searchText.trim().length() == 0) {
            return null;
        }

        String searchValue = searchText.trim();
        String savedName = "";
        String savedRollNumber = "";
        BaseStudent matchedStudent = null;

        File studentInputFile = new File(studentInputFilePath);

        if (studentInputFile.exists()) {
            BufferedReader reader = new BufferedReader(new FileReader(studentInputFile));
            String line;

            while ((line = reader.readLine()) != null) {
                if (line.startsWith("Name: ")) {
                    savedName = line.substring(6).trim();
                } else if (line.startsWith("Roll Number: ")) {
                    savedRollNumber = line.substring(13).trim();
                } else if (line.equals(RECORD_SEPARATOR)) {
                    if (searchByName && savedName.equalsIgnoreCase(searchValue)) {
                        matchedStudent = new BaseStudent(savedName, savedRollNumber);
                    } else if (!searchByName && savedRollNumber.equalsIgnoreCase(searchValue)) {
                        matchedStudent = new BaseStudent(savedName, savedRollNumber);
                    }

                    savedName = "";
                    savedRollNumber = "";
                }
            }

            reader.close();
        }

        if (matchedStudent != null) {
            return matchedStudent;
        }

        File studentTaskFolder = new File(studentTaskFolderPath);

        if (studentTaskFolder.exists() && studentTaskFolder.isDirectory()) {
            File[] fileList = studentTaskFolder.listFiles();

            if (fileList != null) {
                for (int fileIndex = 0; fileIndex < fileList.length; fileIndex++) {
                    if (fileList[fileIndex].isFile() && fileList[fileIndex].getName().toLowerCase().endsWith(".csv")) {
                        Task[] taskList = loadAllTasks(fileList[fileIndex].getPath());

                        for (int taskIndex = 0; taskIndex < taskList.length; taskIndex++) {
                            if (searchByName && taskList[taskIndex].getStudentName().equalsIgnoreCase(searchValue)) {
                                return new BaseStudent(taskList[taskIndex].getStudentName(),
                                        taskList[taskIndex].getStudentRollNumber());
                            } else if (!searchByName
                                    && taskList[taskIndex].getStudentRollNumber().equalsIgnoreCase(searchValue)) {
                                return new BaseStudent(taskList[taskIndex].getStudentName(),
                                        taskList[taskIndex].getStudentRollNumber());
                            }
                        }
                    }
                }
            }
        }

        File legacyTaskFile = new File(legacyTaskFilePath);

        if (legacyTaskFile.exists()) {
            Task[] taskList = loadAllTasks(legacyTaskFilePath);

            for (int taskIndex = 0; taskIndex < taskList.length; taskIndex++) {
                if (searchByName && taskList[taskIndex].getStudentName().equalsIgnoreCase(searchValue)) {
                    return new BaseStudent(taskList[taskIndex].getStudentName(),
                            taskList[taskIndex].getStudentRollNumber());
                } else if (!searchByName && taskList[taskIndex].getStudentRollNumber().equalsIgnoreCase(searchValue)) {
                    return new BaseStudent(taskList[taskIndex].getStudentName(),
                            taskList[taskIndex].getStudentRollNumber());
                }
            }
        }

        return null;
    }

    private Task[] loadAllTasks(String filePath) throws IOException {
        File file = new File(filePath);

        if (!file.exists()) {
            return new Task[0];
        }

        int taskCount = 0;
        BufferedReader reader = new BufferedReader(new FileReader(file));
        String line = reader.readLine();

        while ((line = reader.readLine()) != null) {
            Task task = Task.fromCsvLine(line);

            if (task != null) {
                taskCount++;
            }
        }

        reader.close();

        Task[] tasks = new Task[taskCount];
        int taskIndex = 0;
        reader = new BufferedReader(new FileReader(file));
        reader.readLine();

        while ((line = reader.readLine()) != null) {
            Task task = Task.fromCsvLine(line);

            if (task != null) {
                tasks[taskIndex] = task;
                taskIndex++;
            }
        }

        reader.close();

        return tasks;
    }

    private void rewriteTaskFile(Task[] taskList, String filePath) throws IOException {
        File file = new File(filePath);
        ensureParentFolder(file);

        FileWriter writer = new FileWriter(file);
        writer.write(TASK_HEADER);
        writer.write("\n");

        for (int taskIndex = 0; taskIndex < taskList.length; taskIndex++) {
            writer.write(taskList[taskIndex].toCsvRow());
            writer.write("\n");
        }

        writer.close();
    }

    private void ensureParentFolder(File file) {
        File parentFolder = file.getParentFile();

        if (parentFolder != null && !parentFolder.exists()) {
            parentFolder.mkdirs();
        }
    }
}
