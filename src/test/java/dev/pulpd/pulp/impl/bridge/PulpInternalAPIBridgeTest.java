package dev.pulpd.pulp.impl.bridge;

import io.papermc.paper.InternalAPIBridge;
import io.papermc.paper.plugin.lifecycle.event.LifecycleEventManager;
import org.bukkit.damage.DamageSource;
import org.bukkit.entity.LivingEntity;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.ThrowingConsumer;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.FieldSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.ServiceLoader;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@SuppressWarnings("removal")
@ExtendWith(MockitoExtension.class)
class PulpInternalAPIBridgeTest {

    static final List<ThrowingConsumer<InternalAPIBridge>> UNSUPPORTED = List.of(
            bridge -> bridge.constructLegacyCustomBiome(),
            bridge -> bridge.createCombatEntry((LivingEntity) null, null, 1.0F),
            bridge -> bridge.createCombatEntry((DamageSource) null, 1.0F, null, 1.0F),
            bridge -> bridge.restricted(null, false),
            bridge -> bridge.defaultMannequinProfile(),
            bridge -> bridge.allSkinParts(),
            bridge -> bridge.defaultMannequinDescription(),
            bridge -> bridge.legacyGameRuleBridge(null, null, null, null),
            bridge -> bridge.validMannequinPoses(),
            bridge -> bridge.createOccupancy(null),
            bridge -> bridge.createDamageSourceBuilder(null),
            bridge -> bridge.getDamageEffect(null),
            bridge -> bridge.getTranslationKey(null),
            bridge -> bridge.getSpawnCategory(null),
            bridge -> bridge.deserializeItem(null),
            bridge -> bridge.hasDefaultEntityAttributes(null),
            bridge -> bridge.getDefaultEntityAttributes(null),
            bridge -> bridge.getStatisticCriteriaKey(null),
            bridge -> bridge.createEmptyStack(),
            bridge -> bridge.resolveWithContext(null, null, null, false),
            bridge -> bridge.componentFlattener(),
            bridge -> bridge.createPersistentDataKey(null, null),
            bridge -> bridge.rollEnchantmentOffers(null, 1, 1, 1));

    @Mock
    private Supplier<LifecycleEventManager<Plugin>> managers;

    private PulpInternalAPIBridge bridge;

    @BeforeEach
    void setUp() {
        this.bridge = new PulpInternalAPIBridge(this.managers);
    }

    @Test
    void isRegisteredAsThePaperService() {
        List<Class<? extends InternalAPIBridge>> providers = ServiceLoader.load(InternalAPIBridge.class).stream()
                .<Class<? extends InternalAPIBridge>>map(ServiceLoader.Provider::type)
                .toList();

        assertEquals(List.of(PulpInternalAPIBridge.class), providers);
    }

    @Test
    void givesAPluginALifecycleEventManager(@Mock LifecycleEventManager<Plugin> manager, @Mock JavaPlugin plugin,
                                            @Mock BooleanSupplier registrationCheck) {
        when(this.managers.get()).thenReturn(manager);

        LifecycleEventManager<Plugin> given = this.bridge.createPluginLifecycleEventManager(plugin, registrationCheck);

        assertSame(manager, given);
    }

    @ParameterizedTest
    @FieldSource("UNSUPPORTED")
    void refusesUnsupportedMethods(ThrowingConsumer<InternalAPIBridge> call) {
        assertThrows(UnsupportedOperationException.class, () -> call.accept(this.bridge));
    }
}
