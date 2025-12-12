package eu.sajuk.tsdev.zebrastogglesneak;

import net.fabricmc.api.ClientModInitializer;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.DownloadingTerrainScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.option.GameOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.serializer.GsonConfigSerializer;

import eu.sajuk.tsdev.zebrastogglesneak.ModConfig;

import java.util.Objects;

public class ZebrasToggleSneak implements ClientModInitializer {
	public static final String MOD_ID = "zebrastogglesneak";

	// This logger is used to write text to the console and the log file.
	// It is considered best practice to use your mod id as the logger's name.
	// That way, it's clear which mod wrote info, warnings, and errors.
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	private static final MinecraftClient client = MinecraftClient.getInstance();
	private static ModConfig config;
	//enum
	public enum displayMode{
		no_display,
		color_coded,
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
		unbound
	}

	//variables
	public static boolean toggleSneak = true;
	public static toggleState toggleSneakState = toggleState.disabled;
	public static boolean toggleSprint = true;
	public static toggleState toggleSprintState = toggleState.disabled;
	public int sneakPressingTick = 0;
	public int sprintPressingTick = 0;
	public displayMode statusDisplay = displayMode.color_coded;
	public horizontal hPos = horizontal.left;
	public vertical vPos = vertical.bottom;

	public int keyHoldTicks = 7;

	private final GuiDrawer guiDrawer = new GuiDrawer(this, client);

	@Override
	public void onInitializeClient() {
		// This code runs as soon as Minecraft is in a mod-load-ready state.
		// However, some things (like resources) may still be uninitialized.
		// Proceed with mild caution.

		AutoConfig.register(ModConfig.class, GsonConfigSerializer::new);
		config = AutoConfig.getConfigHolder(ModConfig.class).getConfig();
		//debug
		//guiDrawer.setDrawPosition(horizontal.left, vertical.bottom);
		//guiDrawer.computeDrawPos();
		KeyEvents.register();
		guiDrawer.init(this);
		registerScreenCallbacks();
		LOGGER.info("initialized.");


	}


	public void registerScreenCallbacks() {
		ScreenEvents.AFTER_INIT.register((MinecraftClient client, Screen screen, int scaledWidth, int scaledHeight) -> {
			// 画面が読み込まれた直後に呼ばれる
			Logger logger = LoggerFactory.getLogger("zebrastogglesneak");
			logger.info("Screen initialized: " + screen.getClass().getSimpleName());

			guiDrawer.setDrawPosition(hPos, vPos);
			if (statusDisplay == displayMode.color_coded) {
				guiDrawer.computeDrawPos();
			}
			// 特定の画面だけ処理する例
			// if (screen instanceof ExampleScreen) { ... }
			//DownloadingTerrainScreenの表示時に強制的に座標計算
			if (screen instanceof DownloadingTerrainScreen) {
				guiDrawer.forceComputeDrawPos();
				//バニラのトグル設定を無効化
				disableVanillaToggleSettings();
			}
		});

		//Tick毎に呼ばれる処理
		ClientTickEvents.START_CLIENT_TICK.register(client -> {
			//sneak
			if(toggleSneak){
				//Sneakキーが押されているとき(isPressed())
				if(client.options.sneakKey.isPressed()){
					switch (toggleSneakState){
						case disabled:
							//Stateをholdに移行
							toggleSneakState = toggleState.hold;
							sneakPressingTick = 0;
							//Objects.requireNonNull(client.player).setSneaking(true);
							break;
						case hold:
							if(sneakPressingTick < keyHoldTicks){
								sneakPressingTick++;
							}
							break;
						case toggle:
							//stateをunboundに移行
							toggleSneakState = toggleState.unbound;
							//Objects.requireNonNull(client.player).setSneaking(false);
							sneakPressingTick = -1;
							break;
						case unbound:
							//何もしない
							break;

					}
				}else{//Sneakキーが押されていないとき
					switch (toggleSneakState){
						case disabled:
							//何もしない
							break;
						case unbound:
							toggleSneakState = toggleState.disabled;
							break;
						case hold:
							if(sneakPressingTick < keyHoldTicks){
								//Stateをtoggleに移行
								toggleSneakState = toggleState.toggle;
								//Objects.requireNonNull(client.player).setSneaking(true);
								sneakPressingTick = -1;
							}else{
								//Stateをdisabledに移行
								toggleSneakState = toggleState.disabled;
								//Objects.requireNonNull(client.player).setSneaking(false);
								sneakPressingTick = -1;
							}
							break;
						case toggle:
							//Objects.requireNonNull(client.player).setSneaking(true);
							break;
					}
				}

			}

		//LOGGER.info("sneakState: " + toggleSneakState + ", pressingTick: " + sneakPressingTick);

			//sprint
			if(toggleSprint){
				//Sprintキーが押されているとき(isPressed())
				if(client.options.sprintKey.isPressed()){
					switch (toggleSprintState){
						case disabled:
							//Stateをholdに移行
							toggleSprintState = toggleState.hold;
							sprintPressingTick = 0;
							if(client.player != null) client.player.setSprinting(true);
							break;
						case hold:
							if(sprintPressingTick < keyHoldTicks){
								sprintPressingTick++;
							}
							break;
						case toggle:
							//stateをunboundに移行
							toggleSprintState = toggleState.unbound;
							//Objects.requireNonNull(client.player).setSprinting(false);
							sprintPressingTick = -1;
							break;
						case unbound:
							//何もしない
							break;

					}
				}else{//Sprintキーが押されていないとき
					switch (toggleSprintState){
						case disabled:
							//何もしない
							break;
						case unbound:
							toggleSprintState = toggleState.disabled;
							break;
						case hold:
							if(sprintPressingTick < keyHoldTicks){
								//Stateをtoggleに移行
								toggleSprintState = toggleState.toggle;
								if(client.player != null) client.player.setSprinting(true);
								sprintPressingTick = -1;
							}else{
								//Stateをdisabledに移行
								toggleSprintState = toggleState.disabled;
								//Objects.requireNonNull(client.player).setSprinting(false);
								sprintPressingTick = -1;
							}
							break;
						case toggle:
							if(client.player != null) client.player.setSprinting(true);
							break;
					}
				}

			}

		});
	}

	private void disableVanillaToggleSettings(){
		GameOptions go = client.options;
		go.getSneakToggled().setValue(false);
		go.getSprintToggled().setValue(false);
		LOGGER.info("Vanilla toggle sneak&sprint settings are disabled.");
	}

	public static void changeToggleSneakState(){
		toggleSneak = !toggleSneak;
		config.toggleSneak = toggleSneak;
		AutoConfig.getConfigHolder(ModConfig.class).save();
		LOGGER.info("Toggle Sneak is " + (toggleSneak ? "enable	d" : "disabled") + ".");
	}
	public static void changeToggleSprintState(){
		toggleSprint = !toggleSprint;
		config.toggleSprint = toggleSprint;
		AutoConfig.getConfigHolder(ModConfig.class).save();
		LOGGER.info("Toggle Sprint is " + (toggleSprint ? "enabled" : "disabled") + ".");
	}

}