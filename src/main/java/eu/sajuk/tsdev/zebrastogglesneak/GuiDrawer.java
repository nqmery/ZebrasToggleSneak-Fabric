package eu.sajuk.tsdev.zebrastogglesneak;


import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;

import eu.sajuk.tsdev.zebrastogglesneak.ZebrasToggleSneak.horizontal;
import eu.sajuk.tsdev.zebrastogglesneak.ZebrasToggleSneak.vertical;

public class GuiDrawer {

    //variables
    private final MinecraftClient client;
    private TextRenderer textRenderer;


    //test
    private horizontal hPos;
    private vertical vPos;
    private Text sprintTxt, sneakTxt, onlyTxt;
    private int mcDisplayWidth = -1, mcDisplayHeight = -1;
    private int rectX1, rectX2;
    private int rectSnY1, rectSnY2, rectSpY1, rectSpY2;
    private final ZebrasToggleSneak ZTS;

    public final boolean shadow = true;

    //constructor
    public GuiDrawer(ZebrasToggleSneak zTS, MinecraftClient clientInstance) {
        this.client = clientInstance;
        this.ZTS = zTS;
        this.hPos = horizontal.left; this.vPos = vertical.bottom;
        sprintTxt = Text.translatable("zebrastogglesneak.display.label.sprint"); // Text.translatable : 1.19 and later
        sneakTxt = Text.translatable("zebrastogglesneak.display.label.sneak");
    }

    public void init(ZebrasToggleSneak modInstance) {

        // Register the HUD render callback
        HudRenderCallback.EVENT.register((MatrixStack matrices, float tickDelta) -> {
            if (client.player != null) {
                this.render(matrices);
                //ZebrasToggleSneak.LOGGER.info("init hud render callback");
            }
        });
    }

    public void setDrawPosition(horizontal hPos, vertical vPos) {

        this.hPos = hPos; this.vPos = vPos;
        sprintTxt = Text.translatable("zebrastogglesneak.display.label.sprint"); // Text.translatable : 1.19 and later
        sneakTxt = Text.translatable("zebrastogglesneak.display.label.sneak");


    }



    public void render(MatrixStack matrices){

        textRenderer = client.textRenderer;

        // null check
        Text sne = (sneakTxt != null) ? sneakTxt : Text.literal("");
        Text spr = (sprintTxt != null) ? sprintTxt : Text.literal("");


        switch (ZTS.getStatusDisplay()){
            case color_coded:
                //sneak
                DrawableHelper.fill(matrices, rectX1, rectSnY1, rectX2, rectSnY2, ZTS.isToggleSneakEnabled()?0xC40000C4 : 0x40C4C4C4);
                textRenderer.drawWithShadow(matrices, sne, (float)( rectX1 + 2), (float)(rectSnY1 + 2),(client.player != null &&  client.player.isSneaking())?0x00FFFF00 : 0x00404040);
                //sprint
                DrawableHelper.fill(matrices, rectX1, rectSpY1, rectX2, rectSpY2, ZTS.isToggleSprintEnabled()?0xC40000C4 : 0x40C4C4C4);
                textRenderer.drawWithShadow(matrices, spr,(float)(rectX1 + 2), (float)(rectSpY1 + 2),
                        (ZTS.getToggleSprintState() == ZebrasToggleSneak.toggleState.toggle || ZTS.getToggleSprintState() == ZebrasToggleSneak.toggleState.hold)?0x00FFFF00 : 0x00404040);
                break;
            case text_only:

                onlyTxt = getDisplayText();
                computeTextPos(onlyTxt);
                textRenderer.drawWithShadow(matrices, onlyTxt, rectX1, rectSnY1,0xC0FFFFFF);
                break;
            case no_display:
                //do nothing
                break;
        }
    }

    //return display text
    private Text getDisplayText(){
        StringBuilder sb = new StringBuilder();
        sb.append("");

        switch (ZTS.getToggleSneakState()){
            case hold:
                sb.append("[Sneaking (Key Held)]");
                break;
            case toggle:
                sb.append("[Sneaking (Toggled)]");
                break;
            default:
                if(!ZTS.isToggleSneakEnabled() &&client.player != null && client.player.isSneaking()){
                    sb.append("[Sneaking (Key Held)]");
                    break;
                }
                switch (ZTS.getToggleSprintState()){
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

        return Text.literal(sb.toString());
    }

    public void computeDrawPos(){
        if(client.getWindow() == null) return;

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

    private int textWidthBuffer = -1;

    public void computeTextPos(Text displayTxt) {

        int textWidth = client.textRenderer.getWidth(displayTxt);
        if(textWidthBuffer == textWidth) return; //skip if text width not changed
        textWidthBuffer = textWidth;
        int textHeight = client.textRenderer.fontHeight;

        mcDisplayWidth = client.getWindow().getScaledWidth();
        mcDisplayHeight = client.getWindow().getScaledHeight();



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



}
