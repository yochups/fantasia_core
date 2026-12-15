package arcane_andre.fantasia_core.client;

public class CombatRollInput {

    private static boolean released;
    private static boolean down;

    public static boolean wasReleased() {
        return released;
    }

    public static void setReleased(boolean value) {
        released = value;
    }

    public static boolean isDown() {
        return down;
    }

    public static void setDown(boolean value) {
        down = value;
        if (!value) {
            released = true;
        }
    }
}
