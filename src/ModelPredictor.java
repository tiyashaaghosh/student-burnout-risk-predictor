import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import weka.classifiers.Classifier;
import weka.core.DenseInstance;
import weka.core.Instance;
import weka.core.Instances;
import weka.core.SerializationHelper;

public class ModelPredictor {
    private Classifier classifier;
    private Instances header;

    public ModelPredictor(String modelPath, String arffPath) throws Exception {
        File modelFile = new File(modelPath);
        File arffFile = new File(arffPath);

        if (!modelFile.exists() || !arffFile.exists()) {
            throw new Exception("Train the model first.");
        }

        classifier = (Classifier) SerializationHelper.read(modelPath);

        try (BufferedReader reader = new BufferedReader(new FileReader(arffFile))) {
            Instances data = new Instances(reader);
            data.setClassIndex(data.numAttributes() - 1);
            header = new Instances(data, 0);
        }
    }

    public PredictionResult predict(StudentData studentData) throws Exception {
        Instance instance = new DenseInstance(header.numAttributes());
        instance.setDataset(header);

        double[] values = studentData.getModelInputValues();
        for (int i = 0; i < values.length; i++) {
            instance.setValue(i, values[i]);
        }

        instance.setMissing(header.classIndex());

        double predictionValue = classifier.classifyInstance(instance);
        String classValue = header.classAttribute().value((int) predictionValue);
        String riskLabel = convertToRiskLabel(classValue);

        return new PredictionResult(studentData.getName(), studentData.getRollNumber(), riskLabel, classValue);
    }

    private String convertToRiskLabel(String classValue) {
        if ("0".equals(classValue)) {
            return "LOW";
        }

        if ("1".equals(classValue)) {
            return "MODERATE";
        }

        return "HIGH";
    }
}
