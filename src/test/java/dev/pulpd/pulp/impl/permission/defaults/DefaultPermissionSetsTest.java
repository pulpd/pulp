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
    void trueAddsThePermissionForOperators() {
        when(this.permission.getDefault()).thenReturn(PermissionDefault.TRUE);
        this.sets.add(this.permission);

        Set<Permission> found = this.sets.get(true);

        assertEquals(Set.of(this.permission), found);
    }

    @Test
    void trueAddsThePermissionForOthers() {
        when(this.permission.getDefault()).thenReturn(PermissionDefault.TRUE);
        this.sets.add(this.permission);

        Set<Permission> found = this.sets.get(false);

        assertEquals(Set.of(this.permission), found);
    }

    @Test
    void opIsFiledForOperators() {
        when(this.permission.getDefault()).thenReturn(PermissionDefault.OP);
        this.sets.add(this.permission);

        Set<Permission> found = this.sets.get(true);
        assertEquals(Set.of(this.permission), found);
    }

    @Test
    void opIsNotFiledForOthers() {
        when(this.permission.getDefault()).thenReturn(PermissionDefault.OP);
        this.sets.add(this.permission);

        Set<Permission> found = this.sets.get(false);

        assertTrue(found.isEmpty());
    }

    @Test
    void notOpIsNotFiledForOperators() {
        when(this.permission.getDefault()).thenReturn(PermissionDefault.NOT_OP);
        this.sets.add(this.permission);

        Set<Permission> found = this.sets.get(true);

        assertTrue(found.isEmpty());
    }

    @Test
    void notOpIsFiledForOthers() {
        when(this.permission.getDefault()).thenReturn(PermissionDefault.NOT_OP);
        this.sets.add(this.permission);

        Set<Permission> found = this.sets.get(false);

        assertEquals(Set.of(this.permission), found);
    }

    @Test
    void falseIsNotFiledForOperators() {
        when(this.permission.getDefault()).thenReturn(PermissionDefault.FALSE);
        this.sets.add(this.permission);

        Set<Permission> found = this.sets.get(true);

        assertTrue(found.isEmpty());
    }

    @Test
    void falseIsNotFiledForOthers() {
        when(this.permission.getDefault()).thenReturn(PermissionDefault.FALSE);
        this.sets.add(this.permission);

        Set<Permission> found = this.sets.get(false);

        assertTrue(found.isEmpty());
    }

    @Test
    void removeTakesThePermissionForOperators() {
        defaultsTo(PermissionDefault.TRUE);
        this.sets.remove(this.permission);

        Set<Permission> found = this.sets.get(true);

        assertTrue(found.isEmpty());
    }

    @Test
    void removeTakesThePermissionForOthers() {
        defaultsTo(PermissionDefault.TRUE);
        this.sets.remove(this.permission);

        Set<Permission> found = this.sets.get(false);

        assertTrue(found.isEmpty());
    }

    @Test
    void clearEmptiesTheDefaultsForOperators() {
        defaultsTo(PermissionDefault.TRUE);
        this.sets.clear();

        Set<Permission> found = this.sets.get(true);

        assertTrue(found.isEmpty());
    }

    @Test
    void clearEmptiesTheDefaultsForOthers() {
        defaultsTo(PermissionDefault.TRUE);
        this.sets.clear();

        Set<Permission> found = this.sets.get(false);

        assertTrue(found.isEmpty());
    }

    @Test
    void snapshotIsUnmodifiable() {
        Set<Permission> snapshot = this.sets.get(true);

        assertThrows(UnsupportedOperationException.class, () -> snapshot.add(this.permission));
    }
}
