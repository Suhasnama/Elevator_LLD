package org.example.models;

import java.util.Objects;

public class Floor {
    private Integer id;
    private String name;

    public Floor(Integer id, String name) {
        this.id = id;
        this.name = name;
    }

    public Integer getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    @Override
    public boolean equals(Object obj) {
        if (Objects.isNull(obj) || !obj.getClass().equals(Floor.class))
            return false;
        return Objects.equals(this.getId(), ((Floor) obj).getId());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public String toString() {
        return "Floor{" +
                "id=" + id +
                ", name='" + name + '\'' +
                '}';
    }
}
