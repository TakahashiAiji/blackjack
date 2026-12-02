package com.example.blackjack;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import java.io.IOException;
import java.util.Objects;

public class StartController {
    @FXML private Button startButton;
    @FXML private TextField userName;
    @FXML private Label displayError;
    String name;

    @FXML public void initialize()throws IOException{
        startButton.setOnAction(e ->{
            if(!Objects.equals(userName.getText(), "")){
                name = String.valueOf(userName.getText());
                try {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("Blackjack-view.fxml"));
                    Parent newRoot = loader.load();
                    BlackjackController controller = loader.getController();
                    controller.setLabelText(name);
                    Scene scene = ((Node) e.getSource()).getScene();
                    scene.setRoot(newRoot);
                } catch (IOException ex) {
                    throw new RuntimeException(ex);
                }
            }else{
                displayError.setText("名前を設定してください");
            }
        });
    }
}
