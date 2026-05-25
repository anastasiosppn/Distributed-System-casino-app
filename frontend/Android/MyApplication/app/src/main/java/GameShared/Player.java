package GameShared;


import java.io.Serializable;

public class Player implements Serializable {
    public String PlayerName;
    public int PlayerID;
    public double winMoney;
    public double lostMoney;


    public Player(String playerName, int playerID) {
        PlayerName = playerName;
        PlayerID = playerID;
        winMoney = 0;
        lostMoney = 0;
    }

    public String toString() {
        
        return "Player Name: " + PlayerName +
             ", Player ID: " + PlayerID +
             ", Win Money: " + winMoney +
             ", Lost Money: " + lostMoney;
    }

   
}
