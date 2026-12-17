package hu.szatomi.programmes;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.text.Collator;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

public class ProgrammesGUI extends Application {

    private static final String PARTIES = "Pártok";
    private static final String PROGRAMMES = "Programok";

    private final List<Promise> promises = new ArrayList<>();
    private final ComboBox<String> modeBox = new ComboBox<>();
    private final ListView<String> leftList = new ListView<>();
    private final ListView<String> rightList = new ListView<>();
    private Stage stage;

    @Override
    public void start(Stage stage) {
        this.stage = stage;

        MenuItem openItem = new MenuItem("Megnyitás");
        openItem.setId("openItem");
        openItem.setAccelerator(new KeyCodeCombination(KeyCode.O, KeyCombination.CONTROL_DOWN));
        openItem.setOnAction(event -> chooseFile());
        MenuItem exitItem = new MenuItem("Kilépés");
        exitItem.setId("exitItem");
        exitItem.setOnAction(event -> stage.close());
        Menu fileMenu = new Menu("Fájl", null, openItem, exitItem);

        MenuItem aboutItem = new MenuItem("Névjegy");
        aboutItem.setId("aboutItem");
        aboutItem.setOnAction(event -> showAbout());
        Menu helpMenu = new Menu("Súgó", null, aboutItem);

        MenuBar menuBar = new MenuBar(fileMenu, helpMenu);

        modeBox.setId("modeBox");
        modeBox.setItems(FXCollections.observableArrayList(PARTIES, PROGRAMMES));
        modeBox.setValue(PARTIES);
        modeBox.valueProperty().addListener((observable, oldValue, selected) -> fillLeftList());

        HBox modeRow = new HBox(10, new Label("Megjelenítés:"), modeBox);
        modeRow.setAlignment(Pos.CENTER_LEFT);
        modeRow.setPadding(new Insets(10, 10, 0, 10));

        leftList.setId("leftList");
        leftList.setPrefSize(200, 300);
        leftList.setMinWidth(200);
        leftList.setMaxWidth(200);
        rightList.setId("rightList");
        rightList.setPrefSize(400, 300);
        leftList.getSelectionModel().selectedItemProperty()
                .addListener((observable, oldValue, selected) -> fillRightList(selected));

        HBox listBox = new HBox(10, leftList, rightList);
        listBox.setPadding(new Insets(10));
        HBox.setHgrow(rightList, Priority.ALWAYS);

        VBox root = new VBox(menuBar, modeRow, listBox);
        VBox.setVgrow(listBox, Priority.ALWAYS);

        stage.setTitle("Programok");
        stage.setScene(new Scene(root));
        stage.show();
    }

    void chooseFile() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Megnyitás");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV fájlok", "*.csv"));
        File file = chooser.showOpenDialog(stage);
        if (file != null) {
            loadFile(file);
        }
    }

    void loadFile(File file) {
        try {
            List<String> lines = Files.readAllLines(file.toPath(), StandardCharsets.UTF_8);
            List<Promise> loaded = new ArrayList<>();
            for (String line : lines.subList(1, lines.size())) {
                if (!line.replace(",", "").isBlank()) {
                    loaded.add(Promise.fromLine(line));
                }
            }
            promises.clear();
            promises.addAll(loaded);
            fillLeftList();
        } catch (IOException | RuntimeException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Hiba");
            alert.setHeaderText(null);
            alert.setContentText("A fájl nem olvasható be: " + file.getName());
            alert.showAndWait();
        }
    }

    private void fillLeftList() {
        rightList.getItems().clear();
        List<String> names;
        if (PARTIES.equals(modeBox.getValue())) {
            names = promises.stream().map(Promise::partyName).distinct().toList();
        } else {
            Collator collator = Collator.getInstance(Locale.forLanguageTag("hu"));
            names = promises.stream().map(Promise::programmeTitle).distinct().sorted(collator).toList();
        }
        leftList.setItems(FXCollections.observableArrayList(names));
    }

    private void fillRightList(String selected) {
        if (selected == null) {
            rightList.getItems().clear();
            return;
        }
        List<String> names;
        if (PARTIES.equals(modeBox.getValue())) {
            names = promises.stream()
                    .filter(promise -> promise.partyName().equals(selected))
                    .map(Promise::programmeTitle)
                    .distinct()
                    .toList();
        } else {
            names = promises.stream()
                    .filter(promise -> promise.programmeTitle().equals(selected))
                    .map(Promise::promiseTitle)
                    .toList();
        }
        rightList.setItems(FXCollections.observableArrayList(names));
    }

    private void showAbout() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Névjegy");
        alert.setHeaderText(null);
        alert.setContentText("Programok - pártok programjai és vállalásai\nSzatomi, 13/A");
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
