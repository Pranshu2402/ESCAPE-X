package com.escapex;

import java.net.URL;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class RoomController {

    @FXML private Label roomCounter;
    @FXML private Label roomNumber;
    @FXML private Label roomTitle;
    @FXML private Label roomDescription;
    @FXML private Label objectiveText;
    @FXML private Label visualCaption;
    @FXML private Label clueStatus;
    @FXML private Button nextRoomButton;

    @FXML private ImageView roomImage;
    @FXML private StackPane roomVisual;

    private Stage stage;
    private int currentRoom = 0;
    private final boolean[] cluesDiscovered = new boolean[5];

    private static final String ACCENT = "#00d9ff";

    private final RoomData[] rooms = {
        new RoomData("THE ABANDONED MANSION", "A forgotten mansion hides secrets behind every door.", "Explore the mansion and discover the truth behind its abandonment.", "Every shadow tells a story.", "A brass key is hidden in the old desk. The painting conceals the year 1842.", "Start with the desk and the painting; both hold clues to the exit.", "/images/mansion-room.png", "#101c2b"),
        new RoomData("THE MYSTERY LIBRARY", "An ancient library filled with forgotten knowledge and hidden passages.", "Search the bookshelves and uncover the secret passage.", "Some stories should never be opened.", "A loose book marks the location of a hidden passage.", "Look for a book that does not match the others.", "/images/library.jpg", "#302016"),
        new RoomData("THE SECRET LABORATORY", "A mysterious laboratory contains the remains of a secret experiment.", "Investigate the equipment and uncover the laboratory's secret.", "The experiment was never completed.", "The experiment log reveals what happened in the laboratory.", "Check the lab notes before inspecting the equipment.", "/images/laboratory.jpg", "#071d32"),
        new RoomData("THE FORGOTTEN PRISON", "An abandoned prison holds the secrets of those who disappeared.", "Explore the cells and discover a way through the prison.", "Not everyone who entered escaped.", "A mark on the cell wall points to a loose stone.", "Inspect the cell walls carefully for a hidden mechanism.", "/images/prison.jpg", "#191a20"),
        new RoomData("THE UNDERGROUND VAULT", "An ancient vault protects the final mystery.", "Discover the final secret and find your way out.", "The final door is waiting.", "The vault's inscription holds the final combination.", "Read the inscription before trying the vault door.", "/images/vault.jpg", "#382713")
    };

    @FXML
    public void initialize() {
        showRoom(0);
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    private void showRoom(int index) {
        currentRoom = index;
        RoomData room = rooms[currentRoom];

        roomCounter.setText(String.format("ROOM %02d / %02d", currentRoom + 1, rooms.length));
        roomNumber.setText(String.format("CHAMBER %02d", currentRoom + 1));
        roomTitle.setText(room.title);
        roomDescription.setText(room.description);
        objectiveText.setText(room.objective);
        visualCaption.setText(room.caption);
        clueStatus.setText(cluesDiscovered[currentRoom] ? "CLUE DISCOVERED" : "CLUE NOT FOUND");
        nextRoomButton.setText(currentRoom == rooms.length - 1 ? "FINISH MISSION ✓" : "NEXT ROOM →");

        roomVisual.setStyle("-fx-background-color: " + room.background + ";" + "-fx-background-radius: 12px;" + "-fx-border-color: " + ACCENT + ";" + "-fx-border-radius: 12px;");

        URL imageUrl = getClass().getResource(room.imagePath);
        if (imageUrl != null) {
            roomImage.setImage(new Image(imageUrl.toExternalForm()));
            roomImage.setVisible(true);
        } else {
            roomImage.setImage(null);
            roomImage.setVisible(false);
            System.err.println("Room image not found: " + room.imagePath);
        }
    }

    @FXML
    private void nextRoom() {
        if (currentRoom < rooms.length - 1) {
            showRoom(currentRoom + 1);
            return;
        }

        Alert completed = new Alert(Alert.AlertType.INFORMATION);
        completed.setTitle("ESCAPE-X");
        completed.setHeaderText("MISSION COMPLETE");
        completed.setContentText("You have reached the final chamber and completed this mission.");
        completed.showAndWait();
        new LevelSelection().show(stage);
    }

    @FXML
    private void previousRoom() {
        if (currentRoom > 0) {
            showRoom(currentRoom - 1);
        }
    }

    @FXML
    private void inspectClue() {
        RoomData room = rooms[currentRoom];
        cluesDiscovered[currentRoom] = true;
        clueStatus.setText("CLUE DISCOVERED");
        showMessage("CLUE FOUND — " + room.title, room.clue);
    }

    @FXML
    private void showHint() {
        showMessage("MISSION HINT", rooms[currentRoom].hint);
    }

    private void showMessage(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("ESCAPE-X");
        alert.setHeaderText(title);
        alert.setContentText(content);
        alert.showAndWait();
    }

    @FXML
    private void backToMenu() {
        if (stage != null) {
            new Main().start(stage);
        }
    }

    private static class RoomData {
        final String title;
        final String description;
        final String objective;
        final String caption;
        final String clue;
        final String hint;
        final String imagePath;
        final String background;

        RoomData(String title, String description, String objective, String caption, String clue, String hint, String imagePath, String background) {
            this.title = title;
            this.description = description;
            this.objective = objective;
            this.caption = caption;
            this.clue = clue;
            this.hint = hint;
            this.imagePath = imagePath;
            this.background = background;
        }
    }
}
