import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Locale;
import java.util.Random;
import weka.classifiers.Classifier;
import weka.classifiers.Evaluation;
import weka.classifiers.bayes.NaiveBayes;
import weka.core.Instances;
import weka.core.SerializationHelper;
import weka.core.converters.ArffSaver;
import weka.core.converters.CSVLoader;
import weka.filters.Filter;
import weka.filters.unsupervised.attribute.NumericToNominal;

public class ModelTrainer {
    public double trainModel(String originalCsvPath, String projectCsvPath, String modelPath, String arffPath)
            throws IOException, ProjectFileException, ModelLoadException {
        prepareProjectDataset(originalCsvPath, projectCsvPath);

        File csvFile = new File(projectCsvPath);

        if (!csvFile.exists()) {
            throw new ProjectFileException("Dataset file not found.");
        }

        try {
            CSVLoader loader = new CSVLoader();
            loader.setSource(csvFile);
            Instances data = loader.getDataSet();

            NumericToNominal numericToNominal = new NumericToNominal();
            numericToNominal.setAttributeIndices("last");
            numericToNominal.setInputFormat(data);
            data = Filter.useFilter(data, numericToNominal);

            data.setClassIndex(data.numAttributes() - 1);

            Classifier classifier = new NaiveBayes();
            classifier.buildClassifier(data);

            Evaluation evaluation = new Evaluation(data);
            evaluation.crossValidateModel(classifier, data, 10, new Random(1));

            File modelFile = new File(modelPath);
            ensureParentFolder(modelFile);
            SerializationHelper.write(modelPath, classifier);

            File arffFile = new File(arffPath);
            ensureParentFolder(arffFile);
            ArffSaver saver = new ArffSaver();
            saver.setInstances(data);
            saver.setFile(arffFile);
            saver.writeBatch();

            return evaluation.pctCorrect();
        } catch (Exception e) {
            throw new ModelLoadException("Could not train model: " + e.getMessage());
        }
    }

    private void prepareProjectDataset(String originalCsvPath, String projectCsvPath)
            throws IOException, ProjectFileException {
        File inputFile = new File(originalCsvPath);
        if (!inputFile.exists()) {
            throw new ProjectFileException("Original dataset file not found.");
        }

        File outputFile = new File(projectCsvPath);
        ensureParentFolder(outputFile);

        try (BufferedReader reader = new BufferedReader(new FileReader(inputFile));
             FileWriter writer = new FileWriter(outputFile)) {
            reader.readLine();
            writer.write(
                    "anxiety_level,self_esteem,depression,sleep_quality,academic_performance,study_load,social_support,peer_pressure,pendingTaskCount,totalPendingHours,averageTaskDifficulty,stress_level\n");

            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");

                if (parts.length < 21) {
                    continue;
                }

                int anxietyLevel = scaleToTen(Integer.parseInt(parts[0]), 21);
                int selfEsteem = scaleToTen(Integer.parseInt(parts[1]), 30);
                int depression = scaleToTen(Integer.parseInt(parts[3]), 27);
                int sleepQuality = scaleToTen(Integer.parseInt(parts[6]), 5);
                int academicPerformance = scaleToTen(Integer.parseInt(parts[12]), 5);
                int studyLoad = scaleToTen(Integer.parseInt(parts[13]), 5);
                int socialSupport = scaleToTen(Integer.parseInt(parts[16]), 3);
                int peerPressure = scaleToTen(Integer.parseInt(parts[17]), 5);
                int pendingTaskCount = derivePendingTaskCount(studyLoad, peerPressure, academicPerformance);
                double averageTaskDifficulty = deriveAverageTaskDifficulty(studyLoad, anxietyLevel, depression,
                        pendingTaskCount);
                double totalPendingHours = deriveTotalPendingHours(pendingTaskCount, studyLoad, averageTaskDifficulty);
                String stressLevel = parts[20];

                writer.write(anxietyLevel + "," + selfEsteem + "," + depression + "," + sleepQuality + ","
                        + academicPerformance + "," + studyLoad + "," + socialSupport + "," + peerPressure + ","
                        + pendingTaskCount + "," + formatDouble(totalPendingHours) + ","
                        + formatDouble(averageTaskDifficulty) + "," + stressLevel + "\n");
            }
        }
    }

    private void ensureParentFolder(File file) {
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
    }

    private int scaleToTen(int value, int oldMax) {
        double scaledValue = ((double) value / (double) oldMax) * 9.0 + 1.0;
        int finalValue = (int) Math.round(scaledValue);

        if (finalValue < 1) {
            finalValue = 1;
        }

        if (finalValue > 10) {
            finalValue = 10;
        }

        return finalValue;
    }

    private int derivePendingTaskCount(int studyLoad, int peerPressure, int academicPerformance) {
        int pendingTaskCount = (studyLoad + peerPressure) / 4;
        return pendingTaskCount;
    }

    private double deriveAverageTaskDifficulty(int studyLoad, int anxietyLevel, int depression, int pendingTaskCount) {
        if (pendingTaskCount == 0) {
            return 0;
        }

        double averageTaskDifficulty = (studyLoad + anxietyLevel + depression) / 3.0;

        return roundOneDecimal(averageTaskDifficulty);
    }

    private double deriveTotalPendingHours(int pendingTaskCount, int studyLoad, double averageTaskDifficulty) {
        if (pendingTaskCount == 0) {
            return 0;
        }

        double totalPendingHours = pendingTaskCount * ((studyLoad / 2.0) + (averageTaskDifficulty / 3.0));
        return roundOneDecimal(totalPendingHours);
    }

    private double roundOneDecimal(double value) {
        return Math.round(value * 10.0) / 10.0;
    }

    private String formatDouble(double value) {
        return String.format(Locale.US, "%.1f", value);
    }

    public void showSelectedFeatures() {
        String[] featureNames = {
                "anxiety_level",
                "self_esteem",
                "depression",
                "sleep_quality",
                "academic_performance",
                "study_load",
                "social_support",
                "peer_pressure",
                "pendingTaskCount",
                "totalPendingHours",
                "averageTaskDifficulty"
        };

        System.out.println("Features used in model:");
        for (int i = 0; i < featureNames.length; i++) {
            System.out.println((i + 1) + ". " + featureNames[i]);
        }
        System.out.println("Target: stress_level");
        System.out.println("Class mapping: 0 = LOW, 1 = MODERATE, 2 = HIGH");
    }

    public static void main(String[] args) {
        ModelTrainer trainer = new ModelTrainer();

        try {
            double accuracy = trainer.trainModel("data/StressLevelDataset.csv", "data/project_training_dataset.csv",
                    "models/naive_bayes.model", "data/project_training_data.arff");

            System.out.println("Model training completed.");
            trainer.showSelectedFeatures();
            System.out.println("Accuracy: " + String.format("%.2f", accuracy) + "%");
            System.out.println("Prepared dataset saved in data/project_training_dataset.csv");
            System.out.println("Model saved in models/naive_bayes.model");
        } catch (IOException e) {
            System.out.println("Error while training model: " + e.getMessage());
        } catch (ProjectFileException e) {
            System.out.println("Error while training model: " + e.getMessage());
        } catch (ModelLoadException e) {
            System.out.println("Error while training model: " + e.getMessage());
        }
    }
}
