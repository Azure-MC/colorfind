package colorfind.azure.mc.game;

/** Lifecycle phases of a ColorFind game session. */
public enum RoundState {
    IDLE,
    SPINNING,
    PLAYING,
    ROUND_END,
    FINISHED
}