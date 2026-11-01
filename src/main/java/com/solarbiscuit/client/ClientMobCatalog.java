package com.solarbiscuit.client;

import com.solarbiscuit.SolarsMobs;
import com.solarbiscuit.client.archer.ArcherRenderer;
import com.solarbiscuit.client.arborist.ArboristRenderer;
import com.solarbiscuit.client.bard.BardRenderer;
import com.solarbiscuit.client.dragonknight.DragonKnightRenderer;
import com.solarbiscuit.client.gardener.GardenerRenderer;
import com.solarbiscuit.client.endwarrior.EndWarriorRenderer;
import com.solarbiscuit.client.milliner.MillinerRenderer;
import com.solarbiscuit.client.templar.TemplarRenderer;
import com.solarbiscuit.client.thief.ThiefRenderer;
import com.solarbiscuit.client.travelingwizard.TravelingWizardRenderer;
import com.solarbiscuit.ratlib.client.skin.HumanoidSkinTextures;
import com.solarbiscuit.registry.ModEntities;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.registries.RegistryObject;

import java.util.List;

public final class ClientMobCatalog {
    private ClientMobCatalog() {}

    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        for (RendererEntry<?> entry : ALL) {
            entry.register(event);
        }
    }

    private static final List<RendererEntry<?>> ALL = List.of(
            new RendererEntry<>(ModEntities.THIEF, ThiefRenderer::new),
            new RendererEntry<>(ModEntities.TEMPLAR, TemplarRenderer::new),
            new RendererEntry<>(ModEntities.END_WARRIOR, EndWarriorRenderer::new),
            new RendererEntry<>(ModEntities.ARCHER, ArcherRenderer::new),
            new RendererEntry<>(ModEntities.ARBORIST, ArboristRenderer::new),
            new RendererEntry<>(ModEntities.GARDENER, GardenerRenderer::new),
            new RendererEntry<>(ModEntities.TRAVELING_WIZARD, TravelingWizardRenderer::new),
            new RendererEntry<>(ModEntities.MILLINER, MillinerRenderer::new),
            new RendererEntry<>(ModEntities.BARD, BardRenderer::new),
            new RendererEntry<>(ModEntities.DRAGON_KNIGHT, DragonKnightRenderer::new),
            new RendererEntry<>(ModEntities.WASTELAND_SCAVENGER,
                    ctx -> new NeutralHumanoidRenderer<>(ctx, new HumanoidSkinTextures("wasteland_scavenger"))),
            // Until skins are added to their folders, these borrow a Scavenger / Templar skin.
            new RendererEntry<>(ModEntities.FEASTER,
                    ctx -> new NeutralHumanoidRenderer<>(ctx, new HumanoidSkinTextures("feaster",
                            skin("wasteland_scavenger/wasteland_scavenger_02.png")))),
            new RendererEntry<>(ModEntities.FORGOTTEN_KNIGHT,
                    ctx -> new NeutralHumanoidRenderer<>(ctx, new HumanoidSkinTextures("forgotten_knight",
                            skin("templar/templar.png"))))
    );

    @SuppressWarnings("removal")
    private static ResourceLocation skin(String path) {
        return new ResourceLocation(SolarsMobs.MOD_ID, "textures/entity/" + path);
    }

    private record RendererEntry<T extends Entity>(
            RegistryObject<EntityType<T>> type,
            EntityRendererProvider<T> provider
    ) {
        private void register(EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer(type.get(), provider);
        }
    }
}
