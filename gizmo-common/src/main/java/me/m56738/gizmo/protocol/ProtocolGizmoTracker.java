package me.m56738.gizmo.protocol;

import org.jetbrains.annotations.ApiStatus;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

@ApiStatus.Internal
public final class ProtocolGizmoTracker {
    private final Set<ProtocolGizmo> gizmos = new HashSet<>();

    void add(ProtocolGizmo gizmo) {
        gizmos.add(gizmo);
    }

    void remove(ProtocolGizmo gizmo) {
        gizmos.remove(gizmo);
    }

    public void hideAll() {
        for (ProtocolGizmo gizmo : new ArrayList<>(gizmos)) {
            gizmo.hide();
        }
    }

    public void clear() {
        for (ProtocolGizmo gizmo : gizmos) {
            gizmo.markHidden();
        }
        gizmos.clear();
    }
}
