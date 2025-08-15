public class Dice {
    private int value;
    private boolean held;

    public Dice() {
        this.value = (int) (Math.random() * 6) + 1;  // Random value between 1 and 6
        this.held = false;
    }

    public void roll() {
        if (!held) {
            value = (int) (Math.random() * 6) + 1;
        }
    }

    public void reset() {
        this.value = 0;  // Reset the value to 0
       this.held = false;  // Clear the hold status
    }

    public void hold() {
        held = !held;  // Toggle hold status
    }

    public boolean isHeld() {
        return held;
    }
    public void setHeld(boolean held) {
        this.held = held;
    }
    public int getValue() {
        return value;
    }
}
