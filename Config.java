package pl.dino;

import net.fabricmc.loader.api.FabricLoader;
import java.io.*;
import java.nio.file.*;
import java.util.Properties;

public class Config {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("dinoclient.properties");

    public static void load() {
        if (!Files.exists(FILE)) return;
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(FILE)) {
            p.load(r);
            for (Mod m : Mod.values()) {
                String s = p.getProperty(m.name());
                if (s == null) continue;
                String[] a = s.split(",");
                m.on = Boolean.parseBoolean(a[0]);
                m.x = Integer.parseInt(a[1]);
                m.y = Integer.parseInt(a[2]);
            }
        } catch (IOException | RuntimeException e) { e.printStackTrace(); }
    }

    public static void save() {
        Properties p = new Properties();
        for (Mod m : Mod.values()) p.setProperty(m.name(), m.on + "," + m.x + "," + m.y);
        try (Writer w = Files.newBufferedWriter(FILE)) { p.store(w, "DinoClient"); }
        catch (IOException e) { e.printStackTrace(); }
    }
}
