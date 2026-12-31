package dev.pulpd.pulp.impl.permission;

import dev.pulpd.pulp.impl.permission.defaults.DefaultPermissionSets;
import dev.pulpd.pulp.impl.permission.subscription.WeakSubscriptions;
import org.bukkit.permissions.Permissible;
import org.bukkit.permissions.Permission;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MapPermissionManagerTest {

    @Mock
    private DefaultPermissionSets defaults;

    @Mock
    private WeakSubscriptions<String> byPermission;

    @Mock
    private WeakSubscriptions<Boolean> byDefault;

    @Mock
    private Permission permission;

    @Mock
    private Permission other;

    @Mock
    private Permissible permissible;

    private MapPermissionManager manager;

    @BeforeEach
    void setUp() {
        this.manager = new MapPermissionManager(this.defaults, this.byPermission, this.byDefault);
    }

    private void noDefaultFollowers() {
        when(this.byDefault.snapshot(true)).thenReturn(Set.of());
        when(this.byDefault.snapshot(false)).thenReturn(Set.of());
    }

    @Test
    void addedPermissionIsFoundCaseInsensitively() {
        noDefaultFollowers();
        when(this.permission.getName()).thenReturn("Plugin.Use");
        this.manager.addPermission(this.permission);

        Permission found = this.manager.getPermission("plugin.USE");

        assertSame(this.permission, found);
    }

    @Test
    void addingFilesPermissionInDefaults() {
        noDefaultFollowers();
        when(this.permission.getName()).thenReturn("a");

        this.manager.addPermission(this.permission);

        verify(this.defaults).add(this.permission);
    }

    @Test
    void unknownPermissionIsNull() {
        Permission found = this.manager.getPermission("nope");

        assertNull(found);
    }

    @Test
    void addingTwiceThrows() {
        noDefaultFollowers();
        when(this.permission.getName()).thenReturn("a");
        when(this.other.getName()).thenReturn("A");
        this.manager.addPermission(this.permission);

        assertThrows(IllegalArgumentException.class, () -> this.manager.addPermission(this.other));
    }

    @Test
    void addPermissionsDefinesAll() {
        noDefaultFollowers();
        when(this.permission.getName()).thenReturn("a");
        when(this.other.getName()).thenReturn("b");
        this.manager.addPermissions(List.of(this.permission, this.other));

        Set<Permission> defined = this.manager.getPermissions();

        assertEquals(Set.of(this.permission, this.other), defined);
    }

    @Test
    void addingRecalculatesDefaultFollowers() {
        when(this.permission.getName()).thenReturn("a");
        when(this.byDefault.snapshot(true)).thenReturn(Set.of(this.permissible));
        when(this.byDefault.snapshot(false)).thenReturn(Set.of());

        this.manager.addPermission(this.permission);

        verify(this.permissible).recalculatePermissions();
    }

    @Test
    void addPermissionsRecalculatesOnce() {
        when(this.permission.getName()).thenReturn("a");
        when(this.other.getName()).thenReturn("b");
        when(this.byDefault.snapshot(true)).thenReturn(Set.of(this.permissible));
        when(this.byDefault.snapshot(false)).thenReturn(Set.of());

        this.manager.addPermissions(List.of(this.permission, this.other));

        verify(this.permissible).recalculatePermissions();
    }

    @Test
    void removeByNameForgetsPermission() {
        noDefaultFollowers();
        when(this.permission.getName()).thenReturn("a");
        this.manager.addPermission(this.permission);
        this.manager.removePermission("A");

        Permission found = this.manager.getPermission("a");

        assertNull(found);
    }

    @Test
    void removeByObjectForgetsPermission() {
        noDefaultFollowers();
        when(this.permission.getName()).thenReturn("a");
        this.manager.addPermission(this.permission);
        this.manager.removePermission(this.permission);

        Permission found = this.manager.getPermission("a");

        assertNull(found);
    }

    @Test
    void clearForgetsPermissions() {
        noDefaultFollowers();
        when(this.permission.getName()).thenReturn("a");
        this.manager.addPermission(this.permission);
        this.manager.clearPermissions();

        Set<Permission> remaining = this.manager.getPermissions();

        assertTrue(remaining.isEmpty());
    }

    @Test
    void clearEmptiesDefaults() {
        this.manager.clearPermissions();

        verify(this.defaults).clear();
    }

    @Test
    void defaultPermissionsComeFromTheSets() {
        when(this.defaults.get(true)).thenReturn(Set.of(this.permission));

        Set<Permission> found = this.manager.getDefaultPermissions(true);

        assertEquals(Set.of(this.permission), found);
    }

    @Test
    void recalculateDefaultsRefilesDefinedPermission() {
        noDefaultFollowers();
        when(this.permission.getName()).thenReturn("a");
        this.manager.addPermission(this.permission);

        this.manager.recalculatePermissionDefaults(this.permission);

        InOrder order = inOrder(this.defaults);
        order.verify(this.defaults).add(this.permission);
        order.verify(this.defaults).remove(this.permission);
        order.verify(this.defaults).add(this.permission);
    }

    @Test
    void recalculateDefaultsIgnoresNull() {
        this.manager.recalculatePermissionDefaults(null);

        verifyNoInteractions(this.defaults, this.byDefault);
    }

    @Test
    void recalculateDefaultsIgnoresUndefinedPermission() {
        when(this.permission.getName()).thenReturn("a");

        this.manager.recalculatePermissionDefaults(this.permission);

        verifyNoInteractions(this.defaults);
    }

    @Test
    void subscribingLowerCasesTheName() {
        this.manager.subscribeToPermission("A.B", this.permissible);

        verify(this.byPermission).subscribe("a.b", this.permissible);
    }

    @Test
    void unsubscribingLowerCasesTheName() {
        this.manager.unsubscribeFromPermission("A.B", this.permissible);

        verify(this.byPermission).unsubscribe("a.b", this.permissible);
    }

    @Test
    void subscriptionsAreFoundCaseInsensitively() {
        when(this.byPermission.snapshot("a.b")).thenReturn(Set.of(this.permissible));

        Set<Permissible> found = this.manager.getPermissionSubscriptions("A.B");

        assertEquals(Set.of(this.permissible), found);
    }

    @Test
    void subscribingToDefaultsUsesTheOpFlag() {
        this.manager.subscribeToDefaultPerms(true, this.permissible);

        verify(this.byDefault).subscribe(true, this.permissible);
    }

    @Test
    void unsubscribingFromDefaultsUsesTheOpFlag() {
        this.manager.unsubscribeFromDefaultPerms(false, this.permissible);

        verify(this.byDefault).unsubscribe(false, this.permissible);
    }

    @Test
    void defaultSubscriptionsAreFoundByOpFlag() {
        when(this.byDefault.snapshot(false)).thenReturn(Set.of(this.permissible));

        Set<Permissible> found = this.manager.getDefaultPermSubscriptions(false);

        assertEquals(Set.of(this.permissible), found);
    }
}
