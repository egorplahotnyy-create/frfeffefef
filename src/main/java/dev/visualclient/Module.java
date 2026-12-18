package dev.visualclient;

/** Одна функция клиента. x/y нужны только элементам HUD. */
public enum Module {
    WATERMARK("Watermark", Category.HUD, true, 4, 4),
    FPS("FPS", Category.HUD, true, 4, 18),
    PING("Ping", Category.HUD, true, 4, 32),
    COORDS("Coords", Category.HUD, true, 4, 46),
    DIRECTION("Direction", Category.HUD, true, 4, 60),
    CLOCK("Clock", Category.HUD, false, 4, 74),
    CPS("CPS", Category.HUD, false, 4, 88),
    KEYSTROKES("Keystrokes", Category.HUD, true, 4, 106),
    ARMOR("Armor", Category.HUD, true, 4, 180),
    POTIONS("Potions", Category.HUD, true, 100, 4),
    ARRAY_LIST("ArrayList", Category.HUD, true, -1, -1),

    ZOOM("Zoom", Category.VISUAL, true),
    FULLBRIGHT("Fullbright", Category.VISUAL, false),
    NO_HURT_CAM("NoHurtCam", Category.VISUAL, false),
    CROSSHAIR("Crosshair", Category.VISUAL, false),
    WINTER("Winter", Category.VISUAL, true),

    KILLER("Killer", Category.COMBAT, false),

    TOGGLE_SPRINT("ToggleSprint", Category.MISC, false);

    public enum Category { HUD, VISUAL, COMBAT, MISC }

    public final String title;
    public final Category category;
    public boolean enabled;
    public int x, y;
    /** Размер элемента с последней отрисовки (для редактора HUD). */
    public int width = 40, height = 12;

    Module(String title, Category category, boolean enabled) {
        this(title, category, enabled, 0, 0);
    }

    Module(String title, Category category, boolean enabled, int x, int y) {
        this.title = title;
        this.category = category;
        this.enabled = enabled;
        this.x = x;
        this.y = y;
    }

    public boolean movable() {
        return category == Category.HUD && this != ARRAY_LIST;
    }
}
