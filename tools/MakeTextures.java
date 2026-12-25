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

    /** Leather is drawn in grey, because the game colours it: brown, or the dye. The rivets on top keep their colour. */
    static final int[] LEATHER = {0x4B4B4B, 0x828282, 0xB0B0B0, 0xD6D6D6, 0xFFFFFF};
    static final int[] RIVETS = {0xC9C9C9};

    // o outline and nail holes, d dark, m middle, l light, h highlight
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

/** Goat horn with an amethyst mouthpiece, an ender pearl as the ball and a diamond on the rim. */
static final String[] WHISTLE = {
        "................",
        "................",
        "...oo...........",
        "..o..o..........",
        "..o..ooooooooo..",
        "...oollokllaAAo.",
        "..ollllokmmaAAo.",
        ".ollqqqmmmmaaAo.",
        ".olqPPpqmmmoooo.",
        ".olqPppqmdo.....",
        ".omqpprqddo.....",
        ".odmqqqmdo......",
        "..oDddddo.......",
        "...ooooo........",
        "................",
        "................"};
static final String WHISTLE_KEYS = "okdmlqPprAaD";
static final int[] WHISTLE_COLORS = {0x2B1D14, 0x120B08, 0x7A5A3A, 0xB08C5E, 0xE0C894, 0x4A3423, 0xC9FFF2, 0x4FC9B0, 0x1C6F62, 0xD9A8FF, 0x8A5CCB, 0x4AEDD9};

static BufferedImage whistle() {
    BufferedImage out = image(16, 16);
    for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) {
        int key = WHISTLE_KEYS.indexOf(WHISTLE[y].charAt(x));
        if (key >= 0) out.setRGB(x, y, 0xFF000000 | WHISTLE_COLORS[key]);
    }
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
        String textures = "src/main/resources/assets/honse/textures/";
        for (var metal : METALS.entrySet()) {
            String name = metal.getKey() + "_horseshoe.png";
            save(icon(style, metal.getValue()), textures + "item/" + name);
            save(worn(metal.getValue()), textures + "entity/equipment/horse_body/" + name);
        }

        // The nail holes of the metal ones become rivets
        BufferedImage leather = image(16, 16), rivets = image(16, 16);
        for (int y = 0; y < 16; y++) {
            stamp(leather, new String[]{INVENTORY[y].replace("odl", "ohl").replace("omoo", "omdo")}, LEATHER, 0, y);
        }
        for (int[] at : new int[][]{{4, 8}, {4, 10}, {11, 8}, {11, 10}, {6, 5}, {9, 5}}) rivets.setRGB(at[0], at[1], 0xFF000000 | RIVETS[0]);
        save(leather, textures + "item/leather_horseshoe.png");
        save(rivets, textures + "item/leather_horseshoe_overlay.png");
        BufferedImage wornLeather = image(64, 64), wornRivets = image(64, 64);
        stamp(wornLeather, new String[]{"mmmmlhhlmmmmmmmm", "dmmdmllmdmmdd..d"}, LEATHER, 48, 34);
        stamp(wornLeather, new String[]{"mmmm", "m..m", "m..m", "mmmm"}, LEATHER, 56, 21);
        stamp(wornRivets, new String[]{".o..o..o..o....."}, RIVETS, 48, 34);
        save(wornLeather, textures + "entity/equipment/horse_body/leather_horseshoe.png");
        save(wornRivets, textures + "entity/equipment/horse_body/leather_horseshoe_overlay.png");

        save(whistle(), textures + "item/horse_whistle.png");

        // Empty slot: only the edge of the shape, in the grey of vanilla's horse armor slot
        BufferedImage slot = image(16, 16);
        for (int y = 1; y < 15; y++) for (int x = 1; x < 15; x++) {
            boolean edge = INVENTORY[y].charAt(x - 1) == '.' || INVENTORY[y].charAt(x + 1) == '.' || INVENTORY[y - 1].charAt(x) == '.' || INVENTORY[y + 1].charAt(x) == '.';
            if (INVENTORY[y].charAt(x) != '.' && edge) slot.setRGB(x, y, 0xFF7C7C7C);
        }
        save(slot, textures + "gui/sprites/container/slot/horseshoe.png");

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
