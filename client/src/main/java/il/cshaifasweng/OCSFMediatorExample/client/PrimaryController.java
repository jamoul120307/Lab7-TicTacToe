package il.cshaifasweng.OCSFMediatorExample.client;

import java.io.IOException;

import il.cshaifasweng.OCSFMediatorExample.entities.GameState;
import il.cshaifasweng.OCSFMediatorExample.entities.MoveRequest;
import il.cshaifasweng.OCSFMediatorExample.entities.SessionStatus;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import org.greenrobot.eventbus.Subscribe;

public class PrimaryController {
    @FXML private VBox connectionForm;
    @FXML private TextField addressField;
    @FXML private TextField portField;
    @FXML private Label statusLabel;

    @FXML private GridPane boardGrid;
    private final Button[][] cells = new Button[3][3];
    private int session;

    @FXML
    private void initialize() {
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 3; column++) {
                final int r = row;
                final int c = column;
                Button cell = new Button();
                cell.setPrefSize(56, 56);
                cell.setOnAction(event -> sendMove(r, c));
                cells[row][column] = cell;
                boardGrid.add(cell, column, row);
            }
        }
    }

    private void sendMove(int row, int column) {
        try {
            SimpleClient.getClient().sendToServer(new MoveRequest(session, row, column));
            boardGrid.setDisable(true);
        } catch (IOException e) {
            statusLabel.setText("Could not send the move.");
        }
    }

    @FXML
    private void connect() {
        String host = addressField.getText().trim();
        if (host.isEmpty()) {
            statusLabel.setText("Enter a server address.");
            return;
        }
        int port;
        try {
            port = Integer.parseInt(portField.getText().trim());
            if (port < 1 || port > 65535) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            statusLabel.setText("Enter a port between 1 and 65535.");
            return;
        }

        SimpleClient client = SimpleClient.getClient();
        client.setHost(host);
        client.setPort(port);
        connectionForm.setDisable(true);
        statusLabel.setText("Connecting...");
        Thread connector = new Thread(() -> {
            try {
                client.openConnection();
            } catch (IOException e) {
                Platform.runLater(() -> showForm("Could not connect. Check the address and port, then retry."));
            }
        });
        connector.setDaemon(true);
        connector.start();
    }

    @Subscribe
    public void onSessionStatus(SessionStatus status) {
        Platform.runLater(() -> {
            boardGrid.setVisible(false);
            boardGrid.setManaged(false);
            for (Button[] row : cells) {
                for (Button cell : row) {
                    cell.setText("");
                    cell.setDisable(true);
                }
            }
            switch (status) {
                case WAITING:
                    showSession("Waiting for another player...");
                    break;
                case FULL:
                    showForm("Two players are already connected. Try again later.");
                    break;
                case DISCONNECTED:
                    showForm("Disconnected from the server. You can reconnect.");
                    break;
            }
        });
    }

    @Subscribe
    public void onGameState(GameState event) {
        Platform.runLater(() -> {
            session = event.getSession();
            boardGrid.setManaged(true);
            boardGrid.setVisible(true);
            boardGrid.setDisable(!event.isYourTurn());
            for (int row = 0; row < 3; row++) {
                for (int column = 0; column < 3; column++) {
                    char mark = event.getCell(row, column);
                    cells[row][column].setText(mark == 0 ? "" : String.valueOf(mark));
                    cells[row][column].setDisable(mark != 0);
                }
            }
            String message;
            if (event.getWinner() != 0) {
                message = event.getWinner() == event.getMark() ? "You won!" : "You lost!";
            } else if (event.isDraw()) {
                message = "Draw!";
            } else {
                message = event.isYourTurn() ? "Your turn" : "Opponent's turn";
            }
            showSession("Game ready!\nYour mark: " + event.getMark() + "\n" + message);
        });
    }

    private void showSession(String message) {
        connectionForm.setVisible(false);
        connectionForm.setManaged(false);
        statusLabel.setText(message);
    }

    private void showForm(String message) {
        connectionForm.setVisible(true);
        connectionForm.setManaged(true);
        connectionForm.setDisable(false);
        statusLabel.setText(message);
    }
}
