package me.hypcronite.hRandomKits.other;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

import java.util.Random;

public class Kit {

    public static void equip(Player player) {

        PlayerInventory inventory = player.getInventory();
        Random random = new Random();
        inventory.clear();

        int randint = random.nextInt(3);
        ItemStack sword;
        ItemStack axe;
        if (randint == 0) {
            sword = new ItemStack(Material.STONE_SWORD);
            axe = new ItemStack(Material.STONE_AXE);
        } else if (randint == 1) {
            sword = new ItemStack(Material.IRON_SWORD);
            axe = new ItemStack(Material.GOLDEN_AXE);
        } else {
            sword = new ItemStack(Material.WOODEN_SWORD);
            axe = new ItemStack(Material.IRON_AXE);
        }

        randint = random.nextInt(3);

        ItemStack rangedWeapon;
        if (randint == 0) {
            rangedWeapon = new ItemStack(Material.CROSSBOW);
        } else {
            rangedWeapon = new ItemStack(Material.BOW);
        }

        randint = random.nextInt(4); // 25% chance of getting diamond armour piece
        boolean diamondPiece = false;
        if (randint == 0) {
            diamondPiece = true;
        }

        inventory.addItem(sword);
        inventory.addItem(rangedWeapon);
        inventory.addItem(axe);
        inventory.addItem(new ItemStack(Material.WATER_BUCKET));
        inventory.addItem(new ItemStack(Material.LAVA_BUCKET));

        randint = random.nextInt(3);
        if (randint == 0) {
            inventory.addItem(new ItemStack(Material.COOKED_BEEF, 10));
        } else if (randint == 1) {
            inventory.addItem(new ItemStack(Material.COOKED_PORKCHOP, 10));
        } else {
            inventory.addItem(new ItemStack(Material.COOKED_CHICKEN, 15));
        }

        inventory.addItem(new ItemStack(Material.COBWEB, 8));
        inventory.addItem(new ItemStack(Material.TNT, 5));
        inventory.addItem(new ItemStack(Material.STONE_PICKAXE));

        randint = random.nextInt(2);
        if (randint == 0) {
            inventory.addItem(new ItemStack(Material.COBBLESTONE, 64));
            inventory.addItem(new ItemStack(Material.OAK_PLANKS, 32));
        } else {
            inventory.addItem(new ItemStack(Material.OAK_PLANKS, 64));
            inventory.addItem(new ItemStack(Material.COBBLESTONE, 32));
        }

        inventory.addItem(new ItemStack(Material.ARROW, 16));

        int[] armour = new int[4];
        if (diamondPiece) {
            for (int i = 0; i < 4; i++) {
                armour[i] = random.nextInt(3);
            }
            armour[random.nextInt(4)] = 4;

        } else {
            for (int i = 0; i < 4; i++) {
                armour[i] = random.nextInt(4);
            }
        }

        ItemStack[] helmetTiers = {
                new ItemStack(Material.LEATHER_HELMET),
                new ItemStack(Material.GOLDEN_HELMET),
                new ItemStack(Material.CHAINMAIL_HELMET),
                new ItemStack(Material.IRON_HELMET),
                new ItemStack(Material.DIAMOND_HELMET)
        };

        ItemStack[] chestplateTiers = {
                new ItemStack(Material.LEATHER_CHESTPLATE),
                new ItemStack(Material.GOLDEN_CHESTPLATE),
                new ItemStack(Material.CHAINMAIL_CHESTPLATE),
                new ItemStack(Material.IRON_CHESTPLATE),
                new ItemStack(Material.DIAMOND_CHESTPLATE)
        };

        ItemStack[] leggingsTiers = {
                new ItemStack(Material.LEATHER_LEGGINGS),
                new ItemStack(Material.GOLDEN_LEGGINGS),
                new ItemStack(Material.CHAINMAIL_LEGGINGS),
                new ItemStack(Material.IRON_LEGGINGS),
                new ItemStack(Material.DIAMOND_LEGGINGS)
        };

        ItemStack[] bootsTiers = {
                new ItemStack(Material.LEATHER_BOOTS),
                new ItemStack(Material.GOLDEN_BOOTS),
                new ItemStack(Material.CHAINMAIL_BOOTS),
                new ItemStack(Material.IRON_BOOTS),
                new ItemStack(Material.DIAMOND_BOOTS)
        };

        ItemStack helmet = helmetTiers[armour[0]];
        ItemStack chestplate = chestplateTiers[armour[1]];
        ItemStack leggings = leggingsTiers[armour[2]];
        ItemStack boots = bootsTiers[armour[3]];

        inventory.setHelmet(helmet);
        inventory.setChestplate(chestplate);
        inventory.setLeggings(leggings);
        inventory.setBoots(boots);
    }
}
