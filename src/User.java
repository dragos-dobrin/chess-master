import GameFlow.Game;

import java.util.ArrayList;
import java.util.List;

public class User {
    private String email;
    private String password;
    private List<Game> userGames;
    private int totalPoints;

    public User(String email, String password) {
        this.email = email;
        this.password = password;
        userGames = new ArrayList<>();
        totalPoints = 0;
    }

    public void addGame(Game game) {
        if (game != null) {
            userGames.add(game);
        }
    }

    public void removeGame(Game game) {
        userGames.remove(game);
    }

    public List<Game> getActiveGames() {
        return userGames;
    }

    public int getNrOfActiveGames() {
        int nr = 0;
        if (userGames.isEmpty())
            return nr;
        for (Game game : userGames)
            nr++;

        return nr;
    }

    public int getPoints() {
        return totalPoints;
    }

    public void setPoints(int points) {
        totalPoints += points;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public String toString() {
        return getEmail();
    }

    public Game getGameAt(int gameId) {
        for (Game dummy : getActiveGames()) {
            if (dummy.gameId == gameId)
                return dummy;
        }
        return null;
    }
}
