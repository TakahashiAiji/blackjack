package com.example.blackjack;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Random;

public class BlackjackController {
    @FXML private Button playButton;
    @FXML private Button actionButtonA;
    @FXML private Button actionButtonB;
    @FXML private Button resetButton;
    @FXML private Label displayGameCount;
    @FXML private Label userName;
    @FXML private Label announce;
    @FXML private Label displayUserChip;
    @FXML private Label displayUserBet;
    @FXML private Label displayUserScore;
    @FXML private Label displayDealerScore;
    @FXML private HBox displayUserCard;
    @FXML private HBox displayDealerCard;
    HashMap<Integer, ArrayList<Integer>> trump = new HashMap<>();
    Random random = new Random();
    ArrayList<Integer> num;
    ArrayList<Integer> usersCard = new ArrayList<>();
    ArrayList<Integer> dealersCard  = new ArrayList<>();
    int[] markNumber;
    int userChip = 300;
    int userBet = 0;
    int gameCount = 1;
    int userScore = 0;
    int dealerScore = 0;
    int faze = 1;


    @FXML public void initialize()throws IOException{
        actionButtonA.setDisable(true);
        actionButtonB.setDisable(true);
        resetButton.setDisable(true);
        playButton.setOnAction(e ->{
            announce.setText("");
            switch(faze){
                case 1:
                    displayGameCount.setText("game  " + gameCount + "/3");
                    displayUserChip.setText("chip " + userChip);
                    displayUserBet.setText("bet");
                    setTrump();
                    starting();
                    actionButtonA.setDisable(false);
                    actionButtonB.setDisable(false);
                    resetButton.setDisable(false);
                    faze = 2;
                    break;
                case 2:
                    if(userBet >= 10){
                        actionButtonA.setText("hit");
                        actionButtonB.setText("stand");
                        resetButton.setDisable(true);
                        playButton.setDisable(true);
                        faze = 3;
                    }else{
                        announce.setText("掛け金を設定してください");
                    }
                    break;
                case 3:
                    tableReset();
                    break;
                case 4:
                    try {
                        FXMLLoader loader = new FXMLLoader(getClass().getResource("Result-view.fxml"));
                        Parent newRoot = loader.load();
                        resultController controller = loader.getController();
                        controller.setUserInfo(String.valueOf(userName.getText()),userChip);
                        Scene scene = ((Node) e.getSource()).getScene();
                        scene.setRoot(newRoot);
                    } catch (IOException ex) {
                        throw new RuntimeException(ex);
                    }
            }
        });
        actionButtonA.setOnAction(e ->{
            switch(faze){
                case 2:
                    if(userChip >= 10) {
                        userChip -= 10;
                        userBet += 10;
                        displayUserChip.setText("chip " + userChip);
                        displayUserBet.setText("bet " + userBet);
                    }else{
                        announce.setText("chipが足りません");
                    }
                    break;
                case 3:
                    userDrow();

            }
        });
        resetButton.setOnAction(e->{
            userChip += userBet;
            userBet = 0;
            displayUserChip.setText("chip " + userChip);
            displayUserBet.setText("bet " + userBet);
        });
        actionButtonB.setOnAction(e -> {
            switch(faze){
                case 2:
                    if(userChip >= 100){
                        userChip -= 100;
                        userBet += 100;
                        displayUserChip.setText("chip " + userChip);
                        displayUserBet.setText("bet " + userBet);
                    }else{
                        announce.setText("chipが足りません");
                    }
                    break;
                case 3:
                    dealersTurn();
            }
        });


    }

    public void setLabelText(String name){
        userName.setText(name);
    }

    public void dealersTurn(){
        while(dealerScore <= 16){
            dealerDrow();
        }
        judgment();
        if(gameCount < 3){
            gameCount++;
            playButton.setText("next game");
            actionButtonA.setDisable(true);
            actionButtonB.setDisable(true);
            playButton.setDisable(false);
        }else{
            faze = 4;
            announce.setText("貴方のスコアは" + userChip + "点でした");
            actionButtonA.setDisable(true);
            actionButtonB.setDisable(true);
            playButton.setDisable(false);
            playButton.setText("result");
        }

    }


    public void judgment(){
        int userPoint = setPoint(userScore);
        int dealerPoint = setPoint(dealerScore);
        if(userPoint > dealerPoint){
            userChip += userBet * 2;
            announce.setText("you win" + (userBet * 2) + "get");
        }
        else if(userPoint == 0){
            announce.setText("you lose");
        }
        else if(userPoint == dealerPoint){
            if(userPoint == 1 && userScore > dealerScore){
                userChip += userBet * 2;
                announce.setText("you win" + (userBet * 2) + "get");
            }else if(userPoint == 1 && userScore < dealerScore){
                announce.setText("you lose");
            }else{
                userChip += userBet;
                announce.setText("draw");
            }
        }else{
            announce.setText("you lose");
        }
        if(userChip == 0){
            gameCount = 3;
        }
        userBet = 0;
        displayUserChip.setText("chip" + userChip);
        displayUserBet.setText("bet" + userBet);
    }
    public int setPoint(int score){
        if(score >= 22){
            return 0;
        }else if(score == 21){
            return 2;
        }else{
            return 1;
        }
    }

    public void starting(){
        userDrow();
        userDrow();
        dealerDrow();
    }

    public void userDrow(){
        boolean working = true;
        int getCard;
        while(working){
            int trumpMark = random.nextInt(4);
            int trumpNum = random.nextInt(markNumber[trumpMark]);
            if(trump.get(trumpMark).size() >= trumpNum){
                if(trump.get(trumpMark).contains(trumpNum)){
                    getCard =  trump.get(trumpMark).get(trumpNum);
                    usersCard.add(getCard);
                    trump.get(trumpMark).remove(trumpNum);
                    markNumber[trumpMark]--;
                    setImages(trumpMark,getCard,1);
                    setUserScore();
                    working = false;
                }
            }
        }
    }
    public void dealerDrow(){
        boolean working = true;
        int getCard;
        while (working) {
            int trumpMark = random.nextInt(4);
            int trumpNum = random.nextInt(markNumber[trumpMark]);
            if (trump.get(trumpMark).size() >= trumpNum) {
                if (trump.get(trumpMark).contains(trumpNum)) {
                    getCard = trump.get(trumpMark).get(trumpNum);
                    dealersCard.add(getCard);
                    trump.get(trumpMark).remove(trumpNum);
                    markNumber[trumpMark]--;
                    setDealerScore();
                    setImages(trumpMark, getCard, 2);
                    working = false;
                }
            }
        }
    }
    public void setUserScore(){
        boolean getA = false;
        userScore = 0;
        for(int num : usersCard){
            switch (num){
                case 1:
                    getA = true;
                    userScore += 1;
                    break;
                case 11:
                    userScore += 10;
                    break;
                case 12:
                    userScore += 10;
                    break;
                case 13:
                    userScore += 10;
                    break;
                default:
                    userScore += num;
            }
        }
        if(getA){
            if(userScore <= 11){
                userScore += 10;
            }
        }
        displayUserScore.setText(String.valueOf(userScore));
        if(userScore >= 21){
            resetButton.setDisable(true);
            playButton.setDisable(true);
            dealersTurn();
        }

    }
    public void setDealerScore(){
        boolean getA = false;
        dealerScore = 0;
        for(int num : dealersCard){
            switch (num){
                case 1:
                    getA = true;
                    dealerScore += 1;
                    break;
                case 11:
                    dealerScore += 10;
                    break;
                case 12:
                    dealerScore += 10;
                    break;
                case 13:
                    dealerScore += 10;
                    break;
                default:
                    dealerScore += num;
            }
        }
        if(getA){
            if(dealerScore <= 11){
                dealerScore += 10;
            }
        }
        displayDealerScore.setText(String.valueOf(dealerScore));
    }

    public void setTrump(){
        markNumber = new int[4];
        for(int i = 0; i < 4; i++){
            markNumber[i] = 13;
            num = new ArrayList<>();
            for(int j = 1; j < 14; j++){
                num.add(j);
            }
            trump.put(i,num);
        }
    }

    public void tableReset(){
        actionButtonA.setText("bet×10");
        actionButtonB.setText("bet×100");
        playButton.setText("play");
        faze = 1;
        trump = new HashMap<>();
        usersCard = new ArrayList<>();
        dealersCard = new ArrayList<>();
        userScore = 0;
        dealerScore = 0;
        displayDealerScore.setText("");
        displayUserScore.setText("");
        displayUserCard.getChildren().clear();
        displayDealerCard.getChildren().clear();
    }

    public void allReset(){
        gameCount = 1;
        playButton.setText("play");
        userChip = 300;
    }

    public void setImages(int trumpMark,int trumpNum,int turn){

        String path = "";
        switch(trumpMark) {
            case 0:
                path = "/images/club_" + trumpNum + ".png";
                break;
            case 1:
                path = "/images/diamond_" + trumpNum + ".png";
                break;
            case 2:
                path = "/images/heart_" + trumpNum + ".png";
                break;
            case 3:
                path = "/images/spade_" + trumpNum + ".png";
                break;
            default:
                path = "/images/card_back.png";
        }
        Image cardImg = new Image(getClass().getResource(path).toString());
        ImageView cardView = new ImageView(cardImg);
        cardView.setFitWidth(80);
        cardView.setPreserveRatio(true);
        if(turn == 1){
            displayUserCard.getChildren().add(cardView);
        }
        else {
            displayDealerCard.getChildren().add(cardView);
        }

    }

}
