package dev.fparmtweaker;

import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

/** มอดฝั่งไคลเอนต์เท่านั้น (clientSideOnly=true ใน mods.toml) */
@Mod(FpArmTweaker.MODID)
public final class FpArmTweaker {
	public static final String MODID = "fparmtweaker";

	public FpArmTweaker(FMLJavaModLoadingContext context) {
		ArmConfig.get(); // โหลดไฟล์ตั้งค่า

		RegisterKeyMappingsEvent.BUS.addListener(ArmKeys::register);
		TickEvent.ClientTickEvent.Post.BUS.addListener(ArmKeys::onClientTick);

		TickEvent.RenderTickEvent.Pre.BUS.addListener(ArmHandHook::onRenderFrame);
		RenderHandEvent.BUS.addListener(ArmHandHook::onRenderHand);
	}
}
