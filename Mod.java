package pl.dino;

public enum Mod {
    FPS("FPS", true, 5, 5), CPS("CPS", true, 5, 17), PING("Ping", true, 5, 29),
    COORDS("Koordynaty", true, 5, 41), DIRECTION("Kierunek", true, 5, 53),
    ARMOR("Stan zbroi", true, 5, 70), EFFECTS("Efekty mikstur", true, 100, 5),
    KEYS("Klawisze WASD", true, 5, 150),
    NIGHT("Widzenie w ciemnosci", false), ZOOM("Zoom (klawisz C)", true), SPRINT("Auto sprint", false);

    public final String label;
    public final boolean hud;
    public boolean on;
    public int x, y, w = 60, h = 10;

    Mod(String label, boolean on, int x, int y) { this.label = label; this.on = on; this.x = x; this.y = y; this.hud = true; }
    Mod(String label, boolean on) { this.label = label; this.on = on; this.hud = false; }
}
