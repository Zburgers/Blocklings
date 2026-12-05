package com.willr27.blocklings.client.renderer.entity;

import com.mojang.blaze3d.platform.NativeImage;
import com.willr27.blocklings.Blocklings;
import com.willr27.blocklings.config.BlocklingsConfig;
import com.willr27.blocklings.entity.blockling.BlocklingType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.ARGB;

import java.io.IOException;
import java.util.HashSet;
import java.util.Set;

/** Builds mixed-type textures from the original base textures and alpha masks. */
public final class BlocklingTextures
{
    private static final Set<Identifier> GENERATED = new HashSet<>();
    private static ResourceManager currentResources;

    public static Identifier get(BlocklingType original, BlocklingType current, int variant)
    {
        if (original == current || BlocklingsConfig.CLIENT.disableDirtyBlocklings)
        {
            return current.entityTexture;
        }
        Minecraft minecraft = Minecraft.getInstance();
        ResourceManager resources = minecraft.getResourceManager();
        if (resources != currentResources)
        {
            GENERATED.forEach(minecraft.getTextureManager()::release);
            GENERATED.clear();
            currentResources = resources;
        }
        Identifier mixed = original.getCombinedTexture(current, variant);
        if (GENERATED.add(mixed))
        {
            try (NativeImage base = read(resources, original.entityTexture);
                 NativeImage outer = read(resources, current.entityTexture);
                 NativeImage mask = read(resources, Blocklings.id("textures/entity/blockling/blockling_mask_" + variant + ".png")))
            {
                if (base.getWidth() != outer.getWidth() || base.getHeight() != outer.getHeight()
                        || base.getWidth() != mask.getWidth() || base.getHeight() != mask.getHeight())
                {
                    throw new IOException("Base textures and mask must have the same dimensions");
                }
                NativeImage image = new NativeImage(base.getWidth(), base.getHeight(), false);
                for (int y = 0; y < base.getHeight(); y++)
                {
                    for (int x = 0; x < base.getWidth(); x++)
                    {
                        image.setPixel(x, y, ARGB.srgbLerp(ARGB.alpha(mask.getPixel(x, y)) / 255.0F, outer.getPixel(x, y), base.getPixel(x, y)));
                    }
                }
                minecraft.getTextureManager().register(mixed, new DynamicTexture(mixed::toString, image));
            }
            catch (IOException exception)
            {
                GENERATED.remove(mixed);
                Blocklings.LOGGER.warn("Could not blend Blockling texture {}", mixed, exception);
                return current.entityTexture;
            }
        }
        return mixed;
    }

    private static NativeImage read(ResourceManager resources, Identifier path) throws IOException
    {
        try (var stream = resources.open(path))
        {
            return NativeImage.read(stream);
        }
    }
}
