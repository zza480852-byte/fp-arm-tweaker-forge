package dev.fparmtweaker;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;

/**
 * ปรับ PoseStack ของแขนมุมมองบุคคนที่ 1
 * View space: +X ขวา, +Y ขึ้น, +Z เข้าหาตา
 */
public final class ArmTransform {
	// จุดหมุนโดยประมาณของแขนใน view space (ใช้ย่อแขน "อยู่กับที่" ไม่ลอยเข้ากลางจอ)
	private static final float PIVOT_X = 0.6f;
	private static final float PIVOT_Y = -0.55f;
	private static final float PIVOT_Z = -0.72f;

	/** ค่าที่ใช้จริงในครั้งนั้น เก็บไว้เพื่อย้อนกลับได้เป๊ะ */
	public record Applied(float ox, float oy, float oz, float px, float py, float pz, float scale) {
	}

	private ArmTransform() {
	}

	/** @return ค่าที่ใช้ หรือ null ถ้าปิดมออยู่ */
	public static Applied apply(PoseStack poseStack, InteractionHand hand) {
		ArmConfig c = ArmConfig.get();
		if (!c.enabled) {
			return null;
		}

		LocalPlayer player = Minecraft.getInstance().player;
		HumanoidArm mainArm = player == null ? HumanoidArm.RIGHT : player.getMainArm();
		HumanoidArm arm = hand == InteractionHand.MAIN_HAND
				? mainArm
				: (mainArm == HumanoidArm.RIGHT ? HumanoidArm.LEFT : HumanoidArm.RIGHT);
		float side = arm == HumanoidArm.RIGHT ? 1.0f : -1.0f;

		float ox = c.mirrorX ? c.offsetX * side : c.offsetX;
		Applied a = new Applied(ox, c.offsetY, c.offsetZ, PIVOT_X * side, PIVOT_Y, PIVOT_Z, c.scale);

		// 1) ขยับตำแหน่ง X/Y/Z
		poseStack.translate(a.ox(), a.oy(), a.oz());
		// 2) ย่อ/ขยายรอบจุดหมุนของแขน
		poseStack.translate(a.px(), a.py(), a.pz());
		poseStack.scale(a.scale(), a.scale(), a.scale());
		poseStack.translate(-a.px(), -a.py(), -a.pz());
		return a;
	}

	/** ย้อนการแปลงที่ apply() ทำไว้ (ลำดับกลับด้าน) */
	public static void undo(PoseStack poseStack, Applied a) {
		float inv = 1.0f / a.scale();
		poseStack.translate(a.px(), a.py(), a.pz());
		poseStack.scale(inv, inv, inv);
		poseStack.translate(-a.px(), -a.py(), -a.pz());
		poseStack.translate(-a.ox(), -a.oy(), -a.oz());
	}
}
