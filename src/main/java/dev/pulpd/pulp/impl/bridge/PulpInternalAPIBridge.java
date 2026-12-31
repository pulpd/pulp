package dev.pulpd.pulp.impl.bridge;

import com.destroystokyo.paper.SkinParts;
import dev.pulpd.pulp.impl.bridge.lifecycle.UnsupportedLifecycleEventManager;
import dev.pulpd.pulp.impl.test.UnitTestIgnored;
import io.papermc.paper.InternalAPIBridge;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.datacomponent.item.ResolvableProfile;
import io.papermc.paper.entity.poi.PoiType;
import io.papermc.paper.persistence.PersistentDataKey;
import io.papermc.paper.plugin.lifecycle.event.LifecycleEventManager;
import io.papermc.paper.world.damagesource.CombatEntry;
import io.papermc.paper.world.damagesource.FallLocationType;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.flattener.ComponentFlattener;
import org.bukkit.GameRule;
import org.bukkit.NamespacedKey;
import org.bukkit.Statistic;
import org.bukkit.attribute.Attributable;
import org.bukkit.block.Biome;
import org.bukkit.command.CommandSender;
import org.bukkit.damage.DamageEffect;
import org.bukkit.damage.DamageSource;
import org.bukkit.damage.DamageType;
import org.bukkit.enchantments.EnchantmentOffer;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;
import org.jspecify.annotations.Nullable;

import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * Provides Paper's {@link InternalAPIBridge} service. It gives each plugin a lifecycle event manager and uses the
 * default version fetcher; every other method throws {@link UnsupportedOperationException}.
 */
@SuppressWarnings("removal")
public final class PulpInternalAPIBridge implements InternalAPIBridge {

    private final Supplier<LifecycleEventManager<Plugin>> managers;

    /**
     * Creates a bridge whose lifecycle event managers refuse every handler.
     */
    @UnitTestIgnored(reason = "only wires the default dependencies")
    public PulpInternalAPIBridge() {
        this(UnsupportedLifecycleEventManager::new);
    }

    /**
     * Creates a bridge with every dependency injected.
     *
     * @param managers creates the lifecycle event manager of each plugin
     */
    PulpInternalAPIBridge(Supplier<LifecycleEventManager<Plugin>> managers) {
        this.managers = managers;
    }

    @Override
    public Biome constructLegacyCustomBiome() {
        throw unsupported("constructLegacyCustomBiome");
    }

    @Override
    public CombatEntry createCombatEntry(LivingEntity entity, DamageSource damageSource, float damage) {
        throw unsupported("createCombatEntry");
    }

    @Override
    public CombatEntry createCombatEntry(DamageSource damageSource, float damage, @Nullable FallLocationType fallLocationType, float fallDistance) {
        throw unsupported("createCombatEntry");
    }

    @Override
    public Predicate<CommandSourceStack> restricted(Predicate<CommandSourceStack> predicate, boolean restricted) {
        throw unsupported("restricted");
    }

    @Override
    public ResolvableProfile defaultMannequinProfile() {
        throw unsupported("defaultMannequinProfile");
    }

    @Override
    public SkinParts.Mutable allSkinParts() {
        throw unsupported("allSkinParts");
    }

    @Override
    public Component defaultMannequinDescription() {
        throw unsupported("defaultMannequinDescription");
    }

    @Override
    public <MODERN, LEGACY> GameRule<LEGACY> legacyGameRuleBridge(GameRule<MODERN> rule,
                                                                  Function<LEGACY, MODERN> fromLegacyToModern,
                                                                  Function<MODERN, LEGACY> toLegacyFromModern,
                                                                  Class<LEGACY> legacyClass) {
        throw unsupported("legacyGameRuleBridge");
    }

    @Override
    public Set<Pose> validMannequinPoses() {
        throw unsupported("validMannequinPoses");
    }

    @Override
    public PoiType.Occupancy createOccupancy(String enumNameEntry) {
        throw unsupported("createOccupancy");
    }

    @Override
    public DamageSource.Builder createDamageSourceBuilder(DamageType damageType) {
        throw unsupported("createDamageSourceBuilder");
    }

    @Override
    public DamageEffect getDamageEffect(String key) {
        throw unsupported("getDamageEffect");
    }

    @Override
    public String getTranslationKey(EntityType entityType) {
        throw unsupported("getTranslationKey");
    }

    @Override
    public SpawnCategory getSpawnCategory(EntityType entityType) {
        throw unsupported("getSpawnCategory");
    }

    @Override
    public ItemStack deserializeItem(byte[] data) {
        throw unsupported("deserializeItem");
    }

    @Override
    public boolean hasDefaultEntityAttributes(NamespacedKey entityKey) {
        throw unsupported("hasDefaultEntityAttributes");
    }

    @Override
    public Attributable getDefaultEntityAttributes(NamespacedKey entityKey) {
        throw unsupported("getDefaultEntityAttributes");
    }

    @Override
    public String getStatisticCriteriaKey(Statistic statistic) {
        throw unsupported("getStatisticCriteriaKey");
    }

    @Override
    public LifecycleEventManager<Plugin> createPluginLifecycleEventManager(JavaPlugin plugin, BooleanSupplier registrationCheck) {
        return this.managers.get();
    }

    @Override
    public ItemStack createEmptyStack() {
        throw unsupported("createEmptyStack");
    }

    @Override
    public Component resolveWithContext(Component component, @Nullable CommandSender context,
                                        @Nullable Entity scoreboardSubject, boolean bypassPermissions) {
        throw unsupported("resolveWithContext");
    }

    @Override
    public ComponentFlattener componentFlattener() {
        throw unsupported("componentFlattener");
    }

    @Override
    public <C> PersistentDataKey<C> createPersistentDataKey(Key key, PersistentDataType<?, C> type) {
        throw unsupported("createPersistentDataKey");
    }

    @Override
    public @Nullable EnchantmentOffer[] rollEnchantmentOffers(ItemStack targetStack, int seed, int bookshelfCount,
                                                              int offerAmount) {
        throw unsupported("rollEnchantmentOffers");
    }

    private static UnsupportedOperationException unsupported(String method) {
        return new UnsupportedOperationException(method + " is not supported by Pulp");
    }
}
