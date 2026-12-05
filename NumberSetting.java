package dev.aclotel.visual.module.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public final class NumberSetting extends Setting<Double> {
    private final double min;
    private final double max;
    private final double step;

    public NumberSetting(String id, String name, double defaultValue, double min, double max, double step) {
        super(id, name, defaultValue);
        this.min = min;
        this.max = max;
        this.step = step;
    }

    @Override
    protected Double sanitize(Double newValue) {
        if (newValue == null || !Double.isFinite(newValue)) {
            return get();
        }
        double snapped = min + Math.round((newValue - min) / step) * step;
        // Убираем хвосты вида 0.30000000000000004.
        snapped = Math.round(snapped * 10_000.0) / 10_000.0;
        return Math.max(min, Math.min(max, snapped));
    }

    public float getFloat() {
        return get().floatValue();
    }

    public double min() {
        return min;
    }

    public double max() {
        return max;
    }

    public double step() {
        return step;
    }

    @Override
    public JsonElement toJson() {
        return new JsonPrimitive(get());
    }

    @Override
    public void fromJson(JsonElement json) {
        if (json.isJsonPrimitive() && json.getAsJsonPrimitive().isNumber()) {
            set(json.getAsDouble());
        }
    }
}
