package eu.sajuk.tsdev.zebrastogglesneak;


import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.RunArgs;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

import eu.sajuk.tsdev.zebrastogglesneak.ZebrasToggleSneak.horizontal;
import eu.sajuk.tsdev.zebrastogglesneak.ZebrasToggleSneak.vertical;
import eu.sajuk.tsdev.zebrastogglesneak.ZebrasToggleSneak.displayMode;

import net.minecraft.client.option.GameOptions;

import java.util.Objects;

public class GuiDrawer {

    //variables
    private static MinecraftClient client;
    private TextRenderer textRenderer;


    //test
    private horizontal hPos;
    private vertical vPos;
    private Text sprintTxt, sneakTxt, onlyTxt;
    private int mcDisplayWidth = -1, mcDisplayHeight = -1;
    private int rectX1, rectX2;
    private int rectSnY1, rectSnY2, rectSpY1, rectSpY2;
    private final ZebrasToggleSneak ZTS;

    //private int final colorBox = toggle ? 0x600000FF : 0x60FFFFFF;
    //int colorText = active ? 0xFFFF00 : 0x000000;

    public final boolean shadow = true;

    //初期化
    public GuiDrawer(ZebrasToggleSneak zTS, MinecraftClient clientInstance) {
        client = clientInstance;
        this.ZTS = zTS;
        this.hPos = horizontal.left; this.vPos = vertical.bottom;
        sprintTxt = Text.translatable("zebrastogglesneak.display.label.sprint"); // Text.translatable : 1.19 and later
        sneakTxt = Text.translatable("zebrastogglesneak.display.label.sneak");
    }

    public void init(ZebrasToggleSneak modInstance) {
        //GuiDrawer instance = new GuiDrawer(modInstance);
        // Register the HUD render callback
        HudRenderCallback.EVENT.register((DrawContext context, float tickDelta) -> {
            if (client.player != null) {
                this.render(context);
                //ZebrasToggleSneak.LOGGER.info("init hud render callback");
            }
        });
    }

    public void setDrawPosition(horizontal hPos, vertical vPos) {

        this.hPos = hPos; this.vPos = vPos;
        sprintTxt = Text.translatable("zebrastogglesneak.display.label.sprint"); // Text.translatable : 1.19 and later
        sneakTxt = Text.translatable("zebrastogglesneak.display.label.sneak");
        ZTS.LOGGER.info("Set Draw Position");


    }



    public void render(DrawContext context){

        //null check/*
        if (ZTS == null){
            ZTS.LOGGER.info("ZTS is null");
            return;
        }
        if (client.player == null) {
            ZTS.LOGGER.info("client.player is null");
            return;
        }
        if (client.getWindow() == null) {
            ZTS.LOGGER.info("client.getWindow() is null");
            return;
        }

        textRenderer = client.textRenderer;


        // フォールバック用に null チェック
        Text sne = (sneakTxt != null) ? sneakTxt : Text.literal("");
        Text spr = (sprintTxt != null) ? sprintTxt : Text.literal("");


        switch (ZTS.statusDisplay){
            case color_coded:
                //sneak
                context.fill(rectX1, rectSnY1, rectX2, rectSnY2, ZTS.toggleSneak?0x600000FF : 0x60FFFFFF);
                context.drawText(textRenderer, sne, rectX1 + 2, rectSnY1 + 2,
                        (client.player != null &&  client.player.isSneaking())?0xFFFF00 : 0x000000, shadow);
                //sprint
                context.fill(rectX1, rectSpY1, rectX2, rectSpY2, ZTS.toggleSprint?0x600000FF : 0x60FFFFFF);
                context.drawText(textRenderer, spr, rectX1 + 2, rectSpY1 + 2,
                        (ZTS.toggleSprintState == ZebrasToggleSneak.toggleState.toggle || ZTS.toggleSprintState == ZebrasToggleSneak.toggleState.hold)?0xFFFF00 : 0x000000, shadow);
                break;
            case text_only:

                onlyTxt = getDisplayText();
                computeTextPos(onlyTxt);
                context.drawText(textRenderer, onlyTxt, rectX1, rectSnY1,0xFFFFFFC0, shadow);
                break;
            case no_display:
                //do nothing
                break;
        }
    }

    private Text getDisplayText(){
        StringBuilder sb = new StringBuilder();
        sb.append("");

        switch (ZTS.toggleSneakState){
            case hold:
                sb.append("[Sneaking (Key Held)]");
                break;
            case toggle:
                sb.append("[Sneaking (Toggled)]");
                break;
            default:
                switch (ZTS.toggleSprintState){
                    case hold:
                        sb.append("[Sprinting (Held)]");
                        break;
                    case toggle:
                        sb.append("[Sprinting (Toggled)]");
                        break;
                    default:
                        break;
                }
                break;
        }
        /*
        if(Objects.requireNonNull(client.player).isSneaking()){
            if(client.options.sneakKey.wasPressed()){
                sb.append("[Sneaking (Key Held)]");
            } else{
                sb.append("[Sneaking (Toggled)]");
            }
        } else if(client.options.sprintKey.isPressed()){
            sb.append("[Sprinting (Key Held)]");
        } else if(Objects.requireNonNull(client.player).isSprinting() && ZTS.toggleSprint){
            sb.append("[Sprinting (Toggled)]");
        }*/
        return Text.literal(sb.toString());
    }

    public void computeDrawPos(){
        //check if resolution changed
        if((mcDisplayWidth == client.getWindow().getScaledWidth()) && (mcDisplayHeight == client.getWindow().getScaledHeight())) return;
        mcDisplayWidth = client.getWindow().getScaledWidth();
        mcDisplayHeight = client.getWindow().getScaledHeight();

        int textWidth = Math.max(client.textRenderer.getWidth(sprintTxt), client.textRenderer.getWidth(sneakTxt));
        int textHeight = client.textRenderer.fontHeight;
        //compute horizontal position
        switch (this.hPos){
            case left:
                rectX1 = 2;
                rectX2 = rectX1 + 2 + textWidth + 2;
                break;
            case middle:
                rectX1 = (mcDisplayWidth / 2) - (textWidth / 2) - 2;
                rectX2 = rectX1 + 2 + textWidth + 2;
                break;
            case right:
                rectX2 = mcDisplayWidth - 2;
                rectX1 = rectX2 - 2 - textWidth - 2;
                break;

        }

        //compute vertical position
        switch (this.vPos){
            case top:
                rectSnY1 = 2;
                rectSnY2 = rectSnY1 + 2 + textHeight + 2;
                rectSpY1 = rectSnY2 + 2;
                rectSpY2 = rectSpY1 + 2 + textHeight + 2;
                break;
            case middle:
                rectSnY1 = (mcDisplayHeight / 2) - 1 - 2 - textHeight - 2;
                rectSnY2 = rectSnY1 + 2 + textHeight + 2;
                rectSpY1 = rectSnY2 + 2;
                rectSpY2 = rectSpY1 + 2 + textHeight + 2;
                break;
            case bottom:
                rectSpY2 = mcDisplayHeight - 2;
                rectSpY1 = rectSpY2 - 2 - textHeight - 2;
                rectSnY2 = rectSpY1 - 2;
                rectSnY1 = rectSnY2 - 2 - textHeight - 2;
                break;
        }
        //ZTS.LOGGER.info("Computed Draw Position: rectX1=" + rectX1 + ", rectX2=" + rectX2 + ", rectSnY1=" + rectSnY1 + ", rectSnY2=" + rectSnY2 + ", rectSpY1=" + rectSpY1 + ", rectSpY2=" + rectSpY2);

    }

    public void computeTextPos(Text displayTxt) {

        mcDisplayWidth = client.getWindow().getScaledWidth();
        mcDisplayHeight = client.getWindow().getScaledHeight();

        int textWidth = client.textRenderer.getWidth(displayTxt);
        int textHeight = client.textRenderer.fontHeight;

        switch (this.hPos){
            case left:
                rectX1 = 2;
                rectX2 = rectX1 + 2 + textWidth + 2;
                break;
            case middle:
                rectX1 = (mcDisplayWidth / 2) - (textWidth / 2) - 2;
                break;
            case right:
                rectX1 = mcDisplayWidth - textWidth - 2;
                break;
        }


        switch (this.vPos){
            case bottom:
                rectSnY1 = mcDisplayHeight - textHeight - 2;
                break;
            case middle:
                rectSnY1 = (mcDisplayHeight / 2) + textHeight/2;
                break;
            case top:
                rectSnY1 = 2 ;
                break;
        }
        //ZTS.LOGGER.info("Computed Text Position:rectX1=" + rectX1 + ", rectSnY1=" + rectSnY1);
    }
    //computeDrawPos()を強制実行
    public void forceComputeDrawPos(){
        mcDisplayWidth = -1;
        mcDisplayHeight = -1;
        computeDrawPos();
    }

    /*
    public static void render(DrawContext context) {
        TextRenderer textRenderer = client.textRenderer;
        int x = 10;
        int y = 10;

        //String hudPosition_v = ConfigManager.getHudPosition_v();
        //String hudPosition_h = ConfigManager.getHudPosition_h();
        String hudPosition_v = "bottom";
        String hudPosition_h = "left";



        if (hudPosition_v.equals("middle")) {
            //x = (client.getWindow().getScaledWidth() - textRenderer.getWidth("sneak")) / 2;
            y = (client.getWindow().getScaledHeight() - textRenderer.fontHeight * 2) / 2;
        } else if (hudPosition_v.equals("bottom")) {
            //x = 10;
            y = client.getWindow().getScaledHeight() - textRenderer.fontHeight * 2 - 10;
        }
        if (hudPosition_h.equals("middle")) {
            x = (client.getWindow().getScaledWidth() - textRenderer.getWidth("sneak")) / 2;
        } else if (hudPosition_h.equals("right")) {
            x=client.getWindow().getScaledWidth() - textRenderer.getWidth("sneak") -10;
        }

        renderHudBox(context, textRenderer, "sneak", true, client.player.isSneaking(), x, y);
        renderHudBox(context, textRenderer, "sprint", true, client.player.isSprinting(), x, y + textRenderer.fontHeight + 5);
    }

    private static void renderHudBox(DrawContext context, TextRenderer textRenderer, String label, boolean toggle, boolean active, int x, int y) {
        int colorBox = toggle ? 0x600000FF : 0x60FFFFFF;
        int colorText = active ? 0xFFFF00 : 0x000000;

        // Use DrawContext methods for drawing
        context.fill(x - 2, y - 2, x + textRenderer.getWidth(label) + 2, y + textRenderer.fontHeight + 2, colorBox);
        context.drawText(textRenderer, label, x, y, colorText, false);
    }*/

}
