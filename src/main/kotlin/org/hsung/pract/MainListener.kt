package org.hsung.pract

import io.papermc.paper.event.entity.EntityLoadCrossbowEvent
import org.bukkit.Bukkit
import org.bukkit.GameMode
import org.bukkit.Material
import org.bukkit.NamespacedKey
import org.bukkit.attribute.Attribute
import org.bukkit.attribute.AttributeModifier
import org.bukkit.enchantments.Enchantment
import org.bukkit.entity.AbstractArrow
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.block.Action
import org.bukkit.event.block.BlockBreakEvent
import org.bukkit.event.entity.EntityDamageByEntityEvent
import org.bukkit.event.entity.FoodLevelChangeEvent
import org.bukkit.event.entity.PlayerDeathEvent
import org.bukkit.event.player.PlayerDropItemEvent
import org.bukkit.event.player.PlayerInteractEvent
import org.bukkit.event.player.PlayerJoinEvent
import org.bukkit.inventory.EquipmentSlotGroup
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.CrossbowMeta
import java.util.EventListener

class MainListener(private val plugin: Pract) : EventListener, Listener {
    private var isPlaying: Boolean = false

    fun gameStart() {
        isPlaying = true

        plugin.server.onlinePlayers.forEach {
            it.inventory.clear()

            it.inventory.addItem(createCrossbow())
            it.inventory.addItem(ItemStack(Material.SPECTRAL_ARROW))

            val killItem = ItemStack(Material.MAGMA_CREAM)
            val startItemMeta = killItem.itemMeta
            startItemMeta.setDisplayName("자살(우클릭)")
            it.inventory.addItem(killItem)

            it.gameMode = GameMode.ADVENTURE
            it.health = 20.0
            it.foodLevel = 10
        }
    }

    fun gameEnd() {
        isPlaying = false
        plugin.server.onlinePlayers.forEach {
            it.inventory.clear()
            initPlayer(it)
        }
    }

    @EventHandler
    fun onPlayerKill(event: PlayerDeathEvent) {
        if (isPlaying && plugin.server.onlinePlayers.count(predicate = { it.gameMode == GameMode.ADVENTURE }) < 2) gameEnd()
    }

    private fun initPlayer(player: Player) {
        if (isPlaying) player.gameMode = GameMode.SPECTATOR
        else {
            player.gameMode = GameMode.CREATIVE

            val startItem = ItemStack(Material.SLIME_BALL)
            val startItemMeta = startItem.itemMeta
            startItemMeta.setDisplayName("시작(우클릭)")
            player.inventory.addItem(startItem)
        }
    }

    @EventHandler
    fun onPlayerJoin(event: PlayerJoinEvent) {
        val player = event.player
        initPlayer(player)
        player.isOp = true
    }

    @EventHandler
    fun onPlayerResponded(event: PlayerJoinEvent) {
        val player = event.player
        initPlayer(player)
    }

    @EventHandler
    fun onFoodLevelChange(event: FoodLevelChangeEvent) {
        event.isCancelled = true
    }

    @EventHandler
    fun onPlayerLaunchProjectile(event: EntityLoadCrossbowEvent) {
        event.setConsumeItem(false)
    }

    @EventHandler
    fun onPlayerDropItem(event: PlayerDropItemEvent) {
        if (isPlaying) event.isCancelled = true
    }

    @EventHandler
    fun onBlockBreak(event: BlockBreakEvent) {
        if (isPlaying) event.isCancelled = true
    }

    @EventHandler
    fun onDamage(event: EntityDamageByEntityEvent) {
        if (event.entity is Player) {
            if (event.damager is AbstractArrow) {
                Bukkit.getScheduler().runTaskLater(plugin, Runnable {
                    (event.entity as LivingEntity).noDamageTicks = 0
                }, 1L)
            }
        }
    }

    @EventHandler
    fun onPlayerInteract(event: PlayerInteractEvent) {
        val action = event.action
        val rightClick = action == Action.RIGHT_CLICK_AIR || action == Action.RIGHT_CLICK_BLOCK
        if(rightClick) rightClickInteraction(event.player)
    }

    private fun rightClickInteraction(player: Player) {
        if(isPlaying)
        {
            if (player.inventory.itemInMainHand.type == Material.MAGMA_CREAM) player.damage(100.0)
        }
        else
        {
            if (player.inventory.itemInMainHand.type == Material.SLIME_BALL) gameStart()
        }
    }

    private fun createCrossbow(): ItemStack {
        val crossbow = ItemStack(Material.CROSSBOW)
        val crossbowMeta = crossbow.itemMeta as CrossbowMeta

        crossbowMeta.setDisplayName("훌륭한 대화수단")

        crossbowMeta.addEnchant(Enchantment.KNOCKBACK, 10, true)
        crossbowMeta.addEnchant(Enchantment.QUICK_CHARGE, 1, true)

        // 3. 이동 속도 감소 속성(Attribute) 부여
        val speedAttributeModifier = AttributeModifier(
            NamespacedKey(plugin, "cursed_speed_reduction"), // 플러그인 고유 NamespacedKey
            -0.8, // 감소시킬 값 (-0.1은 10% 감소)
            AttributeModifier.Operation.MULTIPLY_SCALAR_1,
            EquipmentSlotGroup.HAND // 손에 들고 있을 때만 적용
        )


        val jumpAttributeModifier = AttributeModifier(
            NamespacedKey(plugin, "cursed_speed_reduction"), // 플러그인 고유 NamespacedKey
            -0.5, // 감소시킬 값 (-0.1은 10% 감소)
            AttributeModifier.Operation.MULTIPLY_SCALAR_1,
            EquipmentSlotGroup.HAND // 손에 들고 있을 때만 적용
        )

        crossbowMeta.addAttributeModifier(Attribute.MOVEMENT_SPEED, speedAttributeModifier)
        crossbowMeta.addAttributeModifier(Attribute.JUMP_STRENGTH, jumpAttributeModifier)

        // 4. 아이템 스택에 메타데이터 적용
        crossbow.itemMeta = crossbowMeta

        return crossbow
    }
}
