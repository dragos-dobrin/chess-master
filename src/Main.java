import GameFlow.*;
import ScoreStrategy.GameEndStrategy;
import ScoreStrategy.ScoreStrategy;
import Utils.*;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;

import java.awt.*;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

import Pieces.*;

import javax.swing.*;
import java.util.*;
import java.util.List;
import java.util.TreeMap;


public class Main extends JFrame implements GameStatusObserver {
    private static Main obj = null;
    private List<User> users;
    private TreeMap<Integer, Game> games;
    private User currentUser;
    private Game currentGame;

    // pentru GUI
    private CardLayout cardLayout;
    private JPanel mainPanel;
    private GameScreenPanel gameScreenPanel;
    private MainMenuPanel mainMenuPanel;
    private GameOverPanel gameOverPanel;
    private ActiveGamesPanel activeGamesPanel;

    public static Main getInstance() {
        if (obj == null)
            obj = new Main();
        return obj;
    }

    private Main() {
        users = new ArrayList<>();
        games = new TreeMap<>();
        currentUser = null;
        read();

        setTitle("Chess Master");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        setupPanels();

        add(mainPanel);
        setVisible(true);
    }

    public void showScreen(String screenName) {
        cardLayout.show(mainPanel, screenName);
    }

    private void setupPanels() {
        mainPanel.add(new LoginPanel(this), "LOGIN");

        mainMenuPanel = new MainMenuPanel(this);
        mainPanel.add(mainMenuPanel, "MAIN_MENU");

        gameScreenPanel = new GameScreenPanel(this);
        mainPanel.add(gameScreenPanel, "GAME_SCREEN");

        gameOverPanel = new GameOverPanel(this);
        mainPanel.add(gameOverPanel, "GAME_OVER");

        activeGamesPanel = new ActiveGamesPanel(this);
        mainPanel.add(activeGamesPanel, "ACTIVE_GAMES");
    }

    public MainMenuPanel getMainMenuPanel() {
        return mainMenuPanel;
    }
    public GameScreenPanel getGameScreenPanel() {
        return gameScreenPanel;
    }
    public ActiveGamesPanel getActiveGamesPanel() {return activeGamesPanel;}

    @Override
    public void onGameEnded(int finalScore, String endStatus) {
        currentUser.setPoints(finalScore);

        gameOverPanel.setData(endStatus, finalScore);

        showScreen("GAME_OVER");

        removeGamePair(currentGame.gameId);
        currentUser.removeGame(currentGame);

        this.getMainMenuPanel().updateUserData();
        this.setCurrentGame(null);
    }

    public void startNewGame(Colors playerColor) {

        int gameIndex = newIndex();
        Game newGame = new Game(gameIndex, currentUser.getEmail(), playerColor);
        addGamePair(gameIndex, newGame);
        currentUser.addGame(newGame);
        setCurrentGame(newGame);

        newGame.start();
        if (!newGame.moveHistory.isEmpty()) {
            Colors lastMove = newGame.moveHistory.getLast().getColor();
            newGame.playerId = (newGame.player.getColor() != lastMove) ? 0 : 1;
        } else {
            newGame.playerId = (newGame.player.getColor() == Colors.WHITE) ? 0 : 1;
        }

        newGame.addObserver(gameScreenPanel.getBoardPanel());
        newGame.addObserver(gameScreenPanel);

        newGame.addStatusObserver(this);

        showScreen("GAME_SCREEN");

        gameScreenPanel.getBoardPanel().updateBoardUI();
        gameScreenPanel.updateUIElements();

        if (playerColor == Colors.BLACK) {
            newGame.computerTurn();
            newGame.switchPlayer();
        }
    }

    public void resumeGame(Game game) {
        setCurrentGame(game);

        // eliminăm observatorii vechi
        game.removeStatusObserver(this);
        game.removeObserver(gameScreenPanel.getBoardPanel());
        game.removeObserver(gameScreenPanel);

        game.addObserver(gameScreenPanel.getBoardPanel());
        game.addObserver(gameScreenPanel);
        game.addStatusObserver(this);

        showScreen("GAME_SCREEN");

        gameScreenPanel.getBoardPanel().updateBoardUI();
        gameScreenPanel.updateUIElements();

        // aduc tabla in starea in care am lasat o
        gameScreenPanel.restoreHistory(game.moveHistory);
        gameScreenPanel.restoreCapturedPieces(game.player.getCapturedPieces(), game.computer.getCapturedPieces());

        if (currentGame.player.getColor() == Colors.BLACK) {
            game.computerTurn();
            game.switchPlayer();
        }
    }

    public Game getGame() {
        return currentGame;
    }

    public void setCurrentGame(Game game) {
        currentGame = game;
    }

    public void addGamePair(int gameID, Game game){
        games.put(gameID, game);
    }

    public void removeGamePair(int gameID) {
        games.remove(gameID); }

    public int newIndex() {
        if (games.isEmpty())
            return 1;
        Map.Entry<Integer, Game> lastGameEntry = games.lastEntry();
        int lastId = lastGameEntry.getKey();
        return lastId + 1;
    }

    public void checkForPromotionGUI(Game game, Piece pawn, Colors color, int playerId) {
        if (!(pawn instanceof Pawn)) return;
        if (pawn.getColor() == Colors.WHITE && pawn.getPosition().y != 8) return;
        if (pawn.getColor() == Colors.BLACK && pawn.getPosition().y != 1) return;

        ChessPair<Position, Piece> dummy = new ChessPair<>(pawn.getPosition(), pawn);
        game.gameBoard.piecesOnBoard.remove(dummy);
        Position position = pawn.getPosition();
        Piece promotedPiece;

        if (playerId == 0) {
            String[] options = {"Queen", "Rook", "Bishop", "Knight"};

            int choice = JOptionPane.showOptionDialog(
                    this,
                    "Choose a piece for promotion:",
                    "Pawn Promotion",
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    options,
                    options[0]
            );
            char type = switch (choice) {
                case 1 -> 'R';
                case 2 -> 'B';
                case 3 -> 'N';
                default -> 'Q';
            };
            promotedPiece = PieceFactory.factory(color, position, type);

            game.gameBoard.piecesOnBoard.add(new ChessPair<>(position, promotedPiece));
            game.player.removePair(position, pawn);
            game.player.addNewPair(position, promotedPiece);
        } else {
            promotedPiece = PieceFactory.factory(color, position, 'Q');

            game.gameBoard.piecesOnBoard.add(new ChessPair<>(position, promotedPiece));
            game.computer.removePair(position, pawn);
            game.computer.addNewPair(position, promotedPiece);
        }
    }

    public void read() {
        JSONParser parser = new JSONParser();

        // Citire jocuri
        try (FileReader reader = new FileReader("games.json")) {
            Object obj = parser.parse(reader);
            JSONArray gamesList = (JSONArray) obj;

            if (gamesList != null) {
                for (Object o : gamesList) {
                    JSONObject gameJson = (JSONObject) o;

                    // gameId
                    int id = ((Long) gameJson.get("id")).intValue();

                    // Jucatori
                    JSONArray playersJson = (JSONArray) gameJson.get("players");
                    String userName = "Unknown";
                    Colors userColor = Colors.WHITE;

                    if (playersJson != null) {
                        for (Object p : playersJson) {
                            JSONObject playerObj = (JSONObject) p;
                            String email = (String) playerObj.get("email");
                            String colorStr = (String) playerObj.get("color");

                            if (!"computer".equalsIgnoreCase(email)) {
                                userName = email;
                                userColor = "WHITE".equalsIgnoreCase(colorStr) ? Colors.WHITE : Colors.BLACK;
                            }
                        }
                    }

                    Game game = new Game(id, userName, userColor);
                    // Board
                    game.gameBoard = new Board();
                    JSONArray boardJson = (JSONArray) gameJson.get("board");

                    if (boardJson != null) {
                        for (Object b : boardJson) {
                            JSONObject pieceObj = (JSONObject) b;
                            String type = (String) pieceObj.get("type");
                            String colorStr = (String) pieceObj.get("color");
                            String posStr = (String) pieceObj.get("position");

                            if (type != null && posStr != null) {
                                Colors color = "WHITE".equalsIgnoreCase(colorStr) ? Colors.WHITE : Colors.BLACK;
                                Position pos = new Position(posStr.charAt(0), Character.getNumericValue(posStr.charAt(1)));

                                Piece piece = PieceFactory.factory(color, pos, type.charAt(0));

                                if (piece != null) {
                                    game.gameBoard.putPiece(piece);
                                }
                            }
                        }
                    }

                    game.player.setPiecesOnTable(game.gameBoard);
                    game.computer.setPiecesOnTable(game.gameBoard);

                    // Moves
                    JSONArray movesJson = (JSONArray) gameJson.get("moves");
                    if (movesJson != null) {
                        for (Object m : movesJson) {
                            JSONObject moveObj = (JSONObject) m;
                            String pColorStr = (String) moveObj.get("playerColor");
                            String fromStr = (String) moveObj.get("from");
                            String toStr = (String) moveObj.get("to");

                            Colors moveColor = "WHITE".equalsIgnoreCase(pColorStr) ? Colors.WHITE : Colors.BLACK;
                            Position from = new Position(fromStr.charAt(0), Character.getNumericValue(fromStr.charAt(1)));
                            Position to = new Position(toStr.charAt(0), Character.getNumericValue(toStr.charAt(1)));

                            Piece capturedPiece = null;
                            JSONObject capObj = (JSONObject) moveObj.get("captured");
                            if (capObj != null) {
                                String capType = (String) capObj.get("type");
                                String capColorStr = (String) capObj.get("color");
                                Colors capColor = "WHITE".equalsIgnoreCase(capColorStr) ? Colors.WHITE : Colors.BLACK;

                                capturedPiece = PieceFactory.factory(capColor, to, capType.charAt(0));
                            }
                            game.moveHistory.add(new Move(moveColor, from, to, capturedPiece));
                        }
                    }
                    this.games.put(id, game);
                }
            }
        } catch (Exception e) {
            System.out.println("Eroare citire games.json: " + e.getMessage());
        }

        // Citire useri
        try (FileReader reader = new FileReader("accounts.json")) {
            Object obj = parser.parse(reader);
            JSONArray usersList = (JSONArray) obj;

            if (usersList != null) {
                for (Object o : usersList) {
                    JSONObject userJson = (JSONObject) o;

                    String email = (String) userJson.get("email");
                    String password = (String) userJson.get("password");

                    int points = ((Long) userJson.get("points")).intValue();

                    User user = new User(email, password);
                    user.setPoints(points);

                    JSONArray gamesIds = (JSONArray) userJson.get("games");
                    if (gamesIds != null) {
                        for (Object gIdObj : gamesIds) {
                            int gameId = ((Long) gIdObj).intValue();

                            Game game = this.games.get(gameId);
                            if (game != null) {
                                user.addGame(game);
                            }
                        }
                    }
                    this.users.add(user);
                }
            }
        } catch (Exception e) {
            System.out.println("Eroare citire accounts.json: " + e.getMessage());
        }

        System.out.println("Date incarcate: " + users.size() + " useri, " + games.size() + " jocuri.");
    }

    public void write() {
        JSONArray gamesListJson = new JSONArray();

        for (Game game : this.games.values()) {
            // Folosesc LinkedHashMap pentru a păstra ordinea inserării in output File
            Map<String, Object> gameObj = new LinkedHashMap<>();

            gameObj.put("id", game.gameId);

            JSONArray playersArr = new JSONArray();

            Map<String, Object> playerObj = new LinkedHashMap<>();
            playerObj.put("email", game.player.toString());
            playerObj.put("color", game.player.getColor().toString());
            playersArr.add(playerObj);

            Map<String, Object> compObj = new LinkedHashMap<>();
            compObj.put("email", "computer");
            compObj.put("color", game.computer.getColor().toString());
            playersArr.add(compObj);

            gameObj.put("players", playersArr);

            Colors currentColor = (game.playerId == 0) ? game.player.getColor() : game.computer.getColor();
            gameObj.put("currentPlayerColor", currentColor.toString());

            JSONArray boardArr = new JSONArray();
            for (ChessPair<Position, Piece> pair : game.gameBoard.piecesOnBoard) {
                Map<String, Object> pieceObj = new LinkedHashMap<>();
                Piece p = pair.getValue();
                Position pos = pair.getKey();

                String type = "";
                if (p instanceof Pawn) type = "P";
                else if (p instanceof Rook) type = "R";
                else if (p instanceof Knight) type = "N";
                else if (p instanceof Bishop) type = "B";
                else if (p instanceof Queen) type = "Q";
                else if (p instanceof King) type = "K";

                pieceObj.put("type", type);
                pieceObj.put("color", p.getColor().toString());
                pieceObj.put("position", "" + pos.x + pos.y);

                boardArr.add(pieceObj);
            }
            gameObj.put("board", boardArr);

            JSONArray movesArr = new JSONArray();
            for (Move m : game.moveHistory) {
                Map<String, Object> moveObj = new LinkedHashMap<>();

                moveObj.put("playerColor", m.getColor().toString());
                moveObj.put("from", "" + m.getFrom().x + m.getFrom().y);
                moveObj.put("to", "" + m.getTo().x + m.getTo().y);

                if (m.getCapturedPiece() != null) {
                    Map<String, Object> capObj = new LinkedHashMap<>();
                    Piece cap = m.getCapturedPiece();
                    String capType = "";
                    if (cap instanceof Pawn) capType = "P";
                    else if (cap instanceof Rook) capType = "R";
                    else if (cap instanceof Knight) capType = "N";
                    else if (cap instanceof Bishop) capType = "B";
                    else if (cap instanceof Queen) capType = "Q";
                    else if (cap instanceof King) capType = "K";

                    capObj.put("type", capType);
                    capObj.put("color", cap.getColor().toString());

                    moveObj.put("captured", capObj);
                }
                movesArr.add(moveObj);
            }
            gameObj.put("moves", movesArr);

            gamesListJson.add(gameObj);
        }
        try (FileWriter file = new FileWriter("gamesResult.json")) {
            file.write(gamesListJson.toJSONString());
            file.flush();
        } catch (IOException e) {
            System.out.println("Eroare scriere gamesResult: " + e.getMessage());
        }

        JSONArray usersListJson = new JSONArray();
        for (User user : this.users) {
            Map<String, Object> userObj = new LinkedHashMap<>();

            // Ordinea inserării va fi ordinea din fișier
            userObj.put("email", user.getEmail());
            userObj.put("password", user.getPassword());
            userObj.put("points", user.getPoints());

            JSONArray gamesIdsJson = new JSONArray();
            for (Game g : user.getActiveGames()) {
                gamesIdsJson.add(g.gameId);
            }
            userObj.put("games", gamesIdsJson);

            usersListJson.add(userObj);
        }

        try (FileWriter file = new FileWriter("accountsResult.json")) {
            file.write(usersListJson.toJSONString());
            file.flush();
        } catch (IOException e) {
            System.out.println("Eroare scriere accountsResult: " + e.getMessage());
        }

        System.out.println("Salvare efectuata cu succes");
    }

    public User newAccount(String email, String password) {
        User newUser = new User(email, password);
        users.add(newUser);
        currentUser = newUser;
        return newUser;
    }

    public void removeUser(User user) {
        users.remove(user);
    }

    public List<User> getUsers() {
        return users;
    }

    public void setCurrentUser(User user) {
        currentUser = user;
    }

    public User getCurrentUser() {
        return currentUser;
    }
}

class Test {
    public static void main(String [] args) {
        Main myApp = Main.getInstance();
        User dragos = myApp.newAccount("dragos", "12345");
    }
}