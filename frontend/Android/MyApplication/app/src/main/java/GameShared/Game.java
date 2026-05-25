package GameShared;


import java.io.Serializable;


public class Game implements Serializable {
    
    public String GameName;
    public String ProviderName;
    public double MinBet;
    public double MaxBet;
    public int Stars;
    public int TotalRating; // Sum of all ratings received
    public int NoOfVotes;
    public String GameLogo;
    
    public String RiskLevel;
    public String HashKey;
    
    public int Category;
    public double moneyEarn;
    public double moneyLost;
    
    public boolean isDisabled;
    
    //Store object constructor
    public Game(String GameName, String ProviderName, double MinBet, double MaxBet, int Stars, int TotalRating, int TotalReviews, int NoOfVotes, String GameLogo, String RiskLevel, String HashKey) {
        this.GameName = GameName;
        this.ProviderName = ProviderName;
        this.MinBet = MinBet;
        this.MaxBet = MaxBet;
        this.Stars = Stars;
        this.TotalRating = NoOfVotes*Stars;
        this.NoOfVotes = NoOfVotes;
        this.GameLogo = GameLogo;
        this.RiskLevel = RiskLevel;
        this.HashKey = HashKey;
        this.moneyEarn = 0.0;
        this.moneyLost = 0.0;
        this.isDisabled = false;
        
        // Calculate category
        if(MinBet <= 0.1)
            this.Category = 1;
        else if(MinBet <= 1.0)
            this.Category = 2;
        else
            this.Category = 3;
    }
    
    // add a review with stars
    public void review(int stars) {
        if (stars < 1 || stars > 5) {
            return ;
        }
        this.TotalRating += stars;
        this.NoOfVotes++;
        this.Stars = (int) Math.round((double) this.TotalRating / this.NoOfVotes);
    }

    @Override
    public String toString() {
        return "Game{" +
                "GameName='" + GameName + '\'' +
                ", ProviderName='" + ProviderName + '\'' +
                ", MinBet=" + MinBet +
                ", MaxBet=" + MaxBet +
                ", Stars=" + Stars +
                ", TotalRating=" + TotalRating +
                ", NoOfVotes=" + NoOfVotes +
                ", GameLogo='" + GameLogo + '\'' +
                ", RiskLevel='" + RiskLevel + '\'' +
                ", HashKey='" + HashKey + '\'' +
                ", Category=" + Category +
                ", Money Earn=" + moneyEarn +
                ", Money Lost=" + moneyLost +
                '}';
    }

}