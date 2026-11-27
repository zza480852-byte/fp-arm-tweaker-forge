package dev.fparmtweaker;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.event.TickEvent;

/**
 * ต่อเข้ากับ RenderHandEvent ของ Forge (ยิงก่อนวาดแขนแต่ละข้าง)
 *
 * อีเวนต์นี้ยิงก่อน pushPose ของเกม ทำให้การแปลงที่เราใส่ "ค้าง" ไปถึงแขนข้างถัดไป
 * จึงต้องย้อนการแปลงของแขนข้างแรกก่อนใส่ของแขนข้างที่สอง (ใน PoseStack ตัวเดิมและเฟรมเดียวกัน)
 * ไม่ได้ยกเลิกอีเวนต์ จึงทำงานซ้อนกับมออื่นที่ปรับแขนได้
 */
public final class ArmHandHook {
	private static long frameId = 0;
	private static long appliedFrame = -1;
	private static PoseStack appliedStack = null;
	private static ArmTransform.Applied applied = null;

	private ArmHandHook() {
	}

	public static void onRenderFrame(TickEvent.RenderTickEvent.Pre event) {
		frameId++;
	}

	public static void onRenderHand(RenderHandEvent event) {
		PoseStack stack = event.getPoseStack();

		// ย้อนสิ่งที่เราทิ้งไว้ใน PoseStack ตัวนี้ในเฟรมนี้ (ถ้ามี)
		if (applied != null && appliedFrame == frameId && appliedStack == stack) {
			ArmTransform.undo(stack, applied);
		}
		applied = null;
		appliedStack = null;

		ArmTransform.Applied a = ArmTransform.apply(stack, event.getHand());
		if (a != null) {
			applied = a;
			appliedFrame = frameId;
			appliedStack = stack;
		}
	}
}
