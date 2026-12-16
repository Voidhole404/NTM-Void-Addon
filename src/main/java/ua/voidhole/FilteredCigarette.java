package ua.voidhole;

import com.hbm.capability.HbmLivingProps;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.*;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.*;
import java.util.List;

public class FilteredCigarette extends Item {
    @Override public int getMaxItemUseDuration(ItemStack stack) { return 30; }
    @Override public EnumAction getItemUseAction(ItemStack stack) { return EnumAction.NONE; }

    @Override public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);
        if (!world.isRemote && Smoking.remaining(player) > 0) return new ActionResult<>(EnumActionResult.FAIL, stack);
        player.setActiveHand(hand);
        return new ActionResult<>(EnumActionResult.SUCCESS, stack);
    }

    @Override public ItemStack onItemUseFinish(ItemStack stack, World world, EntityLivingBase user) {
        if (!world.isRemote && user instanceof EntityPlayerMP && Smoking.remaining((EntityPlayerMP) user) == 0) {
            EntityPlayerMP player = (EntityPlayerMP) user;
            if (!player.capabilities.isCreativeMode) {
                stack.shrink(1);
                HbmLivingProps.incrementBlackLung(player, 144);
            }
            Smoking.set(player, Smoking.DURATION);
        }
        return stack;
    }

    @Override @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, World world, List<String> tooltip, ITooltipFlag flag) {
        tooltip.add(TextFormatting.GRAY + I18n.format("item.filtered_cigarette.desc"));
    }
}
