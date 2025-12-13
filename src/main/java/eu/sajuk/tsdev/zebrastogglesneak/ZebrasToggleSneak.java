package eu.sajuk.tsdev.zebrastogglesneak;

import net.fabricmc.api.ClientModInitializer;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.DownloadingTerrainScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.option.GameOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.serializer.GsonConfigSerializer;

import java.util.Objects;

public class ZebrasToggleSneak implements ClientModInitializer {
	public static final String MOD_ID = "zebrastogglesneak";

	// This logger is used to write text to the console and the log file.
	// It is considered best practice to use your mod id as the logger's name.
	// That way, it's clear which mod wrote info, warnings, and errors.
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	private static ZebrasToggleSneak ZTS;

	private final MinecraftClient client;
	private final GuiDrawer guiDrawer;
	private final KeyEvents keyEvents;
	private ModConfig config;

	//enum
	public enum displayMode{
		no_display, //nothing is displayed
		color_coded, //color rect
		text_only
	}
	public enum horizontal{
		left,
		middle,
		right
	}
	public enum vertical{
		top,
		middle,
		bottom
	}
	public enum toggleState{
		toggle,
		hold,
		disabled,
		unbound //when unbound toggle behavior
	}

	//variables
	private boolean toggleSneak = true;
	private toggleState toggleSneakState = toggleState.disabled;
	private boolean toggleSprint = true;
	private toggleState toggleSprintState = toggleState.disabled;
	private int sneakPressingTick = 0;
	private int sprintPressingTick = 0;
	private displayMode statusDisplay = displayMode.color_coded;
	private horizontal hPos = horizontal.left;
	private vertical vPos = vertical.bottom;
	private int keyHoldTicks = 7;

	public ZebrasToggleSneak() {
		ZTS = this;
		this.client = MinecraftClient.getInstance();
		this.guiDrawer = new GuiDrawer(this, client);
		this.keyEvents = new KeyEvents(this);
	}

	public static ZebrasToggleSneak getInstance() {
		return ZTS;
	}

	@Override
	public void onInitializeClient() {
		// This code runs as soon as Minecraft is in a mod-load-ready state.
		// However, some things (like resources) may still be uninitialized.
		// Proceed with mild caution.

		AutoConfig.register(ModConfig.class, GsonConfigSerializer::new);
		config = AutoConfig.getConfigHolder(ModConfig.class).getConfig();

		keyEvents.register();
		guiDrawer.init(this);
		registerCallbacks();
		applyConfig();
		LOGGER.info("ZebrasToggleSneak: initialized.");


	}


	public void registerCallbacks() {
		//Process when a screen is initialized
		ScreenEvents.AFTER_INIT.register((MinecraftClient client, Screen screen, int scaledWidth, int scaledHeight) -> {
			//LOGGER.info("Screen initialized: " + screen.getClass().getSimpleName());

			guiDrawer.setDrawPosition(hPos, vPos);
			if (statusDisplay == displayMode.color_coded) {
				guiDrawer.computeDrawPos();
			}
			//Recompute draw position in DownloadingTerrainScreen
			if (screen instanceof DownloadingTerrainScreen) {
				if (statusDisplay == displayMode.color_coded) {
					guiDrawer.forceComputeDrawPos();
				}
			}
			if (screen instanceof TitleScreen){
				disableVanillaToggleSettings();
			}

		});

		AutoConfig.getConfigHolder(ModConfig.class).registerLoadListener((holder, newConfig) -> {
			applyConfig();
            return null;
        });

		AutoConfig.getConfigHolder(ModConfig.class).registerSaveListener((holder, newConfig) -> {
			applyConfig();
			LOGGER.info("ZebrasToggleSneak: Configuration saved.");
            return null;
        });

		//Process each client tick
		ClientTickEvents.START_CLIENT_TICK.register(client -> {
			//sneak behavior: toggleSneak Value is synced by Mixin
			if(toggleSneak){
				if(client.options.sneakKey.isPressed()){
					switch (toggleSneakState){
						case disabled:
							toggleSneakState = toggleState.hold;
							sneakPressingTick = 0;
							break;
						case hold:
							if(sneakPressingTick < keyHoldTicks){
								sneakPressingTick++;
							}
							break;
						case toggle:
							toggleSneakState = toggleState.unbound;
							sneakPressingTick = -1;
							break;
						case unbound:
							break;

					}
				}else{ //when sneak key is not pressed
					switch (toggleSneakState){
						case disabled:
							break;
						case unbound:
							toggleSneakState = toggleState.disabled;
							break;
						case hold:
							if(sneakPressingTick < keyHoldTicks){
								toggleSneakState = toggleState.toggle;
								sneakPressingTick = -1;
							}else{
								toggleSneakState = toggleState.disabled;
								sneakPressingTick = -1;
							}
							break;
						case toggle:
							break;
					}
				}

			}
		//LOGGER.info("sneakState: " + toggleSneakState + ", pressingTick: " + sneakPressingTick);

			if(toggleSprint){
				if(client.options.sprintKey.isPressed()){
					switch (toggleSprintState){
						case disabled:
							toggleSprintState = toggleState.hold;
							sprintPressingTick = 0;
							setSprinting();
							break;
						case hold:
							if(sprintPressingTick < keyHoldTicks){
								sprintPressingTick++;
							}
							break;
						case toggle:
							toggleSprintState = toggleState.unbound;
							sprintPressingTick = -1;
							break;
						case unbound:
							break;

					}
				}else{//when sprint key is not pressed
					switch (toggleSprintState){
						case disabled:
							break;
						case unbound:
							toggleSprintState = toggleState.disabled;
							break;
						case hold:
							if(sprintPressingTick < keyHoldTicks){
								toggleSprintState = toggleState.toggle;
								setSprinting();
								sprintPressingTick = -1;
							}else{
								toggleSprintState = toggleState.disabled;
								sprintPressingTick = -1;
							}
							break;
						case toggle:
							setSprinting();

							break;
					}
				}

			}
			//LOGGER.info("toggleSprint:" + isToggleSprintEnabled() + " / sprintState: " + getToggleSprintState());
			//LOGGER.info("toggleSneakState: " + toggleSneakState + ", toggleSprintState: " + toggleSprintState);
		});
	}

	private void setSprinting(){
		if(client.player != null && client.player.forwardSpeed > 0.f ){
			client.player.setSprinting(true);
		}
	}

	//apply config settings to variables
	private void applyConfig() {
		config = AutoConfig.getConfigHolder(ModConfig.class).getConfig();

		hPos = config.hPos;
		vPos = config.vPos;
		statusDisplay = config.statusDisplay;
		keyHoldTicks = config.keyHoldTicks;
		toggleSneak = config.toggleSneak;
		toggleSprint = config.toggleSprint;
		if(client.player != null){
			//Recompute draw position
			guiDrawer.setDrawPosition(hPos, vPos);
			if (statusDisplay == displayMode.color_coded) {
				guiDrawer.forceComputeDrawPos();
			}
		}

	}

	private void disableVanillaToggleSettings(){
		GameOptions go = client.options;
		go.getSneakToggled().setValue(false);
		go.getSprintToggled().setValue(false);
		LOGGER.info("ZebrasToggleSneak: Vanilla toggle sneak&sprint settings are disabled.");
	}

	public void changeToggleSneakState(){
		toggleSneak = !toggleSneak;
		config.toggleSneak = toggleSneak;
		if(toggleSneak == false) toggleSneakState = toggleState.disabled;
		AutoConfig.getConfigHolder(ModConfig.class).save();
	}
	public void changeToggleSprintState(){
		toggleSprint = !toggleSprint;
		config.toggleSprint = toggleSprint;
		if(toggleSprint == false) toggleSprintState = toggleState.disabled;
		AutoConfig.getConfigHolder(ModConfig.class).save();
	}

	public boolean isToggleSneakEnabled() {
		return toggleSneak;
	}

	public boolean isToggleSprintEnabled() {
		return toggleSprint;
	}

	public toggleState getToggleSneakState() {
		return toggleSneakState;
	}

	public toggleState getToggleSprintState() {
		return toggleSprintState;
	}

	public displayMode getStatusDisplay() {
		return statusDisplay;
	}

	public horizontal getHorizontalPosition() {
		return hPos;
	}

	public vertical getVerticalPosition() {
		return vPos;
	}
}
