package Casino.app.model.Stats;

import Casino.app.controller.Slots;

public class StatisticsModel {
    public static int chips = 1000;
    private static int blackjackWins = 0;
    private static int blackjackGamesPlayed = 0;
    private static int blackjackChipsWon = 0;
    private static int blackjackChipsLost = 0;
    private static int chipsBought = 0;
    private static int rouletteGamesPlayed = 0;
    private static int rouletteWins = 0;
    private static int rouletteChipsWon = 0;
    private static int rouletteChipsLost = 0;


    /**
     * resets all game variables
     */
    public static void resetStats(){
        chips = 1000;

        Slots.setTotalSpins(0);
        Slots.setWins(0);
        Slots.setLosses(0);
        Slots.setJackpots(0);
        Slots.setChipsWon(0);
        Slots.setChipsLost(0);

        blackjackWins = 0;
        blackjackGamesPlayed = 0;
        blackjackChipsWon = 0;
        blackjackChipsLost = 0;

        rouletteGamesPlayed = 0;
        rouletteWins = 0;
        rouletteChipsWon = 0;
        rouletteChipsLost = 0;

        chipsBought = 0;

    }

    /**
     * @return A string with the updated stats
     */
    public static String updatedStats(){
        String statsInfo =
                "Slots Statistics:\n" +
                        "---------------------------\n" +
                        "Games Played: " + Slots.getTotalSpins() + "\n" +
                        "Wins: " + Slots.getWins() + "\n" +
                        "Loses: " + Slots.getLosses() + "\n" +
                        "Jackpots: " + Slots.getJackpots() + "\n" +
                        "Chips Won: " + Slots.getChipsWon() + "\n" +
                        "Chips Lost: " + Slots.getChipsLost() + "\n" +
                        "Win Rate: " + calcWinRate(Slots.getTotalSpins(), Slots.getWins()) + "\n\n" +
                        "Blackjack Statistics:\n" +
                        "---------------------------\n" +
                        "Games Played: " + blackjackGamesPlayed + "\n" +
                        "Wins: " + blackjackWins + "\n" +
                        "Chips Won: " + blackjackChipsWon + "\n" +
                        "Chips Lost: " + blackjackChipsLost + "\n" +
                        "Win Rate: " + calcWinRate(blackjackGamesPlayed, blackjackWins) + "\n\n" +
                        "Roulette Statistics:\n" +
                        "---------------------------\n" +
                        "Games played: " + rouletteGamesPlayed + "\n" +
                        "Wins: " + rouletteWins + "\n" +
                        "Chips Won: " + rouletteChipsWon + "\n" +
                        "Chips Lost: " + rouletteChipsLost + "\n" +
                        "Win Rate: " + calcWinRate(rouletteGamesPlayed, rouletteWins) + "\n\n" +
                        "Bought chips: " + chipsBought + "\n" +
                        "Current Chips: " + chips;

        return statsInfo;
    }

    /**
     * A method that calculates the win rate of a game
     * @param gamesPlayed
     * @param wins
     * @return returns a string of a percentage up to the second decimal
     */
    public static String calcWinRate(int gamesPlayed, int wins) {
        if (gamesPlayed == 0){
            return "N/A";
        }

        double rate = ((double)wins/gamesPlayed) * 100.0;
        double roundedRate = Math.round(rate * 100.0) / 100.0;
        return roundedRate + "%";
    }

    //Blackjack Stats

    /**
     * Adds 1 to blackjackWins variable
     */
    public static void addBlackjackWin() { blackjackWins++; }

    /**
     * Adds 1 to blackjackGamesPlayed variable
     */
    public static void addBlackjackGamePlayed() { blackjackGamesPlayed++; }

    /**
     * Add amount to blackjackChipsWon
     * @param amount won from blackjack game
     */
    public static void addBlackjackChipsWon(int amount) { blackjackChipsWon += amount; }

    /**
     * Add amount to blackjackChipsLost
     * @param amount lost from blackjack game
     */
    public static void addBlackjackChipsLoss(int amount) { blackjackChipsLost += amount; }

    /**
     * @return blackJackWins value
     */
    public static int getBlackjackWins() { return blackjackWins; }

    /**
     * @return blackjackGamesPlayed value
     */
    public static int getBlackjackGamesPlayed() { return blackjackGamesPlayed; }

    /**
     * @return blackjackChipsWon value
     */
    public static int getBlackjackChipsWon() { return blackjackChipsWon; }

    /**
     * @return blackjackChipsLost value
     */
    public static int getBlackjackChipsLost() { return blackjackChipsLost; }

    //Roulette methods

    /**
     * Add 1 to rouletteGamesPlayed
     */
    public static void addRouletteGame() { rouletteGamesPlayed++; }

    /**
     * Add 1 rouletteWins
     */
    public static void addRouletteWin() { rouletteWins++; }

    /**
     * Add amount to rouletteChipsWon
     * @param amount of Chips won in roulette game
     */
    public static void addRouletteChipsWon(int amount) { rouletteChipsWon += amount; }

    /**
     * Add amount to rouletteChipsLost
     * @param amount of chips lost in roulette game
     */
    public static void addRouletteChipsLost(int amount) { rouletteChipsLost += amount; }

    //Chips methods

    /**
     * @return chipsBought value
     */
    public static int getChipsBought(){ return chipsBought; }

    /**
     * sets chipsBought value
     * @param chipsBought
     */
    public static void setChipsBought(int chipsBought) {
        StatisticsModel.chipsBought = chipsBought;
    }

    /**
     * Adds a num to the chips variable
     * @param num of chips you want to buy
     */
    public static void buyChips(int num) {
        chips += num;
        chipsBought += num;
    }
}

