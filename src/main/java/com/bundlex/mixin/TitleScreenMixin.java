package com.bundlex.mixin;

import com.bundlex.UpdateAlertState;
import com.bundlex.gui.ModUpdateAlertScreen;
import com.bundlex.update.GitHubUpdateChecker;
import com.bundlex.update.UpdateInfo;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin extends Screen {
    protected TitleScreenMixin(net.minecraft.text.Text title) {
        super(title);
    }

    @Inject(method = "init", at = @At("TAIL"), require = 0)
    private void bundlex$showUpdateAlertOnce(CallbackInfo ci) {
        if (!UpdateAlertState.shouldShowOnTitle() || this.client == null) {
            return;
        }

        UpdateInfo update = GitHubUpdateChecker.getAvailableUpdate().orElse(null);
        if (update == null) {
            return;
        }

        UpdateAlertState.markShown();
        this.client.setScreen(new ModUpdateAlertScreen((TitleScreen) (Object) this, update));
    }
}
