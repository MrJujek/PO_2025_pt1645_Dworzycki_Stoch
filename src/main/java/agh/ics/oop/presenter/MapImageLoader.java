package agh.ics.oop.presenter;

import agh.ics.oop.model.enums.MapDirection;
import javafx.scene.image.Image;
import javafx.scene.image.PixelReader;
import javafx.scene.image.WritableImage;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class MapImageLoader {
    private final Map<String, Map<MapDirection, Image>> animalSprites = new HashMap<>();
    private final Map<String, Image> terrainImages = new HashMap<>();
    private final Map<MapDirection, Image> borderImages = new HashMap<>();
    
    public void initialize() {
        loadAnimalSprites("Fox", "/textures/sprites/Fox.png");
        loadAnimalSprites("Boar", "/textures/sprites/Boar.png");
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

    private void loadAnimalSprites(String type, String resourcePath) {
        try {

            Image spriteSheet = new Image(Objects.requireNonNull(getClass().getResourceAsStream(resourcePath)));
            PixelReader reader = spriteSheet.getPixelReader();
            Map<MapDirection, Image> sprites = new HashMap<>();

            int width = 32;
            int height = 32;

            sprites.put(MapDirection.SOUTH, new WritableImage(reader, 0, 0, width, height));
            sprites.put(MapDirection.NORTH, new WritableImage(reader, 0, 32, width, height));
            sprites.put(MapDirection.WEST, new WritableImage(reader, 0, 64, width, height));
            sprites.put(MapDirection.EAST, new WritableImage(reader, 0, 96, width, height));

            sprites.put(MapDirection.SOUTHEAST, sprites.get(MapDirection.EAST));
            sprites.put(MapDirection.SOUTHWEST, sprites.get(MapDirection.WEST));
            sprites.put(MapDirection.NORTHEAST, sprites.get(MapDirection.EAST));
            sprites.put(MapDirection.NORTHWEST, sprites.get(MapDirection.WEST));

            animalSprites.put(type, sprites);

        } catch (Exception e) {
            System.err.println("Failed to load sprite: " + e.getMessage());
        }
    }

    public Image getAnimalImage(boolean isFast, MapDirection direction) {
        String type = isFast ? "Boar" : "Fox";

        return animalSprites.getOrDefault(type, Map.of()).get(direction);
    }
}
