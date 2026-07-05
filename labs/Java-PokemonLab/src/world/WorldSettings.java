package world;

import enums.TimeOfDay;
import enums.Weather;

public class WorldSettings {
    private TimeOfDay timeOfDay = TimeOfDay.DAY;
    private Weather weather = Weather.CLEAN;

    public TimeOfDay getTimeOfDay() { return timeOfDay; }
    public void setTimeOfDay(TimeOfDay timeOfDay) { this.timeOfDay = timeOfDay; }

    public Weather getWeather() { return weather; }
    public void setWeather(Weather weather) { this.weather = weather; }

    public String toString() {
        return "Настройки мира [Время=" + timeOfDay + ", Погода=" + weather + "]";
    }
}
