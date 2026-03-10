package no.clueless.openparcel.visualizer;

import javafx.application.Application;
import javafx.scene.*;
import javafx.scene.paint.Color;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.Box;
import javafx.scene.transform.Rotate;
import javafx.stage.Stage;
import no.clueless.openparcel.core.Bin;
import no.clueless.openparcel.core.FirstFitBinPacker;
import no.clueless.openparcel.core.Item;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

public class Bin3DView extends Application {
    private final double scale;
    private final double maxWeight;

    public Bin3DView(double scale, double maxWeight) {
        if (scale <= 0) {
            throw new IllegalArgumentException("scale must be positive");
        }
        if (maxWeight <= 0) {
            throw new IllegalArgumentException("maxWeight must be positive");
        }
        this.scale     = scale;
        this.maxWeight = maxWeight;
    }

    public Bin3DView() {
        this(0.1, 20000.0);
    }

    protected Color getWeightColor(int weight) {
        var ratio = Math.min(weight / maxWeight, 1.0);

        double red;
        double green;

        if (ratio < 0.5) {
            red   = ratio * 2.0;
            green = 1.0;
        } else {
            red   = 1.0;
            green = 2.0 - (ratio * 2.0);
        }

        return Color.color(red, green, 0.0, 0.9);
    }

    protected Box createJfxBox(Item item) {
        var jfxBox = new Box(item.width() * scale, item.height() * scale, item.depth() * scale);

        jfxBox.setTranslateX((item.x() + (item.width() / 2.0)) * scale);
        jfxBox.setTranslateY(-(item.y() + (item.height() / 2.0)) * scale);
        jfxBox.setTranslateZ((item.z() + (item.depth() / 2.0)) * scale);

        var material = new PhongMaterial(getWeightColor(item.weight()));
        jfxBox.setMaterial(material);
        return jfxBox;
    }

    protected Box createJfxFloor(double width, double height, double depth) {
        var floor = new Box(width * scale, height * scale, depth * scale);

        floor.setTranslateX((width / 2.0) * scale);
        floor.setTranslateY(1);
        floor.setTranslateZ((depth / 2.0) * scale);
        floor.setMaterial(new PhongMaterial(Color.GRAY));

        return floor;
    }

    protected Group createJfxGroup(Rotate rotateX, Rotate rotateY) {
        var root  = new Group();

        // Boxes
        itemsToRender.stream()
                .map(this::createJfxBox)
                .forEach(jfxBox -> root.getChildren().add(jfxBox));

        // Floor
        root.getChildren().add(createJfxFloor(binToRender.width(), 1, binToRender.depth()));


        root.getTransforms().addAll(rotateX, rotateY);

        var centerX = (binToRender.width() / 2.0) * scale;
        var centerZ = (binToRender.depth() / 2.0) * scale;
        root.setTranslateX(-centerX);
        root.setTranslateZ(-centerZ);

        return root;
    }

    protected Camera createJfxCamera() {
        var camera = new PerspectiveCamera(true);
        //camera.setTranslateY(-600);
        camera.setTranslateZ(-250);
        camera.setNearClip(0.1);
        camera.setFarClip(2000.0);
        return camera;
    }

    protected Scene createJfxScene(Group root, Camera camera, Rotate rotateX, Rotate rotateY) {
        var scene = new Scene(root, 1024, 768, true, SceneAntialiasing.BALANCED);
        scene.setCamera(camera);
        scene.setFill(Color.ALICEBLUE);

        scene.setOnScroll(e -> {
            var delta = e.getDeltaY();

            var zoomFactor = 5.0;
            var newZ       = camera.getTranslateZ() + (delta * zoomFactor);

            if (newZ < -100 && newZ > -5000) {
                camera.setTranslateZ(newZ);
            }
        });

        var newMousePositionX = new AtomicReference<Double>();
        var newMousePositionY = new AtomicReference<Double>();
        var oldMousePositionX = new AtomicReference<Double>();
        var oldMousePositionY = new AtomicReference<Double>();

        scene.setOnMousePressed(e -> {
            oldMousePositionX.set(e.getSceneX());
            oldMousePositionY.set(e.getSceneY());
        });

        scene.setOnMouseDragged(e -> {
            newMousePositionX.set(e.getSceneX());
            newMousePositionY.set(e.getSceneY());

            rotateY.setAngle(rotateY.getAngle() + (newMousePositionX.get() - oldMousePositionX.get()));
            rotateX.setAngle(rotateX.getAngle() - (newMousePositionY.get() - oldMousePositionY.get()));

            oldMousePositionX.set(newMousePositionX.get());
            oldMousePositionY.set(newMousePositionY.get());
        });

        return scene;
    }

    @Override
    public void start(Stage stage) throws Exception {
        var rotateX = new Rotate(30, Rotate.X_AXIS);
        var rotateY = new Rotate(45, Rotate.Y_AXIS);
        var root    = createJfxGroup(rotateX, rotateY);
        var camera  = createJfxCamera();
        var scene   = createJfxScene(root, camera, rotateX, rotateY);

        stage.setTitle("OpenParcel 3D View");
        stage.setScene(scene);
        stage.show();
    }

    private static Bin        binToRender;
    private static List<Item> itemsToRender;

    public static void showBin(Bin bin, List<Item> items) {
        if (bin == null) {
            throw new IllegalArgumentException("pallet must not be null");
        }
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("items must not be null or empty");
        }
        binToRender   = bin;
        itemsToRender = items;
        launch();
    }

    public static void main(String[] args) {
        var bin       = Bin.createEuroPallet();
        var binPacker = new FirstFitBinPacker();
        var items = List.of(
                new Item(600, 400, 800, 15000),
                new Item(600, 400, 800, 900),
                new Item(300, 600, 300, 200),
                new Item(300, 600, 300, 200),
                new Item(200, 200, 200, 50)
        );

        var result = binPacker.canFitAll(bin, items);
        showBin(bin, result.items());
    }
}
