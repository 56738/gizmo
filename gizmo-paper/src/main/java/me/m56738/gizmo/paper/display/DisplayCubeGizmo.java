package me.m56738.gizmo.paper.display;

import me.m56738.gizmo.AbstractCubeGizmo;
import me.m56738.gizmo.api.color.GizmoColor;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Display;
import org.bukkit.entity.Display.Billboard;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;
import org.bukkit.util.Transformation;
import org.jetbrains.annotations.ApiStatus;
import org.joml.Quaterniond;
import org.joml.Quaterniondc;
import org.joml.Vector3dc;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

@ApiStatus.Internal
public class DisplayCubeGizmo extends AbstractCubeGizmo {
    public static final NamespacedKey KEY = new NamespacedKey("gizmo", "gizmo");
    private static final int MAX_TELEPORT_DURATION = 59;
    private static final Quaterniondc IDENTITY = new Quaterniond();
    private static final Map<GizmoColor, BlockData> COLORS = new HashMap<>();

    static {
        COLORS.put(GizmoColor.WHITE, Material.WHITE_CONCRETE.createBlockData());
        COLORS.put(GizmoColor.RED, Material.RED_CONCRETE.createBlockData());
        COLORS.put(GizmoColor.GREEN, Material.LIME_CONCRETE.createBlockData());
        COLORS.put(GizmoColor.BLUE, Material.BLUE_CONCRETE.createBlockData());
        COLORS.put(GizmoColor.YELLOW, Material.YELLOW_CONCRETE.createBlockData());
        COLORS.put(GizmoColor.GRAY, Material.LIGHT_GRAY_CONCRETE.createBlockData());
        COLORS.put(GizmoColor.AQUA, Material.LIGHT_BLUE_CONCRETE.createBlockData());
    }

    private final Player player;
    private final Plugin plugin;
    private final JOMLMapper mapper;
    private @Nullable BlockDisplay entity;
    private @Nullable BlockData lastBlock;
    private @Nullable Transformation lastTransformation;
    private @Nullable Billboard lastBillboard;

    public DisplayCubeGizmo(Player player, Plugin plugin, JOMLMapper mapper) {
        this.player = player;
        this.plugin = plugin;
        this.mapper = mapper;
    }

    @Override
    public void show() {
        entity = player.getWorld().spawn(getLocation(), BlockDisplay.class, this::configure);
        if (plugin.isEnabled()) {
            player.showEntity(plugin, entity);
        }
        checkAndClearDirty();
    }

    @Override
    public void update() {
        if (entity == null) {
            return;
        }
        if (checkAndClearDirty()) {
            entity.teleport(getLocation());
            update(entity);
        }
    }

    @Override
    public void hide() {
        if (entity == null) {
            return;
        }
        if (plugin.isEnabled()) {
            player.hideEntity(plugin, entity);
        }
        entity.remove();
        entity = null;
        lastBlock = null;
        lastTransformation = null;
        lastBillboard = null;
    }

    protected Location getLocation() {
        Vector3dc position = getPosition();
        return new Location(player.getWorld(), position.x(), position.y(), position.z());
    }

    protected void configure(BlockDisplay entity) {
        entity.setPersistent(false);
        entity.setVisibleByDefault(false);
        entity.getPersistentDataContainer().set(KEY, PersistentDataType.BOOLEAN, true);
        entity.setBrightness(new Display.Brightness(15, 15));
        entity.setGlowing(true);
        update(entity);
    }

    protected void update(BlockDisplay entity) {
        GizmoColor color = getColor();
        int duration = Math.min(getInterpolation().duration(), MAX_TELEPORT_DURATION);
        entity.setInterpolationDuration(duration);
        entity.setTeleportDuration(duration);
        entity.setBlock(COLORS.get(color));
        entity.setGlowColorOverride(Color.fromRGB(color.asRGB()));
        entity.setTransformation(mapper.createTransformation(getOffset(), getRotation(), getScale(), IDENTITY));
        entity.setBillboard(isBillboard() ? Billboard.CENTER : Billboard.FIXED);

        BlockData block = entity.getBlock();
        Transformation transformation = entity.getTransformation();
        Display.Billboard billboard = entity.getBillboard();

        if (!block.equals(lastBlock)
                || !transformation.equals(lastTransformation)
                || !billboard.equals(lastBillboard)) {
            entity.setInterpolationDelay(0);
            lastBlock = block;
            lastTransformation = transformation;
            lastBillboard = billboard;
        }
    }
}
