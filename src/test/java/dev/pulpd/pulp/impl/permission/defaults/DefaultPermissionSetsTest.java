package dev.pulpd.pulp.impl.permission.defaults;

import org.bukkit.permissions.Permission;
import org.bukkit.permissions.PermissionDefault;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DefaultPermissionSetsTest {

    @Mock
    private Permission permission;

    private DefaultPermissionSets sets;

    @BeforeEach
    void setUp() {
        this.sets = new DefaultPermissionSets();
    }

    private void defaultsTo(PermissionDefault value) {
        when(this.permission.getDefault()).thenReturn(value);
        this.sets.add(this.permission);
    }

    @Test
    void trueGoesToBoth() {
        defaultsTo(PermissionDefault.TRUE);

        assertEquals(Set.of(this.permission), this.sets.get(true));
        assertEquals(Set.of(this.permission), this.sets.get(false));
    }

    @Test
    void opGoesToOperatorsOnly() {
        defaultsTo(PermissionDefault.OP);

        assertEquals(Set.of(this.permission), this.sets.get(true));
        assertTrue(this.sets.get(false).isEmpty());
    }

    @Test
    void notOpGoesToOthersOnly() {
        defaultsTo(PermissionDefault.NOT_OP);

        assertTrue(this.sets.get(true).isEmpty());
        assertEquals(Set.of(this.permission), this.sets.get(false));
    }

    @Test
    void falseGoesNowhere() {
        defaultsTo(PermissionDefault.FALSE);

        assertTrue(this.sets.get(true).isEmpty());
        assertTrue(this.sets.get(false).isEmpty());
    }

    @Test
    void removeTakesItFromBoth() {
        defaultsTo(PermissionDefault.TRUE);

        this.sets.remove(this.permission);

        assertTrue(this.sets.get(true).isEmpty());
        assertTrue(this.sets.get(false).isEmpty());
    }

    @Test
    void clearEmptiesBoth() {
        defaultsTo(PermissionDefault.TRUE);

        this.sets.clear();

        assertTrue(this.sets.get(true).isEmpty());
        assertTrue(this.sets.get(false).isEmpty());
    }

    @Test
    void snapshotIsUnmodifiable() {
        Set<Permission> snapshot = this.sets.get(true);

        assertThrows(UnsupportedOperationException.class, () -> snapshot.add(this.permission));
    }
}
