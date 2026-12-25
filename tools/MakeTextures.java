import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.*;
import javax.imageio.ImageIO;

/** Draws every texture of the mod. Run from the project folder: java tools/MakeTextures.java [classic|tilted|pair|heavy] [preview folder] */
public class MakeTextures {
    // Outline, dark, middle, light, highlight
    static final Map<String, int[]> METALS = new LinkedHashMap<>();
    static {
        METALS.put("copper", new int[]{0x54240F, 0x8A3F26, 0xC15A36, 0xE77C56, 0xFCB79A});
        METALS.put("iron", new int[]{0x353535, 0x727272, 0xA8A8A8, 0xD8D8D8, 0xFFFFFF});
        METALS.put("golden", new int[]{0x5D3A08, 0xB26411, 0xE9B115, 0xFDF55F, 0xFFFFD6});
        METALS.put("diamond", new int[]{0x0A3F47, 0x1C919A, 0x2CCDB1, 0x6EECD2, 0xD5FFF6});
        METALS.put("netherite", new int[]{0x111111, 0x2E2628, 0x443B3D, 0x5F5457, 0x867B7F});
    }

    // o outline and nail holes, d dark, m middle, l light, h highlight
    static final String[] CLASSIC = {
            "................",
            ".....oooooo.....",
            "...oohhhllloo...",
            "..ohhllllmmmmo..",
            ".ohhlollmmommdo.",
            ".ohllmoooommmdo.",
            ".ohllo....ommdo.",
            ".oholo....omodo.",
            ".ohllo....ommdo.",
            ".ohllo....ommdo.",
            ".oholo....omodo.",
            ".ohllo....ommdo.",
            ".ohlmo....ommdo.",
            "ohhlmmo..ommmddo",
            "ommmddo..odddddo",
            ".ooooo....ooooo."};
    /** The classic shape for the inventory. Like vanilla boots: three empty rows above and below, so the durability bar fits. */
    static final String[] INVENTORY = {
            "................",
            "................",
            "................",
            ".....oooooo.....",
            "...oohhlllmoo...",
            "..ohhlllmmmmdo..",
            "..ohlloooommdo..",
            "..ohlo....omdo..",
            "..odlo....omoo..",
            "..ohlo....omdo..",
            "..odlo....omoo..",
            "..ohhlo..ommdo..",
            "...oooo..oooo...",
            "................",
            "................",
            "................"};
    static final String[] SMALL = {
            "..oooooo..",
            ".ohhhllmo.",
            "ohhlllmmdo",
            "ohloooomdo",
            "ohlo..omdo",
            "ohoo..oodo",
            "ohlo..omdo",
            "ohlo..omdo",
            "ohmo..oddo",
            ".oo....oo."};
    static final String[] HEAVY = {
            ".ooooo....ooooo.",
            "ohhlmmo..ohlmmdo",
            "ohhlmdo..ohlmmdo",
            "ohllmo....olmmdo",
            "ohlomo....olomdo",
            "ohllmo....olmmdo",
            "ohllmo....olmmdo",
            "ohlomo....olomdo",
            "ohllmo....olmmdo",
            "ohllmmo..ohlmmdo",
            "ohlolmmoohllomdo",
            ".ohlllmhhlllmdo.",
            ".oohllllllmmddo.",
            "..oommmmmmdddo..",
            "....oodhhdoo....",
            "......oooo......"};

    static BufferedImage image(int w, int h) { return new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB); }

    static void stamp(BufferedImage to, String[] art, int[] metal, int x0, int y0) {
        for (int y = 0; y < art.length; y++) for (int x = 0; x < art[y].length(); x++) {
            int tone = "odmlh".indexOf(art[y].charAt(x));
            if (tone >= 0) to.setRGB(x0 + x, y0 + y, 0xFF000000 | metal[tone]);
        }
    }

    /** The classic shape turned by 45 degrees, lit from the top left. */
    static BufferedImage tilted(int[] metal) {
        BufferedImage out = image(16, 16);
        boolean[][] in = new boolean[18][18];
        double[][] side = new double[18][18];
        for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) {
            double dx = x - 9.0, dy = y - 6.0, r = Math.sqrt(0.5);
            double u = (dx + dy) * r, v = (-dx + dy) * r; // v runs towards the open end at the bottom left
            double d = v < 0 ? Math.hypot(u, v) : Math.abs(u);
            in[x + 1][y + 1] = d > 2.3 && d < 5.3 && v < 7.6;
            double nx = v < 0 ? u / Math.max(d, .01) : Math.signum(u), nv = v < 0 ? v / Math.max(d, .01) : 0;
            double toLight = -(nx * r - nv * r) - (nx * r + nv * r);
            side[x + 1][y + 1] = toLight * (d > 3.8 ? 1 : -1);
        }
        for (int y = 1; y < 17; y++) for (int x = 1; x < 17; x++) {
            if (in[x][y]) {
                double s = side[x][y];
                out.setRGB(x - 1, y - 1, 0xFF000000 | metal[s > 0.7 ? 4 : s > 0 ? 3 : s > -0.7 ? 2 : 1]);
            } else if (in[x - 1][y] || in[x + 1][y] || in[x][y - 1] || in[x][y + 1]) {
                out.setRGB(x - 1, y - 1, 0xFF000000 | metal[0]);
            }
        }
    for (int u = -1; u <= 1; u += 2) for (int v = 0; v <= 6; v += 3) {
        double r = Math.sqrt(0.5);
        out.setRGB((int) Math.round(9 + (u * 3.8 - v) * r), (int) Math.round(6 + (u * 3.8 + v) * r), 0xFF000000 | metal[0]);
    }
    return out;
}

static BufferedImage icon(String style, int[] metal) {
        if (style.equals("tilted")) return tilted(metal);
        BufferedImage out = image(16, 16);
        switch (style) {
            case "classic" -> stamp(out, INVENTORY, metal, 0, 0);
            case "pair" -> { stamp(out, SMALL, metal, 6, 0); stamp(out, SMALL, metal, 0, 6); }
            case "heavy" -> stamp(out, HEAVY, metal, 0, 0);
            default -> throw new IllegalArgumentException(style);
        }
        return out;
    }

    static BufferedImage logo(int[] metal) {
        BufferedImage out = image(16, 16);
        stamp(out, CLASSIC, metal, 0, 0);
        return out;
    }

    /** On the hoof, in the layout of horse armor: a rim that is open at the heel, with nail holes and clips above it. */
    static BufferedImage worn(int[] metal) {
        BufferedImage out = image(64, 64);
        // Outer side, front, inner side, back of the leg: its two lowest rows
        stamp(out, new String[]{"..m..hl..m......", "mololhhlololm..m"}, metal, 48, 34);
        // From below
        stamp(out, new String[]{"mllm", "m..m", "m..m", "mllm"}, metal, 56, 21);
        return out;
    }

    static BufferedImage scale(BufferedImage in, int by) {
        BufferedImage out = image(in.getWidth() * by, in.getHeight() * by);
        Graphics2D g = out.createGraphics();
        g.drawImage(in, 0, 0, out.getWidth(), out.getHeight(), null);
        g.dispose();
        return out;
    }

    static void save(BufferedImage image, String path) throws Exception {
        File file = new File(path);
        file.getAbsoluteFile().getParentFile().mkdirs();
        ImageIO.write(image, "png", file);
    }

    public static void main(String[] args) throws Exception {
        String style = args.length > 0 ? args[0] : "classic";
        String textures = "src/main/resources/assets/horse-gear/textures/";
        for (var metal : METALS.entrySet()) {
            String name = metal.getKey() + "_horseshoe.png";
            save(icon(style, metal.getValue()), textures + "item/" + name);
            save(worn(metal.getValue()), textures + "entity/equipment/horse_body/" + name);
        }

        // Empty slot: only the edge of the shape, in the grey of vanilla's horse armor slot
        BufferedImage slot = image(16, 16);
        for (int y = 1; y < 15; y++) for (int x = 1; x < 15; x++) {
            boolean edge = INVENTORY[y].charAt(x - 1) == '.' || INVENTORY[y].charAt(x + 1) == '.' || INVENTORY[y - 1].charAt(x) == '.' || INVENTORY[y + 1].charAt(x) == '.';
            if (INVENTORY[y].charAt(x) != '.' && edge) slot.setRGB(x, y, 0xFF7C7C7C);
        }
        save(slot, textures + "gui/sprites/container/slot/horseshoe.png");

        BufferedImage logo = image(256, 256);
        Graphics2D g = logo.createGraphics();
        g.setColor(new Color(0x5B8C3E));
        g.fillRoundRect(0, 0, 256, 256, 48, 48);
        g.drawImage(scale(logo(METALS.get("diamond")), 13), 24, 24, null);
        g.dispose();
        save(logo, "src/main/resources/assets/horse-gear/icon.png");

        if (args.length > 1) {
            String[] styles = {"classic", "tilted", "pair", "heavy"};
            BufferedImage sheet = image(5 * 110 + 10, 4 * 110 + 10);
            Graphics2D s = sheet.createGraphics();
            s.setColor(new Color(0x8B8B8B));
            s.fillRect(0, 0, sheet.getWidth(), sheet.getHeight());
            for (int row = 0; row < 4; row++) {
                int col = 0;
                for (var metal : METALS.entrySet()) {
                    BufferedImage icon = icon(styles[row], metal.getValue());
                    save(icon, args[1] + "/" + styles[row] + "_" + metal.getKey() + ".png");
                    s.drawImage(scale(icon, 6), 12 + col++ * 110, 12 + row * 110, null);
                }
            }
            s.dispose();
            save(sheet, args[1] + "/sheet.png");
        }
    }
}
