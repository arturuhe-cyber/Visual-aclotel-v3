package dev.aclotel.visual.module;

/**
 * Перетаскиваемый элемент HUD. Позиция хранится долей свободного места (0..1),
 * поэтому элемент не уезжает за экран при смене разрешения или GUI Scale.
 */
public class HudModule extends Module {
    private float relativeX;
    private float relativeY;
    private int width;
    private int height;

    public HudModule(String id, String name, String description, float relativeX, float relativeY,
                     int width, int height) {
        super(id, name, description, Category.INTERFACE);
        this.relativeX = clamp(relativeX);
        this.relativeY = clamp(relativeY);
        this.width = width;
        this.height = height;
    }

    public int x(int screenWidth) {
        return Math.round(relativeX * Math.max(0, screenWidth - width));
    }

    public int y(int screenHeight) {
        return Math.round(relativeY * Math.max(0, screenHeight - height));
    }

    public boolean contains(double mouseX, double mouseY, int screenWidth, int screenHeight) {
        int x = x(screenWidth);
        int y = y(screenHeight);
        return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
    }

    /** Вызывается при перетаскивании, координаты левого верхнего угла в пикселях GUI. */
    public void moveTo(double x, double y, int screenWidth, int screenHeight) {
        float newX = clamp((float) (x / Math.max(1, screenWidth - width)));
        float newY = clamp((float) (y / Math.max(1, screenHeight - height)));
        if (newX != relativeX || newY != relativeY) {
            relativeX = newX;
            relativeY = newY;
            changed();
        }
    }

    /** Загрузка из конфига. */
    public void setRelativePosition(float x, float y) {
        relativeX = clamp(x);
        relativeY = clamp(y);
    }

    /** Рендерер сообщает фактический размер элемента в этом кадре. */
    public void setSize(int width, int height) {
        this.width = width;
        this.height = height;
    }

    private static float clamp(float value) {
        return Float.isNaN(value) ? 0f : Math.max(0f, Math.min(1f, value));
    }

    public float relativeX() {
        return relativeX;
    }

    public float relativeY() {
        return relativeY;
    }

    public int width() {
        return width;
    }

    public int height() {
        return height;
    }
}
