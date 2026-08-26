package Utils;

public interface GameStatusObserver {

    void onGameEnded(int finalScore, String endStatus);
}