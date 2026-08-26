# Chess Master

This project consists of an offline game of chess with an
authentication logic, where you play against the
computer. The computer opponent makes random moves, choosing
both the piece to move and its target position at random.

The graphical interface is built using Java Swing, specifically
relying on a CardLayout. The main layouts implemented are:

- **Authentication Page:** Where you can sign in with your
  credentials or register a new account.

- **Main Menu:** Displays player stats and active games, offering
  options to start a new game (choosing White or Black), continue
  an active match, or log out back to the authentication page.

- **In-Game Screen:** The main chessboard view, where you can see
  the move history, your captured pieces, and the opponent's
  captured pieces. It includes buttons for Resign, Save & Exit,
  and Delete & Exit.

- **Active Games Page:** Uses a tabbed, browser-like layout to switch
  between started games. For each saved game, you can choose to
  resume it, delete it, or return to the main menu.

The game implements standard chess rules, with the exception of
castling and en passant. When selecting a piece, all its
possible moves are highlighted on the board.

If a player's pawn reaches the opposite end of the board, a
pop-up dialog window allows the user to choose which piece to
promote it to. If the computer reaches a promotion square, it
automatically selects a Queen.

The application includes dedicated JSON processing functions to
persist game data:

- **read():** Parses accounts.json and games.json upon startup to
  restore existing user profiles and active game states.

- **write():** Serializes and updates current user points, active
  games, and overall progress back into the JSON files upon
  saving or closing a match.

Each captured piece grants points during the match:

- **Queen:** 90 points
- **Rook:** 50 points
- **Bishop / Knight:** 30 points
- **Pawn:** 10 points

At the end of a match, the user's overall account score is
updated (X_new = X + Y +/- bonus) based on the result:

- **Checkmate Victory:** You receive your captured piece points (Y)
  plus a +300 point bonus.

- **Checkmate Defeat:** You keep your captured piece points (Y),
  but suffer a -300 point penalty.

- **Draw / Computer Resign:** If the computer forfeits (by repeating
  the same position 3 times), you get your piece points (Y) plus a
  +150 point bonus.

- **Player Resign:** If you resign, you receive a -150 point penalty.

The codebase strictly respects the assignment constraints by using
design patterns to bring the code closer to industry standards:

- **Singleton:** Used for the main application class to globally
  manage active users, game sessions, and JSON data.

- **Factory:** Used in PieceFactory to instantiate chess piece objects
  during board setup, loading from JSON files, and pawn promotions.

- **Strategy:** Used to handle movement logic for each piece type
  independently, as well as for calculating match points.

- **Observer:** Used for the chessboard and graphical elements,
  automatically notifying the UI and status listeners when a move
  happens or a piece is captured.

All actions are wrapped in custom exception handling
(InvalidMoveException, InvalidCommandException) to ensure
deterministic behavior. For instance, if a player attempts an illegal move, the
application gracefully shows a "Move is not valid" notification
without crashing.