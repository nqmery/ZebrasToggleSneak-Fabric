package eu.sajuk.tsdev.zebrastogglesneak;

import  eu.sajuk.tsdev.zebrastogglesneak.ZebrasToggleSneak;

import me.shedaniel.autoconfig.ConfigData;
import me.shedaniel.autoconfig.annotation.Config;
import me.shedaniel.autoconfig.annotation.ConfigEntry;

@Config(name = ZebrasToggleSneak.MOD_ID)
public class ModConfig implements ConfigData {
    // Enum fields: show as clickable buttons in Cloth Config using EnumHandler(Button)
    @ConfigEntry.Gui.EnumHandler(option = ConfigEntry.Gui.EnumHandler.EnumDisplayOption.BUTTON)
    @ConfigEntry.Gui.Tooltip
    public ZebrasToggleSneak.horizontal hPos = ZebrasToggleSneak.horizontal.left;
    @ConfigEntry.Gui.Tooltip
    @ConfigEntry.Gui.EnumHandler(option = ConfigEntry.Gui.EnumHandler.EnumDisplayOption.BUTTON)
    public ZebrasToggleSneak.vertical vPos = ZebrasToggleSneak.vertical.bottom;
    @ConfigEntry.Gui.Tooltip
    @ConfigEntry.Gui.EnumHandler(option = ConfigEntry.Gui.EnumHandler.EnumDisplayOption.BUTTON)
    public ZebrasToggleSneak.displayMode statusDisplay = ZebrasToggleSneak.displayMode.color_coded;
    @ConfigEntry.Gui.Tooltip
    public int keyHoldTicks = 7;
    
    @ConfigEntry.Gui.Tooltip
    public boolean toggleSneak = true;
    @ConfigEntry.Gui.Tooltip
    public boolean toggleSprint = true;
}