package arcane_andre.fantasia_core.client;

public class CombatRollInput {

    private static boolean released;

    public static boolean wasReleased() {
        return released;
    }

    public static void setReleased(boolean value) {
        released = value;
    }
}
