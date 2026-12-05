package dev.aclotel.visual.module;

/**
 * Кодировка бинда в одном int: клавиатура >= 0 (коды GLFW), NONE = -1,
 * кнопки мыши = MOUSE_OFFSET - номер кнопки.
 */
public final class Keys {
    public static final int NONE = -1;
    private static final int MOUSE_OFFSET = -100;

    private Keys() {
    }

    public static int mouse(int button) {
        return MOUSE_OFFSET - button;
    }

    public static boolean isMouse(int code) {
        return code <= MOUSE_OFFSET;
    }

    public static int mouseButton(int code) {
        return MOUSE_OFFSET - code;
    }
}
