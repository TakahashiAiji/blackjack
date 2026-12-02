package com.example.blackjack;

import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;

import java.sql.*;

public class resultController {
    @FXML private Label displayUserScore;
    @FXML private Label displayUserRank;
    @FXML private VBox displayRanking;
    @FXML private Label displayUserName;


    final String URL = "jdbc:mysql://localhost:3306/java_test";
    final String USER = "root";
    final String PASSWORD = "root";
    final String INSERTSQL = "INSERT INTO blackjack VALUE (?,?,?)";
    final String RANKSQL = "SELECT RANK() OVER (ORDER BY score DESC) as ranking,name,score FROM blackjack ORDER BY score DESC LIMIT 10";
    final String USERRANK = "SELECT RANK() OVER (ORDER BY score DESC) as ranking, name, score FROM blackjack";
    String userName;
    int userScore;
    @FXML public  void setDB(){
        try (
                Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);

        ) {
            System.out.println(userName);
            PreparedStatement pstmt = conn.prepareStatement(INSERTSQL);
            pstmt.setInt(1, 0);
            pstmt.setString(2, userName);
            pstmt.setInt(3, userScore);
            pstmt.executeUpdate();
            userRank();
            getRanking();
//            PreparedStatement preparedStatement = con.prepareStatement(USERRANK);
//            preparedStatement.setString(1,displayUserName.getText());
//            preparedStatement.setInt(2,userScore);
//            ResultSet resultSet = preparedStatement.executeQuery();
//            while(resultSet.next()){
//                String getName = resultSet.getString("name");
//                int getScore = resultSet.getInt("score");
//                if( getName.equals(userName) && getScore == userScore){
//                    displayUserRank.setText(String.valueOf(resultSet.getInt("ranking")));
//                    break;
//                }
//            }

        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("ユーザ登録に失敗しました。\n");
        }
    }

    public void userRank(){
        try(

                Connection con = DriverManager.getConnection(URL,USER,PASSWORD);
                Statement stmt = con.createStatement();
                ResultSet resultSet = stmt.executeQuery(USERRANK);
        ){
            while(resultSet.next()){
                String getName = resultSet.getString("name");
                int getScore = resultSet.getInt("score");
                if( getName.equals(userName) && getScore == userScore){
                    displayUserRank.setText(String.valueOf(resultSet.getInt("ranking")) + "位");
                    break;
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("ユーザ登録に失敗しました。\n");
        }
    }

    public void getRanking(){
        try(
            Connection connection  = DriverManager.getConnection(URL,USER,PASSWORD);
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(RANKSQL);
        ){
            while(rs.next()){
                Label label = new Label();
                label.setText(rs.getInt("ranking") + "位 " + rs.getString("name") + " score:" + rs.getInt("score"));
                label.setFont(new Font(20));
                label.setStyle("-fx-text-fill: white;");
                VBox.setMargin(label, new Insets(0, 0, 0, 100));
                displayRanking.getChildren().add(label);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("ユーザ登録に失敗しました。\n");
        }
    }

    public void setUserInfo(String name,int score){
        displayUserName.setText(name + "さんの順位");
        displayUserScore.setText(String.valueOf(score));
        userName = name;
        userScore = score;
        setDB();
    }
}
