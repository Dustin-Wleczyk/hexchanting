package gay.thehivemind.hexchanting;
@net.neoforged.fml.common.EventBusSubscriber(modid="hexchanting",value=net.neoforged.api.distmarker.Dist.CLIENT)
public final class HexchantingClientEvents {
 @net.neoforged.bus.api.SubscribeEvent public static void renderers(net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers event){event.registerEntityRenderer(gay.thehivemind.hexchanting.entities.HexchantingEntities.ARROW.get(),net.minecraft.client.renderer.entity.TippableArrowRenderer::new);}
}
