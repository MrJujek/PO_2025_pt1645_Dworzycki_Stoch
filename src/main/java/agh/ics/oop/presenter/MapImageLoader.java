package agh.ics.oop.presenter;

import agh.ics.oop.model.enums.MapDirection;
import javafx.scene.image.Image;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class MapImageLoader {
    private final Map<String, Image> terrainImages = new HashMap<>();
    private final Map<MapDirection, Image> borderImages = new HashMap<>();

    public void initialize() {
        loadBorderImages();
        loadTerrainImages();
    }

    private void loadTerrainImages() {
        try {
            terrainImages.put("grass", new Image(Objects.requireNonNull(getClass().getResourceAsStream("/textures/tilesets/grass.png"))));
            terrainImages.put("steppe", new Image(Objects.requireNonNull(getClass().getResourceAsStream("/textures/tilesets/steppe.png"))));
            terrainImages.put("plant", new Image(Objects.requireNonNull(getClass().getResourceAsStream("/textures/tilesets/plant.png"))));
        } catch (Exception e) {
            System.err.println("Failed to load terrain images: " + e.getMessage());
        }
    }

    public void loadBorderImages() {
        try {
            for (MapDirection direction : MapDirection.values()) {
                String filename = switch (direction) {
                    case MapDirection.NORTH -> "border_n.png";
                    case MapDirection.NORTHEAST -> "border_ne.png";
                    case MapDirection.EAST -> "border_e.png";
                    case MapDirection.SOUTHEAST -> "border_se.png";
                    case MapDirection.SOUTH -> "border_s.png";
                    case MapDirection.SOUTHWEST -> "border_sw.png";
                    case MapDirection.WEST -> "border_w.png";
                    case MapDirection.NORTHWEST -> "border_nw.png";
                };

                borderImages.put(direction, new Image(Objects.requireNonNull(getClass().getResourceAsStream("/textures/tilesets/" + filename))));
            }
        } catch (Exception e) {
            System.err.println("Failed to load border images: " + e.getMessage());
        }
    }

    public Image getTerrainImage(String name) {
        return terrainImages.get(name);
    }

    public Image getBorderImage(MapDirection direction) {
        return borderImages.get(direction);
    }
}
