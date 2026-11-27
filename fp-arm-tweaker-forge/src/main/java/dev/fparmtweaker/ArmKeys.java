package dev.fparmtweaker;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;

public final class ArmKeys {
	// ค่าที่เปลี่ยนต่อ 1 tick ขณะกดค้างปุ่ม (20 tick = 1 วินาที)
	private static final float MOVE_STEP = 0.004f;
	private static final float SCALE_STEP = 0.004f;

	private static KeyMapping xMinus, xPlus, yPlus, yMinus, zPlus, zMinus;
	private static KeyMapping scaleUp, scaleDown, reset, toggle;

	private ArmKeys() {
	}

	private static KeyMapping make(RegisterKeyMappingsEvent event, String name, int code) {
		KeyMapping key = new KeyMapping(
				"key." + FpArmTweaker.MODID + "." + name,
				InputConstants.Type.KEYBOARD,
				code,
				KeyMapping.Category.MISC
		);
		event.register(key);
		return key;
	}

	public static void register(RegisterKeyMappingsEvent event) {
		xMinus = make(event, "x_minus", InputConstants.KEY_LEFT);
		xPlus = make(event, "x_plus", InputConstants.KEY_RIGHT);
		yPlus = make(event, "y_plus", InputConstants.KEY_UP);
		yMinus = make(event, "y_minus", InputConstants.KEY_DOWN);
		zPlus = make(event, "z_plus", InputConstants.KEY_PAGEUP);
		zMinus = make(event, "z_minus", InputConstants.KEY_PAGEDOWN);
		scaleUp = make(event, "scale_up", InputConstants.KEY_HOME);
		scaleDown = make(event, "scale_down", InputConstants.KEY_END);
		reset = make(event, "reset", InputConstants.KEY_DELETE);
		toggle = make(event, "toggle", InputConstants.KEY_INSERT);
	}

	public static void onClientTick(TickEvent.ClientTickEvent.Post event) {
		if (toggle == null || Minecraft.getInstance().player == null) {
			return;
		}

		ArmConfig c = ArmConfig.get();
		boolean changed = false;

		while (toggle.consumeClick()) {
			c.enabled = !c.enabled;
			changed = true;
		}
		while (reset.consumeClick()) {
			c.reset();
			changed = true;
		}

		if (xMinus.isDown()) { c.offsetX -= MOVE_STEP; changed = true; }
		if (xPlus.isDown()) { c.offsetX += MOVE_STEP; changed = true; }
		if (yPlus.isDown()) { c.offsetY += MOVE_STEP; changed = true; }
		if (yMinus.isDown()) { c.offsetY -= MOVE_STEP; changed = true; }
		if (zPlus.isDown()) { c.offsetZ += MOVE_STEP; changed = true; }
		if (zMinus.isDown()) { c.offsetZ -= MOVE_STEP; changed = true; }
		if (scaleUp.isDown()) { c.scale += SCALE_STEP; changed = true; }
		if (scaleDown.isDown()) { c.scale -= SCALE_STEP; changed = true; }

		if (changed) {
			c.clamp();
			c.markDirty();
		} else {
			c.saveIfDirty(); // บันทึกเมื่อปล่อยปุ่มแล้ว
		}
	}
}
