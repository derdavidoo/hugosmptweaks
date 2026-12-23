package de.hugosmp.tweaks;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.components.toasts.ToastManager;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;

final class TpaToast implements Toast {
    private final TpaRequest request;
    private final Component title;
    private final Component hint;
    private final int accentColor;
    private final int hintColor;
    private final int width;
    private final AcceptanceWindow window;

    TpaToast(Font font, TpaRequest request, KeyMapping key, Runnable action) {
        this.request = request;
        boolean here = request.type() == TpaRequest.Type.TPAHERE;
        accentColor = here ? 0xFFFFA64D : 0xFF69E2BE;
        hintColor = here ? 0xFFFFCB91 : 0xFF91ECD3;
        title = Component.translatable(here ? "hugosmp_tweaks.tpahere.title" : "hugosmp_tweaks.tpa.title",
                request.player());
        hint = key.isUnbound() ? Component.translatable("hugosmp_tweaks.tpa.unbound")
                : Component.translatable("hugosmp_tweaks.tpa.accept", key.getTranslatedKeyMessage());
        width = Math.max(DEFAULT_WIDTH, 20 + Math.max(font.width(title), font.width(hint)));
        window = new AcceptanceWindow(action);
    }

    TpaRequest request() {
        return request;
    }

    @Override
    public int width() {
        return width;
    }

    @Override
    public Visibility getWantedVisibility() {
        return finished() ? Visibility.HIDE : Visibility.SHOW;
    }

    @Override
    public void update(ToastManager manager, long fullyVisibleFor) {
        window.update(Util.getMillis(), fullyVisibleFor);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, Font font, long fullyVisibleFor) {
        graphics.fill(0, 0, width, height(), 0xF0181D26);
        graphics.fill(0, 0, 3, height(), accentColor);
        graphics.text(font, title, 10, 5, 0xFFFFFFFF, false);
        graphics.text(font, hint, 10, 18, hintColor, false);
    }

    void accept(long now) {
        window.accept(now);
    }

    void dismiss() {
        window.dismiss();
    }

    boolean finished() {
        return window.finished();
    }

    @Override
    public void onFinishedRendering() {
        dismiss();
    }
}
