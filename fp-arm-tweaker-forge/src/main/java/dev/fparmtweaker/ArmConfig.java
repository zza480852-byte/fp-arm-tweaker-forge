package dev.fparmtweaker;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.minecraftforge.fml.loading.FMLPaths;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

/** ค่าตั้งของแขน เก็บในไฟล์ config/fp-arm-tweaker.json (แก้ด้วยมือได้เช่นกัน) */
public final class ArmConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static ArmConfig instance;

	public boolean enabled = true;
	/** 1.0 = ขนาดปกติ, 0.7 = เล็กลง 30% */
	public float scale = 0.7f;
	/** ขยับซ้าย/ขวา (ถ้า mirrorX เปิด: บวก = ขยับออกด้านนอกของตัวทั้งสองแขน) */
	public float offsetX = 0.0f;
	/** ขยับขึ้น/ลง (บวก = ขึ้น) */
	public float offsetY = 0.0f;
	/** ขยับเข้า/ออกจากตา (บวก = เข้าใกล้ตา, ลบ = ไกลออกไป) */
	public float offsetZ = 0.0f;
	public boolean mirrorX = true;

	private transient boolean dirty;

	public static ArmConfig get() {
		if (instance == null) {
			instance = load();
		}
		return instance;
	}

	public void reset() {
		enabled = true;
		scale = 0.7f;
		offsetX = 0.0f;
		offsetY = 0.0f;
		offsetZ = 0.0f;
	}

	public void clamp() {
		scale = Math.max(0.1f, Math.min(2.0f, scale));
		offsetX = Math.max(-2.0f, Math.min(2.0f, offsetX));
		offsetY = Math.max(-2.0f, Math.min(2.0f, offsetY));
		offsetZ = Math.max(-2.0f, Math.min(2.0f, offsetZ));
	}

	public void markDirty() {
		dirty = true;
	}

	public void saveIfDirty() {
		if (!dirty) {
			return;
		}
		dirty = false;
		try (Writer w = Files.newBufferedWriter(file())) {
			GSON.toJson(this, w);
		} catch (IOException e) {
			System.err.println("[fparmtweaker] could not save config: " + e);
		}
	}

	private static Path file() {
		return FMLPaths.CONFIGDIR.get().resolve("fp-arm-tweaker.json");
	}

	private static ArmConfig load() {
		Path f = file();
		if (Files.exists(f)) {
			try (Reader r = Files.newBufferedReader(f)) {
				ArmConfig c = GSON.fromJson(r, ArmConfig.class);
				if (c != null) {
					c.clamp();
					return c;
				}
			} catch (Exception e) {
				System.err.println("[fparmtweaker] could not read config, using defaults: " + e);
			}
		}
		ArmConfig c = new ArmConfig();
		c.markDirty();
		c.saveIfDirty();
		return c;
	}
}
