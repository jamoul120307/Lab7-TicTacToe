package il.cshaifasweng.OCSFMediatorExample.client;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.greenrobot.eventbus.EventBus;

import java.io.IOException;

public class App extends Application {
    private PrimaryController controller;

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("primary.fxml"));
        Parent root = loader.load();
        controller = loader.getController();
        EventBus.getDefault().register(controller);

        stage.setTitle("Tic-Tac-Toe");
        stage.setScene(new Scene(root, 640, 480));
        stage.show();
    }

    @Override
    public void stop() throws Exception {
        if (controller != null) {
            EventBus.getDefault().unregister(controller);
        }
        SimpleClient.getClient().closeConnection();
        super.stop();
    }

    public static void main(String[] args) {
        launch();
    }
}
