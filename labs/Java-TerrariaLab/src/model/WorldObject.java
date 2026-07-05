package model;

import java.util.Objects;

public abstract class WorldObject {
    private final int id;
    private final String name;

    protected WorldObject(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public final int getId() { return id; }
    public final String getName() { return name; }

    public final String toString() {
        return getClass().getSimpleName() + "[id=" + id + ", имя=" + name + "]";
    }

    public final boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        WorldObject that = (WorldObject) o;
        return id == that.id && Objects.equals(name, that.name);
    }

    public final int hashCode() {
        return Objects.hash(id, name);
    }
}
