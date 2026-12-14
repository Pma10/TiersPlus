// Generates the Spear gamemode icons at build time from the vanilla
// netherite spear sprite, encoded below as a 16x16 palette map.
// The icons are generated instead of committed as PNG files so the
// change can be pushed through text-only tooling; the output matches
// the other gamemode icons (classic silhouette, MCTiers two-tone,
// PvPTiers vanilla sprite).
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import javax.imageio.ImageIO;

public class SpearIconGenerator {
    private static final String[] SPRITE = {
            ".............aaa",
            "...........aabcd",
            ".........aaebcfd",
            ".......aagbecfd.",
            ".......agebcfhd.",
            "........aecfhd..",
            "........ichhhd..",
            ".......ijddhd...",
            "......ikd..dd...",
            ".....ikd........",
            "....ikd.........",
            "...ikd..........",
            "..ikd...........",
            ".ild............",
            "imd.............",
            "md..............",
    };

    private static final Map<Character, Integer> PALETTE = Map.ofEntries(
            Map.entry('a', 0x4A2940),
            Map.entry('b', 0x5D565D),
            Map.entry('c', 0x867B86),
            Map.entry('d', 0x231012),
            Map.entry('e', 0x584E56),
            Map.entry('f', 0x3C3232),
            Map.entry('g', 0x4B3F46),
            Map.entry('h', 0x31292A),
            Map.entry('i', 0x2F2122),
            Map.entry('j', 0x603432),
            Map.entry('k', 0x734543),
            Map.entry('l', 0x434043),
            Map.entry('m', 0x3B393B));

    private static final int CLASSIC_COLOR = 0xFCB054;
    private static final int MCTIERS_LIGHT = 0xC98A4B;
    private static final int MCTIERS_DARK = 0x7D4F21;

    public static void main(String[] args) throws IOException {
        Path base = Path.of(args[0])
                .resolve("resourcepacks/tiers-resources/assets/minecraft/textures/font/gamemodes");

        write(base.resolve("classic/spear.png"), classicIcon());
        write(base.resolve("mctiers/spear.png"), mctiersIcon());
        write(base.resolve("pvptiers/spear.png"), scaled(sprite(), 128));
    }

    private static BufferedImage sprite() {
        BufferedImage image = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                char pixel = SPRITE[y].charAt(x);
                if (pixel != '.')
                    image.setRGB(x, y, 0xFF000000 | PALETTE.get(pixel));
            }
        }
        return image;
    }

    // Single-color silhouette with anti-aliased edges, like the other classic icons.
    private static BufferedImage classicIcon() {
        BufferedImage mask = scaled(sprite(), 256);
        BufferedImage silhouette = new BufferedImage(256, 256, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 256; y++)
            for (int x = 0; x < 256; x++)
                if ((mask.getRGB(x, y) >>> 24) != 0)
                    silhouette.setRGB(x, y, 0xFF000000 | CLASSIC_COLOR);

        BufferedImage icon = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = icon.createGraphics();
        graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        graphics.drawImage(silhouette, 0, 0, 64, 64, null);
        graphics.dispose();
        return icon;
    }

    // Two-tone flat silhouette split by sprite luminance, like the other MCTiers icons.
    private static BufferedImage mctiersIcon() {
        BufferedImage source = sprite();
        BufferedImage flat = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                int rgb = source.getRGB(x, y);
                if ((rgb >>> 24) == 0)
                    continue;
                double luminance = 0.299 * ((rgb >> 16) & 0xFF)
                        + 0.587 * ((rgb >> 8) & 0xFF)
                        + 0.114 * (rgb & 0xFF);
                flat.setRGB(x, y, 0xFF000000 | (luminance >= 70 ? MCTIERS_LIGHT : MCTIERS_DARK));
            }
        }
        return scaled(flat, 128);
    }

    private static BufferedImage scaled(BufferedImage source, int size) {
        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        graphics.drawImage(source, 0, 0, size, size, null);
        graphics.dispose();
        return image;
    }

    private static void write(Path path, BufferedImage image) throws IOException {
        Files.createDirectories(path.getParent());
        File file = path.toFile();
        if (!ImageIO.write(image, "png", file))
            throw new IOException("No PNG writer available for " + file);
    }
}
