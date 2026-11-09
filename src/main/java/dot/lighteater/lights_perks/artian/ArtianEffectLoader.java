package dot.lighteater.lights_perks.artian;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dot.lighteater.lights_perks.LightsPerks;
import dot.lighteater.lights_perks.skill.skill_sets.SkillSetEntry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class ArtianEffectLoader extends SimpleJsonResourceReloadListener {

    private static final Gson GSON = new Gson();

    private static final String DIRECTORY = "artian_effects";

    private static final List<ArtianEffect> ENTRIES =
            new ArrayList<>();

    public ArtianEffectLoader() {
        super(GSON, DIRECTORY);
    }

    @Override
    protected void apply(
            Map<ResourceLocation, JsonElement> resources,
            ResourceManager resourceManager,
            ProfilerFiller profiler
    ) {
        ENTRIES.clear();

        for (Map.Entry<ResourceLocation, JsonElement> entry : resources.entrySet()) {
            try {
                ArtianEffect artianEffect = GSON.fromJson(entry.getValue(), ArtianEffect.class);
                ENTRIES.add(artianEffect);
            } catch (Exception e){
                LightsPerks.LOGGER.debug("Failed to load JSON: " + e);
            }
        }

        LightsPerks.LOGGER.debug("Loaded {} artian entries", ENTRIES.size());
    }

    public static List<ArtianEffect> getEntries() {
        return Collections.unmodifiableList(ENTRIES);
    }
}