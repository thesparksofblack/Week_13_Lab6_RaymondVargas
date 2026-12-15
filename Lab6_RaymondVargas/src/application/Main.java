package application;

import java.util.Hashtable;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.TextArea;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

public class Main extends Application {

    private static final int MAX_RUNS = 5;

    private final LottoDrawService drawService = new LottoDrawService();
    private final LottoResultRepository repository = new LottoResultRepository();

    @Override
    public void start(Stage primaryStage) {
        Label titleLabel = new Label("Quick Pick Lotto:");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 18));

        Spinner<Integer> minSpinner = new Spinner<>(0, 100, 1);
        minSpinner.setEditable(true);

        Spinner<Integer> maxSpinner = new Spinner<>(0, 100, 42);
        maxSpinner.setEditable(true);

        Spinner<Integer> qtySpinner = new Spinner<>(1, 100, 6);
        qtySpinner.setEditable(true);

        GridPane inputGrid = new GridPane();
        inputGrid.setAlignment(Pos.CENTER);
        inputGrid.setHgap(12);
        inputGrid.setVgap(10);
        inputGrid.add(new Label("Minimum number:"), 0, 0);
        inputGrid.add(minSpinner, 1, 0);
        inputGrid.add(new Label("Maximum number:"), 0, 1);
        inputGrid.add(maxSpinner, 1, 1);
        inputGrid.add(new Label("Quantity of balls:"), 0, 2);
        inputGrid.add(qtySpinner, 1, 2);

        Button generateBtn = new Button("Generate Lotto Numbers");
        generateBtn.setFont(Font.font("System", FontWeight.BOLD, 13));

        Label resultHeader = new Label("Your lotto numbers are:");
        resultHeader.setFont(Font.font("System", FontWeight.BOLD, 14));

        TextArea outputArea = new TextArea();
        outputArea.setEditable(false);
        outputArea.setPrefRowCount(7);

        generateBtn.setOnAction(e -> {
            int min = minSpinner.getValue();
            int max = maxSpinner.getValue();
            int qty = qtySpinner.getValue();

            String validationError = drawService.validateInputs(min, max, qty);
            if (validationError != null) {
                showError(validationError);
                return;
            }

            generateBtn.setDisable(true);
            outputArea.clear();

            Thread coordinator = new Thread(() -> {
                Hashtable<Integer, String> runHistory = new Hashtable<>();
                Thread[] workers = new Thread[MAX_RUNS];

                for (int run = 1; run <= MAX_RUNS; run++) {
                    final int currentRun = run;
                    workers[run - 1] = new Thread(() -> {
                        String formattedNumbers = drawService.generateSortedRun(min, max, qty);
                        runHistory.put(currentRun, formattedNumbers);
                        repository.saveRun(currentRun, min, max, qty, formattedNumbers);
                    }, "LottoRun-" + currentRun);
                    workers[run - 1].start();
                }

                for (Thread worker : workers) {
                    try {
                        worker.join();
                    } catch (InterruptedException ex) {
                        Thread.currentThread().interrupt();
                    }
                }

                StringBuilder sb = new StringBuilder();
                for (int run = 1; run <= MAX_RUNS; run++) {
                    String line = runHistory.get(run);
                    if (line != null) {
                        sb.append("Run ").append(run).append(": ").append(line).append("\n");
                    }
                }
                String lastRunNumbers = runHistory.get(MAX_RUNS);
                if (lastRunNumbers != null) {
                    sb.append(lastRunNumbers);
                }

                Platform.runLater(() -> {
                    outputArea.setText(sb.toString());
                    generateBtn.setDisable(false);
                });
            }, "LottoCoordinator");

            coordinator.setDaemon(true);
            coordinator.start();
        });

        VBox root = new VBox(14, titleLabel, inputGrid, generateBtn, resultHeader, outputArea);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(20));

        Scene scene = new Scene(root, 440, 380);
        primaryStage.setTitle("Quick Pick Lotto");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void showError(String message) {
        Alert alert = new Alert(AlertType.ERROR);
        alert.setTitle("Invalid Input");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}